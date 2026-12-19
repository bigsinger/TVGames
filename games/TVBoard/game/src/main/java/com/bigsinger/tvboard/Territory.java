package com.bigsinger.tvboard;

import java.util.Arrays;
import static java.lang.Math.*;

/** 九路围棋。按连通块统一提子、算气、计算围空，位置重复由上一手棋盘校验。 */
final class Territory {
    static final int[] D={1,-1,9,-9};
    static boolean adjacent(int a,int b){return b>=0&&b<81&&abs(a%9-b%9)<=1;}
    final int[] queue=new int[81];
    int region(int[] b,int z,boolean[] seen){
        int n=1;queue[0]=z;seen[z]=true;
        for(int j=0;j<n;j++)for(int d:D){
            int a=queue[j]+d;
            if(adjacent(queue[j],a)&&!seen[a]&&b[a]==b[z]){queue[n++]=a;seen[a]=true;}
        }
        return n;
    }
    int border(int[] b,int n){
        int colors=0;
        for(int j=0;j<n;j++)for(int d:D){
            int a=queue[j]+d;if(adjacent(queue[j],a))colors|=1<<b[a];
        }
        return colors;
    }
    int[] place(int[] b,int pos,int side,int[] previous){
        if(pos<0||pos>=81||b[pos]!=0)return null;
        int[] a=b.clone();a[pos]=side;boolean[] seen=new boolean[81];
        for(int d:D){
            int z=pos+d;
            if(!adjacent(pos,z)||seen[z]||a[z]!=3-side)continue;
            int n=region(a,z,seen);
            if((border(a,n)&1)==0)for(int j=0;j<n;j++)a[queue[j]]=0;
        }
        if((border(a,region(a,pos,new boolean[81]))&1)==0||Arrays.equals(a,previous))return null;
        return a;
    }
    int score(int[] a){
        boolean[] seen=new boolean[81];int margin=0;
        for(int i=0;i<81;i++){
            if(a[i]!=0)margin+=a[i]==1?1:-1;
            else if(!seen[i]){
                int n=region(a,i,seen),color=border(a,n)&6;
                margin+=color==2?n:color==4?-n:0;
            }
        }
        return margin;
    }
    int liberties(int[] a,int z){
        boolean[] seen=new boolean[81];int n=region(a,z,seen),count=0;
        for(int j=0;j<n;j++)for(int d:D){
            int i=queue[j]+d;
            if(adjacent(queue[j],i)&&a[i]==0&&!seen[i]){seen[i]=true;count++;}
        }
        return count;
    }
    int rate(int[] b,int[] a,int i,int strength){
        int v=0,empty=0,enemies=0;
        for(int j=0;j<81;j++)if(a[j]!=b[j]&&j!=i)v+=115;
        for(int d:D)if(adjacent(i,i+d)){
            int z=i+d;
            if(b[z]==0)empty++;
            if(b[z]==1){enemies++;v+=8;if(strength>=2&&a[z]!=0&&liberties(a,z)==1)v+=34;}
            if(strength>=3&&b[z]==2&&liberties(b,z)==1)v+=80;
        }
        if(empty==0&&enemies==0)return -500;
        int lib=liberties(a,i);
        if(strength>=2&&lib==1)v-=88;
        if(strength==4){
            int[] reply=place(b,i,1,null);
            if(reply!=null)for(int j=0;j<81;j++)if(b[j]==2&&reply[j]==0)v+=100;
            v+=min(6,lib)*3;
        }
        return v+2*empty-3*(abs(abs(i%9-4)-2)+abs(abs(i/9-4)-2));
    }
}

