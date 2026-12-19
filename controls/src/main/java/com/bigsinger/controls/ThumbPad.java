package com.bigsinger.controls;

import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

/** 只绘制两组按键，不给棋盘加拦截触摸的覆盖层。 */
public final class ThumbPad {
    public final ThumbInput input=new ThumbInput();
    private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF edge=new RectF(-110,-110,110,110);
    private final RectF orbit=new RectF(-76,-76,76,76);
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
    private void label(Canvas canvas,String text,int color,float size,float y){
        pen.setTextSize(size);
        float width=pen.measureText(text);
        if(width>139)pen.setTextSize(size*139/width);
        pen.setColor(color);
        canvas.drawText(text,0,y-(pen.ascent()+pen.descent())/2,pen);
    }
    public void draw(Canvas canvas,int accent,String action){
        accent|=0xff000000;
        canvas.save();
        canvas.translate(input.left(),ThumbInput.Y);
        disc(canvas,118,BASE);
        for(int i=0;i<4;i++){
            boolean on=input.direction()==i;
            pen.setStyle(Paint.Style.STROKE);
            pen.setStrokeCap(Paint.Cap.BUTT);
            pen.setStrokeWidth(70);
            pen.setColor(on?accent:FACE);
            canvas.drawArc(orbit,138,84,false,pen);
            pen.setStrokeWidth(3);
            pen.setColor(on?WHITE:0xff486785);
            canvas.drawArc(edge,139,82,false,pen);
            pen.setStrokeCap(Paint.Cap.ROUND);
            pen.setColor(on?BASE:WHITE);
            pen.setStrokeWidth(7);
            canvas.drawLine(-67,-15,-83,0,pen);
            canvas.drawLine(-83,0,-67,15,pen);
            canvas.rotate(90);
        }
        disc(canvas,32,FACE);
        disc(canvas,8,input.steering()?accent:0xff7797b2);
        canvas.restore();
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
