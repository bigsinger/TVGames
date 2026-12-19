package com.bigsinger.controls;

import android.app.Activity;
import android.hardware.input.InputManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.SparseArray;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;

/** 大厅、共用画布和独立画布的同一个系统输入入口。触摸、音量、主页交给 Android。 */
public abstract class ControllerActivity extends Activity implements InputManager.InputDeviceListener {
    private static final int[] DPAD={KeyEvent.KEYCODE_DPAD_LEFT,KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_RIGHT,KeyEvent.KEYCODE_DPAD_DOWN};
    private final SparseArray<Direction> directions=new SparseArray<>();
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final PadButtons buttons=new PadButtons();
    private InputManager inputs;

    protected abstract boolean control(KeyEvent event);
    protected void disconnected(int deviceId){}
    protected boolean repeatAxis(){return false;}

    private final class Direction implements Runnable {
        final int id;
        final PadDirections state=new PadDirections();
        int active=-1,repeats;
        long press;
        Direction(int id){this.id=id;}
        void update(){
            int next=state.current();
            if(next==active)return;
            handler.removeCallbacks(this);
            if(active>=0)emit(KeyEvent.ACTION_UP,0);
            active=next;
            if(active<0)return;
            repeats=0;press=SystemClock.uptimeMillis();
            emit(KeyEvent.ACTION_DOWN,0);
            if(repeatAxis())handler.postDelayed(this,310);
        }
        void emit(int action,int repeat){
            control(new KeyEvent(press,SystemClock.uptimeMillis(),action,DPAD[active],repeat,0,
                    id,0,0,InputDevice.SOURCE_DPAD));
        }
        @Override public void run(){
            if(active<0||!hasWindowFocus())return;
            emit(KeyEvent.ACTION_DOWN,++repeats);
            handler.postDelayed(this,95);
        }
    }
    private Direction direction(int id){
        Direction d=directions.get(id);
        if(d==null){d=new Direction(id);directions.put(id,d);}
        return d;
    }
    private static float deadzone(InputDevice d,int axis){
        InputDevice.MotionRange range=d==null?null:d.getMotionRange(axis,InputDevice.SOURCE_JOYSTICK);
        return range==null?0:range.getFlat();
    }
    private static float sample(MotionEvent e,int axis,int index){
        return index==e.getHistorySize()?e.getAxisValue(axis):e.getHistoricalAxisValue(axis,index);
    }
    @Override public final boolean dispatchGenericMotionEvent(MotionEvent event){
        if((event.getSource()&InputDevice.SOURCE_CLASS_JOYSTICK)==0)return super.dispatchGenericMotionEvent(event);
        int action=event.getActionMasked();
        Direction d=direction(event.getDeviceId());
        if(action==MotionEvent.ACTION_CANCEL){
            d.state.motion(0,0,0,0,0);d.update();return true;
        }
        if(action!=MotionEvent.ACTION_MOVE)return super.dispatchGenericMotionEvent(event);
        InputDevice dev=event.getDevice();
        float flat=Math.max(deadzone(dev,MotionEvent.AXIS_X),deadzone(dev,MotionEvent.AXIS_Y));
        for(int i=0;i<=event.getHistorySize();i++){
            d.state.motion(sample(event,MotionEvent.AXIS_X,i),sample(event,MotionEvent.AXIS_Y,i),
                    sample(event,MotionEvent.AXIS_HAT_X,i),sample(event,MotionEvent.AXIS_HAT_Y,i),flat);
            d.update();
        }
        return true;
    }
    private static int button(int key){
        for(int i=0;i<4;i++)if(key==DPAD[i])return i;
        switch(key){
            case KeyEvent.KEYCODE_DPAD_CENTER: case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_BUTTON_1: case KeyEvent.KEYCODE_BUTTON_A:return 4;
            case KeyEvent.KEYCODE_BACK: case KeyEvent.KEYCODE_BUTTON_2:
            case KeyEvent.KEYCODE_BUTTON_B:return 5;
            default:return -1;
        }
    }
    @Override public final boolean dispatchKeyEvent(KeyEvent event){
        int key=event.getKeyCode(),index=button(key);
        if(index>=0){
            int repeat=buttons.repeat(event.getDeviceId(),index,
                    event.getAction()==KeyEvent.ACTION_DOWN&&!event.isCanceled(),event.getRepeatCount());
            if(repeat!=event.getRepeatCount())event=KeyEvent.changeTimeRepeat(event,event.getEventTime(),repeat,
                    event.getFlags()&~KeyEvent.FLAG_LONG_PRESS);
        }
        if(key==KeyEvent.KEYCODE_BUTTON_A||key==KeyEvent.KEYCODE_BUTTON_1||
                key==KeyEvent.KEYCODE_BUTTON_B||key==KeyEvent.KEYCODE_BUTTON_2){
            int code=key==KeyEvent.KEYCODE_BUTTON_A||key==KeyEvent.KEYCODE_BUTTON_1?
                    KeyEvent.KEYCODE_DPAD_CENTER:KeyEvent.KEYCODE_BACK;
            if(event.isCanceled()&&event.getAction()==KeyEvent.ACTION_DOWN)return true;
            control(new KeyEvent(event.getDownTime(),event.getEventTime(),event.getAction(),code,
                    event.getRepeatCount(),event.getMetaState(),event.getDeviceId(),event.getScanCode(),
                    event.getFlags(),event.getSource()));
            return true;
        }
        if(index>=0&&index<4){
            InputDevice device=event.getDevice();
            if(device!=null&&((device.getSources()&InputDevice.SOURCE_JOYSTICK)==InputDevice.SOURCE_JOYSTICK||
                    (device.getSources()&InputDevice.SOURCE_GAMEPAD)==InputDevice.SOURCE_GAMEPAD)){
                if(event.getRepeatCount()>0)return true;
                Direction d=direction(event.getDeviceId());
                d.state.button(index,event.getAction()==KeyEvent.ACTION_DOWN&&!event.isCanceled());
                d.update();return true;
            }
        }
        return control(event)||super.dispatchKeyEvent(event);
    }
    @Override public void onInputDeviceAdded(int id){}
    @Override public void onInputDeviceChanged(int id){}
    @Override public void onInputDeviceRemoved(int id){
        Direction d=directions.get(id);
        if(d!=null){handler.removeCallbacks(d);directions.remove(id);}
        buttons.remove(id);
        disconnected(id);
    }
    private void forget(){
        handler.removeCallbacksAndMessages(null);
        directions.clear();buttons.clear();
    }
    @Override protected void onResume(){
        super.onResume();
        inputs=(InputManager)getSystemService(INPUT_SERVICE);
        if(inputs!=null)inputs.registerInputDeviceListener(this,handler);
    }
    @Override protected void onPause(){
        if(inputs!=null)inputs.unregisterInputDeviceListener(this);
        forget();super.onPause();
    }
    @Override public void onWindowFocusChanged(boolean focus){
        if(!focus)forget();
        super.onWindowFocusChanged(focus);
    }
}
