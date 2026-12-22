package com.bigsinger.controls;

import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;

/** 左侧浮动摇杆与右侧动作键，直接绘制在当前游戏的画布上。 */
public final class ThumbPad {
    public final ThumbInput input=new ThumbInput();
    private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final int BASE=0xff0c1a30, FACE=0xff243f5f, WHITE=0xfff2f8ff;
    public static boolean useTouch(Configuration config){
        return (config.uiMode & Configuration.UI_MODE_TYPE_MASK)!=Configuration.UI_MODE_TYPE_TELEVISION
                && config.touchscreen!=Configuration.TOUCHSCREEN_NOTOUCH;
    }

    public ThumbPad(){
        pen.setTypeface(Typeface.DEFAULT_BOLD);
        pen.setTextAlign(Paint.Align.CENTER);
    }
    private void disc(Canvas canvas,float radius,int color){
        pen.setStyle(Paint.Style.FILL);
        pen.setColor(color);
        canvas.drawCircle(0,0,radius,pen);
    }
    private void ring(Canvas canvas,float radius,float width,int color){
        pen.setStyle(Paint.Style.STROKE);
        pen.setStrokeWidth(width);
        pen.setColor(color);
        canvas.drawCircle(0,0,radius,pen);
    }
    private void label(Canvas canvas,String text,int color,float size,float y){
        pen.setTextSize(size);
        float width=pen.measureText(text);
        if(width>139)pen.setTextSize(size*139/width);
        pen.setColor(color);
        canvas.drawText(text,0,y-(pen.ascent()+pen.descent())/2,pen);
    }
    private void joystick(Canvas canvas,int accent){
        boolean active=input.direction()!=ThumbInput.IDLE;
        float dx=input.offsetX(),dy=input.offsetY();
        canvas.save();
        canvas.translate(input.baseX(),input.baseY());
        disc(canvas,96,0xda0c1a30);
        ring(canvas,91,3,input.steering()?accent:0xff516d8e);
        ring(canvas,ThumbInput.TRAVEL,2,0xff304b69);
        if(active){
            pen.setStrokeCap(Paint.Cap.ROUND);
            pen.setStrokeWidth(14);
            pen.setColor(accent);
            canvas.drawLine(0,0,dx,dy,pen);
            disc(canvas,9,accent);
        }
        canvas.save();
        canvas.translate(dx,dy);
        disc(canvas,34,BASE);
        disc(canvas,31,active?accent:FACE);
        ring(canvas,30,3,active?WHITE:accent);
        disc(canvas,9,active?BASE:accent);
        canvas.restore();
        if(!input.steering())label(canvas,"滑动控制",WHITE,19,121);
        canvas.restore();
    }
    public void draw(Canvas canvas,int accent,String action){
        accent|=0xff000000;
        joystick(canvas,accent);
        canvas.save();
        canvas.translate(input.right(),ThumbInput.Y);
        disc(canvas,91,BASE);
        disc(canvas,86,accent);
        disc(canvas,82,BASE);
        boolean pressed=input.pressing();
        disc(canvas,pressed?72:76,pressed?accent:FACE);
        label(canvas,"OK",pressed?BASE:accent,38,-15);
        label(canvas,action,pressed?BASE:WHITE,21,23);
        canvas.restore();
    }
}
