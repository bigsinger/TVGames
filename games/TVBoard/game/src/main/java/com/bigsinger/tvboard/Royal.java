package com.bigsinger.tvboard;

import static java.lang.Math.*;

/** 正数为玩家。0..63 或 0..89 为格点，90 为易位权，91 为吃过路兵的落点。 */
final class Royal {
    static final int K=1,Q=2,R=3,B=4,N=5,P=6,C=7;
    static final int[] VALUE={0,20000,900,500,328,318,100,360};
    final boolean east;
    final int w,size;
    Royal(boolean east){this.east=east;w=east?9:8;size=east?90:64;}
    int[] open(){
        int[] a=new int[92];
        int[] line=east?new int[]{R,N,B,Q,K,Q,B,N,R}:new int[]{R,N,B,Q,K,B,N,R};
        for(int i=0;i<w;i++){
            a[i]=-line[i];a[size-w+i]=line[i];
            if(!east||i%2==0){int j=(east?3:1)*w;a[j+i]=-P;a[size-w-j+i]=P;}
        }
        if(east){a[19]=a[25]=-C;a[64]=a[70]=C;}
        a[90]=east?0:15;a[91]=-1;return a;
    }
    // 判断棋子本身的几何规则。将帅不能被吃掉，以无应手判胜。
    boolean reaches(int[] b,int f,int z,boolean threat){
        if(f==z)return false;
        int x=f%w,y=f/w,u=z%w,v=z/w,dx=u-x,dy=v-y,ax=abs(dx),ay=abs(dy),s=b[f]>0?1:-1;
        int piece=abs(b[f]);
        if(east){
            boolean palace=u>=3&&u<=5&&(s==1?v>=7:v<=2);
            switch(piece){
                case K:
                    if(threat&&dx==0&&b[z]==-s*K)break;
                    return palace&&ax+ay==1;
                case Q:return palace&&ax==1&&ay==1;
                case P:return dx==0&&dy==-s||ax==1&&dy==0&&(s==1?y<=4:y>=5);
                case N:return ax*ay==2&&b[f+(ax==2?dx/2:dy/2*w)]==0;
                case B:return ax==2&&ay==2&&(s==1?v>=5:v<=4)&&b[(f+z)/2]==0;
                default:if(ax*ay!=0)return false;
            }
        }else{
            switch(piece){
                case K:
                    if(max(ax,ay)==1)return true;
                    if(threat||ax!=2||dy!=0||f!=(s==1?60:4))return false;
                    int right=(dx>0?1:2)*(s==1?1:4),step=dx/2;
                    if((b[90]&right)==0||b[y*w+(step>0?7:0)]!=s*R||b[f+step]!=0||b[z]!=0||dx<0&&b[f-3]!=0)return false;
                    if(attacked(b,f,-s))return false;
                    int[] mid=b.clone();mid[f]=0;mid[f+step]=s*K;
                    return !attacked(mid,f+step,-s);
                case P:
                    if(ax==1&&dy==-s)return threat||b[z]!=0||b[91]==z;
                    if(threat||ax!=0||b[z]!=0)return false;
                    return dy==-s||y==(s==1?6:1)&&dy==-2*s&&b[f-s*w]==0;
                case N:return ax*ay==2;
                case B:if(ax!=ay)return false;break;
                case R:if(ax*ay!=0)return false;break;
                default:if(ax*ay!=0&&ax!=ay)return false;
            }
        }
        int d=Integer.signum(dx)+Integer.signum(dy)*w,blocks=0;
        for(int i=f+d;i!=z;i+=d)if(b[i]!=0)blocks++;
        return blocks==(piece==C&&b[z]!=0?1:0);
    }
    boolean attacked(int[] b,int z,int side){
        for(int i=0;i<size;i++)if(b[i]*side>0&&reaches(b,i,z,true))return true;
        return false;
    }
    boolean check(int[] b,int side){
        for(int i=0;i<size;i++)if(b[i]==K*side)return attacked(b,i,-side);
        return true;
    }
    boolean promotes(int[] b,int f,int z){
        return !east&&abs(b[f])==P&&(z<8||z>=56);
    }
    int[] moved(int[] b,int f,int z,int promote){
        int[] a=b.clone();int s=Integer.signum(a[f]),p=abs(a[f]);
        if(!east){
            if(p==P&&b[91]==z)a[z+s*w]=0;
            if(p==K){
                a[90]&=s==1?12:3;
                if(abs(z-f)==2){a[f+(z-f)/2]=R*s;a[f+(z>f?3:-4)]=0;}
            }
            if(f==63||z==63)a[90]&=14;if(f==56||z==56)a[90]&=13;
            if(f==7||z==7)a[90]&=11;if(f==0||z==0)a[90]&=7;
            a[91]=p==P&&abs(f-z)==16?(f+z)/2:-1;
        }
        a[z]=promotes(b,f,z)?s*promote:b[f];a[f]=0;return a;
    }
    boolean legal(int[] b,int f,int z,int s){
        return f>=0&&z>=0&&f<size&&z<size&&b[f]*s>0&&b[z]*s<=0&&abs(b[z])!=K
                &&reaches(b,f,z,false)&&!check(moved(b,f,z,Q),s);
    }
    int moves(int[] b,int s,int[] out){
        int n=0;
        for(int f=0;f<size;f++)if(b[f]*s>0)for(int z=0;z<size;z++)if(legal(b,f,z,s)){
            if(out==null)return 1;
            int j=n++;
            while(j>0&&VALUE[abs(b[out[j-1]%128])]<VALUE[abs(b[z])]){out[j]=out[j-1];j--;}
            out[j]=f*128+z;
        }
        return n;
    }
    int material(int[] b){
        int sum=0;
        for(int i=0;i<size;i++)if(b[i]!=0){
            int p=abs(b[i]),s=Integer.signum(b[i]);
            int y=s>0?size/w-1-i/w:i/w;
            int center=8-abs(i%w*2-w+1);
            sum+=s*(VALUE[p]+(p==P?y*8+(east&&y>4?68:0):0)+(p==K?-center*2:center*3));
        }
        return sum;
    }
    int budget;
    // 每个根着法单独限额。电视机上不会因某个复杂分支阻塞整个回合。
    int search(int[] b,int s,int depth,int lo,int hi){
        if(depth==0||--budget<0)return s*material(b);
        int[] moves=new int[256];int n=moves(b,s,moves);
        if(n==0)return east||check(b,s)?-50000-depth:0;
        int value=-60000;
        for(int i=0;i<n;i++){
            int m=moves[i];
            int v=-search(moved(b,m/128,m%128,Q),-s,depth-1,-hi,-lo);
            value=max(value,v);lo=max(lo,v);
            if(lo>=hi||budget<0)break;
        }
        return value;
    }
    int rate(int[] b,int m,int difficulty){
        int[] a=moved(b,m/128,m%128,Q);
        budget=difficulty==4?12:1;
        int depth=difficulty==4?2:difficulty>=2?1:0;
        int v=-search(a,1,depth,-60000,60000);
        if(difficulty>=3){
            if(check(a,1))v+=32;
            if(attacked(a,m%128,1))v-=VALUE[abs(a[m%128])]/15;
        }
        return v;
    }
}
