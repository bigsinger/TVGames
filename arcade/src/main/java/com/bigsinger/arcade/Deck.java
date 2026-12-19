package com.bigsinger.arcade;

import android.annotation.SuppressLint;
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
    private static final int MENU=0,PLAY=1,PAUSE=2,OVER=3,RESET=4;
    private static final String[] END={"再来一局","选择模式","退出游戏"};
    private static final String[] ASK={"取消","确认重新开始"};
    private static final String[] ARROWS={"←","↑","→","↓"};
    private static final int[] X={1087,1149,1211,1149}, H={457,394,457,520};
    private final PlayActivity host;
    private final SharedPreferences prefs;
    private final Surface p=new Surface();
    private final SoundPool audio=new SoundPool(6,AudioManager.STREAM_MUSIC,0);
    private final int[] sounds=new int[10];
    private final long[] lastSound=new long[10];
    private int variation;
    private static final int HOLD=780, SHOW=2280, UNLOCK=2680;
    private final String[] pause={"继续游戏","音效","重新开始","选择模式","保存并退出"};
    private Game game;
    private int page,focus,best,heldFor,primary=-1,secondary=-1;
    private boolean muted,failed,blocked;
    private long last,residual,lastBack,entered;
    private float zoom,ox,oy;
    private String slot(){return "run"+game.mode;}
    Deck(PlayActivity host){
        super(host);this.host=host;
        game=host.create();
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
        for(int i=0;i<ids.length;i++)sounds[i]=audio.load(host,ids[i],1);
        setFocusableInTouchMode(true);
        setClickable(true);
        setSoundEffectsEnabled(false);
        focus=Math.max(0,Math.min(game.modes.length-1,prefs.getInt("mode",0)));
        if(prefs.getBoolean("resume",false))open(focus,true);
    }
    void release(){audio.release();}
    private void play(int id){
        if(id<0||muted)return;
        long now=SystemClock.uptimeMillis();
        long interval=now-lastSound[id];
        if(interval<(id==3?115:id==4||id==8?135:48))return;
        lastSound[id]=now;
        float gain=id==0?.42f:id==1||id==2?.48f:id==3?.55f:.77f;
        if(interval<185)gain*=.72f;
        float rate=(id<4||id==5||id==9)?1f+((variation++*7)%9-4)*.013f:1f;
        audio.play(sounds[id],gain,gain,id==6||id==7?4:id>=3?2:1,0,rate);
    }
    private void change(int state){
        game.resetInput();
        game.held=primary=secondary=-1;last=residual=0;
        focus=state==MENU?game.mode:0;
        page=state;entered=SystemClock.uptimeMillis();
        invalidate();
    }
    private void open(int mode,boolean restoring){
        game=host.create();
        String s=prefs.getString("run"+mode,null);
        blocked=false;
        if(s!=null){
            try{
                Game old=Game.read(Base64.decode(s,Base64.NO_WRAP),game.getClass());
                if(old.mode!=mode)throw new IOException();
                old.modes=game.modes;old.goals=game.goals;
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
        best=Math.max(game.score,best);
        SharedPreferences.Editor e=prefs.edit().putInt("mode",game.mode).putInt("best"+game.mode,best)
                .putBoolean("resume",game.result==0);
        if(game.result!=0)e.remove(slot());
        else try{e.putString(slot(),Base64.encodeToString(game.snapshot(),Base64.NO_WRAP));}
        catch(IOException error){failed=true;return false;}
        failed=!e.commit();return !failed;
    }
    void suspend(){
        if(page==PLAY||page==RESET)change(PAUSE);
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
        }else if(game.sound>=0){play(game.sound);game.sound=-1;}
        invalidate();
    }
    private void back(){
        long now=SystemClock.uptimeMillis();
        if(page==MENU||page==OVER)host.finish();
        else if(page==RESET)change(PAUSE);
        else if(lastBack!=0&&now-lastBack<game.backWindow()){
            if(save())host.finish();
        }else if(page==PLAY){change(PAUSE);save();}
        else change(PLAY);
        lastBack=now;
    }
    void up(int k){if(game.held==k)game.held=-1;}
    void down(int k){
        if(k==5){back();return;}
        lastBack=0;
        if(page==PLAY){
            if(k==A&&game.pauseOnOk()){change(PAUSE);save();return;}
            if(k<A){game.held=k;heldFor=0;}
            game.key(k);check();return;
        }
        if(page==OVER&&SystemClock.uptimeMillis()-entered<UNLOCK)return;
        if(k!=A){
            focus=(focus+(k==D||k==R?1:rows()-1))%rows();
            play(0);invalidate();return;
        }
        play(0);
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
            case 1:muted=!muted;prefs.edit().putBoolean("mute",muted).apply();invalidate();break;
            case 2:change(RESET);break;
            case 3:if(save()){prefs.edit().putBoolean("resume",false).apply();change(MENU);}break;
            case 4:if(save())host.finish();break;
        }
    }
    private void fresh(){
        int m=game.mode;game=host.create();game.start(m,(int)System.nanoTime());
        change(PLAY);save();
    }
    private int rows(){return page==MENU?game.modes.length:page==PAUSE?5:page==RESET?2:3;}
    private int pitch(){return rows()>=7?79:90;}
    private int first(){return page==MENU?376-rows()*pitch()/2:411-rows()*34;}
    private int pad(float x,float y){
        for(int k=0;k<4;k++)if(Math.abs(x-X[k])<31&&Math.abs(y-H[k])<31)return k;
        return -1;
    }
    @Override public boolean performClick(){
        super.performClick();
        down(A);
        return true;
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        if(zoom<=0)return true;
        int a=e.getActionMasked(),i=e.getActionIndex(),id=e.getPointerId(i);
        float x=(e.getX(i)-ox)/zoom,y=(e.getY(i)-oy)/zoom;
        if(a==MotionEvent.ACTION_CANCEL){
            primary=secondary=game.held=-1;
        }else if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_POINTER_UP){
            if(id==primary){primary=-1;game.held=-1;}
            if(id==secondary)secondary=-1;
        }else if(a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_POINTER_DOWN){
            if(page!=PLAY){
                if(a!=MotionEvent.ACTION_DOWN)return true;
                if(page==OVER&&SystemClock.uptimeMillis()-entered<UNLOCK)return true;
                int dy=page==MENU?pitch():68, idx=(int)((y-first())/dy);
                if(y>=first()&&idx<rows()&&y<first()+(idx+1)*dy-6
                        &&x>=(page==MENU?660:398)&&x<(page==MENU?1220:882)){
                    focus=idx;performClick();
                }else if(page==MENU&&x<234&&y>600)back();
            }else if(x>=1040&&y>28&&y<118)down(5);
            else if(x>=1040&&y>564&&y<686&&secondary<0){secondary=id;performClick();}
            else if(primary<0){
                int k=pad(x,y);
                if(k!=-1){primary=id;down(k);}
                else if(x>=240&&x<1040&&y>=40&&y<680){
                    primary=id;game.touch(x-240,y-40,true);check();
                }
            }
        }else if(a==MotionEvent.ACTION_MOVE&&page==PLAY&&(i=e.findPointerIndex(primary))>=0){
            x=(e.getX(i)-ox)/zoom;y=(e.getY(i)-oy)/zoom;
            int k=pad(x,y);
            if(k>=0&&k!=game.held)down(k);
            else if(k<0){
                game.held=-1;
                if(x>=240&&x<1040&&y>=40&&y<680){game.touch(x-240,y-40,false);check();}
            }
        }
        return true;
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
        if(page==PLAY)postInvalidateOnAnimation();
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);p.c=c;
        zoom=Math.min(getWidth()/1280f,getHeight()/720f);
        ox=(getWidth()-zoom*1280)/2;oy=(getHeight()-zoom*720)/2;
        c.drawColor(0xff070e20);c.save();c.translate(ox,oy);c.scale(zoom,zoom);
        if(page==MENU)menu();
        else{
            if(page==PLAY)advance();
            playfield(c);
            if(page==OVER)finishScene(c);
            else if(page!=PLAY)overlay(c);
        }
        c.restore();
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
        p.label("方向键选择   ·   OK 开始",260,644,20,SOFT,355);
        p.label("选择玩法",669,first()-54,28,W,315);
        p.word("0"+(focus+1)+"   /   0"+rows(),1210,first()-54,22,a,126,1);
        for(int i=0;i<rows();i++){
            boolean on=i==focus;
            int y=first()+i*pitch(),fg=on?INK:W;
            p.tile(661,y,556,pitch()-11,on?a:0x192943,12);
            p.word(on?"▶":"0"+(i+1),699,y+38,22,on?INK:a,46,0);
            p.label(game.modes[i],737,y+25,26,fg,330);
            p.label(game.goals[i],737,y+(pitch()==79?50:55),18,on?0x213450:SOFT,452);
            if(prefs.contains("run"+i))p.word("续玩",1190,y+25,19,fg,84,1);
        }
        p.label("最佳成绩     "+prefs.getInt("best"+focus,0),667,first()+rows()*pitch()+28,22,a,500);
    }
    private void playfield(Canvas c){
        int a=game.color;
        p.box(235,35,810,650,shade(a,.58f),6);
        c.save();c.translate(240,40);c.clipRect(0,0,800,640);
        game.paint(p);
        if(game.notice>0){
            p.box(133,14,534,43,INK,19);p.word(game.note,400,35,21,Game.Y,512,0);
        }
        c.restore();
        p.rect(35,50,6,30,a);p.label(game.title,53,65,27,W,168);
        p.label(game.modes[game.mode],35,111,21,a,184);
        p.box(26,160,188,190,0x122341,14);
        p.label("得分",44,193,19,SOFT,150);p.label(""+game.score,42,240,41,Game.Y,150);
        p.label("最佳  "+Math.max(best,game.score),44,308,20,W,153);
        p.label("第 "+game.level+" 关",34,405,28,a,180);
        p.label(game.status,34,470,22,W,185);
        p.label(game.detail,34,516,20,SOFT,185);
        p.label("游戏时间",34,606,19,SOFT,180);p.label(clock(game.t),34,649,30,W,180);
        p.tile(1061,42,180,60,0x213654,10);p.text("Ⅱ   暂停",1151,72,22,W);
        p.label("本局目标",1068,160,20,a,172);
        String goal=game.goals[game.mode];
        for(int start=0,row=0;start<goal.length();row++){
            int end=start,width=0;
            while(end<goal.length()){
                int units=goal.charAt(end)<128?1:2;
                if(width+units>16)break;
                width+=units;end++;
            }
            if(end<goal.length()&&Character.isDigit(goal.charAt(end))){
                int next=end;
                while(next>start&&Character.isDigit(goal.charAt(next-1)))next--;
                if(next>start)end=next;
            }
            p.label(goal.substring(start,end),1068,200+row*32,21,W,172);
            start=end;
        }
        p.word(game.keys,1150,316,19,SOFT,186,0);
        for(int i=0;i<4;i++){
            boolean active=game.held==i;
            p.tile(X[i]-28,H[i]-28,56,54,active?a:0x223852,10);
            p.text(ARROWS[i],X[i],H[i]-2,29,active?INK:W);
        }
        p.tile(1060,583,180,79,a,16);
        p.text("OK",1150,604,18,INK);p.word(game.confirm,1150,637,24,INK,160,0);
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
        p.text(won?"挑战成功":"本局结束",640,516,35,color);
        p.word(game.note+"   ·   "+game.score+" 分   ·   "+clock(game.t),640,566,22,W,577,0);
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
        String title=page==PAUSE?"游戏暂停":page==RESET?"重新开始？":game.result==1?"挑战成功":"本局结束";
        p.text(title,640,y-102,36,a);
        String sub=page==PAUSE?(failed?"保存失败，请检查空间":"进度已保存  ·  返回键继续"):
                page==RESET?"当前模式的进度将被替换":game.note+"    得分 "+game.score;
        p.word(sub,640,y-48,21,W,496,0);
        pause[1]="音效    "+(muted?"关闭":"开启");
        String[] items=page==PAUSE?pause:page==RESET?ASK:END;
        for(int i=0;i<n;i++){
            p.tile(399,y+i*68,482,56,i==focus?a:0x1a2e4b,9);
            p.text(items[i],640,y+i*68+28,23,i==focus?INK:W);
        }
    }
}
