package com.bigsinger.tvtank;

import android.content.res.Resources;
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
    static final int FIRST=100, STRIDE=85;
    private static final int NAVY=0x0e1a2e, INK=0x081121, TEXT=0xfff6de, MUTED=0xb2c6d9,
            GOLD=0xffcd48, MINT=0x61e1b2, RED=0xff8164, CYAN=0x67dafa;
    private static final String[] MODE={"经典守卫","绿洲夺旗","智械对决","闪电突袭","钢铁围城","协同破阵"};
    private static final String[] DESC={"守住基地，击退装甲部队","收集三面旗帜，返回基地","单挑战术 AI，先得三分获胜","限时 90 秒，连击赚取倍分","绕到侧后，击破两辆巨型战车","与电脑僚车合攻双塔和总部"};
    private static final String[] SPEED={"休闲","标准","挑战"};
    private static final String[] STRATEGY={"追踪","预判","闪避","瞄准","破墙"};
    private static final String[] BOT={"猎手","截击","哨兵"};
    private static final String[] HINTS={"方向键","OK","返回键"};
    private static final String[] SCORES={"经典","夺旗","对决","突袭","围城","协同"};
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

    void draw(Canvas canvas,TankView v,int direction,boolean trigger) {
        c=canvas;
        art(scene,0,0,1280,720);
        if (v.page==MENU) menu(v);
        else {
            c.drawColor(0xdd071225);
            Game g=v.profile.game();
            battle(g);
            left(v,direction);
            right(v,trigger);
            if (v.page!=PLAY) popup(v);
            else if (g.state==CLEARED) {
                panel(450,293,380,122,NAVY,GOLD);
                mid("关卡胜利",640,333,36,GOLD);
                mid("奖励  +500",640,379,24,TEXT);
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
                cut(x-4,y-4,w+8,81,10,INK);
                cut(x,y,w,73,8,0xda791e);
                cut(x,y,w,69,8,GOLD);
                box(x+7,y+1,w-14,4,0xffef98);
                arrow(x+22,y+36,1,INK,4);
            } else {
                cut(x,y,w,72,6,0x344b65);
                cut(x+2,y+2,w-4,68,5,0x1c3049);
            }
            icon(i==TEAM?8:24+i,731,y+11,50);
            bold(MODE[i],810,y+21,26,focus?INK:TEXT);
            Game slot=p.slots[i];
            boolean resume=slot!=null && !slot.ended();
            String desc=resume?"第 "+slot.level+" 关   ·   "+slot.score+" 分":DESC[i];
            text(desc,810,y+51,19,focus?0x503015:0xb4c8db);
            if (resume) {
                cut(1120,y+17,77,39,4,focus?INK:0x32526b);
                mid("续玩",1158,y+36,19,focus?GOLD:MINT);
            } else {
                arrow(1175,y+36,1,focus?INK:0x7591ac,4);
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
        if (g.mode==TEAM) for(int i=0;i<3;i++) if(g.forts[i]>0) {
            int x=FORTS[i]%W*CELL,y=FORTS[i]/W*CELL;
            boolean locked=i==2&&g.forts[0]+g.forts[1]>0;
            cut(x+3,y+3,46,46,6,locked?MUTED:RED);
            cut(x+7,y+7,38,38,5,INK);
            mid(i<2?"塔":"总",x+26,y+23,20,locked?MUTED:TEXT);
            for(int j=0;j<g.forts[i];j++)box(x+10+j*9,y+37,7,4,locked?MUTED:GOLD);
        }
        for(int p=0;p<W*H;p++) if (g.map.land[p]==TREE) {
            int x=p%W, y=p/W;
            if (near(g.player,x,y,.9f)) {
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
            box(x-6,y-6,12,14,s.friendly?GOLD:RED);box(x-3,y-6,6,10,TEXT);
            c.restore();
        }
        for(int i=0;i<g.effects.size();i++) explode(g.effects.get(i));
        if (g.messageTime>0) {
            cut(322,12,240,42,5,INK);
            mid(g.message,442,32,22,GOLD);
        }
        if (g.freeze>0 || g.fortify>0 || g.player.shield>0) {
            int ticks=g.freeze>0?g.freeze:g.fortify>0?g.fortify:g.player.shield;
            int color=g.freeze>0?0xd1aeff:g.fortify>0?GOLD:CYAN;
            float length=g.freeze>0?360:g.fortify>0?720:540;
            float px=(g.player.x+.5f)*CELL, py=(g.player.y+.5f)*CELL;
            float bar=py>H*CELL-42?py-28:py+24;
            box(px-20,bar,40,5,INK);
            box(px-19,bar+1,38*Math.min(1,ticks/length),3,color);
        }
        c.restore();
    }

    private void vehicle(Game g,Tank t) {
        float x=(t.x+.5f)*CELL, y=(t.y+.5f)*CELL;
        float d=t.kind==TITAN?67:48;
        if(t.burst>0) {
            for(int j=0;j<18;j++) {
                box(x-3+j*13*DX[t.dir],y-3+j*13*DY[t.dir],6,6,RED);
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
        if (t.shield>0 || t.bonus || (g.freeze>0 && t.kind!=0)) {
            int color=t.shield>0?CYAN:t.bonus?GOLD:0xa0e2ff;
            int a=t.bonus?6:12;
            int radius=(t.shield>0?25:23)+(g.time/7%2)*2;
            for(int i=-1;i<=1;i+=2) for(int j=-1;j<=1;j+=2) {
                box(x+i*radius-(i>0?a:0),y+j*radius-2,a,3,color);
                box(x+i*radius-2,y+j*radius-(j>0?a:0),3,a,color);
            }
        }
        if(t.kind==TITAN||t.kind==ALLY){
            float by=y<43?y+34:y-39;
            box(x-27,by,54,6,INK);box(x-26,by+1,52*t.hp/(t.kind==ALLY?3:g.bossHp),4,t.kind==ALLY?CYAN:RED);
        }
        if (t.flash>0) icon(29,x-16,y-16,32);
        if (t.kind==0) {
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

    private void left(TankView v,int direction) {
        Profile p=v.profile;
        Game g=p.game();
        panel(17,19,151,278,NAVY,0x425875);
        icon(29,31,36,30);
        bold("本局得分",66,51,20,TEXT);
        number(Integer.toString(g.score),93,101,34,GOLD,134);
        box(31,136,122,2,0x30445e);
        mid("累计积分",93,169,20,MUTED);
        number(Long.toString(p.total),93,204,25,TEXT,135);
        cut(30,242,126,38,5,0x213953);
        mid("限速  "+SPEED[g.speed],93,261,18,CYAN);
        if (v.touch) {
            icon(g.mode==TEAM?8:24+g.mode,28,336,35);
            bold(MODE[g.mode],72,353,22,TEXT);
            for (int d=0;d<4;d++) {
                int x=101+DX[d]*59, y=528+DY[d]*62;
                cut(x-30,y-30,60,65,6,INK);
                cut(x-30,y-30,60,60,6,d==direction?GOLD:0x3c5573);
                arrow(x,y,d,d==direction?INK:TEXT,5);
            }
            mid("移动",101,528,18,MUTED);
        } else {
            panel(17,318,151,379,NAVY,0x425875);
            mid("得分排行",93,353,23,TEXT);
            box(33,379,118,2,0x384e67);
            for(int i=0;i<5;i++) {
                int y=411+i*58;
                Profile.Record r=p.top[i];
                boolean current=r!=null && r.id==g.id;
                if(current) cut(23,y-19,139,54,4,0x27415a);
                mid(Integer.toString(i+1),39,y,20,i==0?GOLD:MUTED);
                label(r==null?"—":Integer.toString(r.score),153,y,22,current?GOLD:TEXT,DIGITS,Paint.Align.RIGHT,95);
                if (r!=null) label(SCORES[r.mode],152,y+21,16,MUTED,NORMAL,Paint.Align.RIGHT,96);
            }
        }
    }

    private void right(TankView v,boolean trigger) {
        Game g=v.profile.game();
        boolean automatic=v.profile.automatic();
        panel(1110,19,152,362,NAVY,0x425875);
        if (v.touch) {
            cut(1122,32,128,52,5,0x324962);
            mid("Ⅱ  暂停",1186,58,22,TEXT);
        } else {
            icon(g.mode==TEAM?8:24+g.mode,1119,39,33);
            bold(MODE[g.mode],1158,56,21,TEXT);
        }
        if (g.mode==RUSH) {
            int s=(g.remaining+59)/60;
            number(s/60+":"+(s%60<10?"0":"")+s%60,1186,119,32,s<=10?RED:GOLD,137);
        } else mid("第 "+g.level+" 关",1186,119,26,GOLD);
        box(1125,150,121,2,0x384e67);
        String note, detail;
        switch(g.mode) {
            case GUARD: note="剩余敌军"; detail=(g.quota-g.kills)+" / "+g.quota; break;
            case FLAGS: note=g.flags==7?"返回基地":"夺取旗帜"; detail=Integer.bitCount(g.flags)+" / 3"; break;
            case DUEL:
                note=BOT[g.opponent()]+" · "+(g.foes.isEmpty()?"落败":STRATEGY[g.foes.get(0).plan]);
                detail=g.rounds+" : "+g.defeats; break;
            case RUSH: note="连击倍率"; detail="× "+Math.max(1,g.chain); break;
            case TEAM:
                note=g.forts[0]+g.forts[1]>0?"双塔防御":"总部防御";
                detail=g.forts[0]+g.forts[1]>0?g.forts[0]+" + "+g.forts[1]:g.forts[2]+" / 4";break;
            default:
                int hp=0;
                for (Tank f:g.foes) if (f.kind==TITAN) hp+=f.hp;
                note="双车总装甲"; detail=hp+" / "+(2*g.bossHp);
        }
        mid(note,1186,182,20,MUTED);number(detail,1186,220,27,TEXT,138);
        box(1125,247,121,2,0x384e67);
        icon(23,1125,263,37);bold("× "+g.lives,1183,283,24,TEXT);
        icon(29,1129,319,30);bold("Lv."+g.power,1183,333,22,GOLD);
        if (v.touch) {
            cut(1101,464,159,150,20,0x713623);
            cut(1101,454,159,150,18,trigger?0xf39734:GOLD);
            icon(8,1153,471,54);mid(automatic?"自动开火":"开火",1180,558,26,INK);
        } else {
            panel(1110,402,152,295,NAVY,0x425875);
            for(int i=0;i<3;i++) {
                int y=442+90*i;
                cut(1135,y-18,102,37,5,0x2a405c);
                mid(i==1 && automatic?"自动":HINTS[i],1186,y,20,i==1?GOLD:TEXT);
                mid(i==0?"移动":i==1?(automatic?"持续开火":"手动开火"):"暂停设置",1186,y+41,19,MUTED);
            }
        }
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
            cut(425,y,430,52,5,focus?GOLD:0x223751);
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
