package com.bigsinger.tvboard;

import android.content.SharedPreferences;
import android.os.Bundle;

public final class MainActivity extends com.bigsinger.arcade.PlayActivity {
    @Override public Play create(){return new Play();}
    @Override public void onCreate(Bundle state){
        // 只迁移保留的两类单人棋局。旧空间留作备份，旧版其他编号不能套用新棋种。
        SharedPreferences next=getSharedPreferences(new Play().storage(),0);
        if(!next.getBoolean("migrated",false)){
            SharedPreferences old=getSharedPreferences("arcade."+Play.class.getName(),0);
            SharedPreferences.Editor edit=next.edit().putBoolean("mute",old.getBoolean("mute",false));
            for(int i=1;i<=2;i++){
                if(old.contains("run"+i))edit.putString("run"+i,old.getString("run"+i,null));
                edit.putInt("best"+i,old.getInt("best"+i,0));
                if(old.getInt("mode",-1)==i)edit.putInt("mode",i).putBoolean("resume",old.getBoolean("resume",false));
            }
            edit.putBoolean("migrated",true).apply();
        }
        super.onCreate(state);
    }
}
