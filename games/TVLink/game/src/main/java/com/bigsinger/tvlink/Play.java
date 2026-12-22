package com.bigsinger.tvlink;

import com.bigsinger.arcade.*;
import java.util.*;
import static com.bigsinger.arcade.P.*;
import static java.lang.Math.*;

public final class Play extends Game {
    @Override public String guide(){return "选两块相同图案，路径最多拐两次。可以沿棋盘外沿绕行。\n空位按 OK 查看提示。手机直接点两块。";}
    @Override public int instrument(){return PLUCK;}
    private static final long serialVersionUID=1;
    public Play(){
        super("连连看","双星配对",G,
              new String[]{"水果花园","海底寻宝","星象闪电"},
              new String[]{"清空果园，可从场外绕行","五秒内连续配对，累积海星奖励","两分钟内集齐二十四对"});
    }

    int[] b=new int[80],path=new int[4];
    int cur=11,pick=-1,h1,h2,flash,last,pairs,combo,idle;
    public void init(){
        repeat=true;keys="方向键选图案";confirm="配对";detail="空格提示";
        deal();
    }
    boolean clear(int a,int z){
        if(a==z)return true;
        int d=(a/10==z/10?1:10)*(a<z?1:-1);
        for(int i=a+d;i!=z;i+=d)if(b[i]!=0)return false;
        return true;
    }
    boolean via(int a,int u,int v,int z){
        if((u!=a&&b[u]!=0)||(v!=z&&b[v]!=0)||!clear(a,u)||!clear(u,v)||!clear(v,z))return false;
        path[0]=a;path[1]=u;path[2]=v;path[3]=z;return true;
    }
    boolean link(int a,int z){
        if(a==z||b[a]==0||b[a]!=b[z])return false;
        // 先看直线和单弯，避免相邻两张的电光跑到场外再绕回来。
        if((a%10==z%10||a/10==z/10)&&via(a,a,z,z))return true;
        if(a%10!=z%10&&a/10!=z/10){
            int corner=a/10*10+z%10;
            if(via(a,corner,corner,z))return true;
            corner=z/10*10+a%10;
            if(via(a,corner,corner,z))return true;
        }
        for(int x=0;x<10;x++)if(via(a,a/10*10+x,z/10*10+x,z))return true;
        for(int y=0;y<80;y+=10)if(via(a,y+a%10,y+z%10,z))return true;
        return false;
    }
    boolean hint(){
        if(pick>=0)for(int i=11;i<=68;i++)if(link(pick,i)){h1=pick;h2=i;return true;}
        for(int i=11;i<=68;i++)for(int j=i+1;j<=68;j++)
            if(link(i,j)){h1=i;h2=j;return true;}
        return false;
    }
    // 按消除顺序布局。每组同图案的四张在轮到它时两两可通。
    // 提前消除任意合法的两张只会减少障碍，剩下的两张依然可通。
    void deal(){
        int[] slots=new int[48],icons=new int[12];
        for(int i=0;i<48;i++)slots[i]=11+i/8*10+i%8;
        for(int i=0;i<12;i++)icons[i]=1+i;
        for(int i=11;i>0;i--)swap(icons,i,rand(i+1));
        for(int attempt=0;attempt<16;attempt++){
            for(int i:slots)b[i]=1;
            int n=48;
            while(n>0){
                for(int i=n-1;i>0;i--)swap(slots,i,rand(i+1));
                if(!group(slots,n,0))break;
                for(int j=0;j<4;j++)b[slots[--n]]=0;
            }
            if(n==0)break;
            // 保底按每行四张分块，从末行开始，四张均可绕下边界互连。
            if(attempt==15)for(int i=0;i<48;i++)slots[i]=11+i/8*10+i%8;
        }
        for(int i=0;i<48;i++)b[slots[i]]=icons[i/4];
        hint();
    }
    static void swap(int[] a,int i,int j){int v=a[i];a[i]=a[j];a[j]=v;}
    boolean group(int[] a,int n,int size){
        if(size==4)return true;
        for(int i=0;i<n-size;i++){
            boolean ok=true;
            for(int j=n-size;j<n;j++)if(!link(a[i],a[j])){ok=false;break;}
            if(!ok)continue;
            swap(a,i,n-size-1);
            if(group(a,n,size+1))return true;
            swap(a,i,n-size-1);
        }
        return false;
    }
    public void key(int k){
        if(flash>0)return;
        idle=0;
        if(k!=A){cur=11+(cur%10+7+DX[k])%8+10*((cur/10+5+DY[k])%6);return;}
        if(b[cur]==0){pick=-1;idle=360;hint();fx(4);return;}
        if(pick==cur)pick=-1;
        else if(pick<0){pick=cur;fx(0);}
        else if(link(pick,cur)){
            combo=t-last<(mode==1?300:220)?combo+1:1;last=t;score+=100+min(5,combo-1)*20;
            if(mode==1&&combo%3==0){score+=150;msg("海星连击  +150");}
            flash=16;pairs++;fx(combo>1?8:4);
        }else{msg(b[pick]==b[cur]?"转弯太多，试试另一对":"已换选图案");pick=cur;fx(2);}
    }
    public void step(){
        if(t-last>=(mode==1?300:220))combo=0;
        idle++;
        if(idle==360&&pick>=0&&flash==0)hint();
        status=pairs+" / 24 对";detail=mode==2?"倒计时 "+clock(7259-t):"连消  × "+combo;
        if(flash>0&&--flash==0){
            b[cur]=b[pick]=0;pick=-1;
            if(pairs==24){note="全部配对";end(true);return;}
            if(!hint()){note="旧局已无可用连线";end(false);return;}
        }
        if(mode==2&&t>=7200&&flash==0){note="倒计时结束";end(false);}
    }
    int x(int i){return 49+i%10*78;} int y(int i){return 47+i/10*78;}
    public void touch(float x,float y,boolean first){
        if(!first||flash>0||x<88||y<86||x>=712||y>=554)return;
        cur=11+(int)(x-88)/78+10*((int)(y-86)/78);key(A);
    }
    public String visibleState(){return "cursor="+cur+" tiles="+Arrays.toString(b);}
    public void paint(P p){
        p.grad(mode==0?0x0f423a:mode==1?0x106786:0x37205e,0x172641);
        for(int i=0;i<80;i++){
            int u=x(i),v=y(i);
            if(i<10||i>=70||i%10==0||i%10==9){p.dot(u,v,4,0x497862);continue;}
            if(i==cur||i==pick||idle>=360&&(i==h1||i==h2))
                p.box(u-39,v-39,78,78,i==cur?Y:i==pick?B:G,14);
            if(b[i]>0){p.tile(u-32,v-33,64,63,i==pick?0xbbf4ff:W,10);symbol(p,b[i]-1,u,v);}
            else p.box(u-33,v-33,66,66,0x153431,11);
        }
        if(flash>0)for(int j=1;j<4;j++){
            int a=path[j-1],b=path[j];
            if(a==b)continue;
            float px=x(a),py=y(a);int n=abs(x(b)-x(a)+y(b)-y(a))/13;
            p.line(px,py,x(b),y(b),11,0x176bd7);
            for(int i=1;i<=n;i++){
                int offset=i==n?0:(i*31+flash*53)%19-9;
                float nx=x(a)+(x(b)-x(a))*i/n+(x(b)==x(a)?offset:0);
                float ny=y(a)+(y(b)-y(a))*i/n+(y(b)==y(a)?offset:0);
                p.line(px,py,nx,ny,7,B);p.line(px,py,nx,ny,3,W);px=nx;py=ny;
            }
            p.star(px,py,9+flash,W);
        }
        if(flash>0)for(int k=0;k<16;k++){
            int id=k<8?pick:cur;float r=55-flash*2.5f;
            p.star(x(id)+r*cosf(k*.785f),y(id)+r*sinf(k*.785f),3+flash*.46f,k%2==0?Y:W);
        }
        String tip=mode==1?"五秒内连续配对，三连奖海星   ·   空位按 OK 提示":"外圈可通行    ·    停留六秒自动提示";
        if(idle>=360&&pick>=0)tip=h1==pick?"绿色框是可连的另一张":"这张暂时连不上，试试另一对";
        p.text(tip,400,599,19,M);
    }
    void symbol(P p,int i,float x,float y){
        if(mode==0){p.fruit(i,x,y,58);return;}
        p.at(x,y,1);
        int c=new int[]{0xe94a5c,0x207acf,0xf89c14,0x11ac83,0x963ed3,0xf15f1d}[i%6];
        if(mode==1){
            boolean small=i>=6;
            if(small)p.push(0,0,.82f,-32);
            switch(i%6){
                case 0:p.poly(c,6,0,25,-16,25,16);p.oval(-5,0,19,14,c);p.dot(-13,-4,4,W);p.dot(-14,-4,2,INK);break;
                case 1:for(int j=-2;j<=2;j++)p.line(j*7,0,j*9,15+(j%2)*5,5,c);
                    p.oval(0,-6,21,16,c);p.dot(-8,-5,3,W);p.dot(8,-5,3,W);break;
                case 2:p.star(0,0,28,c);p.star(0,0,13,Y);break;
                case 3:p.oval(0,0,24,14,c);p.dot(0,-15,8,c);p.ring(0,0,13,4,0x137454,M);break;
                case 4:for(int j=-2;j<=2;j++)p.line(0,17,j*10,-22+abs(j)*6,9,c);p.dot(0,15,5,W);break;
                default:p.dot(-17,-10,9,c);p.dot(17,-10,9,c);p.oval(0,6,19,13,c);
                    for(int j=-1;j<=1;j+=2){p.line(11*j,7,21*j,18,5,c);p.dot(7*j,3,3,INK);}
            }
            if(small){p.pop();p.star(15,14,12,INK);p.star(15,14,8,Y);}
        }else{
            if(i<6){p.dot(0,0,23,c);p.oval(-7,-10,8,4,mix(c,W,.5f));}
            else p.star(0,0,28,c);
            p.text(new String[]{"☀","◆","+","▲","●","×"}[i%6],0,0,21,INK);
            if(i<6)p.line(-25,16,26,-15,4,INK);
        }
        p.pop();
    }
    public void cover(P p){
        p.grad(0x1c7658,0x093335);
        p.line(195,216,195,95,16,Y);p.line(195,95,525,95,16,Y);p.line(525,95,525,216,16,Y);
        for(int i=0;i<3;i++){p.tile(122+165*i,170,146,156,W,21);p.fruit(i==1?6:2,195+165*i,244,135);}
        p.star(365,96,35,W);
    }
}
