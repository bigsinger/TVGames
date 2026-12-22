package com.bigsinger.tvbottle;

import com.bigsinger.arcade.*;
import java.util.ArrayList;
import java.util.Arrays;
import static java.lang.Math.*;
import static com.bigsinger.arcade.P.*;

public final class Play extends Game {
    @Override public String guide(){return "选一瓶再选目标瓶，瓶口颜色一致或目标为空时才能倒。\n每次尽量倒出连续的同色液体。再次点原瓶取消。\n将每种颜色装满一瓶。用底部按钮撤销或重新开始。";}
    private static final long serialVersionUID=1;
    static final int[] HUE={0,0xfa5362,0x249afa,0xffc236,0x38d7a4,0xbd70fc,0xff8638,0xe958b3,0x95d942};
    static final String[] ACTION={"撤销","提示","重置"};
    transient int resetWindow;
    int[][] water,initial;
    int[] height,route;
    int count,cols,colors,cur,source=-1,from,to,amount,hue,flow,solved,steps;
    ArrayList<int[]> undo=new ArrayList<>();
    public Play(){
        super("倒瓶子","玻璃工坊",M,new String[]{"初调三色","幻彩实验","八色大师"},
            new String[]{"三种颜色，每瓶只留一种","五种颜色，善用剩余空间","八种颜色，规划每次腾挪"});
    }
    public int instrument(){return WATER;}
    public void init(){keys="方向键选瓶";repeat=true;generate();}
    int top(int i){return height[i]==0?0:water[i][height[i]-1];}
    int run(int i){int k=0;while(k<height[i]&&water[i][height[i]-k-1]==top(i))k++;return k;}
    void move(int i,int j,int k){
        while(k-->0){water[j][height[j]++]=top(i);water[i][--height[i]]=0;}
    }
    // 从满瓶倒推：只拆相同颜色的连续层，落在异色或空瓶上。正向倒回时恰好恢复原状。
    void generate(){
        colors=mode==0?3:mode==1?5:8;count=colors+2;cols=(count+1)/2;
        int target=colors*2+level+mode*3,best=-1;
        for(int trial=0;trial<60;trial++){
            water=new int[count][4];height=new int[count];
            for(int i=0;i<colors;i++)for(int j=0;j<4;j++)water[i][height[i]++]=i+1;
            int[] road=new int[target];int length=0;
            for(;length<target;length++){
                int choice=-1,n=0;
                for(int i=0;i<count-1;i++)for(int j=0;j<count-1;j++){
                    if(i==j||height[j]==4||top(i)==top(j))continue;
                    int r=run(i),limit=min(r-(r==height[i]?0:1),4-height[j]);
                    for(int k=1;k<=limit;k++){
                        if(height[j]==0&&height[i]==k)continue;
                        if(rand(++n)==0)choice=i*100+j*10+k;
                    }
                }
                if(choice<0)break;
                int i=choice/100,j=choice/10%10;
                move(i,j,choice%10);road[length]=j*10+i;
            }
            int mixed=0;for(int i=0;i<count;i++)if(run(i)<height[i])mixed++;
            int quality=mixed*100+length;
            if(quality>best){
                best=quality;initial=water;route=new int[length];
                for(int j=0;j<length;j++)route[j]=road[length-j-1];
            }
            if(mixed>=colors&&length==target)break;
        }
        reset();
    }
    void reset(){
        water=new int[count][];
        for(int i=0;i<count;i++){water[i]=initial[i].clone();height[i]=0;for(int v:water[i])if(v>0)height[i]++;}
        source=-1;steps=cur=flow=solved=0;undo.clear();hud();
    }
    boolean legal(int i,int j){return i!=j&&height[i]>0&&height[j]<4&&(height[j]==0||top(i)==top(j));}
    int finished(){int n=0;for(int i=0;i<count;i++)if(run(i)==4)n++;return n;}
    void hud(){
        status="纯色 "+finished()+" / "+colors;detail=steps+" 步  ·  第 "+level+" / 5";
        confirm=cur>=count?ACTION[cur-count]:cur==source?"取消":source<0?"选瓶":"倒入";
    }
    void pour(int i,int j){
        from=i;to=j;hue=top(i);amount=min(4-height[j],run(i));
        undo.add(new int[]{i,j,amount});steps++;move(i,j,amount);source=-1;flow=24;fx(1);hud();
    }
    // 瓶号本身不影响通关。按内容为提示路线中的瓶子找到当前对应瓶号。
    int rejoin(){
        int[][] layout=new int[count][];
        int[] size=new int[count],map=new int[count];
        for(int i=0;i<count;i++){
            layout[i]=initial[i].clone();
            for(int v:layout[i])if(v!=0)size[i]++;
        }
        for(int action:route){
            int used=0;
            for(int i=0;i<count;i++){
                for(int j=0;j<count;j++)if((used&(1<<j))==0&&Arrays.equals(layout[i],water[j])){
                    map[i]=j;used|=1<<j;break;
                }
            }
            int a=action/10,b=action%10;
            if(used==(1<<count)-1)return map[a]*10+map[b];
            int color=layout[a][size[a]-1];
            while(size[a]>0&&layout[a][size[a]-1]==color&&size[b]<4){
                layout[b][size[b]++]=color;layout[a][--size[a]]=0;
            }
        }
        return -1;
    }
    void hint(){
        int common=0;
        while(common<steps&&common<route.length){
            int[] u=undo.get(common);
            if(u[0]*10+u[1]!=route[common])break;
            common++;
        }
        int advice=common==steps&&steps<route.length?route[steps]:rejoin();
        if(advice>=0){
            source=advice/10;cur=advice%10;
            msg("试试 "+(source+1)+" 号倒入 "+(cur+1)+" 号");return;
        }
        for(int i=0;i<count;i++)for(int j=0;j<count;j++)if(legal(i,j)&&height[j]>0&&run(i)<=4-height[j]){
            source=i;cur=j;msg("可尝试合并，或撤销 "+(steps-common)+" 步回到路线");return;
        }
        msg("可撤销 "+(steps-common)+" 步，回到提示路线");
    }
    @Override public void resetInput(){resetWindow=0;}
    public void key(int k){
        if(flow+solved>0||result!=0)return;
        if(k!=A||cur!=count+2)resetWindow=0;
        if(k!=A){
            if(k==U){if(cur>=count)cur=cols+round((cur-count)*(count-cols-1)*.5f);else if(cur>=cols)cur-=cols;}
            else if(k==D)cur=cur>=count?cur:cur<cols?min(count-1,cur+cols):count+round(2f*(cur-cols)/(count-cols-1));
            else{
                int start=cur>=count?count:cur/cols*cols;
                int size=start==count?3:min(count-start,cols);
                cur=start+(cur-start+DX[k]+size)%size;
            }
            fx(0);
        }else if(cur==count){
            source=-1;
            if(!undo.isEmpty()){int[] u=undo.remove(--steps);move(u[1],u[0],u[2]);fx(5);}
            else msg("暂无可撤销的操作");
        }else if(cur==count+1)hint();
        else if(cur==count+2){
            if(steps>1&&resetWindow==0){resetWindow=180;fx(0);}
            else{resetWindow=0;reset();notice=0;fx(5);}
        }
        else if(source<0){if(height[cur]>0){source=cur;fx(0);}else msg("先选有水的瓶子");}
        else if(source==cur)source=-1;
        else if(legal(source,cur))pour(source,cur);
        else{msg(height[cur]==4?"这瓶已满":"只能倒入同色或空瓶");fx(2);}
        hud();
    }
    public void step(){
        if(resetWindow>0)resetWindow--;
        if(solved>0&&--solved==0){level++;generate();notice=0;}
        if(flow>0&&--flow==0){
            fx(run(to)==4?4:5);
            if(finished()==colors){
                score+=max(100,colors*300-steps*6);
                if(level==5){note="五组配色全部完成";end(true);}
                else{solved=80;msg("配色完成  ·  下一组");fx(8);}
            }
        }
    }
    float bx(int i){int row=i/cols,n=row==0?cols:count-cols;return 400+(i%cols-(n-1)*.5f)*min(200,745/cols);}
    int by(int i){return 178+249*(i/cols);}
    public void touch(float x,float y,boolean first){
        if(!first||flow+solved>0)return;
        if(y>552&&x>=115&&x<685)cur=count+(int)(x-115)/190;
        else{int i=0;while(i<count&&(abs(bx(i)-x)>57||abs(by(i)-y)>105))i++;if(i>=count)return;cur=i;}
        key(A);
    }
    void bottle(P p,int[] layers,float fill,float x,float y,float scale,int rim){
        p.at(x,y,scale);
        p.box(-46,-79,92,165,rim,22);p.box(-42,-75,84,156,0x153654,19);
        p.box(-31,-97,62,30,0x153654,5);p.line(-31,-95,-31,-78,4,rim);p.line(31,-95,31,-78,4,rim);
        for(int j=0;j<4&&j<fill;j++){
            int value=layers[j]==0?hue:layers[j];
            int c=HUE[value];float h=min(1,fill-j)*35,z=72-j*35-h;
            p.box(-36,z,72,h+1,shade(c,.78f),6);p.box(-33,z,59,h,c,5);
            p.oval(0,z,35,4,mix(c,W,.31f));
            if(h>26)p.text(""+value,0,z+16,16,INK);
        }
        p.line(-29,-56,-29,45,4,0xd3f8ff);p.line(35,-34,35,-6,2,0x8eb7cc);
        p.box(-39,-105,78,13,rim,6);p.oval(0,-100,34,4,INK);p.pop();
    }
    public void paint(P p){
        p.grad(0x182044,0x093d4b);
        for(int j=0;j<38;j++)p.ring(j*137%800,j*71%630,4+j%9,1,0x305371,0x17334c);
        float f=flow/24f,angle=flow>0?sinf(f*3.14159f)*(bx(to)>=bx(from)?24:-24):0;
        for(int i=0;i<count;i++){
            float x=bx(i),y=by(i),lift=i==source?12:0;
            float h=height[i];
            if(flow>0){if(i==from){h+=amount*f;lift=14;}if(i==to)h-=amount*f;}
            int rim=i==cur?Y:i==source?M:source>=0&&legal(source,i)?0x65ebaf:0x90c6df;
            p.oval(x,y+93,55,7,INK);
            if(i==from&&flow>0){
                p.push(x,y-lift,1,angle);bottle(p,water[i],h,0,0,1,rim);p.pop();
            }else bottle(p,water[i],h,x,y-lift,1,rim);

            p.text(""+(i+1),x,y+111,20,rim);
            if(i==cur)p.poly(Y,x-27,y+104,x-27,y+118,x-16,y+111);
            if(h==4&&run(i)==4)p.star(x+38,y-73,15,Y);
        }
        if(flow>0){
            float rad=(float)toRadians(angle);
            float ax=bx(from)+100*sinf(rad),ay=by(from)-14-100*cosf(rad),bx=bx(to),by=by(to)-105;
            for(int k=0;k<8;k++){
                float u=clip((1-f)*1.42f-k*.057f,0,1);
                p.dot(ax+(bx-ax)*u,ay+(by-ay)*u-38*sinf(3.14159f*u),10-k*.8f,HUE[hue]);
            }
        }
        for(int j=0;j<3;j++){
            p.box(120+j*190,564,180,56,cur==count+j?Y:0x214964,14);
            p.text(j==2&&resetWindow>0?"再按重置":ACTION[j],210+j*190,592,22,cur==count+j?INK:W);
        }
    }
    public void cover(P p){
        p.grad(0x152650,0x146c77);
        for(int j=0;j<3;j++)bottle(p,new int[]{1+j,2+j,3+j,4+j},j==1?3:4,160+200*j,260,1.7f,0xb7edff);
        p.star(394,147,35,Y);p.star(467,84,19,M);
    }
}
