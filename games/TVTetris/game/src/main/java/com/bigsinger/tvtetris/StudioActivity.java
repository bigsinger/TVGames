package com.bigsinger.tvtetris;

import android.content.Intent;
import com.bigsinger.arcade.PlayActivity;

public final class StudioActivity extends PlayActivity {
    @Override public Play create(){return new Play();}
    @Override public int[] soundBank(){return BlockSounds.CLIPS;}
    @Override public float soundGain(int effect){return BlockSounds.GAIN[effect];}
    @Override public boolean launchOther(int mode){
        if(mode!=5)return false;
        startActivity(new Intent(this,MainActivity.class));
        return true;
    }
}
