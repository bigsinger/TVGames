package com.bigsinger.controls;

/** 只记录本次在场的两个输入源。Android 设备号可能重用，不写入存档。 */
public final class LocalPlayers {
    public static final int TOUCH=Integer.MIN_VALUE+1;
    private static final int EMPTY=Integer.MIN_VALUE;
    private int first=EMPTY,second=EMPTY;
    public int count(){return first==EMPTY?0:second==EMPTY?1:2;}
    public boolean ready(){return second!=EMPTY;}
    public int seat(int id){return id==EMPTY?0:first==id?1:second==id?2:0;}
    public boolean join(int id){
        if(id==EMPTY||seat(id)!=0||ready())return false;
        if(first==EMPTY)first=id;else second=id;
        return true;
    }
    public boolean lost(int id){
        if(seat(id)==0)return false;
        clear();return true;
    }
    public void clear(){first=second=EMPTY;}
}
