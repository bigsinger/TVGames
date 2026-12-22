package com.bigsinger.tvtank;

import android.content.res.Resources;
import com.bigsinger.controls.ThumbInput;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import static com.bigsinger.tvtank.Battlefield.*;
import static com.bigsinger.tvtank.Game.*;
import static com.bigsinger.tvtank.TankView.*;

/** 以 1280 × 720 为设计坐标。像素图只做最近邻缩放，汉字在设备分辨率下绘制。 */
final class Screen {
    static final int FIRST=96, STRIDE=73;
    private static final int NAVY=0x0e1a2e, INK=0x081121, TEXT=0xfff6de, MUTED=0xb2c6d9,
            GOLD=0xffcd48, MINT=0x61e1b2, RED=0xff8164, CYAN=0x67dafa;
    private static final String[] MODE={"经典守卫","绿洲夺旗","智械对决","闪电突袭","钢铁围城","协同破阵","双人攻坚"};
    private static final String[] DESC={"守住基地，击退装甲部队","收集三面旗帜，返回基地","单挑战术 AI，先得三分获胜","限时 90 秒，连击赚取倍分","绕到侧后，击破两辆巨型战车","与电脑僚车合攻双塔和总部","两人同屏，分路破塔再攻总部"};
    private static final String[] SPEED={"休闲","标准","挑战"};
    private static final String[] STRATEGY={"追踪","预判","闪避","瞄准","破墙"};
    private static final String[] BOT={"猎手","截击","哨兵"};
    private static final String[] SCORES={"经典","夺旗","对决","突袭","围城","协同","双人"};
    private static final Typeface NORMAL=Typeface.create("sans-serif",Typeface.NORMAL);
    private static final Typeface BOLD=Typeface.create("sans-serif",Typeface.BOLD);
    private static final Typeface DIGITS=Typeface.create("monospace",Typeface.BOLD);
    private final Bitmap scene,title,atlas;
    private final Paint brush=new Paint(), font=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect src=new Rect();
    private final RectF dest=new RectF();
    private Canvas c;
    Screen(Resources res) {
        scene=BitmapFactory.decodeResource(res,R.drawable.tank_valley);
        title=BitmapFactory.decodeResource(res,R.drawable.tank_wordmark);
        atlas=BitmapFactory.decodeResource(res,R.drawable.tank_sprites);
    }

    private void box(float x,float y,float w,float h,int color) {
        brush.setColor(0xff000000|color); c.drawRect(x,y,x+w,y+h,brush);
    }

    private void panel(int x,int y,int w,int h,int color,int line) {
        cut(x-3,y-3,w+6,h+10,8,INK);
        cut(x,y,w,h,6,line);
        cut(x+2,y+2,w-4,h-4,5,color);
    }

    private void cut(int x,int y,int w,int h,int bevel,int color) {
        box(x+bevel,y,w-bevel*2,h,color);
        box(x,y+bevel,w,h-bevel*2,color);
        box(x+3,y+3,w-6,h-6,color);
    }

    private void art(Bitmap art,float x,float y,float w,float h) {
        dest.set(x,y,x+w,y+h);
        brush.setAlpha(255);
        c.drawBitmap(art,null,dest,brush);
    }

    private void icon(int id,float x,float y,float size) {
        int sx=(id%8)*32, sy=(id/8)*32;
        src.set(sx,sy,sx+32,sy+32); dest.set(x,y,x+size,y+size);
        brush.setAlpha(255);
        c.drawBitmap(atlas,src,dest,brush);
    }

    private void label(String value,float x,float y,float size,int color,Typeface face,Paint.Align align,float max) {
        font.setColor(0xff000000|color); font.setTypeface(face);
        font.setFakeBoldText(face==BOLD);
        font.setTextAlign(align);
        font.setTextSize(size);
        if (max>0 && font.measureText(value)>max) font.setTextSize(size*max/font.measureText(value));
        c.drawText(value,x,y-(font.ascent()+font.descent())/2,font);
    }

