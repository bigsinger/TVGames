package com.bigsinger.arcade;

import java.io.*;
import static java.lang.Math.*;

/** 规则层。时间单位为固定的 1/60 秒，持久化限于本应用私有目录。 */
public abstract class Game implements Serializable {
    private static final long serialVersionUID=1;
    public static final int L=0,U=1,R=2,D=3,A=4;
    public static final int[] DX={-1,0,1,0}, DY={0,-1,0,1};
    public static final int INK=0x091328, W=0xfff8e3,Y=0xffcd54,M=0x58ebc4,B=0x61cfff,
            V=0xad91ff,F=0xff676d,O=0xff964b,G=0xa7e365,SOFT=0xa8bfdc;
    public static final int[] COLORS={F,B,Y,M,V,O,G};
    public String title,topic;
    public final int color;
    public String[] modes,goals;
    public String keys="方向键移动", confirm="确认", detail="", status="", note="";
    public int mode,t,score,level=1,result,notice;
    public boolean repeat=false;
    public transient int held=-1,sound=-1;
    public transient int secondary=-1;
    public transient int secondHeld=-1;
    public boolean localPair(){return false;}
    public int displayScore(){return score;}
    public void secondKey(int k){}
    public void secondTouch(float x,float y,boolean first){if(first)secondKey(A);}
    public String seatLabel(int number){return "玩家 "+number;}
    private int seed=217;
    public Game(String title,String topic,int color,String[] modes,String[] goals){
        this.title=title;this.topic=topic;this.color=color;this.modes=modes;this.goals=goals;
    }
    public final void start(int m,int s){mode=m;seed=s==0?517:s;init();}
    /** 在首个随机数产生前调用，双方得到相同的初始随机序列。 */
    protected final void startTwin(Game other){other.start(mode,seed);}
    public abstract void init();
    /** 游戏可独立换存档空间，避免删改模式后把旧局读成另一种玩法。 */
    public String storage(){return "arcade."+getClass().getName();}
    public void restored(){}
    public String guide(){return "";}
    public void releaseTouch(){}
    public static final int CHIP=0,WOOD=1,GLASS=2,WATER=3,STEEL=4,PLUCK=5,SLING=6,BLADE=7,MOTOR=8;
    /** 动力类游戏的归一化车速，零表示停机。 */
    public float engine(){return 0;}
    /** 仅描述屏幕上已公开的状态，供无障碍阅读和系统诊断。 */
    public String visibleState(){return "";}
    /** 棋盘顶行或弹道信息占用顶部时，短提示改放在左侧，避免遮挡。 */
    public boolean sideNotice(){return false;}
    public int instrument(){return CHIP;}
    /** 自带音效表中的关卡循环乐，-1 表示停止。 */
    public int music(){return -1;}
    public abstract void key(int k);
    public void hold(int k){key(k);}
    public void resetInput(){}
    public boolean pauseOnOk(){return false;}
    /** 右手触屏按钮可复用另一键的单次动作，不改变左手按住的方向。 */
    public int touchKey(){return A;}
    public String touchLabel(){return confirm;}
    public int backWindow(){return 460;}
    public void step(){}
    public void touch(float x,float y,boolean first){if(first)key(A);}
    public abstract void paint(P p);
    public abstract void cover(P p);
    public void tick(){
        if(result!=0)return;
        t++;
        if(notice>0)notice--;
        step();
    }
    public void end(boolean win){
        if(result==0){result=win?1:-1;fx(win?7:6);}
    }
    public void msg(String s){note=s;notice=80;}
    public void fx(int s){sound=s;}
    /** 可撤销的动作连同随机进度一起保存，重做时沿用同一序列。旧快照的零值表示未记录。 */
    protected final int randomState(){return seed;}
    protected final void restoreRandomState(int state){if(state!=0)seed=state;}
    public int rand(int max){
        seed^=seed<<13;seed^=seed>>>17;seed^=seed<<5;
        return (seed&0x7fffffff)%max;
    }
    public static float clip(float f,float a,float b){return max(a,min(b,f));}
    public static float sinf(float a){return (float)sin(a);}
    public static float cosf(float a){return (float)cos(a);}
    public static float dist(float x,float y,float a,float b){return (float)hypot(x-a,y-b);}
    public static String clock(int frames){
        int s=max(0,frames)/60;return s/60+":"+(s%60<10?"0":"")+s%60;
    }
    public byte[] snapshot() throws IOException {
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        try(ObjectOutputStream out=new ObjectOutputStream(bytes)){out.writeObject(this);}
        return bytes.toByteArray();
    }
    public static Game read(byte[] bytes,Class<?> type) throws IOException, ClassNotFoundException {
        try(ObjectInputStream in=new ObjectInputStream(new ByteArrayInputStream(bytes)){
            @Override protected Class<?> resolveClass(ObjectStreamClass d)throws IOException,ClassNotFoundException {
                String n=d.getName().replace("[","");
                if(n.startsWith("L")&&n.endsWith(";"))n=n.substring(1,n.length()-1);
                if(!(n.equals(type.getName())||n.startsWith(type.getName()+"$")||n.equals(Game.class.getName())
                        ||n.equals("java.lang.String")||n.equals("java.util.ArrayList")||n.length()==1))
                    throw new InvalidClassException(n);
                return super.resolveClass(d);
            }
            @Override protected Class<?> resolveProxyClass(String[] n)throws IOException{throw new InvalidClassException("proxy");}
        }){
            Game g=(Game)in.readObject();
            if(!type.isInstance(g)||g.mode<0||g.mode>=g.modes.length)throw new InvalidObjectException("mode");
            g.held=g.secondHeld=-1;g.sound=g.secondary=-1;return g;
        }
    }
}
