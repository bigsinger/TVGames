package com.bigsinger.arcade;

import android.annotation.SuppressLint;
import com.bigsinger.controls.ThumbInput;
import com.bigsinger.controls.LocalPlayers;
import com.bigsinger.controls.JoinPanel;
import com.bigsinger.controls.ThumbPad;
import android.content.*;
import android.graphics.*;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.SystemClock;
import android.util.Base64;
import android.view.*;
import java.io.IOException;
import static com.bigsinger.arcade.Game.*;
import static com.bigsinger.arcade.P.*;

@SuppressLint("ViewConstructor")
final class Deck extends View {
    private static final int MENU=0,PLAY=1,PAUSE=2,OVER=3,RESET=4,HELP=5;
    private static final String[] END={"再来一局","选择模式","退出游戏"};
    private static final String[] ASK={"取消","确认重新开始"};
    private final PlayActivity host;
    private final SharedPreferences prefs;
    private final Surface p=new Surface();
    private final SoundPool audio=new SoundPool(6,AudioManager.STREAM_MUSIC,0);
    private final int[] sounds;
    private final long[] lastSound;
    private int musicStream,track=-1;
    private final boolean polish,remix,customAudio;
    private int motor,played,actions,scoreFrom,scoreTo;
    private long scoreAt,motorAt,focusAt;
    private int previousFocus;
    private boolean motorGame(){return game.instrument()==MOTOR;}
    private int variation;
    private static final int HOLD=780, SHOW=2280, UNLOCK=2680;
    private final String[] pause={"继续游戏","音效","重新开始","选择模式","保存并退出","？  玩法帮助"};
    private Game game;
    private final ThumbPad pad=new ThumbPad();
    private final LocalPlayers players=new LocalPlayers();
    private final JoinPanel joinPanel=new JoinPanel();
    private int directionDevice=LocalPlayers.TOUCH;
    private boolean waiting(){return page==PLAY&&game.localPair()&&!players.ready();}
    private void join(int id){
        if(players.join(id)){
            if(id==LocalPlayers.TOUCH)touchPad=true;
            else if(players.seat(LocalPlayers.TOUCH)==0)touchPad=false;
            last=residual=0;lastBack=0;play(0);invalidate();
        }
    }
    void disconnected(int id){
        if(players.lost(id))suspend();
        else if(page==PLAY&&!game.localPair()&&id==directionDevice)clearInput();
    }
    private boolean touchPad;
    private int boardId=-1,lastInput=-1;
    private int helpReturn;
    private float scale,fieldX,fieldY;
    private void help(){
        if(page==HELP){change(helpReturn);return;}
        if(page!=PLAY&&page!=PAUSE)return;
        helpReturn=page;change(HELP);save();
    }
    private int page,focus,best,heldFor;
    private boolean muted,failed,blocked;
    private long last,residual,lastBack,entered;
    private float zoom,ox,oy;
    private String slot(){return "run"+game.mode;}
    Deck(PlayActivity host){
        super(host);this.host=host;
        touchPad=ThumbPad.useTouch(getResources().getConfiguration());
        game=host.create();
        polish=!"飞机大战".equals(game.title);
        remix=polish&&!"乘风水母".equals(game.title)&&!"青蛙过河".equals(game.title);
        prefs=host.getSharedPreferences(game.storage(),Context.MODE_PRIVATE);
        muted=prefs.getBoolean("mute",false);
        int[] ids={com.bigsinger.arcade.R.raw.arc_click,com.bigsinger.arcade.R.raw.arc_shot,com.bigsinger.arcade.R.raw.arc_hit,com.bigsinger.arcade.R.raw.arc_crash,com.bigsinger.arcade.R.raw.arc_gem,
                com.bigsinger.arcade.R.raw.arc_pop,com.bigsinger.arcade.R.raw.arc_lost,com.bigsinger.arcade.R.raw.arc_win,com.bigsinger.arcade.R.raw.arc_chord,com.bigsinger.arcade.R.raw.arc_jump};
        switch(game.instrument()){
            case WOOD:
                ids[0]=com.bigsinger.arcade.R.raw.arc_tap;
                ids[2]=com.bigsinger.arcade.R.raw.arc_wood;
                ids[5]=com.bigsinger.arcade.R.raw.arc_stone;
                break;
            case GLASS:
                ids[1]=com.bigsinger.arcade.R.raw.arc_flick;
                ids[2]=com.bigsinger.arcade.R.raw.arc_glass;
                ids[4]=com.bigsinger.arcade.R.raw.arc_bell;
                ids[5]=com.bigsinger.arcade.R.raw.arc_crystal;
                break;
            case WATER:
                ids[0]=com.bigsinger.arcade.R.raw.arc_drop;
                ids[1]=com.bigsinger.arcade.R.raw.arc_cast;
                ids[3]=com.bigsinger.arcade.R.raw.arc_splash;
                ids[5]=com.bigsinger.arcade.R.raw.arc_ripple;
                ids[9]=com.bigsinger.arcade.R.raw.arc_bloop;
                break;
            case MOTOR:
                ids[1]=com.bigsinger.arcade.R.raw.arc_engine;
                ids[2]=com.bigsinger.arcade.R.raw.arc_pass;
                ids[3]=com.bigsinger.arcade.R.raw.arc_metal;
                ids[5]=com.bigsinger.arcade.R.raw.arc_brake;
                ids[9]=com.bigsinger.arcade.R.raw.arc_rev;
                break;
            case STEEL:
                ids[1]=com.bigsinger.arcade.R.raw.arc_pulse;
                ids[2]=com.bigsinger.arcade.R.raw.arc_metal;
                ids[3]=com.bigsinger.arcade.R.raw.arc_boom;
                ids[5]=com.bigsinger.arcade.R.raw.arc_thud;
                break;
            case SLING:
                ids[0]=com.bigsinger.arcade.R.raw.arc_tap;
                ids[1]=com.bigsinger.arcade.R.raw.arc_split;
                ids[2]=com.bigsinger.arcade.R.raw.arc_metal;
                ids[3]=com.bigsinger.arcade.R.raw.arc_timber;
                ids[5]=com.bigsinger.arcade.R.raw.arc_shard;
                ids[8]=com.bigsinger.arcade.R.raw.arc_boom;
                ids[9]=com.bigsinger.arcade.R.raw.arc_launch;
                break;
            case BLADE:
                ids[0]=com.bigsinger.arcade.R.raw.arc_tap;
                ids[2]=com.bigsinger.arcade.R.raw.arc_thud;
                ids[3]=com.bigsinger.arcade.R.raw.arc_blade;
                ids[4]=com.bigsinger.arcade.R.raw.arc_bell;
                ids[5]=com.bigsinger.arcade.R.raw.arc_metal;
                break;
            case PLUCK:
                ids[0]=com.bigsinger.arcade.R.raw.arc_tap;
                ids[1]=com.bigsinger.arcade.R.raw.arc_string;
                ids[4]=com.bigsinger.arcade.R.raw.arc_harp;
                ids[5]=com.bigsinger.arcade.R.raw.arc_pizz;
                ids[9]=com.bigsinger.arcade.R.raw.arc_skip;
                break;
        }
        int[] bank=host.soundBank();
        customAudio=bank!=null;
        sounds=new int[customAudio?bank.length:13];
        lastSound=new long[sounds.length];
        if(customAudio){
            if(bank.length<12)throw new IllegalArgumentException("音效表至少应有 12 项");
            ids=bank;
        }else if(remix){
            ids[0]=com.bigsinger.arcade.R.raw.arc_cursor;
            ids[3]=game.instrument()==SLING||game.instrument()==BLADE?ids[3]:com.bigsinger.arcade.R.raw.arc_miss;
            ids[4]=com.bigsinger.arcade.R.raw.arc_collect;
            ids[6]=com.bigsinger.arcade.R.raw.arc_returning;ids[7]=com.bigsinger.arcade.R.raw.arc_clear;
            if(game.instrument()!=SLING)ids[8]=com.bigsinger.arcade.R.raw.arc_chain;
            switch(game.instrument()){
                case WOOD:
                    ids[0]=com.bigsinger.arcade.R.raw.arc_felt;ids[2]=com.bigsinger.arcade.R.raw.arc_rubber;ids[4]=com.bigsinger.arcade.R.raw.arc_catch;
                    ids[5]=com.bigsinger.arcade.R.raw.arc_knock;
                    if("棋局雅集".equals(game.title)){ids[3]=com.bigsinger.arcade.R.raw.arc_mallet;ids[2]=com.bigsinger.arcade.R.raw.arc_miss;}
                    if("极光乒乓".equals(game.title))ids[5]=com.bigsinger.arcade.R.raw.arc_mallet;
                    if("数字华容道".equals(game.title))ids[0]=com.bigsinger.arcade.R.raw.arc_slide;
                    if("停车场解堵".equals(game.title))ids[5]=com.bigsinger.arcade.R.raw.arc_slide;
                    if("推箱子".equals(game.title))ids[2]=com.bigsinger.arcade.R.raw.arc_slide;
                    break;
                case GLASS:
                    ids[2]=com.bigsinger.arcade.R.raw.arc_mallet;ids[5]=com.bigsinger.arcade.R.raw.arc_spark;
                    if("2048".equals(game.title))ids[0]=com.bigsinger.arcade.R.raw.arc_slide;
                    break;
                case PLUCK:
                    ids[0]=com.bigsinger.arcade.R.raw.arc_pluck;ids[2]=com.bigsinger.arcade.R.raw.arc_miss;ids[5]=com.bigsinger.arcade.R.raw.arc_pearl;
                    break;
                case WATER:
                    ids[0]=com.bigsinger.arcade.R.raw.arc_pearl;ids[4]=com.bigsinger.arcade.R.raw.arc_wave;
                    if("倒瓶子".equals(game.title))ids[1]=com.bigsinger.arcade.R.raw.arc_pour;
                    if("泡泡爆破".equals(game.title))ids[3]=com.bigsinger.arcade.R.raw.arc_splash;
                    break;
                case STEEL:
                    ids[2]=com.bigsinger.arcade.R.raw.arc_knock;ids[3]=com.bigsinger.arcade.R.raw.arc_timber;
                    break;
                case MOTOR:
                    ids[0]=com.bigsinger.arcade.R.raw.arc_skid;ids[1]=com.bigsinger.arcade.R.raw.arc_rev;ids[3]=com.bigsinger.arcade.R.raw.arc_fender;
                    ids[9]=com.bigsinger.arcade.R.raw.arc_pass; sounds[12]=audio.load(host,com.bigsinger.arcade.R.raw.arc_cruise,1);break;
            }
            sounds[10]=audio.load(host,com.bigsinger.arcade.R.raw.arc_start,1);
            sounds[11]=audio.load(host,com.bigsinger.arcade.R.raw.arc_rest,1);
        }
        for(int i=0;i<ids.length;i++)sounds[i]=audio.load(host,ids[i],1);
        setFocusableInTouchMode(true);
        setClickable(true);
        setSoundEffectsEnabled(false);
        focus=Math.max(0,Math.min(game.modes.length-1,prefs.getInt("mode",0)));
        if(prefs.getBoolean("resume",false))open(focus,true);else describe();
    }
    void release(){stopMusic();stopMotor();audio.release();}
    private void stopMusic(){
        if(musicStream!=0)audio.stop(musicStream);
        musicStream=0;track=-1;
    }
    private void music(){
        if(!customAudio)return;
        int id=page==PLAY&&!muted&&hasWindowFocus()?game.music():-1;
        if(track==id)return;
        stopMusic();
        if(id<0||id>=sounds.length)return;
        float gain=host.soundGain(id);
        musicStream=audio.play(sounds[id],gain,gain,6,-1,1f);
        if(musicStream!=0)track=id;
    }
    private void stopMotor(){if(motor!=0){audio.stop(motor);motor=0;}}
    private void engine(){
        if(!motorGame()||page!=PLAY||muted)return;
        float v=game.engine();
        if(v<.02f){stopMotor();return;}
        long now=SystemClock.uptimeMillis();
        if(now-motorAt<46)return;
        motorAt=now;
        float rate=.64f+v*.82f,volume=.052f+v*.071f;
        if(motor==0)motor=audio.play(sounds[12],volume,volume,5,-1,rate);
        else{audio.setRate(motor,rate);audio.setVolume(motor,volume,volume);}
    }
    String state(){
        return "page="+page+" focus="+focus+" mode="+game.mode+" t="+game.t+" score="+game.score+
            " level="+game.level+" inputs="+actions+" audio="+played+" muted="+muted+" saved="+(!failed&&!blocked)+
            " joined="+players.count()+" p2held="+game.secondHeld+" track="+track+" touch="+touchPad+" held="+game.held+" lastKey="+lastInput+" ok="+pad.input.pressing()+
            " title="+game.title+" status="+game.status+" / "+game.detail+" / "+(touchPad?game.touchLabel():game.confirm)+" "+game.visibleState()+(page==MENU?" preview="+preview(focus):"");
    }
    private void play(int id){
        if(id<0||muted)return;
        long now=SystemClock.uptimeMillis();
        long interval=now-lastSound[id];
        // 连续微调车道时让一次轮胎摩擦声自然衰减，避免密集切片盖过引擎。
        int spacing=motorGame()&&page==PLAY&&id==0?145:id==3?115:id==4||id==8?135:48;
        if(interval<spacing)return;
        lastSound[id]=now;
        if(customAudio){
            float volume=host.soundGain(id);
            if(audio.play(sounds[id],volume,volume,id>=6?4:id>=2?2:1,0,1f)!=0)played++;
            return;
        }
        float gain=id==0?.42f:id==1||id==2?.48f:id==3?.55f:.77f;
        if(interval<185)gain*=.72f;
        if(game.instrument()==MOTOR&&(id==1||id==2||id==5||id==9))gain*=id==9?.32f:.53f;
        float rate=(id<4||id==5||id==9)?1f+((variation++*7)%9-4)*.013f:1f;
        if(remix){
            gain*=id>=6?.65f:id==0?.67f:.79f;
            if(motorGame()&&id==0&&page!=PLAY){if(audio.play(sounds[10],.19f,.19f,1,0,1.2f)!=0)played++;return;}
            if(motorGame()){
                if(id==0){gain=.29f;rate*=.88f+.17f*Math.min(1f,game.engine());}
                // 擦身得分和远距离超车共用声源，用更近、更亮的掠过声提示得分。
                if(id==2)rate*=1.14f;
                if(id==9)rate*=.90f;
            }
            if(id==8&&interval<1000)rate=1.12246f;
        }
        if(audio.play(sounds[id],gain,gain,id==6||id==7?4:id>=3?2:1,0,rate)!=0)played++;
    }
    private void change(int state){
        if(state==MENU||state==OVER)players.clear();
        if(state==PLAY&&game.localPair()&&players.ready())touchPad=players.seat(LocalPlayers.TOUCH)>0;
        if(state!=PLAY)stopMusic();
        if(state!=PLAY)stopMotor();
        if(remix&&page==PLAY&&state==PAUSE&&hasWindowFocus())play(11);
        if(remix&&page==PAUSE&&state==PLAY)play(10);
        clearInput();last=residual=0;
        focus=state==MENU?game.mode:0;
        page=state;entered=SystemClock.uptimeMillis();focusAt=0;
        scoreFrom=scoreTo=game.displayScore();scoreAt=0;
        describe();
        invalidate();
    }
    private void describe(){
        String item=page==MENU?game.modes[focus]:page==PAUSE?pause[focus]:page==RESET?ASK[focus]:page==OVER?END[focus]:
                page==HELP?game.guide():game.modes[game.mode]+"，"+game.keys+"，"+(touchPad?"右下"+game.touchLabel():"确定键"+game.confirm);
        setContentDescription(game.title+"，"+(page==PAUSE?"暂停，":"")+item);
    }
    private void open(int mode,boolean restoring){
        game=host.create();
        String s=prefs.getString("run"+mode,null);
        blocked=false;
        if(s!=null){
            try{
                Game old=Game.read(Base64.decode(s,Base64.NO_WRAP),game.getClass());
                if(old.mode!=mode)throw new IOException();
                old.title=game.title;old.topic=game.topic;old.modes=game.modes;old.goals=game.goals;
                old.restored();game=old;
            }catch(Exception e){
                blocked=!prefs.edit().putString("backup."+mode+"."+System.currentTimeMillis(),s).commit();
                s=null;
                android.widget.Toast.makeText(host,blocked?"进度读取失败，已停止写入":"旧进度异常，已备份",
                        android.widget.Toast.LENGTH_LONG).show();
            }
        }
        if(s==null)game.start(mode,(int)System.nanoTime());
        best=prefs.getInt("best"+mode,0);
        change(restoring&&s!=null?PAUSE:PLAY);
        save();
    }
    private boolean save(){
        if(blocked){failed=true;return false;}
        if(page==MENU)return true;
        best=Math.max(game.displayScore(),best);
        SharedPreferences.Editor e=prefs.edit().putInt("mode",game.mode).putInt("best"+game.mode,best)
                .putBoolean("resume",game.result==0);
        if(game.result!=0)e.remove(slot()).remove("preview"+game.mode);
        else try{
            e.putString(slot(),Base64.encodeToString(game.snapshot(),Base64.NO_WRAP));
            // 与进度一起提交，切换焦点不反序列化其他棋盘。旧局下一次保存时补齐。
            String detail=game.detail;
            if(detail==null||detail.trim().isEmpty()||detail.length()>14)detail=clock(game.t);
            e.putString("preview"+game.mode,game.displayScore()+" 分   ·   "+detail);
        }
        catch(IOException error){failed=true;return false;}
        failed=!e.commit();return !failed;
    }
    void suspend(){
        players.clear();
        if(page==PLAY||page==RESET||page==HELP)change(PAUSE);
        if(page==PAUSE)save();
        audio.autoPause();
    }
    private void check(){
        if(game.result!=0&&page==PLAY){
            game.sound=-1;
            change(OVER);save();
            long transition=entered;
            postDelayed(()->{
                if(page==OVER&&entered==transition&&hasWindowFocus())play(game.result>0?7:6);
            },HOLD);
        }else{
            if(game.sound>=0){play(game.sound);game.sound=-1;}
            if(game.secondary>=0){play(game.secondary);game.secondary=-1;}
        }
        invalidate();
    }
    private void back(){
        if(waiting()){
            if(save()){prefs.edit().putBoolean("resume",false).apply();change(MENU);}
            lastBack=0;return;
        }
        long now=SystemClock.uptimeMillis();
        if(page==MENU||page==OVER)host.finish();
        else if(page==RESET)change(PAUSE);
        else if(lastBack!=0&&now-lastBack<game.backWindow()){
            if(save())host.finish();
        }else if(page==PLAY){change(PAUSE);save();}
        else change(PLAY);
        lastBack=now;
    }
    void up(int k,int id){
        if(page!=PLAY||waiting())return;
        if(game.localPair()){
            if(players.seat(id)==2){if(game.secondHeld==k)game.secondHeld=-1;return;}
            if(players.seat(id)!=1)return;
        }
        if(directionDevice==id&&game.held==k)game.held=-1;
    }
    private boolean second(int id){return game.localPair()&&players.seat(id)==2;}
    private void secondDown(int k){
        if(k<A)game.secondHeld=k;
        lastInput=k;lastBack=0;actions++;game.secondKey(k);check();
    }
    void down(int k){
        if(k==6||page==HELP){
            lastBack=0;
            if(k>=A)help();
            return;
        }
        if(k==5){back();return;}
        lastBack=0;
        if(page==PLAY){
            lastInput=k;
            if(k==A&&game.pauseOnOk()){change(PAUSE);save();return;}
            if(k<A){game.held=k;heldFor=0;}
            actions++;game.key(k);check();return;
        }
        if(page==OVER&&SystemClock.uptimeMillis()-entered<UNLOCK)return;
        if(k!=A){
            previousFocus=focus;focusAt=SystemClock.uptimeMillis();
            if(gridMenu()&&(k==L||k==R)){
                int other=focus<menuRows()?focus+menuRows():focus-menuRows();
                focus=Math.min(rows()-1,other);
            }else focus=(focus+(k==D||k==R?1:rows()-1))%rows();
            describe();play(0);invalidate();return;
        }
        if(!remix||page!=MENU&&page!=PAUSE)play(0);
        if(page==MENU){if(remix)play(10);}
        if(page==MENU){if(!host.launchOther(focus))open(focus,false);}
        else if(page==RESET){
            if(focus==0)change(PAUSE);
            else fresh();
        }else if(page==OVER){
            if(focus==0)fresh();
            else if(focus==1)change(MENU);
            else host.finish();
        }else switch(focus){
            case 0:change(PLAY);break;
            case 1:
                muted=!muted;
                // 连同暂停提示、通关和弦的尾音一起停止，重新开启时不回放旧音。
                if(muted){stopMusic();stopMotor();audio.autoPause();}
                else play(0);
                prefs.edit().putBoolean("mute",muted).apply();
                invalidate();break;
            case 2:change(RESET);break;
            case 3:if(save()){prefs.edit().putBoolean("resume",false).apply();change(MENU);}break;
            case 4:if(save())host.finish();break;
            case 5:help();break;
        }
    }
    private void fresh(){
        int m=game.mode;game=host.create();game.start(m,(int)System.nanoTime());
        change(PLAY);save();
    }
    private int rows(){return page==MENU?game.modes.length:page==PAUSE?pause.length:page==RESET?2:3;}
    private boolean gridMenu(){return page==MENU&&rows()>7;}
    private int menuRows(){return gridMenu()?(rows()+1)/2:rows();}
    private int pitch(){return gridMenu()?Math.min(106,548/menuRows()):rows()>=7?79:90;}
    private int first(){return page==MENU?376-menuRows()*pitch()/2:411-rows()*34;}
    private void clearInput(){
        pad.input.clear();
        boardId=game.held=game.secondHeld=-1;
        game.resetInput();
        heldFor=0;
    }
    void hardware(int k,int id){
        if(waiting()){
            if(k==A)join(id);else if(k==5)back();
            return;
        }
        if(page==PLAY&&game.localPair()&&k<=A){
            if(players.seat(id)==0)return;
            if(second(id)){secondDown(k);return;}
        }
        if(k<A)directionDevice=id;
        if(k<=A&&touchPad&&!(page==PLAY&&players.seat(LocalPlayers.TOUCH)!=0)){
            if(boardId>=0||pad.input.active())clearInput();
            touchPad=false;
            invalidate();
        }
        down(k);
    }
    private void steer(int k){
        if(k==ThumbInput.IDLE)up(second(LocalPlayers.TOUCH)?game.secondHeld:game.held,LocalPlayers.TOUCH);
        else if(k>=L&&k<A){
            if(second(LocalPlayers.TOUCH))secondDown(k);
            else{directionDevice=LocalPlayers.TOUCH;down(k);}
        }
    }
    @Override public boolean performClick(){
        super.performClick();
        if(page==PLAY&&second(LocalPlayers.TOUCH)){
            int action=game.touchKey();
            if(action==A)secondDown(A);
            else{lastBack=0;lastInput=action;actions++;game.secondKey(action);check();}
            return true;
        }
        if(page==PLAY&&game.touchKey()!=A){
            lastBack=0;lastInput=game.touchKey();
            actions++;game.key(lastInput);check();
        }else down(A);
        return true;
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        if(zoom<=0)return true;
        int a=e.getActionMasked();
        if(waiting()){
            if(a==MotionEvent.ACTION_DOWN)join(LocalPlayers.TOUCH);
            return true;
        }
        if(page==PLAY&&game.localPair()&&players.seat(LocalPlayers.TOUCH)==0){
            if(a==MotionEvent.ACTION_DOWN)down(5);
            return true;
        }
        if(a==MotionEvent.ACTION_CANCEL){
            if(page==PLAY&&game.localPair()){
                steer(ThumbInput.IDLE);pad.input.clear();boardId=-1;game.releaseTouch();
            }else clearInput();
            invalidate();return true;
        }
        if(a==MotionEvent.ACTION_MOVE){
            if(page!=PLAY)return true;
            for(int i=0;i<e.getPointerCount();i++){
                int id=e.getPointerId(i);
                float x=(e.getX(i)-ox)/zoom,y=(e.getY(i)-oy)/zoom;
                if(id==boardId){
                    boardTouch(clip((x-fieldX)/scale,0,799),clip((y-fieldY)/scale,0,639),false);check();
                }else steer(pad.input.move(id,x,y));
                if(page!=PLAY)break;
            }
            return true;
        }
        int i=e.getActionIndex(),id=e.getPointerId(i);
        if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_POINTER_UP){
            steer(pad.input.lastMove(id,(e.getX(i)-ox)/zoom,(e.getY(i)-oy)/zoom));
            if(pad.input.release(id)==ThumbInput.IDLE)steer(ThumbInput.IDLE);
            if(id==boardId){boardId=-1;game.releaseTouch();check();}
            invalidate();
            return true;
        }
        if(a!=MotionEvent.ACTION_DOWN&&a!=MotionEvent.ACTION_POINTER_DOWN)return true;
        if(a==MotionEvent.ACTION_DOWN&&!touchPad){
            if(!second(LocalPlayers.TOUCH))game.held=-1;
            touchPad=true;invalidate();
        }
        float x=(e.getX(i)-ox)/zoom,y=(e.getY(i)-oy)/zoom;
        if(page!=PLAY){
            if(a!=MotionEvent.ACTION_DOWN)return true;
            if(page==HELP){help();return true;}
            if(page==OVER&&SystemClock.uptimeMillis()-entered<UNLOCK)return true;
            int dy=page==MENU?pitch():68, idx=(int)((y-first())/dy);
            int height=page==MENU?dy-(gridMenu()?12:11):56;
            if(y>=first()&&idx<rows()&&y<first()+idx*dy+height
                    &&x>=(page==MENU?661:399)&&x<(page==MENU?(gridMenu()?1218:1217):881)){
                if(gridMenu()){
                    if(idx>=menuRows()||x>=932&&x<947)return true;
                    if(x>=947)idx+=menuRows();
                    if(idx>=rows())return true;
                }
                focus=idx;performClick();
            }else if(page==MENU&&x<234&&y>600)back();
            return true;
        }
        // 菜单跳转后，上一页仍按住的手指不能启动下一页的操作。
        if(a==MotionEvent.ACTION_POINTER_DOWN&&!pad.input.active()&&boardId<0)return true;
        lastBack=0;
        float hudX=x+ox/zoom;
        if(hudX>=0&&hudX<226&&y>=0&&y<99){if(hudX<112)help();else down(5);return true;}
        // 棋盘拖动和摇杆互斥，二者都能同时按 OK，抬指顺序不限。
        if(boardId>=0&&x<pad.input.right()-98)return true;
        int k=pad.input.press(id,x,y);
        if(k==ThumbInput.OK)performClick();
        else if(k!=ThumbInput.OUTSIDE)steer(k);
        else if(boardId<0&&!pad.input.steering()&&x>=fieldX&&x<fieldX+800*scale&&y>=fieldY&&y<fieldY+640*scale){
            boardId=id;boardTouch((x-fieldX)/scale,(y-fieldY)/scale,true);check();
        }
        invalidate();
        return true;
    }
    private void boardTouch(float x,float y,boolean first){
        if(second(LocalPlayers.TOUCH))game.secondTouch(x,y,first);
        else game.touch(x,y,first);
    }
    private void advance(){
        long n=System.nanoTime();
        if(last!=0)residual+=Math.min(n-last,100000000);
        last=n;
        while(page==PLAY&&residual>=16666667){
            residual-=16666667;
            if(game.repeat&&game.held>=0&&++heldFor>=18&&(heldFor-18)%7==0)game.hold(game.held);
            game.tick();check();
        }
        engine();
        music();
        if(page==PLAY)postInvalidateOnAnimation();
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);p.c=c;
        zoom=Math.min(getWidth()/1280f,getHeight()/720f);
        ox=(getWidth()-zoom*1280)/2;oy=(getHeight()-zoom*720)/2;
        pad.input.layout(ox/zoom);
        c.drawColor(0xff070e20);c.save();c.translate(ox,oy);c.scale(zoom,zoom);
        if(page==MENU)menu();
        else if(waiting())joinPanel.draw(c,players,game.seatLabel(1),game.seatLabel(2));
        else{
            if(page==PLAY)advance();
            playfield(c);
            if(page==OVER)finishScene(c);
            else if(page!=PLAY){
                float progress=polish?Math.min(1,(SystemClock.uptimeMillis()-entered)/155f):1;
                if(progress<1){
                    postInvalidateOnAnimation();
                    c.saveLayerAlpha(0,0,1280,720,(int)(255*progress),Canvas.ALL_SAVE_FLAG);
                    c.translate(0,14*(1-progress)*(1-progress));
                }
                if(page==HELP)guide(c);else overlay(c);
                if(progress<1)c.restore();
            }
        }
        c.restore();
    }
    private static String number(int n){return n<10?"0"+n:""+n;}
    private String preview(int i){
        return prefs.contains("run"+i)?prefs.getString("preview"+i,""):"";
    }
    private void menu(){
        int a=game.color;
        p.grad(0x132541,INK);
        p.rect(660,0,620,720,INK);
        p.rect(52,52,9,36,a);
        p.label("TV GAMES    /    "+game.topic,79,70,22,a,530);
        p.label(game.title,49,136,51,W,560);
        p.box(48,200,568,382,shade(a,.5f),18);
        p.c.save();
        p.c.clipRect(52,204,612,578);
        p.at(52,204,560f/720);
        game.cover(p);p.pop();p.c.restore();
        p.tile(51,616,164,56,0x213657,10);
        p.text("返回退出",133,644,21,W);
        p.label(touchPad?"轻触右侧玩法开始":"方向键选择   ·   OK 开始",260,644,20,SOFT,355);
        p.label("选择玩法",669,first()-54,28,W,315);
        p.word(number(focus+1)+"   /   "+number(rows()),1210,first()-54,22,a,126,1);
        float slide=polish?Math.min(1,(SystemClock.uptimeMillis()-focusAt)/138f):1;
        if(slide<1)postInvalidateOnAnimation();
        for(int i=0;i<rows();i++){
            boolean on=i==focus;
            int y=first()+i%menuRows()*pitch(),fg=on?INK:W;
            float glow=on?slide:i==previousFocus?1-slide:0;
            int fill=slide>=1?(on?a:0x192943):mix(0x192943,a,glow);
            if(slide<1)fg=glow>.48f?INK:W;
            if(gridMenu()){
                int x=i<menuRows()?661:947;
                p.tile(x,y,271,pitch()-12,fill,12);
                p.label(on?"▶":number(i+1),x+13,y+29,18,on?INK:a,28);
                p.label(game.modes[i],x+47,y+29,23,fg,162);
                if(prefs.contains("run"+i))p.word("续玩",x+257,y+29,17,fg,47,1);
                p.label(game.goals[i],x+14,y+pitch()-40,18,on?0x213450:SOFT,243);
                continue;
            }
            p.tile(661,y,556,pitch()-11,fill,12);
            p.word(on?"▶":"0"+(i+1),699,y+38,22,on?INK:a,46,0);
            p.label(game.modes[i],737,y+25,26,fg,330);
            p.label(game.goals[i],737,y+(pitch()==79?50:55),18,on?0x213450:SOFT,452);
            if(prefs.contains("run"+i))p.word("续玩",1190,y+25,19,fg,84,1);
        }
        int footer=first()+menuRows()*pitch()+28;
        p.label("最佳成绩     "+prefs.getInt("best"+focus,0),667,footer,22,a,206);
        String summary=preview(focus);
        if(!summary.isEmpty())p.word("续玩  "+summary,1215,footer,20,W,326,1);
    }
    private void noticeCard(float x,float y,float w){
        p.box(x-w/2,y-27,w,54,0x353044,11);
        String msg=game.note;
        if(msg.length()<=8){p.word(msg,x,y,23,Game.Y,w-12,0);return;}
        int cut=(msg.length()+1)/2;
        int comma=msg.indexOf('，');
        if(comma>=3&&Math.abs(comma+1-cut)<=2)cut=comma+1;
        p.word(msg.substring(0,cut).trim(),x,y-12,20,Game.Y,w-12,0);
        p.word(msg.substring(cut).trim(),x,y+12,20,Game.Y,w-12,0);
    }
    private void playfield(Canvas c){
        int a=game.color;
        // 固定世界坐标，按可用高度等比放大。边缘延续场景底色，碰撞和触控共用逆变换。
        scale=Math.min(1.30f,getHeight()/zoom/640f);
        if(touchPad)scale=Math.min(scale,pad.input.fieldWidth()/800);
        fieldX=(touchPad?ThumbInput.CENTER:750)-400*scale;fieldY=360-320*scale;
        c.save();c.translate(fieldX,fieldY);c.scale(scale,scale);
        c.clipRect(-1500,0,2300,640);
        p.extend=true;game.paint(p);p.extend=false;
        boolean sideNote=game.notice>0&&game.sideNotice();
        if(game.notice>0&&!sideNote){
            p.box(133,14,534,43,INK,19);p.word(game.note,400,35,21,Game.Y,512,0);
        }
        c.restore();
        long now=SystemClock.uptimeMillis();
        if(scoreTo!=game.displayScore()){
            scoreFrom=scoreTo;scoreTo=game.displayScore();scoreAt=now;
        }
        float progress=polish&&page==PLAY?Math.min(1,(now-scoreAt)/240f):1;
        int value=scoreTo-Math.round((scoreTo-scoreFrom)*(1-progress)*(1-progress));
        if(touchPad){c.save();c.translate(-ox/zoom,0);}
        p.box(15,18,touchPad?226:210,touchPad?384:684,0x0b1930,21);
        p.ring(66,62,28,2,a,0x193250);p.text("?",66,62,33,W);
        p.box(114,34,91,56,0x213654,14);p.text("Ⅱ",160,62,26,W);
        if(touchPad){
            p.label(game.title,32,125,27,W,191);
            p.label(game.modes[game.mode],32,162,21,a,191);
            p.rect(31,184,193,2,0x2c4562);
            p.label("第 "+game.level+" 关",32,212,20,SOFT,98);
            p.word(clock(game.t),224,212,20,SOFT,91,1);
            p.label(""+value,31,sideNote?244:254,32,Game.Y,192);
            if(sideNote)noticeCard(128,289,204);
            else p.label("最佳  "+Math.max(best,game.displayScore()),32,293,18,SOFT,191);
            p.label(game.status,32,334,22,W,191);
            p.label(game.detail,32,371,20,a,191);
            c.restore();
            pad.draw(c,a,game.touchLabel());
            return;
        }
        p.label(game.title,35,135,28,W,173);
        p.label(game.modes[game.mode],35,179,21,a,173);
        p.rect(35,208,169,2,0x2c4562);
        p.label("得分",35,242,18,SOFT,170);
        p.label(""+value,33,287,39,Game.Y,173);
        if(progress<1&&scoreTo>scoreFrom)p.word("+"+(scoreTo-scoreFrom),201,242-10*progress,18,M,90,1);
        p.label("最佳  "+Math.max(best,game.displayScore()),35,338,20,W,170);
        p.label("第 "+game.level+" 关",35,388,23,a,170);
        p.label(game.status,35,444,23,W,173);
        p.label(game.detail,35,486,21,SOFT,173);
        p.label(clock(game.t),35,sideNote?530:557,29,W,170);
        if(sideNote)noticeCard(120,582,184);
        p.box(29,622,182,62,0x223a58,14);
        p.word("OK  "+game.confirm,120,653,21,a,168,0);
    }
    private void guide(Canvas c){
        c.drawColor(0xbf030719);
        int a=game.color;
        p.box(218,76,844,568,shade(a,.65f),26);
        p.box(221,79,838,562,INK,23);
        p.label(game.title+"  /  "+game.modes[game.mode],279,144,34,a,726);
        p.label(game.goals[game.mode],279,211,27,W,726);
        p.rect(279,253,722,2,0x274765);
        p.label(game.keys+"      OK  "+game.confirm,279,300,24,Game.Y,722);
        String[] hints=game.guide().split("\n");
        for(int i=0;i<hints.length&&i<3;i++)p.label(hints[i],279,355+44*i,23,W,722);
        p.label("手机左下滑动摇杆，松手回中。右下按钮"+game.touchLabel()+"，可同时操作",279,495,21,SOFT,722);
        p.box(278,546,724,62,a,14);
        p.text("OK  /  返回键  /  轻触关闭",640,577,23,INK);
    }
    private void finishScene(Canvas c){
        long elapsed=SystemClock.uptimeMillis()-entered;
        if(elapsed<UNLOCK)postInvalidateOnAnimation();
        if(elapsed<HOLD)return;
        if(elapsed>=UNLOCK){overlay(c);return;}
        if(elapsed>=SHOW){
            float v=(elapsed-SHOW)/(float)(UNLOCK-SHOW);
            c.saveLayerAlpha(0,0,1280,720,(int)(255*v),Canvas.ALL_SAVE_FLAG);
            c.translate(0,26*(1-v)*(1-v));overlay(c);c.restore();return;
        }
        boolean won=game.result>0;
        int color=won?Game.Y:F;
        float v=(elapsed-HOLD)/(float)(SHOW-HOLD);
        float f=Math.min(1f,Math.min(v*5,(1-v)*6));
        c.saveLayerAlpha(0,0,1280,720,(int)(255*f),Canvas.ALL_SAVE_FLAG);
        c.translate(0,22*(1-f)*(1-f));
        p.box(322,474,636,131,shade(color,.6f),24);
        p.box(326,478,628,123,INK,21);
        p.text(game.localPair()?"比赛结束":won?"挑战成功":"本局结束",640,516,35,color);
        p.word(game.note+"   ·   "+game.displayScore()+" 分   ·   "+clock(game.t),640,566,22,W,577,0);
        if(won)for(int i=0;i<38;i++){
            float x=640+(i%2==0?1:-1)*(90+((i*73)%330)*v);
            float y=537-v*(550+i*37%540)+560*v*v;
            p.star(x,y,5+i%6,COLORS[i%7]);
        }
        c.restore();
    }
    private void overlay(Canvas c){
        c.drawColor(0xbb030719);
        int a=game.result<0?F:game.color,y=first(),n=rows();
        p.box(362,y-153,556,n*68+179,shade(a,.55f),18);
        p.box(365,y-150,550,n*68+173,INK,16);
        String title=page==PAUSE?"游戏暂停":page==RESET?"重新开始？":game.localPair()?"比赛结束":game.result==1?"挑战成功":"本局结束";
        p.text(title,640,y-102,36,a);
        String sub=page==PAUSE?(failed?"保存失败，请检查空间":"进度已保存  ·  返回键继续"):
                page==RESET?"当前模式的进度将被替换":game.note+"    得分 "+game.displayScore();
        p.word(sub,640,y-48,21,W,496,0);
        pause[1]="音效    "+(muted?"关闭":"开启");
        String[] items=page==PAUSE?pause:page==RESET?ASK:END;
        for(int i=0;i<n;i++){
            p.tile(399,y+i*68,482,56,i==focus?a:0x1a2e4b,9);
            p.text(items[i],640,y+i*68+28,23,i==focus?INK:W);
        }
    }
}