    private void text(String s,float x,float y,float size,int color) {
        label(s,x,y,size,color,NORMAL,Paint.Align.LEFT,0);
    }
    private void bold(String s,float x,float y,float size,int color) {
        label(s,x,y,size,color,BOLD,Paint.Align.LEFT,0);
    }
    private void mid(String s,float x,float y,float size,int color) {
        label(s,x,y,size,color,BOLD,Paint.Align.CENTER,0);
    }
    private void number(String s,float x,float y,float size,int color,float max) {
        label(s,x,y,size,color,DIGITS,Paint.Align.CENTER,max);
    }

    void draw(Canvas canvas,TankView v) {
        c=canvas;
        art(scene,0,0,1280,720);
        if (v.page==MENU) menu(v);
        else {
            c.drawColor(0xdd071225);
            Game g=v.profile.game();
            c.save();
            float center=v.touch?ThumbInput.CENTER:735;
            float zoom=v.touch?Math.min(1.045f,v.pad.input.fieldWidth()/(W*CELL+20)):1.045f;
            c.translate(center,360);c.scale(zoom,zoom);c.translate(-640,-360);
            battle(g);c.restore();
            c.save();
            if(v.touch)c.translate(v.pad.input.left()-132,0);
            left(v);c.restore();
            if(v.touch)v.pad.draw(c,GOLD,v.profile.automatic()?"自动 · 补射":"开火");
            if(v.page==HELP)guide(g);
            else if (v.page!=PLAY) popup(v);
            else if (g.state==CLEARED) {
                c.save();c.translate(center-735,0);
                panel(545,293,380,122,NAVY,GOLD);
                mid("关卡胜利",735,333,36,GOLD);
                mid("奖励  +500",735,379,24,TEXT);c.restore();
            }
        }
        c=null;
    }

    private void menu(TankView view) {
        Profile p=view.profile;
        art(title,50,45,598,145);
        for (int i=0;i<3;i++) {
            box(119+12*i,220+i*6,85-12*i,4,INK);
            box(485,220+i*6,85-12*i,4,INK);
        }
        icon(29,206,207,35);icon(29,448,207,35);
        mid("坦 克 大 战",345,226,36,INK);

        cut(688,28,551,586,12,INK);
        cut(692,32,543,578,10,0x263951);
        cut(695,35,537,572,8,NAVY);
        for(int i=0;i<3;i++) box(723+i*10,56,6,24,GOLD);
        bold("选择模式",769,67,28,TEXT);
        if (view.touch) text("点击开始",1105,68,20,MUTED);
        else text("↑ ↓  切换模式",1055,68,20,MUTED);
        for (int i=0;i<MODE_COUNT;i++) {
            int y=FIRST+i*STRIDE;
            boolean focus=i==p.selected;
            int x=focus?675:713, w=focus?546:500;
            if (focus) {
                cut(x-4,y-4,w+8,70,10,INK);
                cut(x,y,w,62,8,0xda791e);
                cut(x,y,w,59,8,GOLD);
                box(x+7,y+1,w-14,4,0xffef98);
                arrow(x+22,y+31,1,INK,4);
            } else {
                cut(x,y,w,62,6,0x344b65);
                cut(x+2,y+2,w-4,58,5,0x1c3049);
            }
            if(i==PAIR){icon(8,727,y+7,38);icon(8,756,y+19,35);box(768,y+32,11,9,CYAN);}
            else icon(i==TEAM?8:24+i,731,y+7,47);
            bold(MODE[i],810,y+18,24,focus?INK:TEXT);
            Game slot=p.slots[i];
            boolean resume=slot!=null && !slot.ended();
            String desc=resume?"第 "+slot.level+" 关   ·   "+slot.score+" 分":DESC[i];
            text(desc,810,y+45,19,focus?0x503015:0xb4c8db);
            if (resume) {
                cut(1120,y+12,77,39,4,focus?INK:0x32526b);
                mid("续玩",1158,y+31,19,focus?GOLD:MINT);
            } else {
                arrow(1175,y+31,1,focus?INK:0x7591ac,4);
            }
        }
        box(0,631,1280,89,INK); box(0,631,1280,3,0x46556a);
        icon(29,50,656,40);text("累计积分",103,675,22,MUTED);
        label(Long.toString(p.total),213,675,30,GOLD,DIGITS,Paint.Align.LEFT,128);
        box(348,657,2,37,0x394f69);
        text("最高分",380,675,22,MUTED);
        label(p.top[0]==null?"0":Integer.toString(p.top[0].score),476,675,30,TEXT,DIGITS,Paint.Align.LEFT,148);
        if (view.backHint()) mid("再按返回键退出",922,676,25,GOLD);
        else {
            cut(674,650,262,53,6,GOLD);
            boolean resume=p.slots[p.selected]!=null && !p.slots[p.selected].ended();
            mid((view.touch?"":"OK   ")+(resume?"继续作战":"开始游戏"),805,676,24,INK);
            cut(959,650,271,53,6,0x263c55);
            mid((view.touch?"":"‹  ")+"速度上限   "+SPEED[p.speed]+(view.touch?"":"  ›"),1094,676,22,TEXT);
        }
    }

