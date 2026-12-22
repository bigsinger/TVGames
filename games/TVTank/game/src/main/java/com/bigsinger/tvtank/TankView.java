package com.bigsinger.tvtank;

import android.app.Activity;
import com.bigsinger.controls.ThumbInput;
import com.bigsinger.controls.LocalPlayers;
import com.bigsinger.controls.JoinPanel;
import com.bigsinger.controls.ThumbPad;
import android.graphics.Canvas;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;

/** 输入、存档和固定步长时钟都在 UI 线程，暂停时没有后台游戏循环。 */
final class TankView extends View {
    static final int MENU=0, PLAY=1, PAUSE=2, END=3, CONFIRM=4, HELP=5;
    enum PauseAction {
        RESUME("继续作战"), FIRE("自动开火"), SPEED("速度上限"), AUDIO("游戏音效"),
        MODES("切换模式"), RESTART("重新开始"), EXIT("保存并退出"), GUIDE("？  玩法帮助");
        final String label;
        PauseAction(String label) { this.label=label; }
    }
    static final PauseAction[] PAUSE_OPTIONS=PauseAction.values();
    static final int ROW_HEIGHT=54;
    int popupStart() { return page==PAUSE?158:367; }
    int popupCount() { return page==PAUSE?PAUSE_OPTIONS.length:2; }
    private static final int DOUBLE_MS=450;
    private static final long STEP_NS=1_000_000_000L/60;
    private final Activity activity;
    private final SaveStore store;
    private final Screen screen;
    private final SoundPool sounds;
    private final int[] clips=new int[7];
    final Profile profile;
    int page, row, helpReturn;
    boolean touch, saved=true;
    final ThumbPad pad=new ThumbPad();
    final LocalPlayers players=new LocalPlayers();
    final JoinPanel joinPanel=new JoinPanel();
    private static final class Driver {
        int held=-1,tap=-1,tapSteps,device,fireDevice;
        boolean trigger,shot;
        void clear(){held=tap=-1;tapSteps=0;trigger=shot=false;}
        void press(int direction,int id){device=id;held=tap=direction;tapSteps=5;}
        int direction(){
            int d=held>=0?held:tapSteps>0?tap:-1;
            if(tapSteps>0)tapSteps--;
            return d;
        }
    }
    private final Driver one=new Driver(),two=new Driver();
    private boolean pair(){return profile.game()!=null&&profile.game().mode==Game.PAIR;}
    boolean waiting(){return page==PLAY&&pair()&&!players.ready();}
    private void join(int id){
        if(players.join(id)){
            touch=players.seat(LocalPlayers.TOUCH)>0;
            clearInput();lastBack=-1000;play(0);invalidate();
        }
    }
    private Driver driver(int id){return pair()&&players.seat(id)==2?two:one;}
    void disconnected(int id){
        if(players.lost(id))suspend();
        else if(!pair()&&(id==one.device||id==one.fireDevice))clearInput();
    }
    private long lastFrame, residue, lastBack=-1000;
    private float scale, offsetX, offsetY;

    @SuppressWarnings("deprecation")
    TankView(Activity activity) {
        super(activity);
        this.activity=activity;
        store=new SaveStore(activity);
        profile=store.read();
        page=profile.game()==null?MENU:profile.game().ended()?END:PAUSE;
        screen=new Screen(getResources());
        touch=ThumbPad.useTouch(getResources().getConfiguration());
        sounds=new SoundPool(6,AudioManager.STREAM_MUSIC,0);
        int[] ids={R.raw.tank_select,R.raw.tank_shoot,R.raw.tank_impact,R.raw.tank_explode,R.raw.tank_pickup,R.raw.tank_clear,R.raw.tank_defeat};
        for (int i=0;i<clips.length;i++) clips[i]=sounds.load(activity,ids[i],1);
        setFocusable(true);
        setFocusableInTouchMode(true);
        setClickable(true);
        setContentDescription("TVTank 坦克大战");
    }

    private void play(int sound) {
        if (!profile.audio) return;
        float volume=sound==Game.HIT?.22f:.68f;
        sounds.play(clips[sound],volume,volume,1,0,1);
    }

    private void clearInput() {
        pad.input.clear();one.clear();two.clear();
        residue=lastFrame=0;
    }

    private void change(int next) {
        if(next==MENU||next==END)players.clear();
        page=next; row=0;
        if(page==PLAY&&pair()&&players.ready())touch=players.seat(LocalPlayers.TOUCH)>0;
        clearInput(); invalidate();
    }

    private void save() { saved=store.write(profile); }

    void suspend() {
        players.clear();
        if (page==PLAY || page==CONFIRM || page==HELP) change(PAUSE);
        lastBack=-1000;
        save();
    }

    void release() { sounds.release(); }

    private void exit() { suspend(); activity.finish(); }

    boolean backHint() { return SystemClock.uptimeMillis()-lastBack<DOUBLE_MS; }

