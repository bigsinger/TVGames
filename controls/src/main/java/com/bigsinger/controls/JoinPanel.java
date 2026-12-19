package com.bigsinger.controls;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

/** 1280 × 720 的双人入场面板。两次确认必须来自不同的设备。 */
public final class JoinPanel {
    private static final int GOLD=0xffffcd54,BLUE=0xff6ce0ff,INK=0xff091528,WHITE=0xfffff8eb;
    private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect=new RectF();
    private void box(Canvas c,int x,int y,int w,int h,int radius,int color){
        rect.set(x,y,x+w,y+h);pen.setColor(color);c.drawRoundRect(rect,radius,radius,pen);
    }
    private void label(Canvas c,String s,int x,int y,int size,int color){
        pen.setColor(color);pen.setTextAlign(Paint.Align.CENTER);pen.setTextSize(size);
        c.drawText(s,x,y-(pen.ascent()+pen.descent())/2,pen);
    }
    public void draw(Canvas c,LocalPlayers players,String one,String two){
        c.drawColor(0xbb030711);
        pen.setTypeface(Typeface.DEFAULT_BOLD);
        box(c,239,134,802,452,26,0xff375670);
        box(c,242,137,796,446,24,INK);
        label(c,"双人入场",640,193,36,WHITE);
        for(int j=0;j<2;j++){
            int x=465+350*j,col=j==0?GOLD:BLUE;
            boolean ready=players.count()>j;
            box(c,x-162,245,324,176,17,col);
            if(!ready)box(c,x-159,248,318,170,14,0xff172842);
            label(c,j==0?"1P":"2P",x,285,35,ready?INK:col);
            label(c,j==0?one:two,x,331,23,ready?INK:WHITE);
            label(c,ready?"已就位":j==players.count()?"请按 A / OK":"等待加入",x,383,24,
                    ready?INK:j==players.count()?col:0xff92a5bb);
        }
        label(c,players.count()==0?"两位玩家依次按 A 或 OK 加入":"请换另一支手柄或遥控器按 A / OK",640,468,25,WHITE);
        label(c,"轻触屏幕可加入一位玩家      ·      B / 返回  回到模式选择",640,533,20,0xffafc5e0);
    }
}
