package com.bigsinger.tvtank;

import com.bigsinger.controls.ControllerActivity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;

public final class MainActivity extends ControllerActivity {
    private TankView game;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        game=new TankView(this);
        setContentView(game);
        // 提前取焦，避免从触摸切到遥控器时第一下方向键只用于查找焦点。
        game.requestFocus();
        fullscreen();
    }

    @SuppressWarnings("deprecation")
    private void fullscreen() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN |
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    @Override public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (focus) fullscreen();
        else if (game!=null) game.suspend();
    }

    @Override protected boolean control(KeyEvent event) {
        return game!=null && game.key(event);
    }
    @Override protected void disconnected(int id){if(game!=null)game.disconnected(id);}

    @Override public void onBackPressed() { game.back(); }

    @Override public void dump(String prefix,java.io.FileDescriptor fd,java.io.PrintWriter out,String[] args) {
        super.dump(prefix,fd,out,args);
        if(game!=null)out.println(prefix+"TVTank "+game.state());
    }

    @Override protected void onPause() {
        game.suspend();
        super.onPause();
    }

    @Override protected void onDestroy() {
        game.release();
        super.onDestroy();
    }
}