    private void arrow(float x,float y,int dir,int color,int unit) {
        c.save();
        c.rotate(dir*90,x,y);
        for (int i=0;i<4;i++) box(x-(i+.5f)*unit,y+(i-2)*unit,(2*i+1)*unit,unit,color);
        c.restore();
    }
    private static final int CELL=52, X=198, Y=22;
    private void battle(Game g) {
        panel(X-10,Y-10,W*CELL+20,H*CELL+20,0x415575,0x627995);
        box(X-4,Y-4,W*CELL+8,H*CELL+8,INK);
        for(int i=0;i<5;i++) {
            box(X+13+i*11,Y-9,7,4,GOLD);
            box(X+W*CELL-65+i*11,Y+H*CELL+5,7,4,GOLD);
        }
        int floor=g.mode==FLAGS ? 7 : g.mode==DUEL ? 15 : 0;
        c.save();
        c.clipRect(X,Y,X+W*CELL,Y+H*CELL);
        c.translate(X,Y);
        for(int p=0;p<W*H;p++) {
            int x=p%W*CELL,y=p/W*CELL;
            int t=g.map.land[p];
            if (t!=STEEL && t!=WATER && t!=ICE) icon(floor,x,y,CELL);
            if (t==TREE || t==ROAD) continue;
            if (t==BRICK && g.map.bricks[p]!=15) {
                for (int i=0;i<4;i++) if ((g.map.bricks[p]&(1<<i))!=0) {
                    int dx=x+i%2*26,dy=y+i/2*26;
                    c.save(); c.clipRect(dx,dy,dx+26,dy+26);
                    icon(BRICK,x,y,CELL); c.restore();
                }
            } else if (t==WATER) icon((g.time/25+p)%2==0 ? 3:14,x,y,CELL);
            else icon(t,x,y,CELL);
            if (t==CORE && g.mode==GUARD) {
                for(int i=0;i<3;i++) box(x+5+i*15,y+46,12,4,i<g.armor?CYAN:INK);
            }
        }
        for (int i=0;i<g.foes.size();i++) vehicle(g,g.foes.get(i));
        if (g.ally!=null) vehicle(g,g.ally);
        if (g.state!=LOST || g.coreLost) vehicle(g,g.player);
        if (g.assault()) for(int i=0;i<3;i++) if(g.forts[i]>0) {
            int x=FORTS[i]%W*CELL,y=FORTS[i]/W*CELL;
            boolean locked=i==2&&g.forts[0]+g.forts[1]>0;
            cut(x+3,y+3,46,46,6,locked?MUTED:RED);
            cut(x+7,y+7,38,38,5,INK);
            mid(i<2?"塔":"总",x+26,y+23,20,locked?MUTED:TEXT);
            for(int j=0;j<g.forts[i];j++)box(x+10+j*9,y+37,7,4,locked?MUTED:GOLD);
        }
        for(int p=0;p<W*H;p++) if (g.map.land[p]==TREE) {
            int x=p%W, y=p/W;
            if (near(g.player,x,y,.9f)||g.mode==PAIR&&near(g.ally,x,y,.9f)) {
                int layer=c.saveLayerAlpha(x*CELL,y*CELL,(x+1)*CELL,(y+1)*CELL,110,Canvas.ALL_SAVE_FLAG);
                icon(4,x*CELL,y*CELL,CELL); c.restoreToCount(layer);
            } else icon(4,x*CELL,y*CELL,CELL);
        }
        if (g.mode==FLAGS) {
            for(int i=0;i<3;i++) if ((g.flags&(1<<i))==0) {
                int p=FLAG_CELLS[i]; icon(22,p%W*CELL,p/W*CELL,CELL);
            }
        }
        if (g.item>=0 && (g.itemTime>120 || g.time%20<14)) {
            int p=g.itemPos;
            icon(g.item+16,p%W*CELL+3,p/W*CELL+3+(float)Math.sin(g.time*.09)*3,46);
        }
        for(int i=0;i<g.shells.size();i++) {
            Shell s=g.shells.get(i);
            if (s.dir<0) continue;
            float x=(s.x+.5f)*CELL,y=(s.y+.5f)*CELL;
            c.save(); c.rotate(90*s.dir,x,y);
            box(x-3,y+6,6,10,s.friendly?0xdc8527:0xb24241);
            box(x-6,y-6,12,14,s.friendly?(s.assist&&g.mode==PAIR?CYAN:GOLD):RED);box(x-3,y-6,6,10,TEXT);
            c.restore();
        }
        for(int i=0;i<g.effects.size();i++) explode(g.effects.get(i));
        if (g.messageTime>0) {
            cut(322,12,240,42,5,INK);
            label(g.message,442,32,22,GOLD,BOLD,Paint.Align.CENTER,226);
        }
        timers(g,g.player,true);
        if(g.mode==PAIR&&g.ally!=null)timers(g,g.ally,false);
        c.restore();
    }

