package com.bigsinger.controls;

/** 横屏 1280×720 设计坐标。左手从落指处滑动，右手独立按住动作键。 */
public final class ThumbInput {
    public static final int IDLE=-1, OUTSIDE=-2, CONSUMED=-3, OK=4;
    public static final float Y=540, CENTER=664;
    static final float TRAVEL=61;
    private static final float START=16, STOP=10, TURN=1.24f;
    private int stick=-1, action=-1, direction=IDLE;
    private float inset, originX, originY, dx, dy;
    private boolean directed;

    public void layout(float extraWidthPerSide){
        inset=Math.max(0,extraWidthPerSide);
    }
    public float left(){return 132-inset;}
    public float right(){return 1170+inset;}
    public float fieldWidth(){return 812+2*inset;}
    public int direction(){return direction;}
    public boolean pressing(){return action>=0;}
    public boolean active(){return stick>=0 || action>=0;}
    public boolean steering(){return stick>=0;}
    // 只约束图形位置，避免遮挡棋盘或在屏幕边缘被截掉。判向始终以落指处为准。
    float baseX(){return steering()?Math.max(left()-34,Math.min(left()+27,originX)):left();}
    float baseY(){return steering()?Math.max(Y-36,Math.min(Y+78,originY)):Y;}
    float offsetX(){return dx;}
    float offsetY(){return dy;}

    private void center(){
        stick=direction=IDLE;
        dx=dy=0;directed=false;
    }
    public void clear(){center();action=IDLE;}

    /** 在左下留白内任意位置落指只建立原点，不根据触屏位置猜方向。 */
    public int press(int id,float x,float y){
        if(id<0)return OUTSIDE;
        if(x>=left()-132 && x<left()+125 && y>=Y-132 && y<=720){
            if(steering()||action==id)return CONSUMED;
            stick=id;originX=x;originY=y;
            return CONSUMED;
        }
        if(x>=right()-98 && x<=right()+110 && Math.abs(y-Y)<=126)
            return pressOk(id);
        return OUTSIDE;
    }
    public int pressOk(int id){
        if(id<0)return OUTSIDE;
        if(pressing()||stick==id)return CONSUMED;
        action=id;
        return OK;
    }
    public int move(int id,float x,float y){
        if(id!=stick || id<0)return OUTSIDE;
        float u=x-originX,v=y-originY;
        float distance=u*u+v*v;
        float scale=distance>TRAVEL*TRAVEL?TRAVEL/(float)Math.sqrt(distance):1;
        dx=u*scale;dy=v*scale;
        // 回中阈值低于启动阈值。越过对角线一定角度才换向，避免斜推反复触发。
        float threshold=direction==IDLE?START:STOP;
        int next=IDLE;
        if(distance>=threshold*threshold){
            float ax=Math.abs(u),ay=Math.abs(v);
            int horizontal=u<0?0:2,vertical=v<0?1:3;
            if(direction==horizontal&&ax*TURN>=ay || direction==vertical&&ay*TURN>=ax)
                return CONSUMED;
            next=ax>ay?horizontal:vertical;
        }
        if(direction==next)return CONSUMED;
        direction=next;
        if(next!=IDLE)directed=true;
        return next;
    }
    /** 极短划动可能只有 DOWN 和 UP。已经触发过的手势不在抬指时再走一步。 */
    public int lastMove(int id,float x,float y){
        if(id!=stick||id<0)return OUTSIDE;
        return directed?CONSUMED:move(id,x,y);
    }
    public int release(int id){
        if(id<0)return OUTSIDE;
        if(id==stick){center();return IDLE;}
        if(id==action){action=IDLE;return OK;}
        return OUTSIDE;
    }
}
