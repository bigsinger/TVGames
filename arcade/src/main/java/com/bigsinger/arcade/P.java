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
    public void fold(float centerX,float amount){push(0,0,1,0);}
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
    /** 果园图标，轮廓和果肉纹理同时区分种类。 */
    public void fruit(int kind,float x,float y,float size){
        at(x,y,size/50);
        switch(kind){
            case 0:
                line(0,0,4,-21,4,0x713b32);oval(9,-18,8,4,0x61c246);
                oval(-7,2,13,17,0xed3759);oval(6,2,13,17,0xe53149);
                oval(-10,-6,4,5,0xffb5a4);break;
            case 1:
                poly(0x228565,-24,-11,24,-11,0,24);
                poly(0xb7e965,-21,-11,21,-11,0,20);
                poly(0xf95162,-18,-11,18,-11,0,16);
                dot(-7,-5,2,0x412532);dot(6,-5,2,0x412532);dot(0,4,2,0x412532);break;
            case 2:
                line(-12,11,3,-18,3,0x308256);line(12,11,3,-18,3,0x308256);
                oval(10,-16,8,4,0x8cce51);bead(-10,8,10,0xe52d59);bead(12,11,9,0xb91b4b);break;
            case 3:
                oval(-5,-16,10,5,0x5eae41);
                for(int i=0;i<6;i++)bead(i<3?i*13-13:i==3?-6:i==4?6:0,i<3?-7:i<5?5:16,7,0x9861da);break;
            case 4:
                ring(0,0,21,4,0x4b9d47,0xb4db4e);dot(0,0,8,0xfffac9);
                for(int i=0;i<10;i++)dot((float)Math.cos(i*.628)*11,(float)Math.sin(i*.628)*11,1.7f,0x382836);break;
            case 5:
                ring(0,0,21,3,0xff801f,0xffbe36);
                for(int i=0;i<8;i++)line(0,0,(float)Math.cos(i*.785)*17,(float)Math.sin(i*.785)*17,2,0xffeca3);break;
            case 6:
                poly(0x349c6a,-13,-23,0,-17,12,-23,6,-8,-7,-8);
                oval(0,5,14,17,0xfabf35);
                for(int i=-1;i<=1;i++){line(i*6-4,0,i*6+3,10,2,0xd88920);line(i*6+3,0,i*6-4,10,2,0xd88920);}break;
            case 7:
                oval(0,8,16,14,0x6fba2b);oval(0,-3,10,14,0x94d83f);
                line(0,-13,3,-21,3,0x5c4331);oval(-6,1,3,6,0xdbff80);break;
            case 8:star(0,0,24,0xea9826);star(0,-2,20,0xffde44);break;
            case 9:
                oval(-7,4,13,16,0xff89ab);oval(7,4,13,16,0xee719d);oval(1,-13,12,5,0x58ad46);break;
            case 10:
                oval(1,0,14,20,0x6732ac);oval(-4,-3,5,12,0xaf87eb);star(0,-16,10,0x278549);break;
            default:
                bead(0,0,18,0x4387db);star(0,-9,8,0x15327d);
        }
        pop();
    }
    public static int shade(int a,float f){return mix(0,a,f);}
    public static int mix(int a,int b,float f){
        int n=Math.max(0,Math.min(256,(int)(256*f)));
        int rb=(((a&0xff00ff)*(256-n)+(b&0xff00ff)*n)>>>8)&0xff00ff;
        return rb|((((a&0xff00)*(256-n)+(b&0xff00)*n)>>>8)&0xff00);
    }
}
