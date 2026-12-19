package com.bigsinger.tvtower;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public int instrument(){return WOOD;}
    private static final long serialVersionUID=1;
    public Play(){
        super("魔塔 · 守灯人","潮汐档案",Y,
              new String[]{"归航之夜","逐页寻踪","寒潮试炼"},
              new String[]{"集齐三枚灯芯点亮塔顶","每层找齐蓝色残页","用更少补给登顶"});
    }

    static final String[] MAP={
        "############..m..x..>##h###m######.#hg.#.D.##.#####.#.##r..a..p#m##########.##.g..k..s.##.#######.##@#am..xp?############",
        "############.D..p#p.>##.###.###.##m.g#a#.x.##.#.#.#.#.##.#.#.#m#.####k#r#.#m##s..#..h#g##.#######.##@#h?..mxa############",
        "############?#..m.x.>##.#.#.###.##.mx#h#.#.######.#h#g##k.s#r#.#p##.#.#.#.#.##g#m#a#a.m##.#.#.#.####@#D.p#...############",
        "############m......h>##p#######.##m#..p.a#.##a#D###.#*##.#.m.#r#.######g#.#B##s.k..#.K.##.#######.##@#g..x..?############",
        "############.#h..x..>##m#m#.######...#m.h..##########r##.k.#p.a..##.#.#.###a##g#s#.#.pg##.#.#D#x####@#m..#?..############",
        "############.m..D#mp>##.###.###.##g#x#..p#.##.#a###.#.##.#m?.a.#x##.###.###.##k..#r#.m.####s#.#.#h##@..#..h#g############",
        "############..p.m.x.>##a###.######m..#h.r.a####.#####.##.h.#m.D.p##.###.###?##g#k.s#.#.####.###.#.##@.g#xm...############",
        "############p.?m.*..>######B###.##r..K.#.#.##.#####.#.##a.p..#...######D#.####s.k#.#h#x##.#.#m#.#m##@#.g.#.ag############",
        "############p.a.r#x.>##.###.###.##D#.#h.m.x##.#m#####.##m#...p.#h##.###m#.#.##s.k#.#.a.####.#.######@.g#..?.g############",
        "############hxD.p.a#>##p#.###.#.##m#m#.#r#x####.#.#.#.##k.g#.#h.m##.###.###m##s#.#...#g##.#?#a#.#.##@#...#...############",
        "############.#x.p...>##m#.#####.##.#a#D.p#x##.#.#.#.#.##m..#m#a#m######.#.#.##g.k.s#r.h##.#######.##@#..hg.?.############",
        "############.a...g.m>######.###.##.g.#.ph#.##.#m#####*##k#.D..p#.##.#####.#B##s#...#a#.##.#m#.#.#K##@#?#x.r..############"
    };
    static final String[] NAMES={"潮门","旧工坊","积雨廊","铜钟厅","风井","断索桥","蓝图室","水镜台","白霜道","星仪室","旋梯","引航灯"};
    static final String[] TALE={
        "引航灯忽然熄灭。父亲的船还在海上。带上他的旧钥匙。",
        "一张图纸写着，灯芯分成三段，守卫从此不再认人。",
        "雨沿着裂缝倒流。墙上刻着先取盾再敲钟。",
        "铜钟守卫抱着第一段灯芯。它的胸口还印着船徽。",
        "铜钟响起，风井传来父亲的哨音。他还活着。",
        "桥断了。灯匠留下绳结，指向一扇被水淹过的门。",
        "蓝图上有人涂掉了封塔命令。守卫一直在等你。",
        "镜中是港口的旧日。击碎镜卫，取回第二段灯芯。",
        "海面开始结冰。一盏信号灯从远处连闪三次。",
        "转动星仪，塔顶对准航道。父亲正带船队返港。",
        "最后的门上有灯匠的字。点灯的人必须亲眼看见海。",
        "风暴化成最后的守卫。带着三段灯芯登上白阶。"
    };
    static final int[] DIR={-1,-11,1,11};
    char[] cells;
    int player,hp=180,atk=10,def=4,gold,keysHeld,cores,pages,enemy=-1;
    boolean found;
    ArrayList<int[]> undo=new ArrayList<>();
    public void init(){repeat=true;keys="方向键探索";if(mode==2)hp=195;floor();}
    void floor(){
        undo.clear();cells=MAP[level-1].toCharArray();
        player=100;cells[100]='.';found=false;enemy=-1;hud();
    }
    int rank(int cell){return cells[cell]=='B'?3:cells[cell]=='h'?2:cells[cell]=='m'?1:0;}
    int health(int i){return new int[]{14,22,30,54}[rank(i)]+(level-1)*(rank(i)==3?4:2);}
    int power(int i){return new int[]{7,9,11,15}[rank(i)]+level-1+(mode==2?1:0);}
    int armor(int i){return level-1+new int[]{0,2,3,5}[rank(i)];}
    int cost(int i){
        int damage=atk-armor(i);
        return damage<=0?9999:(health(i)-1)/damage*max(0,power(i)-def);
    }
    void hud(){
        status="生命  "+hp+" / 240";detail="攻击 "+atk+"   防御 "+def;
        confirm=enemy<0?"撤销一步":"确认交战";
    }
    void enter(int i){
        char a=cells[i];
        if(a=='#')return;
        if(a=='D'&&keysHeld==0){msg("需要金钥匙");return;}
        if(a=='>'&&mode==1&&!found){msg("本层还有一页航海日志");return;}
        if(a=='>'){
            if(level==12){
                if(cores!=3){msg("灯芯尚未集齐");return;}
                score+=hp*5+pages*200;note=pages==12?"灯匠归来，船队平安靠岸":"引航灯重燃，父亲归航";end(true);
            }else{level++;hp=min(240,hp+14);floor();fx(8);}
            return;
        }
        undo.add(new int[]{player,i,(int)a,hp,atk,def,gold,keysHeld,cores,pages,score,found?1:0});
        player=i;fx(0);
        switch(a){
            case 's':atk+=2;msg("拾取星铁剑   攻击 +2");break;
            case 'a':def++;msg("拾取青铜盾   防御 +1");break;
            case 'p':hp=min(240,hp+(mode==2?21:36));msg("饮下生命药剂");break;
            case 'r':hp=min(240,hp+18);msg("温泉恢复   生命 +18");break;
            case 'k':keysHeld++;msg("拿到金钥匙");break;
            case 'D':keysHeld--;msg("铜门开启");break;
            case 'K':hp=min(240,hp+34);msg("守卫之前   篝火恢复");break;
            case 'x':gold+=30;score+=150;break;
            case '?':pages++;found=true;score+=300;msg("航海日志   第 "+level+" 页");break;
            case '*':cores++;msg("收回灯芯   "+cores+" / 3");break;
            case 'B':case 'h':case 'g':case 'm':
                int lost=cost(i);hp-=lost;
                score+=90*(1+rank(i));gold+=rank(i)+1;msg("击退守卫   生命 −"+lost);
                fx(3);break;
        }
        if(a!='.'&&"Bmhg".indexOf(a)<0)fx(4);
        cells[i]='.';enemy=-1;hud();
    }
    public void key(int k){
        if(k==A){
            if(enemy>=0){
                if(cost(enemy)>=hp){msg("生命不足，先找补给");enemy=-1;hud();return;}
                enter(enemy);return;
            }
            if(undo.isEmpty())return;
            int[] v=undo.remove(undo.size()-1);player=v[0];cells[v[1]]=(char)v[2];
            hp=v[3];atk=v[4];def=v[5];gold=v[6];keysHeld=v[7];cores=v[8];pages=v[9];score=v[10];found=v[11]!=0;
            fx(0);notice=0;hud();return;
        }
        int i=player+DIR[k];enemy=-1;hud();
        if("gmhB".indexOf(cells[i])>=0){enemy=i;notice=0;hud();return;}
        enter(i);
    }
    public void hold(int k){if(enemy<0)key(k);}
    public void touch(float x,float y,boolean first){
        if(!first||x<8||x>=580||y<34||y>=606)return;
        int i=(int)((x-8)/52)+11*(int)((y-34)/52);
        if(i==enemy){key(A);return;}
        for(int j=0;j<4;j++)if(i-player==DIR[j])key(j);
    }
    void hero(P p,float x,float y,float s){
        p.at(x,y,s);
        p.poly(F,6,-8,25,18,-22,19,-12,-5);
        p.tile(-12,-11,24,26,0x4a96c3,4);
        p.box(-16,-21,32,24,0x9dcbe5,7);p.box(-12,-13,26,10,INK,4);
        p.rect(-2,-11,3,5,W);p.rect(7,-11,3,5,W);
        p.poly(Y,-5,-21,-6,-26,11,-27,4,-20);
        p.line(15,16,20,-8,3,W);p.line(11,8,21,10,3,O);p.pop();
    }
    void foe(P p,float x,float y,float s,int r){
        p.at(x,y,s);int c=new int[]{G,O,V,F}[r];
        p.poly(c,-18,0,-21,-21,-4,-9,6,-10,22,-21,18,7);
        p.box(-19,-12,38,30,c,11);p.box(-13,0,26,9,0x301633,4);
        p.dot(-7,3,3,W);p.dot(7,3,3,W);if(r==3)p.star(0,-16,9,Y);p.pop();
    }
    void item(P p,int i,float x,float y){
        char a=cells[i];
        if("gmhB".indexOf(a)>=0)foe(p,x,y,.78f+rank(i)*.06f,rank(i));
        if(a=='k'){p.ring(x-7,y-4,9,4,Y,INK);p.line(x,y,x+14,y+8,5,Y);p.rect(x+8,y+7,5,7,Y);}
        if(a=='D'){p.tile(x-22,y-23,44,43,0xb16a36,4);p.ring(x,y,10,5,Y,INK);}
        if(a=='s'){p.line(x-10,y+14,x+12,y-15,7,B);p.line(x-13,y,x+3,y+13,5,W);}
        if(a=='a')p.poly(M,x-15,y-14,x+15,y-14,x+13,y+9,x,y+19,x-13,y+9);
        if(a=='*')p.star(x,y,19,Y);
        if(a=='x')p.bead(x,y,12,Y);
        if("prK".indexOf(a)>=0){p.bead(x,y,14,a=='p'?F:a=='r'?B:O);p.text("+",x,y,20,W);}
        if(a=='?'){p.tile(x-10,y-16,20,29,B,3);p.text("?",x,y,19,INK);}
        if(a=='>')for(int j=0;j<4;j++)p.rect(x-20+j*4,y+11-j*9,40-j*5,6,W);
    }
    public void paint(P p){
        p.grad(0x140f2e,0x23304a);
        for(int i=0;i<121;i++){
            float x=34+i%11*52,y=60+i/11*52;
            if(cells[i]=='#'){
                p.tile(x-25,y-27,50,48,level<=4?0x504768:level<=8?0x345c69:0x575d7d,5);
                p.rect(x-17,y-13,18,3,0x7d7d96);
            }else{
                p.box(x-25,y-25,50,50,i%2==0?0x2d2b48:0x272540,3);
                item(p,i,x,y);
                if(i==player)hero(p,x,y+2*sinf(t*.1f),.95f);
            }
        }
        p.box(591,35,202,570,INK,12);p.text(NAMES[level-1],692,74,26,Y);
        p.label("钥匙 "+keysHeld+"    灯芯 "+cores,609,126,20,W,167);
        p.label("日志 "+pages+"    金 "+gold,609,163,19,B,167);
        p.rect(608,195,168,2,0x344067);
        if(enemy>=0){
            foe(p,690,268,1.8f,rank(enemy));
            p.text("生命 "+health(enemy),691,349,20,W);
            p.text("攻 "+power(enemy)+"    防 "+armor(enemy),691,389,19,SOFT);
            p.text("损耗 "+cost(enemy),691,457,25,cost(enemy)>=hp?F:M);
            p.text("转向可取消",691,543,19,SOFT);
        }else{
            String text=TALE[level-1];
            for(int i=0;i<text.length();i+=8)p.label(text.substring(i,min(text.length(),i+8)),610,247+i*4,20,W,164);
            p.star(689,492,26+4*sinf(t*.05f),Y);p.text(found?"已收回日志":"白阶通往上层",691,565,18,M);
        }
    }
    public void cover(P p){
        p.grad(0x261840,0xb05368);p.dot(487,138,119,0xffcc80);
        for(int i=0;i<8;i++){
            int x=i*111-70,y=246-(i%3)*40;
            p.rect(x,y,94,360,0x25223c);p.poly(0x141b37,x-10,y,x+49,y-117,x+104,y);
            p.rect(x+37,y+36,21,46,Y);
        }
        hero(p,269,286,6.5f);foe(p,543,354,3.8f,3);p.star(390,91,36,Y);
    }
}