    private void help() {
        lastBack=-1000;
        if(page==HELP){change(helpReturn);return;}
        if(page!=PLAY&&page!=PAUSE)return;
        helpReturn=page;change(HELP);save();
    }
    void back() {
        if(waiting()){lastBack=-1000;menu();return;}
        if(page==HELP){help();return;}
        if (page==CONFIRM) { change(PAUSE); return; }
        if (backHint()) { exit(); return; }
        lastBack=SystemClock.uptimeMillis();
        if (page==PLAY) { change(PAUSE); save(); }
        else if (page==PAUSE) change(PLAY);
        else if (page==END) menu();
        invalidate();
        postInvalidateDelayed(DOUBLE_MS+10);
    }

    private void menu() { profile.menu(); change(MENU); save(); }

    private void start(boolean fresh) {
        profile.open(fresh);
        change(PLAY);
        save();
    }

    private void speed(int step) {
        profile.speed=(profile.speed+3+step)%3;
        if (profile.game()!=null) profile.game().speed=profile.speed;
        save();
    }

    private void adjust(PauseAction option,int delta) {
        switch (option) {
            case FIRE: profile.toggleFire(); save(); break;
            case SPEED: speed(delta); break;
            case AUDIO: profile.audio=!profile.audio; save(); break;
            default: break;
        }
    }

    private void select() {
        lastBack=-1000;
        play(0);
        switch (page) {
            case MENU: start(false); break;
            case PAUSE:
                switch (PAUSE_OPTIONS[row]) {
                    case RESUME: change(PLAY); break;
                    case MODES: menu(); break;
                    case RESTART: change(CONFIRM); break;
                    case GUIDE: help();break;
                    case EXIT: exit(); break;
                    default: adjust(PAUSE_OPTIONS[row],1);
                }
                break;
            case HELP: help();break;
            case CONFIRM:
                if (row==0) change(PAUSE); else start(true);
                break;
            case END:
                if (row==0) start(true); else menu();
                break;
        }
        invalidate();
    }

    private void navigate(int d) {
        lastBack=-1000;
        int delta=(d==0 || d==3)?-1:1;
        if (page==MENU) {
            if (d%2==0) profile.selected=(profile.selected+Game.MODE_COUNT+delta)%Game.MODE_COUNT;
            else speed(delta);
        } else if (page==PAUSE && d%2==1) {
            adjust(PAUSE_OPTIONS[row],delta);
        } else {
            int count=popupCount();
            row=(row+count+delta)%count;
        }
        play(0); invalidate();
    }

    boolean key(KeyEvent event) {
        boolean down=event.getAction()==KeyEvent.ACTION_DOWN;
        boolean first=down && event.getRepeatCount()==0;
        int d=-1;
        switch (event.getKeyCode()) {
            case KeyEvent.KEYCODE_HELP: case KeyEvent.KEYCODE_MENU:
                if(first)help();return true;
            case KeyEvent.KEYCODE_BACK: case KeyEvent.KEYCODE_ESCAPE: case KeyEvent.KEYCODE_BUTTON_B:
                if (first) back();
                return true;
            case KeyEvent.KEYCODE_DPAD_UP: case KeyEvent.KEYCODE_W: d=0; break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: case KeyEvent.KEYCODE_D: d=1; break;
            case KeyEvent.KEYCODE_DPAD_DOWN: case KeyEvent.KEYCODE_S: d=2; break;
            case KeyEvent.KEYCODE_DPAD_LEFT: case KeyEvent.KEYCODE_A: d=3; break;
            case KeyEvent.KEYCODE_DPAD_CENTER: case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER: case KeyEvent.KEYCODE_BUTTON_A:
            case KeyEvent.KEYCODE_SPACE: break;
            default: return false;
        }
        int id=event.getDeviceId();
        if(waiting()){
            if(first&&d<0)join(id);
            return true;
        }
        if(page==PLAY&&pair()&&players.seat(id)==0)return true;
        Driver owner=driver(id);
        if(first&&touch&&!(page==PLAY&&pair())){touch=false;clearInput();invalidate();}
        if(page==HELP&&d>=0)return true;
        if (page!=PLAY) {
            if (first) { if (d<0) select(); else navigate(d); }
        } else if (d<0) {
            if(first){owner.fireDevice=id;owner.trigger=owner.shot=true;}
            if(!down&&owner.fireDevice==id)owner.trigger=false;
        } else if(first)owner.press(d,id);
        else if(!down&&owner.held==d&&owner.device==id)owner.held=-1;
        return true;
    }

    private void steer(int key) {
        Driver owner=driver(LocalPlayers.TOUCH);
        if(key==ThumbInput.IDLE){owner.held=owner.tap=-1;owner.tapSteps=0;}
        else if (key>=0 && key<ThumbInput.OK) {
            // 摇杆从左开始，战车朝向从上开始。
            owner.press((key+3)%4,LocalPlayers.TOUCH);
            // 短划可能在两帧之间完成。只保留一次转向，不沿用遥控器点按的五帧微调。
            owner.tapSteps=1;
        }
    }