    private void timers(Game g,Tank t,boolean global) {
        float x=(t.x+.5f)*CELL, y=(t.y+.5f)*CELL;
        int step=y>H*CELL-45?-6:6;
        float bar=step<0?y-29:y+24;
        if(t.shield>0){meter(x,bar,t.shield/540f,CYAN);bar+=step;}
        if(global&&g.freeze>0){meter(x,bar,g.freeze/360f,0xd1aeff);bar+=step;}
        if(global&&g.fortify>0)meter(x,bar,g.fortify/720f,GOLD);
    }
    private void meter(float x,float y,float ratio,int color){
        box(x-20,y,40,5,INK);
        box(x-19,y+1,38*Math.min(1,ratio),3,color);
    }

    private void vehicle(Game g,Tank t) {
        float x=(t.x+.5f)*CELL, y=(t.y+.5f)*CELL;
        float d=t.kind==TITAN?67:48;
        if(t.burst>0) {
            // 三条预警与三发炮弹共用偏移量，水面可穿过，实体掩体处截断。
            for(int lane=-1;lane<=1;lane++){
                float side=lane*Game.SALVO_OFFSET;
                for(int j=2;j<4*W;j++){
                    float u=t.x+DX[t.dir]*j*.25f+DY[t.dir]*side;
                    float v=t.y+DY[t.dir]*j*.25f+DX[t.dir]*side;
                    if(!inside(Math.round(u),Math.round(v)))break;
                    int tile=g.map.land[cell(u,v)];
                    if(tile==BRICK||tile==STEEL||tile==CORE)break;
                    int r=lane==0||t.burst<=10?3:2;
                    box((u+.5f)*CELL-r,(v+.5f)*CELL-r,2*r,2*r,RED);
                }
            }
        }
        c.save(); c.rotate(t.dir*90,x,y);
        box(x-.40f*d,y-.28f*d,.8f*d,d*.79f,0x192536);
        icon(t.kind==ALLY?8:8+t.kind,x-d/2,y-d/2,d);
        if(t.kind==ALLY){
            box(x-21,y-15,6,32,CYAN);box(x+15,y-15,6,32,CYAN);
            box(x-7,y-7,14,14,MINT);
        }
        if(t.kind==TITAN){
            box(x-28,y-31,56,6,INK);box(x-26,y-30,52,4,CYAN);
            box(x-31,y-15,4,32,t.vent>0?GOLD:RED);box(x+27,y-15,4,32,t.vent>0?GOLD:RED);
        }
        if (((int)(t.travel*9)&1)!=0) {
            for(int j=0;j<5;j++) {
                box(x-d*.4f,y+d*(j*.125f-.24f),d*.15f,2,0x394257);
                box(x+d*.25f,y+d*(j*.125f-.24f),d*.15f,2,0x394257);
            }
        }
        if (t.recoil>0) {
            icon(29,x-11,y-d/2-12,22);
        }
        c.restore();
        if (t.shield>0 || t.bonus || (g.freeze>0 && t.kind!=0&&t.kind!=ALLY)) {
            int color=t.shield>0?CYAN:t.bonus?GOLD:0xa0e2ff;
            int a=t.bonus?6:12;
            int radius=(t.shield>0?25:23)+(g.time/7%2)*2;
            for(int i=-1;i<=1;i+=2) for(int j=-1;j<=1;j+=2) {
                box(x+i*radius-(i>0?a:0),y+j*radius-2,a,3,color);
                box(x+i*radius-2,y+j*radius-(j>0?a:0),3,a,color);
            }
        }
        if(t.kind==TITAN||t.kind==ALLY&&g.mode!=PAIR){
            float by=y<43?y+34:y-39;
            box(x-27,by,54,6,INK);box(x-26,by+1,52*t.hp/(t.kind==ALLY?3:g.bossHp),4,t.kind==ALLY?CYAN:RED);
        }
        if (t.flash>0) icon(29,x-16,y-16,32);
        if(g.mode==PAIR&&(t==g.player||t==g.ally)){
            int by=(int)y+(y<44?34:-34);
            cut((int)x-16,by-11,32,22,3,INK);
            mid(t==g.player?"1P":"2P",x,by,16,t==g.player?GOLD:CYAN);
        }else if (t.kind==0) {
            float top=y-34;
            if(y<39) top=y+34;
            arrow(x,top,top<y?2:0,INK,4);
            arrow(x,top,top<y?2:0,GOLD,3);
        }
    }

