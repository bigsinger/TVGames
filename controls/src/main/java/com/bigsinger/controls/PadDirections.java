package com.bigsinger.controls;

/** 每台设备单独合并十字键、方向帽和摇杆。值与 ThumbInput 的左上右下顺序相同。 */
final class PadDirections {
    static final int NONE=-1;
    private int pressed,digital=NONE,hat=NONE,stick=NONE;
    int current(){return digital!=NONE?digital:hat!=NONE?hat:stick;}
    void button(int d,boolean down){
        if(down){
            pressed|=1<<d;
            digital=d;
        }else{
            pressed&=~(1<<d);
            if(digital==d)digital=pressed==0?NONE:Integer.numberOfTrailingZeros(pressed);
        }
    }
    void motion(float x,float y,float hx,float hy,float flat){
        hat=axis(hx,hy,hat,0);
        stick=axis(x,y,stick,flat);
    }
    // 双阈值避免回中漂移。斜推时保持原来的主方向，明显越过对角线才转向。
    static int axis(float x,float y,int old,float flat){
        float ax=Math.abs(x),ay=Math.abs(y);
        float enter=Math.max(.48f,Math.min(.85f,flat+.10f)),leave=enter*.64f;
        int dx=x<0?0:2,dy=y<0?1:3;
        if(old==dx&&ax>=leave&&ay<ax+.14f)return dx;
        if(old==dy&&ay>=leave&&ax<ay+.14f)return dy;
        if(Math.max(ax,ay)<enter)return NONE;
        return ax>ay?dx:dy;
    }
}