    String state() {
        Game g=profile.game();
        return "page="+page+" row="+row+" touch="+touch+" held="+one.held+" firing="+one.trigger+
                " selected="+profile.selected+" joined="+players.count()+" p2held="+two.held+" p2fire="+two.trigger+
                (pair()?" x2="+g.ally.x+" y2="+g.ally.y+" lives="+g.lives+" power2="+g.secondPower:"")+
                (g==null?"":" mode="+g.mode+" t="+g.time+" level="+g.level+" enemies="+g.foes.size()+
                " x="+g.player.x+" y="+g.player.y+" score="+g.score+" saved="+saved);
    }

    @Override public boolean performClick() {
        super.performClick();
        if(page==PLAY)driver(LocalPlayers.TOUCH).shot=true;
        else select();
        return true;
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (scale==0) return true;
        int action=event.getActionMasked(), idx=event.getActionIndex(), id=event.getPointerId(idx);
        float x=(event.getX(idx)-offsetX)/scale,y=(event.getY(idx)-offsetY)/scale;
        if(waiting()){
            if(action==MotionEvent.ACTION_DOWN)join(LocalPlayers.TOUCH);
            return true;
        }
        if(page==PLAY&&pair()&&players.seat(LocalPlayers.TOUCH)==0){
            if(action==MotionEvent.ACTION_DOWN){change(PAUSE);save();}
            return true;
        }
        Driver owner=driver(LocalPlayers.TOUCH);
        if(action==MotionEvent.ACTION_CANCEL){pad.input.clear();owner.clear();return true;}
        if (action==MotionEvent.ACTION_DOWN || action==MotionEvent.ACTION_POINTER_DOWN) {
            if (action==MotionEvent.ACTION_POINTER_DOWN && (page!=PLAY || !pad.input.active())) return true;
            if (!touch) { touch=true; clearInput(); invalidate(); }
            lastBack=-1000;
            if (page==MENU) {
                int choice=(int)((y-Screen.FIRST)/Screen.STRIDE);
                if (x>692 && x<1245 && y>=Screen.FIRST && choice<Game.MODE_COUNT) {
                    profile.selected=choice; performClick();
                } else if (y>=632) {
                    if (x>972) { speed(1); play(0); invalidate(); }
                    else if (x>625) performClick();
                }
            } else if (page==PLAY) {
                float hudX=x+offsetX/scale;
                if(hudX<210&&y>=0&&y<100){if(hudX<105)help();else{change(PAUSE);save();}}
                else {
                    int k=pad.input.press(id,x,y);
                    if(k==ThumbInput.OUTSIDE && hudX>=257)k=pad.input.pressOk(id);
                    if(k==ThumbInput.OK){owner.fireDevice=LocalPlayers.TOUCH;owner.trigger=owner.shot=true;}
                    else steer(k);
                }
            } else if (page==HELP) {
                help();
            } else if (x>=425 && x<=855) {
                int start=popupStart();
                if (y>=start && y<start+popupCount()*ROW_HEIGHT) {
                    row=(int)((y-start)/ROW_HEIGHT);
                    if (page==PAUSE && PAUSE_OPTIONS[row]==PauseAction.SPEED && x<640) { speed(-1); play(0); invalidate(); }
                    else performClick();
                }
            }
        } else if (action==MotionEvent.ACTION_MOVE && pad.input.steering()) {
            for(int i=0;i<event.getPointerCount();i++){
                steer(pad.input.move(event.getPointerId(i),(event.getX(i)-offsetX)/scale,
                        (event.getY(i)-offsetY)/scale));
            }
        } else if (action==MotionEvent.ACTION_UP || action==MotionEvent.ACTION_POINTER_UP) {
            steer(pad.input.lastMove(id,x,y));
            int released=pad.input.release(id);
            if(released==ThumbInput.IDLE)owner.held=-1;
            if(released==ThumbInput.OK)owner.trigger=false;
        }
        return true;
    }

    private void frame() {
        long now=System.nanoTime();
        if (lastFrame!=0) residue+=Math.min(now-lastFrame,100_000_000L);
        lastFrame=now;
        Game game=profile.game();
        while (residue>=STEP_NS) {
            residue-=STEP_NS;
            int oldLevel=game.level;
            profile.step(one.direction(),one.trigger||one.shot,two.direction(),two.trigger||two.shot);
            one.shot=two.shot=false;
            if (game.sound>0) { play(game.sound); game.sound=0; }
            if (game.ended()) { change(END); save(); break; }
            if (oldLevel!=game.level) save();
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        if (page==PLAY&&!waiting()) frame();
        scale=Math.min(getWidth()/1280f,getHeight()/720f);
        offsetX=(getWidth()-1280*scale)/2; offsetY=(getHeight()-720*scale)/2;
        canvas.drawColor(0xff0c1829);
        canvas.save();
        canvas.translate(offsetX,offsetY);
        canvas.scale(scale,scale);
        pad.input.layout(offsetX/scale);
        if(waiting())joinPanel.draw(canvas,players,"金色战车","蓝色战车");
        else screen.draw(canvas,this);
        canvas.restore();
        if (page==PLAY&&!waiting()) postInvalidateOnAnimation();
    }
}
