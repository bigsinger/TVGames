package com.bigsinger.arcade;

/** 游戏和封面共用的几何绘图接口。颜色采用 RGB，文字纵坐标位于行中。 */
public abstract class P {
    public abstract void box(float x,float y,float w,float h,int c,float radius);
    public abstract void oval(float x,float y,float rx,float ry,int c);
    public abstract void line(float x,float y,float u,float v,float w,int c);
    public abstract void poly(int c,float... xy);
    public abstract void word(String s,float x,float y,float size,int c,float max,int align);
    public abstract void grad(int c,int b);
    public abstract void push(float x,float y,float scale,float degrees);
    public abstract void pop();
    public void at(float x,float y,float scale){push(x,y,scale,0);}
    public void text(String s,float x,float y,float size,int c){word(s,x,y,size,c,790,0);}
    public void label(String s,float x,float y,float size,int c,float w){word(s,x,y,size,c,w,-1);}
    public void rect(float x,float y,float w,float h,int c){box(x,y,w,h,c,0);}
    public void dot(float x,float y,float r,int c){oval(x,y,r,r,c);}
    public void ring(float x,float y,float r,float w,int c,int inside){
        dot(x,y,r,c);dot(x,y,r-w,inside);
    }
    public void tile(float x,float y,float w,float h,int c,float r){
        box(x,y+4,w,h,shade(c,.48f),r);
        box(x,y,w,h,c,r);
        box(x+3,y+2,w-6,Math.min(5,h*.2f),mix(c,0xffffff,.28f),r*.4f);
    }
    public void bead(float x,float y,float r,int c){
        dot(x,y+2,r+1,0x0a1425);dot(x,y,r,shade(c,.55f));
        dot(x,y-r*.14f,r*.84f,c);dot(x-r*.28f,y-r*.46f,r*.22f,mix(c,0xffffff,.8f));
    }
    public void star(float x,float y,float r,int c){
        float[] a=new float[20];
        for(int i=0;i<10;i++){
            double angle=Math.PI*i/5;
            float rad=(i%2==0?r:r*.48f);
            a[2*i]=x+(float)Math.sin(angle)*rad;
            a[2*i+1]=y-(float)Math.cos(angle)*rad;
        }
        poly(c,a);
    }
    public static int shade(int a,float f){return mix(0,a,f);}
    public static int mix(int a,int b,float f){
        int n=Math.max(0,Math.min(256,(int)(256*f)));
        int rb=(((a&0xff00ff)*(256-n)+(b&0xff00ff)*n)>>>8)&0xff00ff;
        return rb|((((a&0xff00)*(256-n)+(b&0xff00)*n)>>>8)&0xff00);
    }
}
