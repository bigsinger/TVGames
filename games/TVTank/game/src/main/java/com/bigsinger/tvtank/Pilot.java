package com.bigsinger.tvtank;

import java.util.Arrays;
import static com.bigsinger.tvtank.Battlefield.*;
import static com.bigsinger.tvtank.Game.*;

/** 每到格心才规划下一步，所有敌车复用同一份搜索空间。 */
final class Pilot {
    private final int[] dist=new int[W*H], queue=new int[W*H];

    void act(Game g,Tank t) {
        t.tick();
        if (t.shield>0 && t.kind!=ALLY) return;
        if (t.vent>0) {t.vent--;return;}
        if (t.burst>0) {
            if (--t.burst==0) g.fire(t);
            return;
        }
        if (t.steps==0) plan(g,t);
        if (t.steps==0) return;
        float stride=Math.min(t.steps/10000f,g.enemySpeed(t)/60);
        if (g.move(t,stride)) {
            t.steps-=Math.round(stride*10000);
            if (t.steps<=0) {
                t.x=Math.round(t.x); t.y=Math.round(t.y); t.steps=0;
            }
        } else {
            // 被另一辆车截停时沿原路退回格心。
            float residual=Math.abs(t.x-Math.round(t.x))+Math.abs(t.y-Math.round(t.y));
            if (residual<.001f) t.steps=0;
            else {
                t.steps=10000-t.steps;
                t.dir=(t.dir+2)%4;
            }
        }
    }

    private void plan(Game g,Tank t) {
        boolean rival=t.kind==RIVAL;
        boolean huntBase=g.mode==GUARD && t.kind!=FAST && (t.kind==HEAVY || g.choose(3)==0);
        int x=Math.round(t.x), y=Math.round(t.y);
        int tx=huntBase ? 8 : Math.round(g.player.x), ty=huntBase ? 12 : Math.round(g.player.y);
        if(t.kind==ALLY){
            int fort=FORTS[g.objective];
            tx=fort%W;ty=fort/W;
            // 先突破随机分配的侧翼，遇敌拦截。两塔倒下后掩护玩家攻击总部。
            boolean cover=g.forts[0]+g.forts[1]==0;
            float best=cover?100:4.5f;
            for(Tank enemy:g.foes){
                float distance=Math.abs(x-enemy.x)+Math.abs(y-enemy.y);
                if(distance<best&&(cover||Math.round(enemy.x)==x||Math.round(enemy.y)==y)){
                    tx=Math.round(enemy.x);ty=Math.round(enemy.y);best=distance;
                }
            }
            if(cover&&g.foes.isEmpty()){tx=6;ty=2;}
        }else if(g.ally!=null&&Math.abs(x-g.ally.x)+Math.abs(y-g.ally.y)<Math.abs(x-tx)+Math.abs(y-ty)){
            tx=Math.round(g.ally.x);ty=Math.round(g.ally.y);
        }
        t.plan=TRACK;
        if (rival) {
            int dodge=dodge(g,t);
            if (dodge>=0) { t.plan=EVADE; t.dir=dodge; t.steps=10000; return; }
            if (tx!=x && ty!=y) {
                // 截击型会提前封堵两格，守望型更偏好卡住射线。
                int lead=g.opponent()==INTERCEPTOR?2:0;
                int px=tx+lead*DX[g.player.dir], py=ty+lead*DY[g.player.dir];
                if (lead>0 && inside(px,py) && !g.map.blocks(py*W+px)) {
                    tx=px; ty=py; t.plan=FLANK;
                }
            }
        }
        boolean lined=tx==x || ty==y;
        if (t.kind==TITAN && !lined && t.cooldown==0 && (Math.abs(tx-x)==1||Math.abs(ty-y)==1)) {
            t.dir=Math.abs(tx-x)==1?(ty>y?2:0):(tx>x?1:3);t.plan=AIM;t.burst=32;return;
        }
        if (lined && t.cooldown==0) {
            t.dir=tx==x ? (ty>y?2:0) : (tx>x?1:3);
            t.plan=AIM;
            if (t.kind==TITAN) t.burst=28;
            else g.fire(t);
            return;
        }
        if (rival && g.opponent()==SENTINEL && lined && t.cooldown<30 &&
                Math.abs(x-tx)+Math.abs(y-ty)>3 && clearSight(g,x,y,tx,ty)) {
            t.dir=tx==x ? (ty>y?2:0) : (tx>x?1:3);
            t.plan=AIM;
            return;
        }
        distances(g,ty*W+tx);
        int best=Integer.MAX_VALUE, direction=-1;
        int offset=g.choose(4);
        boolean detour=!rival && g.choose(5)==0;
        for (int i=0;i<4;i++) {
            int d=(i+offset)%4, nx=x+DX[d], ny=y+DY[d], p=ny*W+nx;
            if (!inside(nx,ny) || g.occupied(t,nx,ny) || dist[p]<0) continue;
            if (g.map.land[p]==CORE) continue;
            int cost=dist[p]*4+(g.map.land[p]==BRICK ? 5 : 0)+(t.dir==(d+2)%4 ? 2 : 0);
            if (detour) cost+=g.choose(15);
            if (cost<best) { best=cost; direction=d; }
        }
        if (direction<0) return;
        t.dir=direction;
        if (g.map.land[(y+DY[direction])*W+x+DX[direction]]==BRICK) {
            t.plan=BREAK;
            g.fire(t);
        } else {
            if (!lined && !rival && t.cooldown==0 && g.choose(4)==0) g.fire(t);
            t.steps=10000;
        }
    }

    private boolean clearSight(Game g,int x,int y,int tx,int ty) {
        int step=Integer.signum(ty-y)*W+Integer.signum(tx-x);
        for (int p=y*W+x+step;p!=ty*W+tx;p+=step) {
            if (g.map.land[p]==STEEL || g.map.land[p]==BRICK) return false;
        }
        return true;
    }

    private void distances(Game g,int from) {
        Arrays.fill(dist,-1);
        dist[from]=0; queue[0]=from;
        int size=1;
        for (int i=0;i<size;i++) {
            int p=queue[i];
            for (int d=0;d<4;d++) {
                int x=p%W+DX[d], y=p/W+DY[d], next=y*W+x;
                if (!inside(x,y) || dist[next]>=0) continue;
                int tile=g.map.land[next];
                if (tile==WATER || tile==STEEL || tile==CORE) continue;
                dist[next]=dist[p]+1;
                queue[size++]=next;
            }
        }
    }

    private int dodge(Game g,Tank t) {
        for (int i=0;i<g.shells.size();i++) {
            Shell s=g.shells.get(i);
            if (!s.friendly || s.dir<0) continue;
            float ahead=DX[s.dir]*(t.x-s.x)+DY[s.dir]*(t.y-s.y);
            float side=DY[s.dir]*(t.x-s.x)+DX[s.dir]*(t.y-s.y);
            if (Math.abs(side)>.55f || ahead<1 || ahead>5) continue;
            for (int d=(s.dir+1)%2;d<4;d+=2) if (g.free(t,t.x+DX[d],t.y+DY[d])) return d;
        }
        return -1;
    }
}
