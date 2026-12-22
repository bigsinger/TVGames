package com.bigsinger.tvboard;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){if(mode==3)return "先选己方棋子，再选亮点落子。红方先行，从右侧一路起算。\n最右列再按右，进入棋谱。上下翻页，左或 OK 回棋盘。\n终局左右逐手复盘。";return "先选电脑难度。跟随棋盘亮点选落点，选中的棋子再按一次可取消。\n围棋在顶行再按上可停手。飞行棋全员待飞可掷三次，1 或 6 起飞。\n终局可用左右逐手复盘。";}
    @Override public boolean sideNotice(){return true;}
    @Override public int instrument(){return WOOD;}
    private static final long serialVersionUID=1;
    public Play(){
        super("棋局雅集","竹影棋社",Y,
              new String[]{"国际象棋","黑白棋","五子棋","中国象棋","九路围棋","飞行棋","星盘跳棋"},
              new String[]{"执白先行，将死对方的王","夹住对方，终场棋多者胜","横竖斜任意五子相连","执红先行，将死或困毙对方","提子围地，双方停手数子","掷 1 或 6 起飞，四架到港","连跳跨桥，率先占领对角营地"});
    }
    static final String[] LEVELS={"入门","简单","中级","困难","大师"};
    static final String[] STYLE={"轻松试走，熟悉规则","优先争取眼前收益","兼顾落点与防守","预防威胁，争夺要点","强化局面评估与反击"};
    int[] board,history;
    int attempts;
    transient int movingPlane,airTime;
    transient float launchX,launchY;
    transient boolean reading;
    transient int offset;
    transient ArrayList<String> lines;
    transient int slideFrom=-1,slide;
    static final int ROWS=10;
    String notation(int hand){
        if(lines==null)lines=new ArrayList<>();
        while(lines.size()<hand){
            int n=lines.size();
            lines.add(Notation.move(positions.get(n),positions.get(n+1)));
        }
        return lines.get(hand-1);
    }
    void page(int step){
        int rounds=((winner>=0?review:count)+1)/2;
        offset=max(0,min(max(0,rounds-ROWS),offset+step*ROWS));
        reading=true;fx(0);hud();
    }
    void closeBook(){reading=false;offset=0;fx(0);hud();}
    int w,h,turn=1,cursor,last=-1,count,think,winner=-1,review;
    int selected=-1,difficulty=2,roll,passes,skip,flash,promote=-1,promotion,quiet;
    boolean choosing=true,passFocus;
    ArrayList<int[]> positions=new ArrayList<>();
    static final int[] VX={1,1,0,-1,-1,-1,0,1},VY={0,1,1,1,0,-1,-1,-1};
    public String storage(){return super.storage()+".solo";}
    boolean royal(){return mode==0||mode==3;}
    Royal chess(){return new Royal(mode==3);}
    public void init(){
        w=mode==2?13:mode==3||mode==4?9:8;h=mode==3?10:w;
        repeat=true;
        if(royal()){board=chess().open();cursor=mode==0?52:58;}
        else if(mode==6){board=Star.open();cursor=13*25+9;}
        else if(mode==5){board=Flight.open();cursor=0;}
        else{
            board=new int[w*h];cursor=w*h/2;
            if(mode==1){board[27]=board[36]=2;board[28]=board[35]=1;cursor=19;}
        }
        positions.add(board.clone());hud();
    }
    public void restored(){
        if(positions==null){
            int[] saved=board;board=new int[w*h];positions=new ArrayList<>();
            if(mode==1){board[27]=board[36]=2;board[28]=board[35]=1;}
            positions.add(board.clone());
            for(int i=0;i<count;i++){
                int z=history[i]%200,p=history[i]/200;
                if(mode==1)flips(z,p,true);board[z]=p;positions.add(board.clone());
            }
            board=Arrays.copyOf(saved,w*h);history=null;promotion=0;selected=promote=-1;difficulty=2;
        }
        hud();
    }
    int index(int x,int y){return x>=0&&x<w&&y>=0&&y<h?y*w+x:-1;}
    int stepFrom(int i,int k){return index(i%w+VX[k],i/w+VY[k]);}
    int flips(int i,int p,boolean apply){
        if(i<0||board[i]!=0)return 0;
        int total=0;
        for(int d=0;d<8;d++){
            int a=stepFrom(i,d),n=0;
            while(a>=0&&board[a]==3-p){n++;a=stepFrom(a,d);}
            if(a>=0&&board[a]==p){
                total+=n;if(apply)for(int j=0;j<n;j++){a=stepFrom(a,d+4&7);board[a]=p;}
            }
        }
        return total;
    }
    int line(int i,int d,int p){
        int n=0;
        for(int a=stepFrom(i,d);a>=0&&board[a]==p;a=stepFrom(a,d))n++;
        return n;
    }
    int weight(int i,int p){
        int v=0;
        for(int d=0;d<4;d++){
            int a=line(i,d,p),b=line(i,d+4,p),n=a+b+1;
            if(n>=5)return 100000;
            int ends=0;
            for(int s=-1;s<=1;s+=2){
                int len=(s==1?a:b)+1,q=index(i%w+s*VX[d]*len,i/w+s*VY[d]*len);
                if(q>=0&&board[q]==0)ends++;
            }
            v+=(1<<(n*2))*ends;
        }
        return v;
    }
    int stones(int side){int n=0;for(int p:board)if(p==side)n++;return n;}
    int[] previous(){int n=positions.size();return n<2?null:positions.get(n-2);}
    void hud(){
        if(choosing){status="单人对弈";detail="电脑  ·  "+LEVELS[difficulty];keys="上下选择难度";confirm="开始棋局";return;}
        if(reading){status="查看棋谱";detail="上下翻页";confirm="回棋盘";return;}
        if(winner>=0){status=note;detail="复盘 "+review+" / "+count;keys="左右逐手复盘";confirm="查看结算";return;}
        keys=mode==4?"顶行再上可停手":mode>=5?"方向键切换":"方向键定位";
        confirm=promote>=0?"升变":mode==5?(roll==0?"掷骰":"起飞 / 移动"):passFocus?"停手":royal()||mode==6?(selected<0?"选子":"落子"):"落子";
        status=turn==2?"电脑思考":skip>0?(attempts>0?"准备重掷":"本轮停飞"):royal()&&chess().check(board,1)?"正在被将军":"轮到你了";
        detail=LEVELS[difficulty]+"   第 "+(count+1)+" 手";
        if(mode==5)detail=LEVELS[difficulty]+"   到港 "+Flight.arrived(board,1)+" : "+Flight.arrived(board,2);
        if(mode==6)detail=LEVELS[difficulty]+"   入营 "+Star.finished(board,1)+" : "+Star.finished(board,2);
        if(mode==1)detail=LEVELS[difficulty]+"   黑 "+stones(1)+" 白 "+stones(2);
    }
    void finish(int side,String why){
        winner=side;score=side==1?1000+200*difficulty+max(0,150-count):side==0?300:0;
        note=(side==1?"你获胜":side==2?"电脑胜":"和棋")+" · "+why;
        notice=0;review=count;think=skip=0;fx(8);hud();
    }
    int flipChoice(int side,int strength){
        int best=-1,value=Integer.MIN_VALUE;
        for(int i=0;i<64;i++){
            int n=flips(i,side,false);if(n==0)continue;
            if(strength<0)return i;
            int x=min(i%8,7-i%8),y=min(i/8,7-i/8),v=n*5;
            if(strength>=2)v+=x+y==0?180:min(x,y)==0?20:0;
            if(strength>=3&&x<2&&y<2&&x+y>0)v-=65;
            if(strength>=4){
                int[] old=board;board=old.clone();flips(i,side,true);board[i]=side;
                for(int j=0;j<64;j++)if(flips(j,3-side,false)>0)v-=j%7==0&&(j<8||j>55)?60:2;
                board=old;
            }
            v+=noise(60,15,7,3);
            if(v>value){best=i;value=v;}
        }
        return best;
    }
    int noise(int a,int b,int c,int d){
        return difficulty==0?rand(a):difficulty==1?rand(b):difficulty==2?rand(c):difficulty==3?rand(d):0;
    }
    int five(){
        int val=Integer.MIN_VALUE,pick=-1;
        for(int i=0;i<board.length;i++)if(board[i]==0){
            int attack=weight(i,2),defense=weight(i,1);
            int v=attack*10+(difficulty==0?0:defense*(difficulty==1?2:9))-abs(i%w-6)-abs(i/w-6)+noise(18000,2500,450,80);
            // 有一步成五时优先获胜，不能被对方威胁和局面加分挤掉。
            if(attack>=100000)return i;
            if(difficulty>=3&&defense>=100000)v+=90000;
            if(difficulty==4&&attack<100000){
                board[i]=2;int threats=0;
                for(int j=0;j<board.length;j++)if(board[j]==0&&weight(j,2)>=100000)threats++;
                board[i]=0;v+=min(2,threats)*1800;
            }
            if(v>val){val=v;pick=i;}
        }
        return pick;
    }
    void record(int i){record(i,false);}
    void record(int i,boolean capture){
        last=i;flash=34;count++;positions.add(board.clone());selected=-1;passFocus=false;promote=-1;
        fx(capture?3:5);
    }
    void next(boolean again){
        if(!again)turn=3-turn;
        if(turn==2)think=34;
        hud();
    }
    void royalMove(int f,int z,int promotion){
        Royal r=chess();int s=turn==1?1:-1;
        if(!r.legal(board,f,z,s)){msg("此处不能落子");fx(2);return;}
        // 合法的国际象棋兵斜走必然吃子，吃过路兵时落点本身为空。
        boolean take=board[z]!=0||(!r.east&&abs(board[f])==Royal.P&&f%w!=z%w);
        quiet=take||abs(board[f])==Royal.P?0:quiet+1;
        board=r.moved(board,f,z,promotion);record(z,take);
        slideFrom=f;slide=12;
        boolean check=r.check(board,-s);
        if(r.moves(board,-s,null)==0){finish(check||mode==3?turn:0,check?"将死":"困毙");return;}
        int times=0;
        for(int i=count;i>=0;i-=2)if(Arrays.equals(positions.get(i),board))times++;
        if(times>=3||quiet>=100){finish(0,times>=3?"三次重复":"连续无吃子");return;}
        if(mode==0){
            int minor=0,major=0;
            for(int i=0;i<64;i++)if(abs(board[i])>1){
                if(abs(board[i])==4||abs(board[i])==5)minor++;else major++;
            }
            if(major==0&&minor<=1){finish(0,"子力不足");return;}
        }
        if(check){msg("将军");fx(8);}
        next(false);
    }
    void place(int z){
        if(mode==4){
            int taken=0;
            if(z<0){passes++;msg(turn==1?"黑方停手":"白方停手");}
            else{
                int[] a=new Territory().place(board,z,turn,previous());
                if(a==null){msg("此处不能落子，检查气与劫");fx(2);return;}
                int was=stones(3-turn);board=a;passes=0;
                taken=was-stones(3-turn);
                if(taken>0)msg("提走 "+taken+" 子");
            }
            record(z,taken>0);
            if(passes>=2||stones(1)+stones(2)==81){
                float margin=new Territory().score(board)-6.5f;
                finish(margin>0?1:2,"胜 "+abs(margin)+" 目");return;
            }
        }else{
            if(board[z]!=0||mode==1&&flips(z,turn,true)==0){msg(board[z]!=0?"此处已有棋子":"请选择标有翻转数的落点");fx(2);return;}
            board[z]=turn;record(z);
            if(mode==2){
                if(weight(z,turn)>=100000){finish(turn,"五子相连");return;}
                if(count==169){finish(0,"满盘");return;}
            }else{
                int k=flipChoice(3-turn,-1);
                if(k<0){
                    k=flipChoice(turn,-1);
                    if(k<0){finish(stones(1)==stones(2)?0:stones(1)>stones(2)?1:2,stones(1)+" 比 "+stones(2));return;}
                    cursor=k;msg("无落点，自动让手");next(true);return;
                }
                if(turn==2)cursor=k;
            }
        }
        next(false);
    }
    void jump(int f,int z){
        board[z]=turn;board[f]=0;record(z);
        if(Star.finished(board,turn)==10){finish(turn,"全员入营");return;}
        next(false);
    }
    boolean waiting(){
        for(int i=4*(turn-1);i<turn*4;i++)if(board[i]!=-1)return false;
        return true;
    }
    void dice(){
        roll=1+rand(6);fx(9);
        for(int i=4*(turn-1);i<turn*4;i++)if(Flight.advance(board[i],roll)>=0){
            attempts=0;cursor=i;if(turn==2)think=28;hud();return;
        }
        if(waiting()&&++attempts<3){
            skip=27;msg("掷出 "+roll+"  ·  还可试 "+(3-attempts)+" 次");hud();return;
        }
        attempts=0;
        skip=42;msg("掷出 "+roll+"  ·  没有可飞的飞机");hud();
    }
    void fly(int f){
        if(Flight.advance(board[f],roll)<0){msg("换一架飞机");return;}
        movingPlane=f;launchX=x(f);launchY=y(f);airTime=20;
        int[] old=board;board=Flight.move(old,f,roll);record(f);
        int n=roll;roll=0;
        if(Flight.arrived(board,turn)==4){finish(turn,"全部抵达");return;}
        if(board[f]==56){msg("安全到港");fx(8);}
        else if(n==6)msg("掷出六点，奖励一轮");
        for(int i=0;i<8;i++)if(old[i]>=0&&board[i]<0){msg("撞机！退回机场");fx(2);}
        next(n==6);
    }
    void cpu(){
        int best=Integer.MIN_VALUE,pick=-1,from=-1;
        if(royal()){
            Royal r=chess();int[] m=new int[256];int n=r.moves(board,-1,m);
            for(int i=0;i<n;i++){
                int v=r.rate(board,m[i],difficulty)+noise(2500,320,92,32);
                if(v>best){best=v;pick=m[i];}
            }
            royalMove(pick/128,pick%128,Royal.Q);
        }else if(mode==5){
            if(roll==0){dice();return;}
            for(int i=4;i<8;i++)if(Flight.advance(board[i],roll)>=0){
                int v=Flight.rate(board,i,roll,difficulty)+noise(240,60,25,8);
                if(v>best){best=v;pick=i;}
            }
            fly(pick);
        }else if(mode==6){
            for(int i=0;i<425;i++)if(board[i]==2){
                boolean[] hit=Star.reach(board,i);
                for(int j=0;j<425;j++)if(hit[j]){
                    int v=Star.rate(board,i,j,difficulty)+noise(168,67,24,10);
                    if(v>best){best=v;pick=j;from=i;}
                }
            }
            if(pick<0)finish(1,"对方无路");else jump(from,pick);
        }else if(mode==4){
            Territory go=new Territory();
            for(int i=0;i<81;i++){
                int[] a=go.place(board,i,2,previous());if(a==null)continue;
                int v=go.rate(board,a,i,difficulty)+noise(125,51,25,8);
                if(v>best){best=v;pick=i;}
            }
            place(best<0||passes==1&&go.score(board)<7?-1:pick);
        }else place(mode==1?flipChoice(2,difficulty):five());
    }
    public void step(){
        if(slide>0)slide--;
        if(flash>0)flash--;
        if(airTime>0)airTime--;
        if(skip>0&&--skip==0){roll=0;next(attempts>0);}
        else if(think>0&&--think==0)cpu();
    }
    boolean[] targets(){
        if(mode==6)return Star.reach(board,selected);
        boolean[] a=new boolean[w*h];Royal r=chess();
        for(int i=0;i<a.length;i++)a[i]=r.legal(board,selected,i,1);
        return a;
    }
    // 横移按行轮选，纵移按列轮选。两种顺序都能到达所有合法点。
    void flipCursor(int sign,boolean vertical){
        int pos=vertical?(cursor%8)*8+cursor/8:cursor;
        for(int i=0;i<64;i++){
            pos=(pos+64+sign)%64;
            int next=vertical?(pos%8)*8+pos/8:pos;
            if(flips(next,1,false)>0){cursor=next;return;}
        }
    }
    void starCursor(int sign){
        boolean[] a=selected<0?null:targets();
        for(int i=0;i<425;i++){
            cursor=(cursor+sign+425)%425;
            if(a==null?board[cursor]==1:cursor==selected||a[cursor])return;
        }
    }
    public void key(int k){
        int d=k==L||k==U?-1:1;
        if(choosing){
            if(k==A){choosing=false;fx(8);}
            else{difficulty=(difficulty+5+d)%5;fx(0);}
            hud();return;
        }
        if(mode==3&&reading){
            if(k==U||k==D)page(k==U?1:-1);else closeBook();
            return;
        }
        if(mode==3&&winner<0&&k==R&&cursor%9==8&&selected<0){page(0);return;}
        if(winner>=0){
            if(k==A){end(winner!=2);return;}
            review=max(0,min(count,review+d));board=positions.get(review).clone();last=-1;fx(0);hud();return;
        }
        if(think+skip>0||turn!=1)return;
        if(promote>=0){
            if(k==A)royalMove(selected,promote,2+promotion);
            else{promotion=(promotion+4+d)%4;fx(0);}
            return;
        }
        if(mode==5){
            if(k==A){if(roll==0)dice();else fly(cursor);}
            else if(roll>0){
                for(int n=0;n<4;n++){
                    cursor=(cursor+d+4)%4;
                    if(Flight.advance(board[cursor],roll)>=0)break;
                }
                fx(0);
            }
            return;
        }
        if(k!=A){
            if(mode==6)starCursor(d);
            else if(mode==1)flipCursor(d,k==U||k==D);
            else if(passFocus)passFocus=false;
            else if(mode==4&&k==U&&cursor<w)passFocus=true;
            else cursor=(cursor%w+DX[k]+w)%w+w*((cursor/w+DY[k]+h)%h);
            fx(0);hud();return;
        }
        if(mode==6||royal()){
            if(cursor==selected){selected=-1;fx(0);}
            else if(board[cursor]>0&&(mode!=6||board[cursor]==1)){
                selected=cursor;fx(0);
                if(mode==6)starCursor(1);
            }else if(selected>=0&&targets()[cursor]){
                if(mode==6)jump(selected,cursor);
                else if(chess().promotes(board,selected,cursor)){promote=cursor;promotion=0;}
                else royalMove(selected,cursor,Royal.Q);
            }else{msg("选自己的子，再选亮点");fx(2);}
            hud();
        }else place(passFocus?-1:cursor);
    }
    public void touch(float x,float y,boolean first){
        if(!first)return;
        if(choosing){
            int n=(int)((y-143)/81);
            if(x>=145&&x<655&&y>=143&&n<5&&y-143-81*n<68){difficulty=n;key(A);}return;
        }
        if(mode==3&&x>=568){if(reading&&y>220&&y<440)closeBook();else page(y<320?1:-1);return;}
        if(reading)closeBook();
        if(winner>=0){key(x<400?L:R);return;}
        if(turn!=1||skip>0)return;
        if(promote>=0){
            if(x>=160&&x<640&&y>=255&&y<=371){promotion=(int)((x-160)/120);key(A);}
            return;
        }
        if(mode==4&&x>=686&&x<790&&y>=45&&y<103){
            if(passFocus)key(A);
            else{passFocus=true;fx(0);hud();}
            return;
        }
        if(mode==5&&roll==0){dice();return;}
        float closest=mode==6?26:mode==5?36:scale()*.69f;int hit=-1;
        for(int i=0;i<(mode==5?4:mode==6?425:w*h);i++){
            if(mode==6&&!Star.ok(i))continue;
            float dist=dist(x,y,x(i),y(i));if(dist<closest){hit=i;closest=dist;}
        }
        if(hit<0)return;
        if(mode==5||mode==6||royal()||cursor==hit&&!passFocus){cursor=hit;passFocus=false;key(A);}
        else{cursor=hit;passFocus=false;fx(0);hud();}
    }
    float scale(){return mode==0||mode==1?71:mode==3?56:mode==4?64:43;}
    float path(int n,boolean horizontal){
        return (horizontal?400:320)+256*(horizontal?sinf(n*.1208305f):cosf(n*.1208305f));
    }
    float flightPos(int i,boolean horizontal){
        int v=board[i],sign=i<4?1:-1;
        if(v<0)return horizontal?(i<4?68:732):(i%4)*74+211;
        float x=v<52?path(Flight.global(i,v),horizontal):horizontal?400:320+sign*(223-32*(v-52));
        int k=0;for(int j=i/4*4;j<i;j++)if(board[j]==v)k++;
        return x+(horizontal?k%2:k/2)*14;
    }
    float x(int i){return mode==6?400+(i%25-12)*27:mode==5?flightPos(i,true):(mode==3?300:400)+(i%w-(w-1)*.5f)*scale();}
    float y(int i){return mode==6?320+(i/25-8)*35:mode==5?flightPos(i,false):322+(i/w-(h-1)*.5f)*scale();}
    void stone(P p,float x,float y,float r,int side){
        int c=side==1?0x182336:0xfff3dd;
        p.dot(x,y+2,r+1,0x182536);p.dot(x,y,r,c);
        p.oval(x-r*.24f,y-r*.5f,r*.51f,r*.22f,mix(c,0xffffff,.27f));
    }
    void chessman(P p,int v,float x,float y,float s){
        int color=v>0?0xfff5d8:0x13233d,accent=v>0?0x935d32:0x6883b0;
        p.at(x,y,s);p.oval(0,21,22,5,0x475161);
        p.box(-20,14,40,8,color,3);p.box(-15,8,30,5,color,2);
        p.poly(color,-12,10,-6,-10,6,-10,12,10);
        switch(abs(v)){
            case Royal.K:
                p.dot(0,-9,12,color);p.line(0,-26,0,-12,5,color);p.line(-7,-21,7,-21,5,color);break;
            case Royal.Q:
                p.poly(color,-11,-5,-18,-21,-6,-14,0,-25,6,-14,18,-21,11,-5);
                p.dot(0,-23,4,color);p.dot(-17,-21,3,color);p.dot(17,-21,3,color);break;
            case Royal.R:
                p.rect(-14,-17,28,12,color);for(int i=-1;i<=1;i++)p.rect(i*11-3,-23,6,8,color);break;
            case Royal.B:
                p.oval(0,-11,11,14,color);p.line(0,-10,10,-21,4,accent);p.dot(0,-25,3,color);break;
            case Royal.N:
                p.poly(color,-17,0,-17,-8,-9,-16,-10,-23,-2,-20,9,-16,15,-6,14,10,2,10,0,-4);
                p.dot(-6,-12,2,accent);break;
            default:p.dot(0,-11,9,color);
        }
        p.rect(-12,12,24,2,accent);p.pop();
    }
    void flight(P p){
        for(int i=0;i<52;i++){
            int c=i%4==0?M:i%4==2?O:0x506683;
            p.dot(path(i,true),path(i,false),14,c);
            if(i==16||i==42)p.star(path(i,true),path(i,false),12,Y);
        }
        for(int j=-1;j<=1;j+=2)for(int i=0;i<5;i++)p.dot(400,320+j*(223-32*i),14,j>0?M:O);
        p.box(340,274,120,92,INK,17);p.text(roll>0?""+roll:"掷骰",400,320,37,Y);
        p.text("我方",68,140,23,M);p.text("电脑",732,140,23,O);
        p.text("1 或 6 起飞",246,312,20,W);
        if(waiting())p.text("全员待飞  ·  最多三掷",400,398,18,SOFT);p.text("同色跃进",555,312,20,W);
        for(int i=0;i<8;i++){
            float x=x(i),y=y(i);
            if(i==movingPlane&&airTime>0){
                float v=airTime/20f;v=v*v*(3-2*v);
                x+=(launchX-x)*v;y+=(launchY-y)*v-37*sinf(v*3.141593f);
                p.oval(x,y+16+25*sinf(v*3.141593f),13,5,INK);
            }
            if(i==cursor&&roll>0&&skip==0)p.dot(x,y,24+2*sinf(t*.13f),Y);
            p.push(x,y,1,i<4?0:180);p.dot(0,0,17,INK);
            p.poly(i<4?M:O,0,-17,4,-4,15,3,15,7,4,4,3,10,8,15,-8,15,-3,10,-4,4,-15,7,-15,3,-4,-4);
            p.pop();p.text(""+(i%4+1),x+14,y-13,15,W);
        }
        if(roll>0&&skip==0&&turn==1){
            int dest=Flight.advance(board[cursor],roll);
            if(dest>=0){
                int[] next=Flight.move(board,cursor,roll);
                boolean hit=false;
                for(int i=4;i<8;i++)if(board[i]>=0&&next[i]<0)hit=true;
                String event=hit?"可撞机":dest==Flight.GOAL?"到港":board[cursor]<0?"起飞":
                        dest<board[cursor]+roll?"折返":dest>board[cursor]+roll?"跃进":"前进";
                float tx=dest<52?path(Flight.global(cursor,dest),true):400;
                float ty=dest<52?path(Flight.global(cursor,dest),false):320+223-32*(dest-52);
                for(int i=0;i<12;i++){
                    float angle=t*.024f+i*.523599f;
                    p.dot(tx+23*cosf(angle),ty+23*sinf(angle),2.6f,hit?O:Y);
                }
                p.text((cursor+1)+" 号  ·  "+event+"  ·  距到港 "+(Flight.GOAL-dest)+" 格",400,623,19,Y);
            }else p.text("请换一架飞机",400,623,19,Y);
        }
    }
    public String visibleState(){
        if(choosing)return "difficulty="+difficulty;
        return "moves="+count+" cursor="+cursor+
            (mode==3&&count>0?" last="+notation(count):"");
    }
    void book(P p){
        int end=winner>=0?review:count;
        int rounds=(end+1)/2,start=max(0,rounds-ROWS-offset);
        p.box(569,66,230,515,reading?Y:0x365469,16);
        p.box(572,69,224,509,INK,14);
        p.text("棋谱   ·   "+rounds+" 回合",684,100,22,W);
        p.text("我方",646,141,18,0xff9583);p.text("电脑",744,141,18,M);
        for(int i=0;i<ROWS&&i+start<rounds;i++){
            int hand=2*(i+start)+1,y=179+36*i;
            if(hand+1>=end)p.box(577,y-16,214,32,0x294462,8);
            p.text(""+(i+start+1),596,y,15,SOFT);
            p.text(notation(hand),646,y,18,0xff9583);
            if(hand<end)p.text(notation(hand+1),744,y,18,M);
        }
        if(end==0)p.text("红方先行",684,314,21,SOFT);
        p.text(reading?"↑ ↓ 翻页   OK 返回":winner>=0?"跟随复盘":"最右列按 → 翻谱",684,550,17,reading?Y:SOFT);
    }
    void grid(P p){
        float s=scale();
        boolean[] hit=selected>=0?targets():null;
        int n=mode==6?425:w*h;
        if(mode==6){
            p.poly(0x25444e,x(12),y(12),x(300),y(300),x(324),y(324));
            p.poly(0x25444e,x(412),y(412),x(100),y(100),x(124),y(124));
            p.text("目标营地",135,80,22,M);p.text("我方",656,556,22,M);
        }else if(mode==1||mode==0){
            p.box(x(0)-s*.5f-6,y(0)-s*.5f-6,s*w+12,s*h+12,INK,8);
            for(int i=0;i<n;i++){
                int c=mode==1?0x226450:(i+i/w)%2==0?0xe3c9a1:0x708d88;
                p.rect(x(i)-s*.5f+1,y(i)-s*.5f+1,s-2,s-2,c);
            }
        }else{
            p.tile(x(0)-s*.55f,y(0)-s*.55f,(w+.1f)*s,(h+.1f)*s,0xedc180,12);
            int line=0x925634;
            for(int i=0;i<w;i++){
                if(mode==3&&i>0&&i<8){p.line(x(i),y(0),x(i),y(36),2,line);p.line(x(i),y(45),x(i),y(89),2,line);}
                else p.line(x(i),y(0),x(i),y(n-1),2,line);
            }
            for(int j=0;j<h;j++)p.line(x(0),y(j*w),x(w-1),y(j*w),2,line);
            if(mode==3){
                for(int z:new int[]{3,66}){p.line(x(z),y(z),x(z+20),y(z+20),2,line);p.line(x(z+2),y(z),x(z),y(z+20),2,line);}
                p.text("楚 河                 汉 界",300,322,24,line);
                for(int k=0;k<9;k++){
                    p.text(Notation.digit(true,9-k),x(k),622,19,Y);
                    p.text(Notation.digit(false,k+1),x(k),18,18,SOFT);
                }
                book(p);
            }else for(int j:new int[]{2,w-3})for(int i:new int[]{2,w-3})p.dot(x(i),y(j*w),5,line);
        }
        for(int i=0;i<n;i++){
            if(mode==6&&!Star.ok(i))continue;
            float x=x(i),y=y(i);
            boolean focus=!reading&&i==cursor&&turn==1&&!passFocus&&winner<0;
            if(mode==6)p.dot(x,y,16,i<100?0x49736b:i>=325?0x685544:0x112334);
            if(focus||selected==i){
                float r=(mode==6?22:s*.48f);
                p.box(x-r,y-r,2*r,2*r,INK,8);p.box(x-r+2,y-r+2,2*r-4,2*r-4,focus?Y:M,7);
            }
            if(board[i]!=0){
                if(royal()&&last==i&&slide>0&&slideFrom>=0){
                    float v=slide/12f;v=v*v*(3-2*v);
                    x+=(x(slideFrom)-x)*v;y+=(y(slideFrom)-y)*v;
                }
                if(mode==6)p.bead(x,y,15,board[i]==1?M:O);
                else if(mode==0)chessman(p,board[i],x,y,1);
                else if(mode==3){
                    int ink=board[i]>0?0xb52b24:INK;
                    p.ring(x,y,23,3,ink,0xffe3af);
                    p.text(Notation.piece(board[i]),x,y,29,ink);
                }else stone(p,x,y,s*.39f,board[i]);
            }else if(mode==1&&flips(i,1,false)>0&&turn==1&&winner<0)p.text(""+flips(i,1,false),x,y,22,focus?INK:M);
            if(hit!=null&&hit[i])p.ring(x,y,9,3,INK,M);
            if(last==i&&winner<0)p.dot(x,y+(mode==6?11:s*.32f),flash>0?7:4,F);
            if(winner>=0&&review>0&&board[i]!=positions.get(review-1)[i]){
                float r=mode==6?17:s*.4f;
                p.line(x-r,y+r,x+r,y+r,5,INK);
                p.line(x-r,y+r,x+r,y+r,3,board[i]==0?F:Y);
            }
        }
        if(mode==4){
            p.box(686,45,104,58,passFocus?Y:INK,10);p.text(passFocus?"确认停手":"停手",738,74,22,passFocus?INK:W);
            p.text("贴 6.5",738,135,18,SOFT);
        }
        if(promote>=0){
            p.box(160,255,480,116,INK,16);
            for(int j=0;j<4;j++){chessman(p,j+2,220+j*120,298,1);p.text(""+ "后车象马".charAt(j),220+j*120,348,22,j==promotion?Y:SOFT);}
        }
    }
    public void paint(P p){
        p.grad(0x1b3742,0x0c152b);
        if(choosing){
            p.text(modes[mode]+"   /   选择对手",400,71,34,W);
            for(int j=0;j<5;j++){
                boolean active=j==difficulty;int y=143+j*81;
                p.tile(145,y,510,68,active?Y:0x284456,12);
                p.text(LEVELS[j],225,y+34,26,active?INK:W);
                for(int a=0;a<5;a++)p.star(357+a*53,y+34,15,a<=j?(active?INK:Y):active?0xd59e47:0x507081);
            }
            p.text(STYLE[difficulty],400,589,23,M);return;
        }
        if(mode==5)flight(p);else grid(p);
        if(winner>=0){p.box(173,4,454,45,INK,14);p.text(note+"   ·   左右复盘",400,26,22,Y);}
    }
    public void cover(P p){
        p.grad(0x19364b,0x0f1829);
        for(int i=0;i<8;i++)for(int j=0;j<6;j++)p.rect(i*90,j*90,90,90,(i+j)%2==0?0x2d5460:0x406970);
        p.at(255,230,5);chessman(p,1,0,0,1);p.pop();
        p.ring(484,243,111,10,0x98282d,0xffdb96);p.text("将",484,243,135,0x98282d);
        stone(p,340,349,61,1);stone(p,465,380,62,2);
    }
}
