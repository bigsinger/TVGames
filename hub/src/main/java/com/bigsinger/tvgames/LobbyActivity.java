package com.bigsinger.tvgames;

import com.bigsinger.controls.ControllerActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;

public final class LobbyActivity extends ControllerActivity {
    private LobbyView lobby;
    private SharedPreferences history;
    private boolean opening;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        // 外部首次启动的 Intent 和桌面入口可能不同。复用栈底大厅和已暂停的游戏。
        Intent intent = getIntent();
        if (!isTaskRoot() && Intent.ACTION_MAIN.equals(intent.getAction())
                && (intent.hasCategory(Intent.CATEGORY_LAUNCHER)
                    || intent.hasCategory(Intent.CATEGORY_LEANBACK_LAUNCHER))) {
            finish();
            return;
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        history=getSharedPreferences("hub_history",MODE_PRIVATE);
        lobby=new LobbyView(this,history.getString("last",""));
        setContentView(lobby);
        lobby.requestFocus();
    }

    void launch(LobbyView.Entry game) {
        if (opening) return;
        opening=true;
        // 包固定为当前合集，不能启动独立版或外部安装器。
        startActivity(new Intent().setClassName(this,game.activity));
        history.edit().putString("last",game.id).apply();
    }

    @Override protected void onResume() {
        super.onResume();
        opening=false;
        if (lobby != null) lobby.returned(history.getString("last",""));
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override protected boolean control(KeyEvent event) {
        return lobby!=null && lobby.key(event);
    }
    @Override protected void disconnected(int id){if(lobby!=null)lobby.cancelPress(id);}
    @Override public void dump(String prefix,java.io.FileDescriptor fd,java.io.PrintWriter out,String[] args){
        super.dump(prefix,fd,out,args);
        out.println(prefix+(lobby!=null?"TVG "+lobby.getContentDescription():"loading"));
    }
}
