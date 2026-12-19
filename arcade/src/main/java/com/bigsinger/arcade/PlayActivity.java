package com.bigsinger.arcade;

import com.bigsinger.controls.ControllerActivity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.WindowManager;

public abstract class PlayActivity extends ControllerActivity {
    private Deck deck;
    public abstract Game create();
    /** 游戏自带音效，索引 10、11 为开始和暂停，之后为扩展音色。缺省沿用大厅音色。 */
    public int[] soundBank(){return null;}
    public float soundGain(int effect){return .5f;}
    public boolean launchOther(int mode){return false;}
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        deck=new Deck(this);
        setContentView(deck);
        deck.requestFocus();
    }
    @Override public void onWindowFocusChanged(boolean focus){
        super.onWindowFocusChanged(focus);
        if(focus)getWindow().getDecorView().setSystemUiVisibility(5894);
        else if(deck!=null)deck.suspend();
    }
    @Override protected void disconnected(int id){if(deck!=null)deck.disconnected(id);}
    @Override protected boolean control(KeyEvent event){
        int k;
        switch(event.getKeyCode()){
            case 21:k=0;break;
            case 19:k=1;break;
            case 22:k=2;break;
            case 20:k=3;break;
            case 23:case 66:case 96:case 160:case 62:k=4;break;
            case 4:case 97:case 111:k=5;break;
            case KeyEvent.KEYCODE_MENU:case KeyEvent.KEYCODE_HELP:k=6;break;
            default:return false;
        }
        if(event.getAction()==KeyEvent.ACTION_UP)deck.up(k,event.getDeviceId());
        else if(event.getAction()==KeyEvent.ACTION_DOWN&&event.getRepeatCount()==0)deck.hardware(k,event.getDeviceId());
        return true;
    }
    @Override public void onBackPressed(){deck.down(5);}
    @Override protected void onPause(){deck.suspend();super.onPause();}
    @Override protected void onDestroy(){deck.release();super.onDestroy();}
    @Override public void dump(String prefix,java.io.FileDescriptor fd,java.io.PrintWriter out,String[] args){
        super.dump(prefix,fd,out,args);
        out.println(prefix+(deck!=null?"TVG "+deck.state():"loading"));
    }
}
