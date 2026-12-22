package com.bigsinger.tvdig;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "在泥土中开路，石块只能横推。别让头顶的石头砸下来。\n集齐蓝晶后回升降机。避开红圈，OK 最多回退十二步。";}
    @Override public int instrument(){return STEEL;}
    private static final long serialVersionUID=1;
    public Play(){
        super("矿洞挖宝","地底探险",Y,
              new String[]{"琥珀岩层","赤砂峡谷","全晶勘探"},
              new String[]{"每层采四颗蓝晶后到达电梯","采集六颗蓝晶，穿过四层","每层集齐七颗蓝晶再离开"});
    }

    static final String[] ROCK={
        " .........*.#O*...........#.........*..O*...........O.........##O#.......*.O###........#OO#.......*.O..#....*.......E",
        " .......OOOO#O......*O##O.#....*.......O....*.....#.#.......*..##.##........#####...*.....O...*........O......*.....E",
        " ......*...##O..........O##.*........O#.......*...#O....*......#OO..........#OO*........*O#O..........##O.*.........E",
        " .....*.#.#.#OO.......######*..........##.......*...#O#.*......#O###.*......O#O#O.....*..##O##O.......OOOOOO*.......E",
        " ..*....#OO#.#O......O#O.#O...*........OOO#......*..#OO#...*..######..*....#O###O.......*OO..##.......O..O.#....*...E",
        " .....*...###..........OOO*......*OO.O#........O#.O#..*..........#O.....*.....O#.....*##.OO.O#.....O.OO###O.....*...E",
        " .......*..............*......*........O##........*.#O##..*..#O#O#.#O.....OOOO#O#O....##O.O..*.....OO.OO...*........E",
        " ...*.......O#.....*.....#O#...*.O.OO#OO......#O.O#O#.......*.#OO#.*.......O.OO......*.#O###O......###.##O......*...E",
        " ..*.......O#.......*...O#O......*...#O#OO#*......O##O#........*.OOO..*.......O.#....OOOO###......##O#OO#O#O*.......E",
        " ....*......*O...*........O......#.####O#...*.O#OOO###....*###OOOOO......####..O.*...###OO##.O#...#OOOOOOO.#.*......E",
        " .....*....#O#O.....*....OO.....*.....##O#...*.....#O#O...*..O##OO.......OO#OOO.*.....O###O#O.O...O####.O#OO...*....E",
        " ...*....OOO.#O#....*.O.#OOO#....##O#.OOOO...*####OOO#.#......#O#O##....*.OOO.#.#O...#OO#.#.....*.O#O#O#*.....*.....E"
    };
    char[] b,old;int hero,gem,need,lives=3,delay,prev,prevGem,entry;boolean hurt;
    // 保留旧存档的单步记录。更早的脚印只属于当前矿层、当前生命。
    static final int UNDO_LIMIT=12;
    static final class Footprint implements java.io.Serializable {
        private static final long serialVersionUID=1;
        final char[] map;
        final int position,gems;
        Footprint(char[] map,int position,int gems){
            this.map=map;this.position=position;this.gems=gems;
        }
    }
    ArrayList<Footprint> earlier;
    int undoCount(){return old==null?0:1+(earlier==null?0:earlier.size());}
    void remember(){
        if(old!=null){
            if(earlier==null)earlier=new ArrayList<>();
            if(earlier.size()==UNDO_LIMIT-1)earlier.remove(0);
            earlier.add(new Footprint(old,prev,prevGem));
        }
        old=b.clone();prev=hero;prevGem=gem;
    }
    void undo(){
        if(old==null){msg("暂无可撤回的脚印");return;}
        b=old;hero=prev;gem=prevGem;score=entry+gem*100;
        if(earlier==null||earlier.isEmpty())old=null;
        else{
            Footprint f=earlier.remove(earlier.size()-1);
            old=f.map;prev=f.position;prevGem=f.gems;
        }
        fx(0);
    }
    boolean danger(int i){
        return i>=26&&b[i]!='#'&&b[i]!='E'&&b[i-13]==' '&&b[i-26]=='O';
    }
    public void init(){keys="挖土或推石";confirm="撤一步";repeat=true;need=mode==0?4:mode==1?6:7;load();}
    void load(){b=ROCK[mode*4+level-1].toCharArray();old=null;earlier=null;gem=hero=0;hurt=false;entry=score;}
    int x(int i){return 40+i%13*60;}int y(int i){return 74+i/13*60;}
    public void key(int k){
        if(delay>0)return;
        if(k==A){undo();return;}
        int dx=hero%13+DX[k],z=hero+DY[k]*13+DX[k];
        if(dx<0||dx>12||z<0||z>=117||b[z]=='#'){fx(2);return;}
        if(b[z]=='E'){
            if(gem<need){msg("还需 "+(need-gem)+" 颗蓝晶");return;}
            delay=50;hero=z;score+=250;fx(8);return;
        }
        if(b[z]=='O'&&(DY[k]!=0||dx+DX[k]<0||dx+DX[k]>12||b[z+DX[k]]!=' ')){fx(2);return;}
        remember();
        if(b[z]=='O')b[z+DX[k]]='O';
        if(b[z]=='*'){gem++;score+=100;fx(4);}else fx(5);
        hero=z;b[z]=' ';
        for(int i=103;i>=0;i--)if(b[i]=='O'&&b[i+13]==' '&&hero!=i+13){
            b[i]=' ';b[i+13]='O';
            if(hero==i+26){hurt=true;fx(3);delay=52;msg("小心头顶的落石");}
        }
    }
    public void step(){
        status="蓝晶 "+gem+" / "+need;detail="安全帽 × "+lives;
        if(delay>0&&--delay==0){
            if(hurt){
                if(--lives==0){note="勘探中止";end(false);return;}score=entry;
            }else if(level==4){note="矿层勘探完毕";end(true);return;}else level++;
            load();
        }
    }
    public void touch(float u,float v,boolean first){
        if(!first)return;u-=x(hero);v-=y(hero);
        key(max(abs(u),abs(v))<25?A:abs(u)>abs(v)?u<0?L:R:v<0?U:D);
    }
    void crystal(P p){
        p.poly(0x1490c7,0,-26,21,-5,0,25,-21,-5);
        p.poly(B,0,-26,21,-5,0,7,-21,-5);p.poly(W,0,-26,0,7,-21,-5);p.star(11,-10,7,W);
    }
    void miner(P p){
        p.dot(0,2,25,INK);p.oval(0,6,20,17,0xffbd87);
        p.dot(-9,4,4,INK);p.dot(9,4,4,INK);p.box(-21,-23,42,17,Y,8);
        p.tile(-25,-13,50,7,O,3);p.bead(0,-17,10,W);p.box(-12,19,24,8,B,3);
    }
    public void paint(P p){
        p.grad(0x241724,0x3a1b25);
        for(int i=0;i<117;i++){
            p.at(x(i),y(i),1);
            if(b[i]=='.'||b[i]=='*'){
                p.box(-29,-29,58,58,(i*7%3==0)?0x955942:0x824332,6);
                p.oval(-14,i%21-7,6,3,0x673827);p.dot(13,-15,4,0xb76c44);
                if(b[i]=='*')crystal(p);
            }else if(b[i]=='#')p.tile(-29,-29,58,54,0x524758,5);
            else if(b[i]=='O'){
                p.bead(0,0,26,0x948a96);
                if(i<104&&b[i+13]==' ')p.poly(F,-10,11,10,11,0,24);
            }else if(b[i]=='E'){
                p.box(-26,-26,52,52,gem<need?O:G,6);p.text("出口",0,0,18,INK);
            }
            if(i!=hero&&danger(i)){
                p.ring(15,-15,13,3,F,INK);p.text("!",15,-15,19,W);
            }
            if(hero==i){miner(p);if(hurt)p.star(0,0,28,F);}
            p.pop();
        }
        p.text("红圈内有落石危险   ·   可撤 "+undoCount()+" 步   ·   "+level+" / 4 层",400,608,21,Y);
    }
    public void cover(P p){
        p.grad(0x603728,0x281825);
        for(int i=0;i<6;i++)p.tile(i*124-8,378,120,100,0x86452a,9);
        p.at(325,232,5);miner(p);p.pop();p.at(532,200,2.8f);crystal(p);p.pop();
    }
}
