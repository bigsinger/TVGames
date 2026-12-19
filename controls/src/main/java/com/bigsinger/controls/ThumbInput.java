package com.bigsinger.controls;

/** 输入坐标以横屏 1280×720 为基准。方向顺序与大厅一致，左、上、右、下。 */
public final class ThumbInput {
    public static final int IDLE=-1, OUTSIDE=-2, CONSUMED=-3, OK=4;
    public static final float Y=540, CENTER=664;
    private int stick=-1, action=-1, direction=IDLE;
    private float inset;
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
    public void clear(){stick=action=direction=IDLE;}

    /** 只在按下时分配触点。越过边界仍归原手指，经过中心会松开方向。 */
    public int press(int id,float x,float y){
        if(x>=left()-132 && x<left()+125 && Math.abs(y-Y)<=132){
            if(stick>=0)return CONSUMED;
            stick=id;
            return move(id,x,y);
        }
        if(x>=right()-98 && x<=right()+110 && Math.abs(y-Y)<=126)
            return pressOk(id);
        return OUTSIDE;
    }
    public int pressOk(int id){
        if(action>=0)return CONSUMED;
        action=id;
        return OK;
    }
    public int move(int id,float x,float y){
        if(id!=stick || id<0)return OUTSIDE;
        float dx=x-left(),dy=y-Y;
        float ax=Math.abs(dx),ay=Math.abs(dy);
        int next;
        if(dx*dx+dy*dy< (direction==IDLE?22*22:15*15)) next=IDLE;
        else if(direction==0 && dx<0 && ax*1.22f>=ay ||
                direction==2 && dx>0 && ax*1.22f>=ay ||
                direction==1 && dy<0 && ay*1.22f>=ax ||
                direction==3 && dy>0 && ay*1.22f>=ax) return CONSUMED;
        else next=ax>ay?(dx>0?2:0):(dy>0?3:1);
        if(direction==next)return CONSUMED;
        direction=next;
        return direction;
    }
    public int release(int id){
        if(id<0)return OUTSIDE;
        if(id==stick){stick=direction=IDLE;return IDLE;}
        if(id==action){action=IDLE;return OK;}
        return OUTSIDE;
    }
}
