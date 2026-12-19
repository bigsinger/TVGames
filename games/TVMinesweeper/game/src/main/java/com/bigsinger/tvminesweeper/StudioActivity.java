package com.bigsinger.tvminesweeper;

import android.content.Intent;
import com.bigsinger.arcade.PlayActivity;

public final class StudioActivity extends PlayActivity {
    @Override public Play create(){return new Play();}
    @Override public boolean launchOther(int mode){
        if(mode!=5)return false;
        startActivity(new Intent(this,com.bigsinger.tvminesweeper.ui.GameActivity.class));
        return true;
    }
}
