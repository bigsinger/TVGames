package com.bigsinger.tvgames;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.graphics.*;
import android.util.Base64;
import java.lang.reflect.*;
import java.util.concurrent.*;
import java.io.*;
import org.json.*;


/** 隔离包的设备回放。只经由 Android 按键进入、操作和暂停，旁路读取状态用于定位故障。 */
public class Trial extends Instrumentation {
    Bundle args; Activity active; int inputs; String label;
    public static volatile int streams, missed;
    public static volatile String events="";
    public static void sound(int event,int stream){
        if(stream>0){streams++;events+=event;}else missed++;
    }
    @Override public void onCreate(Bundle data){args=data;start();}
    void say(String msg){Bundle out=new Bundle();out.putString("stream",msg+"\n");sendStatus(0,out);}
    void sleep(int n){SystemClock.sleep(n);}
    void press(char c,int duration){
        int k=new int[]{21,19,22,20,23,4,82}["LURDABH".indexOf(c)];
        long start=SystemClock.uptimeMillis();
        sendKeySync(new KeyEvent(start,start,0,k,0));sleep(duration);
        sendKeySync(new KeyEvent(start,SystemClock.uptimeMillis(),1,k,0));inputs++;sleep(78);
    }
    Object field(Object o,String key){
        if(o==null)return null;
        for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{
            Field f=c.getDeclaredField(key); f.setAccessible(true);return f.get(o);
        }catch(Exception e){}
        return null;
    }
    Object game(){return field(((ViewGroup)active.findViewById(android.R.id.content)).getChildAt(0),"game");}
    int n(String s){return ((Number)field(game(),s)).intValue();}
    void seek(int i,int z,int w){
        while(i/w!=z/w){press(i<z?'D':'U',30);i+=i<z?w:-w;}
        while(i!=z){press(i<z?'R':'L',30);i+=i<z?1:-1;}
    }
    // 在副本中求解，再按数字盘对应的键。
    boolean solve(int[] board){
        int best=-1,mask=0;
        for(int i=0;i<81;i++)if(board[i]==0){
            int allow=1022;
            for(int k=0;k<9;k++){
                allow&=~(1<<board[i/9*9+k]);
                allow&=~(1<<board[i%9+k*9]);
                allow&=~(1<<board[i/27*27+i%9/3*3+k/3*9+k%3]);
            }
            if(allow==0)return false;
            if(best<0||Integer.bitCount(allow)<Integer.bitCount(mask)){best=i;mask=allow;}
        }
        if(best<0)return true;
        for(int k=1;k<10;k++)if((mask&(1<<k))!=0){
            board[best]=k;
            if(solve(board))return true;
        }
        board[best]=0;return false;
    }
    void drag(float x,float y,float u,float v)throws Exception{
        View view=active.getWindow().getDecorView();
        float scale=Math.min(view.getWidth()/1280f,view.getHeight()/720f);
        float x0=(view.getWidth()-1280*scale)/2,y0=(view.getHeight()-720*scale)/2;
        long start=SystemClock.uptimeMillis();
        for(int i=0;i<=5;i++){
            int type=i==0?MotionEvent.ACTION_DOWN:i==5?MotionEvent.ACTION_UP:MotionEvent.ACTION_MOVE;
            MotionEvent e=MotionEvent.obtain(start,SystemClock.uptimeMillis(),type,
                    x0+scale*(x+(u-x)*i/5),y0+scale*(y+(v-y)*i/5),0);
            e.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            sendPointerSync(e);e.recycle();sleep(22);
        }
        sleep(140);
    }
    void touchCase(String id)throws Exception{
        drag(64,60,64,60);
        if(!stats().startsWith("page=5 "))throw new IOException("触摸帮助未展开");
        int before=id.equals("TVTank")?0:n("t");sleep(130);
        if(!id.equals("TVTank")&&before!=n("t"))throw new IOException("帮助未暂停");
        drag(620,580,620,580);
        if(!stats().startsWith("page=1 "))throw new IOException("触摸帮助未关闭");
        if(id.equals("TVMerge")){
            before=n("steps");
            drag(550,320,883,320);drag(810,331,510,331);
            if(n("steps")==before)throw new IOException("滑动无响应");
        }else if(id.equals("TVRace")){
            drag(735,300,755,300);
            Object m=field(game(),"meters");sleep(330);
            if(!m.equals(field(game(),"meters")))throw new IOException("松手后仍在行驶");
        }else if(id.equals("TVTank"))drag(815,320,815,320);
        say("touch "+label+" "+stats());
    }
    void effect(String id)throws Exception{
        if(id.equals("TVTetrisOld")){drag(80,220,80,220);snap(4);return;}
        if(id.equals("TVMinesOld")){
            drag(292,550,292,550);
            Dialog help=(Dialog)field(active,"modal");
            if(help==null||!help.isShowing())throw new IOException("原版扫雷帮助未打开");
            snap(4,help.getWindow());press('B',30);return;
        }
        if(id.equals("TVTank")){
            touchCase(id);snap(4);
            press('B',40);snap(5);press('A',30);return;
        }
        if(id.equals("TVGem")){
            // 找一次非法交换，检查动画结束后没有扣步或改变棋盘。
            Object g=game();
            int[] b=((int[])field(g,"b")).clone();
            int left=n("moves");
            for(int i=0;i<63;i++){
                if(i%8==7||b[i]==b[i+1])continue;
                int[] tmp=b.clone();tmp[i]=b[i+1];tmp[i+1]=b[i];
                boolean match=false;
                for(int j=0;j<64;j++)for(int d:new int[]{1,8})
                    if((d==1?j%8:j/8)<6&&tmp[j]==tmp[j+d]&&tmp[j]==tmp[j+d*2])match=true;
                if(match)continue;
                seek(n("cur"),i,8);press('A',28);press('R',18);snap(4);sleep(260);
                if(n("moves")!=left||!java.util.Arrays.equals(b,(int[])field(g,"b")))
                    throw new IOException("无效交换未正确回弹");
                snap(5);break;
            }
        }else if(id.equals("TVLink")){
            int i=n("h1"),j=n("h2");
            seek(n("cur"),i,10);press('A',26);seek(i,j,10);press('A',23);snap(4);sleep(330);
        }
    }
    void act(String id)throws Exception{
        Object g=game();
        if(id.equals("TVBottle")){
            for(int j=0;j<2&&n("solved")==0;j++){
                int action=((int[])field(g,"route"))[n("steps")];
                int i=action/10,z=action%10,w=n("cols");
                for(int target:new int[]{i,z}){
                    int start=n("cur");
                    if(start/w!=target/w)press(start<target?'D':'U',30);
                    seek(n("cur"),target,w);press('A',30);
                }
                sleep(500);
                if(n("flow")!=0||n("source")>=0)throw new IOException("倒水未完成");
            }
        }else if(id.equals("TVGlide")){
            Method center=g.getClass().getDeclaredMethod("center",int.class);center.setAccessible(true);
            int until=n("pass")+2;
            for(int r=0;r<460&&n("result")==0&&n("pass")<until;r++){
                float[] xx=(float[])field(g,"xx");int nearest=0;
                for(int k=1;k<3;k++)if(xx[nearest]<118||xx[k]>=118&&xx[k]<xx[nearest])nearest=k;
                float target=(Float)center.invoke(g,nearest);
                if(!(Boolean)field(g,"flying")||(Float)field(g,"y")>target+28&&(Float)field(g,"vy")>0)press('A',28);
                else sleep(22);
            }
        }else if(id.equals("TVPong")){
            for(int r=0;r<80&&n("result")==0;r++){
                if(!(Boolean)field(g,"moving"))press('A',30);
                float y=(Float)field(g,"y"),left=(Float)field(g,"left");
                if(Math.abs(y-left)>42)press(y<left?'U':'D',28);
                else sleep(55);
            }
        }else if(id.equals("TVPlane")||id.equals("TVBrick")){
            boolean air=id.equals("TVPlane");int stop=n("t")+(air?348:305);
            for(int j=0;j<270&&n("t")<stop&&n("result")==0;j++){
                float x=((Number)field(g,air?"x":"bar")).floatValue();
                float target=x;java.util.List<?> list=(java.util.List<?>)field(g,air?"enemies":"balls");
                if(!list.isEmpty()){
                    Object u=list.get(0);
                    if(air&&(Integer)field(u,"type")==3)target=400+263*(float)Math.sin((((Integer)field(u,"age"))+39)*.014);
                    else if(!air){
                        float w=((Number)field(u,"w")).floatValue();
                        if(w>0){
                            float y=((Number)field(u,"y")).floatValue();
                            target=((Number)field(u,"x")).floatValue()+(564-y)*((Number)field(u,"v")).floatValue()/w;
                            if(target>782)target=1564-target;if(target<18)target=36-target;
                        }
                    }else target=((Number)field(u,"x")).floatValue();
                }else if(!air){press('A',35);continue;}
                if(air&&n("energy")==480)press('A',30);
                else if(Math.abs(target-x)>(air?20:39))press(x<target?'R':'L',Math.min(176,(int)(Math.abs(x-target)/(air?.40:.91))));
                else sleep(41);
            }
        }else if(id.equals("TVLight")){
            int[] b=(int[])field(g,"mirror");String grid=((String[])field(g,"SET"))[n("stage")];
            for(int i=0;i<49&&n("delay")==0;i++)if(b[i]!=grid.charAt(i)-'0'){
                seek(n("cur"),i,7);press('A',30);
            }
        }else if(id.equals("TVPipe")){
            int[] b=(int[])field(g,"b"),solution=(int[])field(g,"solution");
            for(int y=0;y<6&&n("delay")==0;y++)for(int x=0;x<6&&n("delay")==0;x++){
                int i=y*6+(y%2==0?x:5-x);
                if(b[i]!=solution[i]){
                    seek(n("cur"),i,6);for(int j=0;j<3&&b[i]!=solution[i]&&n("delay")==0;j++)press('A',27);
                }
            }
        }else if(id.equals("TVSudoku")){
            int[] grid=(int[])field(g,"grid"),answer=grid.clone();
            if(!solve(answer))throw new IOException("题面没有解");
            int placed=0;
            for(int j=0;j<81&&placed<4;j++)if(grid[j]==0){
                seek(n("cursor"),j,9);press('A',26);
                for(int k=1;k<answer[j];k++)press('R',26);
                press('A',26);placed++;
            }
        }else if(id.equals("TVBoard")){
            if(n("mode")==1){
                for(int i=0;i<740&&n("winner")<0;i++){
                    if(n("turn")==1)press('A',35);else sleep(70);
                }
                return;
            }
            int initial=n("count");
            for(int j=0;j<600&&n("count")<initial+2;j++){
                if(n("turn")==1&&n("skip")==0)press('A',37);
                else sleep(45);
            }
        }else if(id.equals("TVFrog")){
            Method landing=g.getClass().getDeclaredMethod("landing",int.class);landing.setAccessible(true);
            long start=SystemClock.uptimeMillis();
            while(n("reached")==0&&n("hearts")>0&&SystemClock.uptimeMillis()-start<23000){
                int r=n("row");
                if(n("jump")==0&&n("cool")==0&&(Boolean)landing.invoke(g,r-1))press('U',35);else sleep(30);
            }
        }else if(id.equals("TVMemory")){
            int[] b=(int[])field(g,"cards");boolean[] done=(boolean[])field(g,"done");
            for(int i=0;i<b.length;i++)if(!done[i])for(int j=i+1;j<b.length;j++)if(b[j]==b[i]){
                seek(n("cursor"),i,n("w"));press('A',30);seek(i,j,n("w"));press('A',30);sleep(440);return;
            }
        }else if(id.equals("TVPark")){
            int[] car=(int[])field(g,"car"),axis=(int[])field(g,"axis"),len=(int[])field(g,"len");
            boolean[] b=new boolean[36];for(int i=0;i<car.length;i++)for(int j=0;j<len[i];j++)b[car[i]+axis[i]*j]=true;
            for(int i=car.length-1;i>=0;i--)for(int d=1;d>=-1;d-=2){
                int z=car[i]+(d==1?len[i]:-1)*axis[i];if(z<0||z>=36||b[z]||axis[i]==1&&car[i]/6!=z/6)continue;
                seek(n("cur"),car[i],6);press('A',35);press(axis[i]==1?(d==1?'R':'L'):(d==1?'D':'U'),35);press('A',30);return;
            }
        }else if(id.equals("TVSokoban")){
            BufferedReader solutions=new BufferedReader(new InputStreamReader(active.getAssets().open("warehouse.txt"),"UTF-8"));
            String route=null;
            for(int i=27;i<=n("map");i++)route=solutions.readLine();
            solutions.close();
            if(route==null)throw new IOException("缺少仓库路线");
            for(char c:route.toCharArray())press("LURD".charAt(c-'0'),26);
        }else{
            boolean link=id.equals("TVLink");int a=n(link?"h1":"h"),z=n(link?"h2":"j"),w=link?10:8;
            seek(n("cur"),a,w);press('A',30);seek(a,z,w);if(link)press('A',30);sleep(link?480:1310);
        }
    }
    String stats(){
        Object view=((ViewGroup)active.findViewById(android.R.id.content)).getChildAt(0);
        Object g=field(view,"game"),profile=field(view,"profile");
        if(profile!=null){
            int selected=(Integer)field(profile,"selected");g=((Object[])field(profile,"slots"))[selected];
        }
        StringBuilder s=new StringBuilder("page="+field(view,"page"));
        for(String f:"mode t score level result status detail note moves pairs placed hits x y hp lives life reached caught hero player count aim n attempts total phase strength difficulty ate enemy turns meters speed collected stars flow steps boxes pass shield boss kills checked roll turn gold forge anim hearts skip".split(" ")){
            Object v=field(g,f);if((v instanceof Number||v instanceof Boolean||v instanceof String)&&!v.toString().isEmpty())s.append(" ").append(f).append("=").append(v);
        }
        if(profile!=null&&g!=null){
            int[] a=(int[])field(g,"forts");Object ally=field(g,"ally");
            s.append(" foes=").append(((java.util.List)field(g,"foes")).size()).append(" forts=").append(java.util.Arrays.toString(a)).append(" ally=").append(field(ally,"travel")).append(" message=").append(field(g,"message"));
        }
        return s.toString();
    }
    void snap(int n)throws Exception{snap(n,active.getWindow());}
    void snap(int n,Window window)throws Exception{
        final CountDownLatch latch=new CountDownLatch(1);int[] result={-1};
        Bitmap pic=Bitmap.createBitmap(800,450,Bitmap.Config.ARGB_8888);
        runOnMainSync(()->PixelCopy.request(window,pic,r->{result[0]=r;latch.countDown();},new Handler(Looper.getMainLooper())));
        if(!latch.await(4,TimeUnit.SECONDS)||result[0]!=0)throw new IOException("PixelCopy "+result[0]);
        ByteArrayOutputStream dst=new ByteArrayOutputStream();pic.compress(Bitmap.CompressFormat.JPEG,76,dst);pic.recycle();
        String jpeg=Base64.encodeToString(dst.toByteArray(),Base64.NO_WRAP);
        for(int i=0;i<jpeg.length();i+=6000)say("pic "+label+"-"+n+" "+jpeg.substring(i,Math.min(i+6000,jpeg.length())));
        say("frame "+label+" "+n+" "+stats());
    }
    public void onStart(){
        try{
            Context ctx=getTargetContext();
            if(!ctx.getPackageName().equals("com.bigsinger.tvgames.rehearsal"))throw new SecurityException();

            System.getProperties().put("trial.sounds",new java.util.ArrayList<Integer>(){
                @Override public boolean add(Integer v){sound(Math.max(0,v),v<0?0:1);return true;}
            });
            String match=args.getString("match","all");
            JSONArray shelf=new JSONArray(new BufferedReader(new InputStreamReader(ctx.getAssets().open("games.json"),"UTF-8")).readLine());
            BufferedReader script=new BufferedReader(new InputStreamReader(ctx.getAssets().open("moves.txt"),"UTF-8"));
            for(String row;(row=script.readLine())!=null;){
                if(row.startsWith("#")||row.isEmpty())continue;
                String[] step=row.split(" ");label=step[0];boolean use=match.equals("all");
                for(String prefix:match.split(","))use|=label.startsWith(prefix);
                if(!use)continue;
                String id=label.split("-")[0];int mode=Integer.parseInt(label.split("-")[1]);
                String cls=null;
                for(int j=0;j<shelf.length();j++)if(shelf.getJSONObject(j).getString("id").equals(id))cls=shelf.getJSONObject(j).getString("activity");
                if(id.equals("TVHub"))cls="com.bigsinger.tvgames.LobbyActivity";
                if(id.equals("TVTetrisOld"))cls="com.bigsinger.tvtetris.MainActivity";
                if(id.equals("TVMinesOld"))cls="com.bigsinger.tvminesweeper.ui.GameActivity";
                if(cls==null)throw new IOException("未注册 "+label);
                say("begin "+label);
                ctx.getSharedPreferences("arcade."+cls.substring(0,cls.lastIndexOf('.'))+".Play",0).edit().clear().commit();
                if(id.equals("TVBoard"))ctx.getSharedPreferences("arcade.com.bigsinger.tvboard.Play.solo",0).edit().clear().commit();
                if(id.equals("TVTank"))ctx.deleteFile("campaign.bin");
                Intent launch=new Intent().setClassName(ctx,cls).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);
                active=startActivitySync(launch);sleep(385);
                if(label.equals("TVTank-0"))snap(6);
                for(int j=0;j<mode;j++)press('D',28);
                if(!id.endsWith("Old")&&!id.equals("TVHub"))press('A',30);sleep(165);streams=missed=inputs=0;events="";int shot=0;
                if(id.equals("TVBoard")){
                    int strength=Integer.parseInt(label.split("-")[2]);
                    for(int j=0;j<5&&n("difficulty")!=strength;j++)press('D',26);
                    if(n("difficulty")!=strength)throw new IOException("未找到难度 "+strength);
                    press('A',35);
                }
                for(int j=1;j<step.length;j++){
                    String token=step[j];
                    if(token.equals("@"))snap(++shot);
                    else if(token.equals("!"))effect(id);
                    else if(token.equals("%"))touchCase(id);
                    else if(token.equals("*"))act(id);
                    else if(Character.isDigit(token.charAt(0)))sleep(Integer.parseInt(token));
                    else if(token.length()>1&&Character.isDigit(token.charAt(1)))press(token.charAt(0),Integer.parseInt(token.substring(1)));
                    else for(char c:token.toCharArray())press(c,40);
                }
                String end=stats();if(end.startsWith("page=1 ")){press('B',40);sleep(140);}
                if(end.startsWith("page=1 ")&&stats().startsWith("page=2 ")){
                    runOnMainSync(()->active.finish());sleep(268);
                    active=startActivitySync(launch);sleep(470);
                    String resume=stats();
                    if(!resume.startsWith("page=2 "))throw new IOException("没有恢复到暂停 "+label+" "+resume);
                    else {
                        press('A',36);sleep(135);say("restore "+label+" "+stats());press('B',42);sleep(165);
                    }
                }
                say("done "+label+" keys="+inputs+" sounds="+streams+" missed="+missed+" events="+events+" "+end+" pause="+stats().split(" ")[0]);
                runOnMainSync(()->active.finish());sleep(215);
            }
            finish(Activity.RESULT_OK,new Bundle());
        }catch(Throwable t){say("fault "+label+" "+android.util.Log.getStackTraceString(t));finish(Activity.RESULT_CANCELED,new Bundle());}
    }
}