    private void explode(Impact hit) {
        float x=(hit.x+.5f)*CELL,y=(hit.y+.5f)*CELL;
        int timer=hit.age;
        if (timer<17) {
            float r=(hit.points<0?.4f:1)*(timer<5?timer*5:Math.max(0,33-timer*2));
            for(int j=0;j<9;j++) {
                float dx=(float)Math.cos(j*2.79)*(timer+1)*2,dy=(float)Math.sin(j*2.79)*(timer+1)*2;
                box(x+dx-r*.32f,y+dy-r*.32f,r*.64f,r*.64f,j%2==0?RED:GOLD);
            }
            box(x-r*.55f,y-r*.55f,1.1f*r,1.1f*r,TEXT);
        }
        if (hit.points>0) {
            mid("+"+hit.points,x+2,y-timer+2,22,INK);
            mid("+"+hit.points,x,y-timer,22,GOLD);
        }
    }

    private void left(TankView v) {
        Profile p=v.profile;
        Game g=p.game();
        panel(13,15,196,v.touch?385:690,NAVY,0x425875);
        cut(27,28,70,54,9,0x294766);mid("?",62,55,30,CYAN);
        cut(107,28,88,54,9,0x294766);mid("Ⅱ",151,55,24,TEXT);
        mid(MODE[g.mode],111,119,24,TEXT);
        if(g.mode==RUSH){
            int secs=(g.remaining+59)/60;
            number(secs/60+":"+(secs%60<10?"0":"")+secs%60,111,156,25,secs<=10?RED:GOLD,160);
        }else mid("第 "+g.level+" 关   "+SPEED[g.speed],111,156,21,CYAN);
        box(29,182,164,2,0x344969);
        number(Integer.toString(g.score),111,215,32,GOLD,174);
        label("累计 "+p.total,111,255,19,MUTED,NORMAL,Paint.Align.CENTER,174);
        String note, detail;
        switch(g.mode) {
            case GUARD: note="剩余敌军"; detail=(g.quota-g.kills)+" / "+g.quota; break;
            case FLAGS: note=g.flags==7?"返回基地":"夺取旗帜"; detail=Integer.bitCount(g.flags)+" / 3"; break;
            case DUEL:
                note=BOT[g.opponent()]+" · "+(g.foes.isEmpty()?"落败":STRATEGY[g.foes.get(0).plan]);
                detail=g.rounds+" : "+g.defeats; break;
            case RUSH: note="连击倍率"; detail="× "+Math.max(1,g.chain); break;
            case TEAM:case PAIR:
                note=g.forts[0]+g.forts[1]>0?"双塔防御":"总部防御";
                detail=g.forts[0]+g.forts[1]>0?g.forts[0]+" + "+g.forts[1]:g.forts[2]+" / 4";break;
            default:
                int hp=0;
                for (Tank f:g.foes) if (f.kind==TITAN) hp+=f.hp;
                note="双车总装甲"; detail=hp+" / "+(2*g.bossHp);
        }
        mid(note,111,301,20,MUTED);number(detail,111,337,25,TEXT,162);
        icon(23,28,362,29);bold("×"+g.lives,62,378,19,TEXT);
        if(g.mode==PAIR){
            bold("1P ×"+g.power,94,378,17,GOLD);bold("2P ×"+g.secondPower,146,378,17,CYAN);
        }else{icon(29,111,365,24);bold("Lv."+g.power,140,378,19,GOLD); }
        if(!v.touch){
            mid("得分排行",111,432,22,CYAN);
            for(int i=0;i<5;i++){
                int y=477+i*43; Profile.Record r=p.top[i];
                if(r!=null&&r.id==g.id)cut(24,y-17,173,35,4,0x27415a);
                mid(""+(i+1),38,y,18,i==0?GOLD:MUTED);
                if(r!=null)mid(SCORES[r.mode],78,y,16,MUTED);
                label(r==null?"—":""+r.score,189,y,20,TEXT,DIGITS,Paint.Align.RIGHT,86);
            }
        }
    }
    private void guide(Game g){
        c.drawColor(0xb5050b17);
        panel(235,129,810,462,NAVY,CYAN);
        mid(MODE[g.mode]+"   /   玩法帮助",640,197,33,GOLD);
        mid(DESC[g.mode],640,267,27,TEXT);
        mid("方向键移动，默认自动开火，按 OK 补射或长按连发",640,331,23,TEXT);
        mid(g.mode==PAIR?"金色 1P 与蓝色 2P 共用生命和积分，分别升级火力":"手机左下滑动摇杆转向，右手按 OK 或按住战场开火",640,383,23,TEXT);
        mid("按返回键暂停，可切换自动开火、速度和音效",640,435,23,MUTED);
        cut(383,487,514,60,6,GOLD);
        mid("OK  /  返回键  /  轻触关闭",640,517,22,INK);
    }
    private void popup(TankView v) {
        Game g=v.profile.game();
        c.drawColor(0x9f050b17);
        boolean pause=v.page==PAUSE, confirm=v.page==CONFIRM;
        int top=pause?36:192;
        panel(389,top,502,pause?648:336,NAVY,0x7b96b2);
        String heading=pause?"游戏暂停":confirm?"重新开始？":g.state==TIME_UP?"时间到":g.coreLost?"基地失守":"作战结束";
        mid(heading,640,top+48,36,GOLD);
        String line=confirm?"本模式进度将重置，历史得分保留":pause?DESC[g.mode]:MODE[g.mode]+"    第 "+g.level+" 关    "+g.score+" 分";
        mid(line,640,top+96,21,TEXT);
        if (!pause && !confirm) mid("累计积分   "+v.profile.total,640,top+136,21,MUTED);
        for(int i=0;i<v.popupCount();i++) {
            int y=v.popupStart()+i*ROW_HEIGHT;
            boolean focus=i==v.row;
            cut(425,y,430,48,5,focus?GOLD:0x223751);
            String s;
            if (pause) {
                PauseAction option=PAUSE_OPTIONS[i];
                s=option.label;
                String value=null;
                switch (option) {
                    case FIRE: value=v.profile.automatic()?"开启":"关闭"; break;
                    case SPEED: value=SPEED[g.speed]; break;
                    case AUDIO: value=v.profile.audio?"开启":"关闭"; break;
                    default: break;
                }
                if (value!=null) s+="     ‹   "+value+"   ›";
            } else s=confirm?(i==0?"取消":"确认重开"):(i==0?"再来一局":"切换模式");
            mid(s,640,y+26,23,focus?INK:TEXT);
            if (focus) arrow(454,y+26,1,INK,3);
        }
        if (pause) {
            mid(v.saved?"本局已保存   ·   返回键继续":"存档失败，请检查设备空间",640,611,20,v.saved?MINT:RED);
            mid(v.backHint()?"再次按返回键退出":"快速连按两次返回键退出",640,647,19,v.backHint()?GOLD:MUTED);
        }
    }
}
