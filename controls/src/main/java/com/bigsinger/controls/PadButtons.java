package com.bigsinger.controls;

import java.util.HashMap;

/** 有些系统把另一支手柄同时按下同名键报告成重复。仅纠正跨设备的首按。 */
final class PadButtons {
    private final HashMap<Integer,Integer> held=new HashMap<>();
    int repeat(int id,int button,boolean down,int repeat){
        int bit=1<<button;
        Integer old=held.get(id);
        int before=old==null?0:old;
        if(!down){
            int after=before&~bit;
            if(after==0)held.remove(id);else held.put(id,after);
        }else if((before&bit)==0){
            if(repeat>0)for(int other:held.values()){
                if((other&bit)!=0){repeat=0;break;}
            }
            held.put(id,before|bit);
        }
        return repeat;
    }
    void remove(int id){held.remove(id);}
    void clear(){held.clear();}
}
