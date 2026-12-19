package com.bigsinger.arcade;

import android.graphics.*;

final class Surface extends P {
    Canvas c;
    private final Paint b=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect=new RectF();
    private final Path path=new Path();
    private Shader gradient;
    private int top,bottom;
    boolean extend;
    Surface(){b.setTypeface(Typeface.DEFAULT_BOLD);b.setStrokeCap(Paint.Cap.ROUND);}
    @Override public void fold(float centerX,float amount){c.save();c.scale(amount,1,centerX,0);}
    private void ink(int rgb){b.setColor(rgb|0xff000000);}
    public void box(float x,float y,float w,float h,int color,float r){
        if(w<=0||h<=0)return;
        ink(color);rect.set(x,y,x+w,y+h);
        if(r<=0)c.drawRect(rect,b);else c.drawRoundRect(rect,r,r,b);
    }
    public void oval(float x,float y,float rx,float ry,int color){
        ink(color);rect.set(x-rx,y-ry,x+rx,y+ry);c.drawOval(rect,b);
    }
    public void line(float x,float y,float u,float v,float w,int color){
        ink(color);b.setStrokeWidth(w);c.drawLine(x,y,u,v,b);
    }
    public void poly(int color,float... xy){
        ink(color);path.rewind();path.moveTo(xy[0],xy[1]);
        for(int i=2;i<xy.length;i+=2)path.lineTo(xy[i],xy[i+1]);
        path.close();c.drawPath(path,b);
    }
    public void word(String s,float x,float y,float size,int color,float max,int align){
        if(s==null||s.length()==0)return;
        ink(color);b.setTextSize(size);
        b.setTextAlign(align==0?Paint.Align.CENTER:align>0?Paint.Align.RIGHT:Paint.Align.LEFT);
        float n=b.measureText(s);
        if(n>max)b.setTextSize(size*max/n);
        c.drawText(s,x,y-(b.ascent()+b.descent())/2,b);
    }
    public void grad(int a,int z){
        if(a!=top||z!=bottom||gradient==null){
            top=a;bottom=z;
            gradient=new LinearGradient(0,0,0,640,a|0xff000000,z|0xff000000,Shader.TileMode.CLAMP);
        }
        b.setShader(gradient);c.drawRect(extend?-1500:0,0,extend?2300:800,640,b);b.setShader(null);
    }
    public void push(float x,float y,float scale,float degrees){
        c.save();c.translate(x,y);c.scale(scale,scale);c.rotate(degrees);
    }
    public void pop(){c.restore();}
}
