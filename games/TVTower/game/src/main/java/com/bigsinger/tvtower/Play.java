package com.bigsinger.tvtower;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "收集钥匙开门。遇敌先看预计损失，确认再战，避开高消耗路线。\n可以返回下层收集资源，在商店用上下挑选装备。";}
    @Override public int instrument(){return BLADE;}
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
    char[][] floors=new char[12][];
    int firstFloor=1,forge,selection,oldPlayer,stepTime,effect,anim,damage,origin,climb;
    boolean shopping;
    static final String[] OFFERS={"星铁剑   攻 +2","石纹盾   防 +2","暖汤   生命 +54","离开工坊"};
    public void init(){repeat=true;keys="方向键探索";if(mode==2)hp=205;floor();}
    @Override public void restored(){
        if(floors==null){floors=new char[12][];firstFloor=level;floors[level-1]=cells;}
        hud();
    }
    void floor(){
        if(floors[level-1]==null){
            floors[level-1]=MAP[level-1].toCharArray();floors[level-1][100]='.';
        }
        cells=floors[level-1];player=100;found=!new String(cells).contains("?");
        enemy=-1;stepTime=anim=0;hud();
    }
    int rank(int cell){return cells[cell]=='B'?3:cells[cell]=='h'?2:cells[cell]=='m'?1:0;}
    static final int[] HEALTH={16,25,36,60},POWER={8,10,13,17},ARMOR={0,2,4,6};
    int health(int i){return HEALTH[rank(i)]+(level-1)*(rank(i)==3?8:3);}
    int power(int i){return POWER[rank(i)]+(level-1)*2+(mode==2&&rank(i)==3?1:0)-level/6;}
    int armor(int i){return (level-1)*2+ARMOR[rank(i)];}
    int cost(int i){return cost(i,atk,def);}
    int cost(int i,int attack,int defense){
        int damage=attack-armor(i);
        if(damage<=0)return 9999;
        int hits=(health(i)-1)/damage;
        // 幻影在每轮反击时穿透部分防御，守卫先手一次。
        int r=rank(i),injury=max(0,power(i)-(r==2?defense*3/4:defense));
        return (hits+(r==3?1:0))*injury;
    }
    // 试算只改变界面使用的数值。交战、购买与存档始终采用真实属性。
    int previewLoss(int i){
        if(!shopping||selection>=2)return cost(i);
        return cost(i,atk+(selection==0?2:0),def+(selection==1?2:0));
    }
    int previewHp(){return shopping&&selection==2?min(240,hp+54):hp;}
    String battleOutcome(int i){
        int loss=cost(i);
        if(loss==9999)return "攻击还差 "+(armor(i)+1-atk)+" 点";
        if(loss>=hp)return loss>=240?"需要强化装备":"还差 "+(loss-hp+1)+" 生命";
        return "战后生命 "+(hp-loss);
    }
    void hud(){
        status="生命  "+hp+" / 240";detail="攻击 "+atk+"   防御 "+def;
        confirm=shopping?selection==3?"离开":"兑换":enemy<0?"撤销一步":"确认交战";
        keys=shopping?"上下选择 · 左键离开":"方向键探索";
    }
    void remember(int i){
        if(undo.size()>=900)undo.remove(0);
        undo.add(new int[]{player,i,cells[i],hp,atk,def,gold,keysHeld,cores,pages,score,found?1:0,level,forge});
    }
    int price(){return selection==2?10:16+forge*2;}
    void shop(int k){
        if(k==L||k==A&&selection==3){shopping=false;hud();return;}
        if(k==U||k==D){selection=(selection+4+DY[k])%4;fx(0);}
        if(k==A){
            if(gold<price()){msg("金币不足，左键离开");fx(2);return;}
            if(selection==2&&hp==240){msg("生命已满");return;}
            remember(player);gold-=price();
            if(selection==2)hp=min(240,hp+54);
            else{forge++;if(selection==0)atk+=2;else def+=2;}
            msg(OFFERS[selection]);fx(8);shopping=false;origin=player;effect='x';anim=24;
        }
        hud();
    }
    void enter(int i){
        char a=cells[i];
        if(a=='#')return;
        if(a=='D'&&keysHeld==0){msg("需要金钥匙");return;}
        if(a=='>'&&mode==1&&!found){msg("本层还有一页航海日志");return;}
        if(a=='>'&&cores<level/4){msg("先找回本层的灯芯");return;}
        if(a=='>'){
            if(level==12){
                score+=hp*5+pages*200;note=pages==12?"灯匠归来，船队平安靠岸":"引航灯重燃，父亲归航";end(true);
            }else{
                remember(player);level++;floor();fx(8);climb=38;msg(NAMES[level-1]+"  ·  左侧工坊可兑换");
            }
            return;
        }
        remember(i);oldPlayer=player;stepTime=8;player=i;fx(0);
        if(a!='.'){origin=i;effect=a;anim=24;}
        switch(a){
            case 's':atk+=2;msg("拾取星铁剑   攻击 +2");break;
            case 'a':def++;msg("拾取青铜盾   防御 +1");break;
            case 'p':hp=min(240,hp+(mode==2?25:36));msg("饮下生命药剂");break;
            case 'r':hp=min(240,hp+18);msg("温泉恢复   生命 +18");break;
            case 'k':keysHeld++;msg("拿到金钥匙");break;
            case 'D':keysHeld--;msg("铜门开启");break;
            case 'K':hp=min(240,hp+34);msg("篝火恢复   生命 +34");break;
            case 'x':gold+=12;score+=150;msg("拾取 12 金   ·   入口左侧可锻造");break;
            case '?':pages++;found=true;score+=300;msg("航海日志   第 "+level+" 页");break;
            case '*':cores++;msg("收回灯芯   "+cores+" / 3");break;
            case 'B':case 'h':case 'g':case 'm':
                damage=cost(i);hp-=damage;anim=32;
                score+=90*(1+rank(i));gold+=rank(i)+3;msg("击退守卫   生命 −"+damage);
                fx(3);break;
        }
        if(a!='.'&&"Bmhg".indexOf(a)<0)fx(4);
        cells[i]='.';enemy=-1;hud();
    }
    public void key(int k){
        if(shopping){shop(k);return;}
        if(k==A){
            if(enemy>=0){
                if(cost(enemy)>=hp){msg(atk<=armor(enemy)?"攻击不足，先锻剑":"生命不足，先找补给");enemy=-1;hud();return;}
                enter(enemy);return;
            }
            if(undo.isEmpty())return;
            int[] v=undo.remove(undo.size()-1);
            if(v.length>=14){level=v[12];forge=v[13];cells=floors[level-1];}
            oldPlayer=player;player=v[0];cells[v[1]]=(char)v[2];
            hp=v[3];atk=v[4];def=v[5];gold=v[6];keysHeld=v[7];cores=v[8];pages=v[9];score=v[10];found=v[11]!=0;
            stepTime=abs(oldPlayer-player)==1||abs(oldPlayer-player)==11?7:0;anim=climb=0;
            fx(0);notice=0;hud();return;
        }
        int i=player+DIR[k];enemy=-1;hud();
        if(player==100&&k==L){selection=0;shopping=true;notice=0;fx(5);hud();return;}
        if(player==100&&k==D&&level>firstFloor){
            remember(player);level--;floor();player=20;climb=38;fx(5);msg("返回 "+NAMES[level-1]);return;
        }
        if("gmhB".indexOf(cells[i])>=0){enemy=i;notice=0;hud();return;}
        enter(i);
    }
    public void hold(int k){if(enemy<0&&!shopping&&climb==0)key(k);}
    @Override public void step(){
        if(stepTime>0)stepTime--;
        if(climb>0)climb--;
        if(anim>0&&--anim==18&&"gmhB".indexOf(effect)>=0)fx(2);
    }
    public void touch(float x,float y,boolean first){
        if(!first)return;
        if(shopping){
            if(x<590||y<230||y>=502){key(L);return;}
            if(x<600||x>=783||(y-230)%68>=58)return;
            int slot=(int)((y-230)/68);
            if(selection==slot)key(A);else{selection=slot;hud();}
            return;
        }
        if(x<8||x>=580||y<34||y>=606)return;
        int i=(int)((x-8)/52)+11*(int)((y-34)/52);
        if(i==enemy){key(A);return;}
        for(int j=0;j<4;j++)if(i-player==DIR[j]){key(j);return;}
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
        if("gmhB".indexOf(a)>=0){
            foe(p,x,y-7+2*sinf(t*.08f+i),.72f+rank(i)*.05f,rank(i));
            int loss=previewLoss(i);
            p.text(loss==9999?"破防?":""+loss,x,y+17,15,
                    loss>=previewHp()?F:loss==0?M:loss<cost(i)?B:Y);
            if(i==enemy){p.line(x-21,y-22,x+21,y-22,3,Y);p.line(x-21,y+24,x+21,y+24,3,Y);}
        }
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

            }
        }
        p.tile(9,502,49,49,0x915731,8);p.text("锻",34,528,24,Y);
        if(level>firstFloor){p.tile(61,554,49,49,0x325675,8);p.text("下",86,580,22,B);}
        float f=stepTime/8f;f=f*f*(3-2*f);
        float px=34+52*(player%11+f*(oldPlayer%11-player%11)),py=60+52*(player/11+f*(oldPlayer/11-player/11));
        p.oval(px,py+20,20,5,INK);hero(p,px,py+2*sinf(t*.1f)-7*sinf(f*3.14159f),.95f);
        if(anim>0){
            float x=34+52*(origin%11),y=60+52*(origin/11);
            if("gmhB".indexOf(effect)>=0){
                if(anim>16){
                    foe(p,x,y,1,(effect=='B'?3:effect=='h'?2:effect=='m'?1:0));
                    float d=(32-anim)*3;p.line(x-29,y+d-34,x+27,y+d-54,6,Y);
                }
                p.text("−"+damage,x,y-66+anim,22,F);
            }else if(effect=='D'){
                p.box(x-21,y-anim,42,anim*1.7f,0xbb7544,3);
            }else{
                for(int i=0;i<7;i++)p.star(x+(26-anim)*cosf(i*.9f),y+(26-anim)*sinf(i*.9f)-24+anim,anim*.27f,Y);
            }
        }
        if(climb>0){p.box(103,278,380,78,INK,16);p.text("第 "+level+" 层    "+NAMES[level-1],293,317,31,Y);}
        p.box(591,35,202,570,INK,12);p.text(NAMES[level-1],692,74,26,Y);
        p.label("钥匙 "+keysHeld+"    灯芯 "+cores,609,126,20,W,167);
        p.label("日志 "+pages+"    金 "+gold,609,163,19,B,167);
        p.rect(608,195,168,2,0x344067);
        if(shopping){
            for(int i=0;i<4;i++){
                int y=230+i*68;
                p.tile(600,y,183,58,i==selection?Y:0x273a5a,9);
                p.text(OFFERS[i],691,y+18,20,i==selection?INK:W);
                p.text(i==3?"左键返回":(i==2?10:16+forge*2)+" 金",691,y+43,17,i==selection?INK:M);
            }
            p.text(selection<2?"地图显示强化后损耗":selection==2?"饮用后生命 "+previewHp():"锻造后价格上升",691,529,18,M);
            p.text(selection==3?"按 OK 离开":selection==2&&hp==240?"生命已满":gold<price()?"还差 "+(price()-gold)+" 金":"兑换后余 "+(gold-price())+" 金",691,569,18,Y);
        }else if(enemy>=0){
            foe(p,690,268,1.8f,rank(enemy));
            p.text("生命 "+health(enemy),691,349,20,W);
            p.text("攻 "+power(enemy)+"    防 "+armor(enemy),691,389,19,SOFT);
            p.text(cost(enemy)==9999?"无法破防":"损耗 "+cost(enemy),691,449,24,cost(enemy)>=hp?F:M);
            p.text(rank(enemy)==2?"幻影穿透护甲":rank(enemy)==3?"守卫抢先反击":"我方先攻",691,492,18,Y);
            p.text(battleOutcome(enemy),691,532,19,cost(enemy)>=hp?F:M);
            p.text("转向可取消",691,573,18,SOFT);
        }else{
            String text=TALE[level-1];
            for(int i=0;i<text.length();i+=8)p.label(text.substring(i,min(text.length(),i+8)),610,247+i*4,20,W,164);
            p.star(689,428,20+4*sinf(t*.05f),Y);p.text("怪物下方为损耗",691,481,18,SOFT);
            p.text("入口左侧可锻造",691,521,18,Y);p.text(found?"已收回日志":"白阶通往上层",691,565,18,M);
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