/** 六角星坐标用半格横距编码，棋盘包含 121 个孔位。 */
final class Star {
    static final int[] D={-2,2,-26,-24,24,26};
    static final boolean[] VALID=new boolean[425];
    static {
        int[] widths={1,2,3,4,13,12,11,10,9,10,11,12,13,4,3,2,1};
        for(int y=0;y<17;y++)for(int j=0;j<widths[y];j++)VALID[y*25+13-widths[y]+2*j]=true;
    }
    static boolean ok(int i){return i>=0&&i<425&&VALID[i];}
    static boolean adjacent(int i,int j){return ok(j)&&abs(i%25-j%25)<=2;}
    static int[] open(){
        int[] b=new int[425];for(int i=0;i<425;i++)if(ok(i))b[i]=i<100?2:i>=325?1:0;return b;
    }
    static boolean[] reach(int[] b,int from){
        boolean[] seen=new boolean[425];int[] list=new int[121];int n=1;
        seen[from]=true;list[0]=from;
        for(int j=0;j<n;j++)for(int d:D){
            int mid=list[j]+d,z=mid+d;
            if(adjacent(list[j],mid)&&b[mid]!=0&&mid!=from&&adjacent(mid,z)&&b[z]==0&&!seen[z]){seen[z]=true;list[n++]=z;}
        }
        seen[from]=false;
        for(int d:D)if(adjacent(from,from+d)&&b[from+d]==0)seen[from+d]=true;
        return seen;
    }
    static int finished(int[] b,int s){
        int n=0;for(int i=s==1?0:325;i<(s==1?100:425);i++)if(b[i]==s)n++;return n;
    }
    static int rate(int[] b,int f,int z,int strength){
        int v=(z/25-f/25)*22;
        if(strength>=2)v+=abs(f%25-12)-abs(z%25-12)+12-f/25;
        if(strength>=3&&f<100)v+=24;
        if(strength>=3&&z>=325)v+=35;
        if(strength==4){
            int[] a=b.clone();a[z]=2;a[f]=0;
            boolean[] options=reach(a,z);int next=z/25;
            for(int i=0;i<a.length;i++)if(options[i])next=max(next,i/25);
            v+=(next-z/25)*5;
            if(f>=325&&z<325)v-=50;
        }
        return v;
    }
}

/** 飞行棋双阵营短局规则。每方四架，外圈 52 格，之后进入各自的 5 格航道。 */
final class Flight {
    static final int GOAL=56;
    static int[] open(){int[] a=new int[8];Arrays.fill(a,-1);return a;}
    static int global(int piece,int progress){return (progress+(piece<4?0:26))%52;}
    static int advance(int i,int roll){
        if(i<0)return roll==6||roll==1?0:-1;
        if(i==GOAL)return -1;
        int j=i+roll;
        if(j>GOAL)return 2*GOAL-j;
        if(j==16)return 28;
        return j<47&&j%4==0?j+4:j;
    }
    static int[] move(int[] b,int f,int roll){
        int[] a=b.clone();int z=advance(b[f],roll);a[f]=z;
        if(z<52)for(int i=0;i<8;i++)if(i/4!=f/4&&a[i]>=0&&a[i]<52&&global(i,a[i])==global(f,z))a[i]=-1;
        return a;
    }
    static int arrived(int[] b,int side){
        int total=0;
        for(int i=(side-1)*4;i<side*4;i++)if(b[i]==GOAL)total++;
        return total;
    }
    static int rate(int[] b,int f,int roll,int strength){
        int[] a=move(b,f,roll);int v=(a[f]-b[f])*2;
        if(strength>=1&&b[f]<0)v+=20;
        if(a[f]==GOAL)v+=140;
        for(int i=0;i<4;i++){
            if(a[i]!=b[i])v+=40+(strength>=2?b[i]:0);
            if(strength>=3&&a[i]>=0&&a[i]<52&&a[f]<52){
                for(int r=1;r<=6;r++){
                    int j=advance(a[i],r);
                    if(j<52&&j==global(f,a[f]))v-=strength==4?24:13;
                }
            }
        }
        if(strength==4&&a[f]>=52)v+=30;
        return v;
    }
}
