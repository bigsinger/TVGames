import com.bigsinger.arcade.Game;
import com.bigsinger.arcade.P;
import java.util.Random;

/** 不在设备上清档。通过 Release 的纯 Java 逻辑注入遥控、触屏、暂停和进程重建。 */
public final class ArcadeCheck extends P {
    private int stack;
    private static void finite(float v) {
        if (!Float.isFinite(v)) throw new AssertionError("非有限绘制坐标");
    }
    public void grad(int a,int b) {}
    public void box(float x,float y,float w,float h,int c,float r) { finite(x+y+w+h+r); }
    public void oval(float x,float y,float w,float h,int c) { finite(x+y+w+h); }
    public void line(float x,float y,float u,float v,float w,int c) { finite(x+y+u+v+w); }
    public void poly(int c,float... points) { for(float a:points) finite(a); }
    public void word(String s,float x,float y,float sz,int c,float limit,int align) {
        if(s==null) throw new AssertionError("文字为空");
        finite(x+y+sz+limit);
    }
    public void push(float x,float y,float scale,float angle) {finite(x+y+scale+angle);stack++;}
    public void pop() {if (--stack<0) throw new AssertionError("多余的画布还原");}

    public static void main(String[] names) throws Exception {
        ArcadeCheck canvas=new ArcadeCheck();
        int modes=0,runs=0,restores=0,frames=0;
        for(String name:names) {
            Class<? extends Game> type=Class.forName(name+".Play").asSubclass(Game.class);
            Game sample=type.getDeclaredConstructor().newInstance();
            sample.cover(canvas);
            if(canvas.stack!=0) throw new AssertionError(name+" 封面未还原画布");
            for(int mode=0;mode<sample.modes.length;mode++){
                if(sample.modes[mode].equals("原版与记录"))continue;
                modes++;
                for(int seed=1;seed<=10;seed++){
                    int i=0;
                    try {
                        Random input=new Random(seed*73L+mode);
                        Game g=type.getDeclaredConstructor().newInstance();
                        g.start(mode,seed);
                        runs++;
                        for(;i<3600&&g.result==0;i++){
                            if(i%10==0){
                                g.held=-1;
                                if(g.localPair()){
                                    int other=input.nextInt(6);
                                    g.secondHeld=other<4?other:-1;
                                    if(other<=4)g.secondKey(other);
                                    else g.secondTouch(input.nextInt(800),input.nextInt(640),true);
                                }
                                if(input.nextInt(4)==0){
                                    g.touch(input.nextInt(800),input.nextInt(640),true);
                                    if(g.result==0)g.touch(input.nextInt(800),input.nextInt(640),false);
                                    g.releaseTouch();
                                }else{
                                    int key=input.nextInt(5);
                                    if(key<4)g.held=key;
                                    if(key!=4||!g.pauseOnOk())g.key(key);
                                }
                            }
                            g.tick();frames++;
                            if(i%31==0||g.result!=0){
                                g.paint(canvas);
                                if(canvas.stack!=0)throw new AssertionError("未还原画布");
                            }
                            if(i%379==157&&g.result==0){
                                g.resetInput();g.held=g.secondHeld=-1;
                                byte[] data=g.snapshot();
                                Game restored=Game.read(data,type);
                                restored.resetInput();
                                restored.restored();
                                if(restored.score!=g.score||restored.level!=g.level||restored.t!=g.t||restored.mode!=mode)
                                    throw new AssertionError("存档关键数据不一致");
                                g=restored;restores++;g.paint(canvas);
                            }
                        }
                    } catch(Throwable e) {
                        throw new AssertionError(name+" "+sample.modes[mode]+" seed="+seed+" t="+i,e);
                    }
                }
            }
            System.out.println(name+" OK");
        }
        System.out.printf("games=%d modes=%d runs=%d frames=%d restores=%d%n",names.length,modes,runs,frames,restores);
    }
}
