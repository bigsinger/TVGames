package com.bigsinger.tvtetris;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    static final int MARATHON=6, CHILL=7, TARGET=8, DUEL=9;
    static final int MARATHON_ROWS=150, PRACTICE_ROWS=40, CHASE_FRAMES=120*60;
    static final int[] POINTS={0,100,300,500,800};
    // 槽位 0 至 5 沿用旧版。暂存 0 表示空，避免旧档凭空多出一根长条。
    int reserve,restores,starsHit,stageStars,chase,holdGlow,stagePulse;
    boolean swapped,out,rightSide,rotated,difficult;
    String trick="";
    Play rival;
    transient int rivalRepeat;
    @Override public int displayScore(){return rival==null?score:max(score,rival.score);}
    @Override public boolean localPair(){return mode==DUEL;}
    @Override public String seatLabel(int n){return n==1?"左场 · 金色":"右场 · 蓝色";}
    @Override public String guide(){
        String base="左右移动，上旋转，下软降，快速双击下直落。";
        String swap="OK 暂存或交换，每块一次。返回键暂停。";
        switch(mode){
            case MARATHON:return base+"\n"+swap+"\n消满 150 行通关，连续四消或 T 形旋入消行有加成。";
            case CHILL:return base+"\n"+swap+"\n恒定慢速。堆顶会清空棋盘，已消行数继续累计。";
            case TARGET:return base+"\n"+swap+"\n消掉金星所在行即可命中。全部命中自动换图。";
            case DUEL:return base+"  OK 暂存。\n两边出块同序，各自得分。返回可同时暂停。\n领先者先封顶，对方最多有两分钟反超。";
            default:return base+"\n填满一整行即可消除。给长条保留一条竖井。";
        }
    }
    @Override public int touchKey(){return U;}
    @Override public String touchLabel(){return "旋转";}
    private static final long serialVersionUID=1;
    public Play(){
        super("俄罗斯方块","暮光之城",V,
              new String[]{"霓虹经典","四十行竞速","两分钟冲刺","地下挖掘","完美拼图","原版与记录",
                  "马拉松","休闲练习","星标消除","双人比分赛"},
              new String[]{"持续消行，冲击最高分","尽快完成四十行","在两分钟内打出连消","清掉底部八行矿层","用指定方块补全七张图","继续原版对局和排行榜",
                  "消满 150 行，挑战高分","慢速 40 行，堆顶也能继续","消掉带星行，连闯八关","两块棋盘，同序出块比高分"});
    }

    static final int[] TINT={B,Y,V,G,F,0x6387ff,O,0x697590};
    int[] board=new int[200],queue=new int[14],flash=new int[20];
    int size,type,rotation,x,y,lines,cool,combo,placed,targetX,targetRot,comboTime;
    transient int downAt=-100;
    public void init(){
        repeat=true;keys="上旋转 · 双下直落";confirm=pauseOnOk()?"暂停":"暂存";
        if(localPair()&&!rightSide){
            rival=new Play();rival.rightSide=true;
            startTwin(rival);
        }
        if(mode==TARGET)loadStage();
        else{fill();spawn();}
        if(mode==3)for(int row=12;row<20;row++)for(int c=0;c<10;c++)if(c!=(row/2*3)%10)board[row*10+c]=8;
        if(mode==4)puzzle();
        hud();
    }
    @Override public void restored(){
        if(trick==null)trick="";
        if(rival!=null){
            rival.held=rival.secondHeld=rival.sound=rival.secondary=-1;
            rival.restored();
        }
        resetInput();hud();
    }
    int stars(){
        int count=0;for(int c:board)if(c==TargetCourse.STAR)count++;
        return count;
    }
    void loadStage(){
        size=reserve=combo=comboTime=comet=holdGlow=0;
        swapped=difficult=false;
        Arrays.fill(flash,0);
        fill();TargetCourse.load(level,board,queue);
        stageStars=stars();spawn();
    }
    void fill(){
        if(size>7)return;
        for(int i=0;i<7;i++){
            int j=size+rand(i+1);
            queue[size+i]=queue[j];queue[j]=i;
        }
        size+=7;
    }
    void spawn(){
        fill();type=queue[0];size--;System.arraycopy(queue,1,queue,0,size);
        swapped=false;enter();
    }
    void enter(){
        x=3;y=rotation=0;cool=interval();downAt=-100;rotated=false;
        if(fits(x,y,rotation))return;
        if(mode==CHILL){
            Arrays.fill(board,0);Arrays.fill(flash,0);
            combo=comboTime=comet=0;difficult=false;restores++;
            msg("棋盘已清空   ·   继续练习");
        }else if(localPair())out=true;
        else{note="堆叠到顶";end(false);}
    }
    void swap(){
        if(swapped){holdGlow=15;if(!localPair())msg("每块只能暂存一次，落地后可再用");return;}
        int next=reserve;reserve=type+1;
        if(next==0)spawn();
        else{type=next-1;enter();}
        swapped=true;holdGlow=15;fx(1);
        hud();
    }
    void puzzle(){
        downAt=-100;rotated=false;
        Arrays.fill(board,0);type=level-1;targetX=level%6;targetRot=(level*3)%4;
        int top=20,bot=0;
        for(int[] q:shape(type,targetRot)){top=min(top,q[1]);bot=max(bot,q[1]);}
        // 上方预置矿层不能挡住须穿过它的方块，只保留可从上方落入的连续行。
        int rows=1;
        for(int row=bot-1;row>=top;row--){
            int below=0,above=0;
            for(int[] cell:shape(type,targetRot)){
                if(cell[1]>row)below|=1<<cell[0];
                if(cell[1]==row)above|=1<<cell[0];
            }
            if((below&~above)!=0)break;
            rows++;
        }
        Arrays.fill(board,(20-rows)*10,200,8);
        for(int[] q:shape(type,targetRot))board[(19-bot+q[1])*10+targetX+q[0]]=0;
        x=3;rotation=y=0;cool=interval();
    }
    int[][] shape(int k,int r){return GameEngine.getBlocks(k,r);}
    int interval(){return mode==CHILL?51:(int)ceil((850-min(4,lines/10)*65)*.06);}
    boolean fits(int col,int row,int rot){
        for(int[] q:shape(type,rot)){
            int a=col+q[0],b=row+q[1];
            if(a<0||a>9||b>=20||b<0||board[b*10+a]!=0)return false;
        }
        return true;
    }
    int ghost(){int v=y;while(fits(x,v+1,rotation))v++;return v;}
    // 只检查落点覆盖的行，预告不改写棋盘，也不代替落地后的实际消行。
    int previewRows(int dest){
        int rows=0;
        int[][] cells=shape(type,rotation);
        for(int[] q:cells){
            int row=dest+q[1],bit=1<<row;
            if((rows&bit)!=0)continue;
            int mask=0;
            for(int[] block:cells)if(dest+block[1]==row)mask|=1<<(x+block[0]);
            for(int c=0;c<10;c++)if(board[10*row+c]!=0)mask|=1<<c;
            if(mask==1023)rows|=bit;
        }
        return rows;
    }
    public void resetInput(){
        downAt=-100;rivalRepeat=0;
        if(rival!=null)rival.resetInput();
    }
    public int backWindow(){return 2000;}
    public boolean pauseOnOk(){return mode<MARATHON;}
    void hud(){
        if(rightSide)return;
        if(!pauseOnOk())confirm=swapped?"已暂存":reserve==0?"暂存":"交换";
        status="已消 "+lines+" 行";
        if(mode==1)detail="还差 "+max(0,40-lines)+" 行";
        else if(mode==2)detail="倒计时 "+clock(7259-t);
        else if(mode==3)detail="剩余矿层 "+ore();
        else if(mode==4)detail="图纸 "+level+" / 7";
        else if(mode==MARATHON)detail="还差 "+max(0,MARATHON_ROWS-lines)+" 行";
        else if(mode==CHILL)detail="还差 "+max(0,PRACTICE_ROWS-lines)+" 行";
        else if(mode==TARGET){
            status="第 "+level+" / "+TargetCourse.count()+" 关";
            detail="剩余 "+stars()+" 颗星";
        }else if(localPair()){
            status="2P  "+rival.score+" 分";
            detail=chase>0?"追分 "+clock(chase+59):score==rival.score?"比分持平":(score>rival.score?"1P":"2P")+" 领先 "+abs(score-rival.score);
        }else detail="速度 "+min(5,1+lines/10)+" / 5";
    }
    int ore(){
        int rows=0;
        for(int i=0;i<200;i+=10)for(int j=0;j<10;j++)if(board[i+j]==8){rows++;break;}
        return rows;
    }
    public void key(int k){
        if(out||result!=0)return;
        if(k!=D)downAt=-100;
        if(k==A&&!pauseOnOk()){swap();return;}
        if(k==U){
            for(int dx:new int[]{0,-1,1,-2,2})if(fits(x+dx,y,rotation+1)){
                x+=dx;rotation=(rotation+1)%4;rotated=true;fx(1);break;
            }
        }else if(k==D){
            if(t-downAt<=25)hard();
            else {downAt=t;drop(true);}
        }else if(k==L||k==R){if(fits(x+DX[k],y,rotation)){x+=DX[k];rotated=false;fx(0);}}
    }
    public void hold(int k){if(!out&&result==0){if(k==D)drop(true);else if(k!=U)key(k);}}
    public void touch(float a,float b,boolean first){
        if(!first||out||result!=0)return;
        if(localPair()){
            int left=rightSide?527:17,panel=rightSide?455:345;
            if(abs(a-panel)<54&&b>=340&&b<484){key(A);return;}
            if(a<left-8||a>=left+264)return;
            if(b>=586&&b<636)hard();else if(b>=70&&b<586)key(U);
        }else if(a>=16&&a<216&&b>=456&&b<546)hard();
        else if(!pauseOnOk()&&a>=16&&a<216&&b>=264&&b<427)key(A);
        else if(a>=228&&a<572&&b>=0&&b<640)key(U);
    }
    @Override public void secondTouch(float u,float v,boolean first){
        if(rival!=null){rival.touch(u,v,first);rivalSound();}
    }
    @Override public void secondKey(int k){
        if(rival==null||result!=0)return;
        if(k<A)rivalRepeat=0;
        rival.key(k);rivalSound();
    }
    void rivalSound(){
        if(rival.sound>=0){secondary=rival.sound;rival.sound=-1;}
    }
    int comet,dropX,dropY;
    public String visibleState(){
        String s="placed="+placed+" rotation="+rotation+" col="+x+" row="+y+" type="+type+
                " lines="+lines+" reserve="+reserve+" swapped="+swapped;
        if(mode==TARGET)s+=" stars="+stars()+" hit="+starsHit;
        if(rival!=null)s+=" placed2="+rival.placed+" col2="+rival.x+" row2="+rival.y+
                " type2="+rival.type+" rotation2="+rival.rotation+" reserve2="+rival.reserve+
                " score2="+rival.score+" chase="+chase+" out="+out+" out2="+rival.out;
        return s;
    }
    void hard(){
        int dest=ghost();comet=min(12,dest-y);dropX=x;dropY=dest;
        if(dest>y)rotated=false;
        if(mode!=CHILL)score+=2*(dest-y);
        y=dest;lock();
    }
    void drop(boolean manual){
        cool=interval();
        if(fits(x,y+1,rotation)){y++;rotated=false;if(manual&&mode!=CHILL)score++;}
        else lock();
    }
    // 新模式用旋转落位、中心周围至少三个角被占用判断 T 形旋入。
    boolean spin(){
        if(mode<MARATHON||type!=GameEngine.T||!rotated)return false;
        int corners=0;
        for(int j=y;j<=y+2;j+=2)for(int i=x;i<=x+2;i+=2)
            if(i<0||i>=10||j>=20||j<0||board[j*10+i]!=0)corners++;
        return corners>=3;
    }
    void award(int cleared,boolean spin){
        int base=spin?400*(cleared+1):POINTS[cleared];
        boolean special=cleared==4||spin;
        boolean bonus=mode>=MARATHON&&cleared>0&&special&&difficult;
        if(bonus)base+=base/2;
        if(cleared>0){
            difficult=special;
            combo++;comboTime=80;
            score+=base*(1+lines/10)+(combo-1)*50;
            lines+=cleared;fx(cleared==1?4:cleared==2?5:cleared==3?9:8);
        }else{
            combo=0;score+=base*(1+lines/10);fx(2);
            if(spin)comboTime=80;
        }
        if(cleared>0||spin)trick=(bonus?"连续 ":"")+(spin?"T 旋入":cleared==4?"四消":combo+" 连消");
    }
    void lock(){
        placed++;
        int before=mode==TARGET?stars():0;
        boolean spin=spin();
        for(int[] q:shape(type,rotation))board[(y+q[1])*10+x+q[0]]=type+1;
        int cleared=0;
        for(int row=19;row>=0;row--){
            boolean full=true;
            for(int i=0;i<10;i++)if(board[row*10+i]==0)full=false;
            if(full){flash[row]=20;cleared++;}
            else if(cleared>0)System.arraycopy(board,row*10,board,(row+cleared)*10,10);
        }
        Arrays.fill(board,0,cleared*10,0);
        award(cleared,spin);
        if(mode==4){
            if(ore()>0){msg("再试一次   ·   对准缺口");score=(level-1)*500;puzzle();return;}
            score=level*500;
            if(level==7){note="七张图纸完成";end(true);return;}
            level++;puzzle();hud();return;
        }
        if(mode==TARGET){
            int remaining=stars();starsHit+=before-remaining;
            if(remaining==0){
                if(level==TargetCourse.count()){note="八关全中   ·   用时 "+clock(t);hud();end(true);return;}
                level++;loadStage();stagePulse=54;hud();return;
            }
        }else{
            level=mode==CHILL?1:1+lines/10;
            if(mode==MARATHON)level=min(15,level);
        }
        hud();
        if(mode==1&&lines>=40){score+=max(0,18000-t);note="用时 "+clock(t);end(true);return;}
        if(mode==3&&ore()==0){note="矿层清空";end(true);return;}
        if(mode==MARATHON&&lines>=MARATHON_ROWS){note="150 行完赛   ·   "+clock(t);end(true);return;}
        if(mode==CHILL&&lines>=PRACTICE_ROWS){note="40 行练习完成";end(true);return;}
        spawn();
    }
    void decideMatch(){
        if(!out&&!rival.out)return;
        if(out!=rival.out){
            boolean caughtUp=out?rival.score>score:score>rival.score;
            if(!caughtUp){
                if(chase==0){chase=CHASE_FRAMES;return;}
                if(--chase>0)return;
            }
        }
        note=(score==rival.score?"平局":score>rival.score?"1P 胜出":"2P 胜出")+"   "+score+" 比 "+rival.score;
        end(true);
    }
    public void step(){
        if(comet>0)comet--;
        if(holdGlow>0)holdGlow--;
        if(stagePulse>0)stagePulse--;
        if(mode==2&&t>=7200){note="两分钟完成";end(true);return;}
        if(!out&&mode!=4&&--cool<=0)drop(false);
        if(rival!=null){
            if(secondHeld>=0&&++rivalRepeat>=18&&(rivalRepeat-18)%7==0)rival.hold(secondHeld);
            rival.tick();rivalSound();decideMatch();
        }
        if(comboTime>0)comboTime--;
        for(int i=0;i<20;i++)if(flash[i]>0)flash[i]--;
        hud();
    }
    void city(P p){
        p.grad(0x130f40,0xa14581);
        for(int i=0;i<90;i++)p.dot(i*157%799,i*63%407,1+i%2,0xad9cdc);
        p.dot(619,218,112,0xffab85);
        for(int j=0;j<8;j++)p.rect(500,215+j*15,233,1+j,0x793b79);
        for(int i=0;i<22;i++){
            int a=i*39,b=303+(i*47)%138;p.rect(a,b,38,640-b,0x2b264e);
            for(int j=0;j<11;j++)if((j+i)%4!=0)p.rect(a+6,b+9+j*18,19,5,0x704989);
        }
        for(int i=0;i<18;i++){
            int a=i*49,b=424+(i*87)%127;p.rect(a,b,48,640-b,0x110f32);
            for(int j=0;j<7;j++)if((j+i)%4!=0)p.rect(a+8,b+11+j*19,11,5,0x965390);
        }
    }
    void cube(P p,float u,float v,float s,int color){
        p.box(u,v,s-1,s-1,shade(color,.6f),4);p.box(u+2,v+1,s-5,s-6,color,3);
        p.rect(u+4,v+3,s-10,3,mix(color,W,.55f));p.rect(u+4,v+7,3,s-17,mix(color,W,.3f));
    }
    void preview(P p,int k,int u,int v,int size){
        for(int[] q:shape(k,0))cube(p,u+size*q[0],v+size*q[1],size,TINT[k]);
    }
    void matrix(P p,int edge){
        p.box(233,3,334,634,edge,13);p.box(236,6,328,628,INK,11);
        for(int i=0;i<200;i++){
            float u=245+i%10*31,v=10+i/10*31;
            if(board[i]==0)p.box(u,v,30,30,0x15213d,3);
            else if(board[i]==TargetCourse.STAR){
                cube(p,u,v,31,O);p.dot(u+15,v+15,13,INK);
                p.star(u+15,v+15,11+sinf(t*.08f),Y);
                p.poly(Y,236,v+6,243,v+15,236,v+24);
                p.poly(Y,564,v+6,557,v+15,564,v+24);
            }else cube(p,u,v,31,TINT[board[i]-1]);
        }
        if(comet>0)for(int j=0;j<3;j++){
            float u=clip(260+(dropX+j)*31,251,549),v=clip(10+dropY*31,18,620);
            p.line(u,max(15,v-comet*(8+j*3)),u,v,comet*.38f,mix(0x15213d,M,comet/12f));
        }
        if(!out){
            int gy=ghost();
            if(mode==CHILL||mode==4||mode==TARGET){
                int rows=previewRows(gy);
                for(int row=0;row<20;row++)if((rows&(1<<row))!=0){
                    int cy=25+row*31;
                    p.box(236,cy-11,7,22,M,3);p.box(557,cy-11,7,22,M,3);
                }
            }
            for(int[] q:shape(type,rotation)){
                int u=245+(x+q[0])*31,v=10+(gy+q[1])*31;
                p.box(u,v,30,30,TINT[type],5);p.box(u+2,v+2,26,26,INK,4);
            }
            for(int[] q:shape(type,rotation))cube(p,245+(x+q[0])*31,10+(y+q[1])*31,31,TINT[type]);
        }
        for(int i=0;i<20;i++)if(flash[i]>0)p.rect(245,10+i*31,311,flash[i],W);
    }
    void smallPiece(P p,int kind,int cx,int cy,int size){
        int dx=kind==GameEngine.I||kind==GameEngine.O?2*size:3*size/2;
        int dy=kind==GameEngine.I?3*size/2:size;
        preview(p,kind,cx-dx,cy-dy,size);
    }
    void pocket(P p,int cx,int y,int w,int h,int size,int color){
        int edge=swapped?0x485875:color;
        p.box(cx-w/2,y,w,h,holdGlow>0?W:edge,14);
        p.box(cx-w/2+3,y+3,w-6,h-6,INK,12);
        p.word(swapped?"已暂存":reserve==0?"暂存":"交换",cx,y+26,21,swapped?SOFT:color,w-12,0);
        if(reserve>0)smallPiece(p,reserve-1,cx,y+h/2+15,size);
        else p.text("＋",cx,y+h/2+15,31,color);
    }
    void matchSide(P p,int left,int panel,int color,String label){
        int mid=left+128;
        p.box(left,15,256,55,INK,14);p.label(label,left+13,42,24,color,74);
        p.word(""+score,left+241,42,28,W,151,1);
        p.at(left-187,76,.8f);matrix(p,color);p.pop();
        p.tile(left,588,256,40,color,10);
        p.text(out?"已封顶":"↓↓  直落",mid,608,21,INK);
        if(out){
            p.box(left+16,280,224,85,INK,14);
            p.text("已封顶",mid,322,27,color);
        }
        p.box(panel-49,152,98,170,INK,13);
        p.text("接下来",panel,180,19,color);
        smallPiece(p,queue[0],panel,225,20);
        p.rect(panel-33,259,66,2,0x314168);
        smallPiece(p,queue[1],panel,288,17);
        pocket(p,panel,350,98,123,18,color);
        p.word(lines+" 行",panel,507,22,color,94,0);
        if(comboTime>0)p.word(trick,panel,545,18,W,97,0);
    }
    void duel(P p){
        p.grad(0x111c3d,0x343073);
        for(int i=0;i<20;i++)p.line(400,296,i*91-440,680,2,0x3c397e);
        p.box(289,15,222,111,INK,17);
        p.text(chase>0?"反超倒计时":"双人比分赛",400,47,23,W);
        p.word(chase>0?clock(chase+59):detail,400,87,27,chase>0?O:M,197,0);
        matchSide(p,17,345,Y,"1P");
        rival.matchSide(p,527,455,B,"2P");
        p.text("OK 暂存",400,601,22,W);
    }
    void stageSky(P p){
        boolean calm=mode==CHILL;
        p.grad(calm?0x08495e:mode==TARGET?0x100e39:0x311947,calm?0x78dec7:mode==TARGET?0x402782:0xf17863);
        for(int i=0;i<75;i++){
            int x=(i*97+93)%800,y=(i*161+47)%480;
            if(calm)p.ring(x,y,3+i%8,1,0x9bebe8,0x468e9e);
            else p.dot(x,y,1+i%2,0xbbbade);
        }
        if(mode==TARGET){
            for(int i=0;i<8;i++){
                int x=605+(i%4)*49,y=463+(i/4)*58;
                float pulse=i+2==level&&stagePulse>0?6*sinf(stagePulse*.058f):0;
                p.star(x,y,18+pulse,i+1<=level?Y:0x6a5995);
                if(i+1==level)p.star(x,y,9,W);
            }
        }else{
            for(int i=-1;i<7;i++){
                int x=i*170;
                p.poly(calm?0x28888e:0x784063,x-84,640,x+60,320+(i*73)%120,x+228,640);
                p.poly(calm?0x185566:0x452749,x-66,640,x+24,443+(i*31)%90,x+142,640);
            }
        }
    }
    public void paint(P p){
        if(localPair()){duel(p);return;}
        boolean modern=mode>=MARATHON;
        if(modern)stageSky(p);else city(p);
        int edge=mode==CHILL?M:mode==MARATHON?O:mode==TARGET?Y:V;
        matrix(p,edge);
        if(stagePulse>0){
            int top=302+(int)(max(0,stagePulse-42)*1.25f);
            p.box(260,top,280,60,INK,13);
            p.word("全中！  进入第 "+level+" 关",400,top+30,24,Y,264,0);
        }
        p.box(24,69,184,182,INK,18);
        if(modern){
            int goal=mode==CHILL?PRACTICE_ROWS:mode==TARGET?stageStars:MARATHON_ROWS;
            int progress=mode==TARGET?goal-stars():min(goal,lines);
            p.text(mode==TARGET?"本关命中":mode==CHILL?"休闲练习":"马拉松",116,103,23,SOFT);
            p.word(progress+" / "+goal,116,149,33,edge,163,0);
            p.box(40,179,152,9,0x253350,4);
            if(progress>0)p.box(40,179,152f*progress/goal,9,edge,4);
            p.text(mode==CHILL?"重整 "+restores+" 次":mode==TARGET?"共 "+starsHit+" 颗":"速度 "+min(5,1+lines/10)+" / 5",116,219,20,W);
            pocket(p,116,272,184,147,27,edge);
            if(comboTime>0)p.word(trick,116,36,25,Y,185,0);
        }else{
            p.text("消除行数",116,108,22,SOFT);
            p.text(""+lines,116,163,51,Y);p.text("已放置 "+placed,116,219,20,W);
            if(comboTime>0)p.text(combo+" 连消",117,310,30,Y);
        }
        p.box(590,63,185,344,INK,16);
        p.text(mode==4?"图纸目标":"即将落下",682,105,22,W);
        if(mode==4){
            for(int[] q:shape(type,targetRot))cube(p,622+30*q[0],157+30*q[1],30,TINT[type]);
            p.text("填满所有缺口",682,332,21,Y);
            p.text("绿条预告消行",682,372,18,M);
        }else{
            if(mode==CHILL||mode==TARGET)p.text("绿条预告消行",682,386,18,M);
            smallPiece(p,queue[0],682,194,32);p.rect(610,258,145,2,0x314168);smallPiece(p,queue[1],682,328,26);
        }
        p.tile(26,466,180,70,edge,11);p.text("↓↓   直落",116,499,24,INK);
        if(modern){
            p.box(21,562,191,46,INK,12);
            p.word("OK 暂存 · 返回暂停",116,585,19,W,180,0);
        }
    }
    public void cover(P p){
        city(p);
        for(int i=0;i<10;i++)for(int j=0;j<(i<4?4-i:i>6?i-5:1);j++)cube(p,i*73,411-j*73,73,TINT[(i+j/2)%7]);
        preview(p,2,232,91,82);
    }
}
