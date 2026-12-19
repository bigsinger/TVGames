import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;
import javax.imageio.ImageIO;

/** 生成大厅的原创像素场景和封面。运行位置为仓库根目录。 */
public class ArcadeArt {
    static final String DIR="hub/src/main/res/drawable-nodpi/";
    static final int INK=0x0b122c, MILK=0xfff8df, GOLD=0xffcc49, AQUA=0x63f8ed;
    static BufferedImage frame;
    static Graphics2D g;
    static Random random;
    static int n(int max) {return random.nextInt(max);}
    static void begin(int w,int h) {
        random=new Random(163);
        frame=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        g=frame.createGraphics();
    }
    static BufferedImage write(String file) throws Exception {
        File target=new File(file+".png");
        target.getParentFile().mkdirs();
        ImageIO.write(frame,"png",target); g.dispose();
        return frame;
    }
    static void rect(int c,int x,int y,int w,int h) {
        g.setColor(new Color(c));g.fillRect(x,y,w,h);
    }
    static void line(int c,int x,int y,int a,int b) {
        g.setColor(new Color(c));g.drawLine(x,y,a,b);
    }
    static void poly(int c,int... points) {
        Polygon p=new Polygon();
        for (int i=0;i<points.length;i+=2) p.addPoint(points[i],points[i+1]);
        g.setColor(new Color(c));g.fillPolygon(p);
    }
    static void circle(int c,int x,int y,int radius) {
        for (int i=-radius;i<=radius;i++) {
            int w=(int)Math.sqrt(radius*radius-i*i);
            rect(c,x-w,y+i,w*2+1,1);
        }
    }
    static int mix(int a,int b,double ratio) {
        int rgb=0;
        for (int s=0;s<24;s+=8) rgb|=(int)(((a>>s)&255)*(1-ratio)+((b>>s)&255)*ratio)<<s;
        return rgb;
    }
    static void sky(int from,int to,int y,int height) {
        for(int i=0;i<height;i+=2) rect(mix(from,to,(double)i/height),0,y+i,frame.getWidth(),2);
    }
    static void glint(int c,int x,int y,int size) {
        rect(c,x-size,y,2*size+1,1);rect(c,x,y-size,1,2*size+1);
        if(size>3) rect(c,x-1,y-1,3,3);
    }
    static void city(int height,int color,int light,int scale) {
        for(int x=-4;x<frame.getWidth();) {
            int w=scale*(4+n(7)),y=height-n(19)*scale;
            rect(color,x,y,w,frame.getHeight()-y);
            if(n(3)==0) {
                rect(color,x+w/4,y-scale*2,w/2,scale*2);
                line(color,x+w/2,y,x+w/2,y-scale*6);
                rect(0xff8b97,x+w/2,y-scale*6,1,1);
            }
            for(int a=x+2;a<x+w-1;a+=4) for(int b=y+3;b<height+15;b+=5)
                if(n(7)<2) rect(n(4)==0?0xffbd7a:light,a,b,2,2);
            x+=w+1;
        }
    }
    static void night() throws Exception {
        begin(640,360);
        sky(0x080f2b,0x253779,0,109);
        sky(0x253779,0x795799,109,106);
        sky(0x795799,0xec8895,215,73);
        for (int i=0;i<235;i++) glint(n(3)>0?0x9ab5f0:0x667cbb,n(640),n(183),n(10)>8?2:0);
        for(int i=0;i<38;i++) {
            int x=n(670)-50,y=n(125)+83;
            int c=mix(0x33448b,0x9664a2,Math.min(1,(y-80)/140.));
            for(int k=0;k<12;k++)rect(c,x+n(50),y+2*n(6),n(45)+8,2);
        }
        for(int i=0;i<3;i++) {
            int x=358+i*24,y=27+i*7;
            for(int a=0;a<15;a++) rect(mix(0x78bff3,0x233672,a/15.),x+a*2,y-a,2,1);
        }
        city(272,0x3e356f,0xa760aa,3);
        city(300,0x211e50,0x9062c1,4);
        city(328,0x111733,0x476398,3);
        for(int x=0;x<640;x+=5) {
            int y=300+n(12);
            rect(0x0a142d,x,y,8,360-y);
            if (n(3)==0) rect(0x334779,x,y,5,1);
        }
        write(DIR+"arcade_night");
    }
    static void pad(int x,int y) {
        for (int i=0;i<2;i++) {
            int p=i==0?0:3,c=i==0?INK:0x93abdc;
            poly(c,x+2+p,y+30,x+6+p,y+10,x+12+p,y+4+p,x+36-p,y+4+p,
                    x+42-p,y+10,x+46-p,y+30,x+42-p,y+35-p,x+36,y+35-p,
                    x+28,y+27-p,x+20,y+27-p,x+12,y+35-p,x+6+p,y+35-p);
        }
        poly(0xeaf5fe,x+6,y+25,x+9,y+10,x+13,y+7,x+35,y+7,x+39,y+11,
                x+42,y+26,x+38,y+29,x+30,y+21,x+18,y+21,x+10,y+29);
        rect(INK,x+10,y+14,12,4);rect(INK,x+14,y+10,4,12);
        circle(INK,x+30,y+18,3);circle(INK,x+36,y+13,3);
        circle(0xff6361,x+30,y+18,2);circle(0x15c9c3,x+36,y+13,2);
        rect(0x596585,x+22,y+8,5,2);
    }
    static void branding() throws Exception {
        String[] letters={
            "11111001000010000100001000010000100",
            "10001100011000110001100010101000100",
            "01111100001000010101100011000101111",
            "01110100011000111111100011000110001",
            "10001110111010110101100011000110001",
            "11111100001000011110100001000011111",
            "01111100001000001110000010000111110"
        };
        begin(305,52);
        pad(0,4);
        for (int layer=0;layer<4;layer++) {
            int b=layer==0?3:0;
            for(int i=0;i<7;i++) for(int y=0;y<35;y++) for(int x=0;x<5;x++) {
                if(letters[i].charAt(y/5*5+x)=='0')continue;
                int col=layer==0?INK:layer==1?(i<2?0x4b6295:0xbd522f):
                        layer==2?(i<2?0xb8d7eb:0xff972e):(i<2?0xfff9e9:0xffda53);
                int off=layer==0?2:layer==1?5:layer==2?2:0;
                if (layer==3 && y>=21) col=i<2?0xcde7f7:0xffb839;
                rect(col,54+i*34+(i>=2?8:0)+x*6+6-y/6-b,5+y+off-b,6+b*2,1+b*2);
            }
        }
        BufferedImage logo=write(DIR+"arcade_logo");
        begin(192,192);sky(0x294798,0x111934,0,192);
        g.scale(4,4);pad(0,5);glint(GOLD,37,7,4);glint(AQUA,9,5,2);
        write(DIR+"arcade_icon");
        begin(320,180);sky(0x121d4a,0x785baa,0,158);city(173,INK,0x665ac7,2);
        for(int i=0;i<110;i++) glint(0xd5f6ff,n(320),n(135),n(6)>4?2:0);
        g.drawImage(logo,9,58,null);write(DIR+"arcade_banner");
    }
    static void cube(int x,int y,int c) {
        int hi=mix(c,MILK,.6),dark=mix(c,INK,.44);
        rect(INK,x,y,24,24);rect(dark,x+1,y+1,22,22);
        poly(hi,x+1,y+1,x+23,y+1,x+19,y+5,x+5,y+19,x+1,y+23);
        poly(mix(c,INK,.2),x+1,y+23,x+5,y+19,x+19,y+19,x+23,y+23);
        rect(c,x+4,y+4,16,15);
        rect(mix(c,MILK,.24),x+4,y+4,16,4);
        rect(hi,x+5,y+4,4,2);rect(dark,x+18,y+11,2,8);
        rect(0xffffff,x+2,y+2,3,2);
    }
    static void blocks() throws Exception {
        begin(240,160);
        sky(0x140f4a,0x594bc2,0,90);sky(0x594bc2,0xfd80cd,90,70);
        for(int i=0;i<88;i++) glint(0xb2b9ff,n(240),n(110),n(8)>6?2:0);
        circle(0xb597ff,178,66,37);circle(0xffdaea,178,66,32);
        for(int y=58;y<99;y+=5) rect(0xeb99d3,146,y,65,1+(y-58)/13);
        city(145,0x352369,0xdd74c0,2);
        int red=0xfb435a,blue=0x3a8cf6,cyan=0x11dce8,green=0x55da56,orange=0xff9425,pink=0xcf4aff;
        int[][] stack={{cyan,blue,blue,blue,0,0,0,red,red,orange},
                       {cyan,pink,pink,blue,0,0,red,red,orange,orange},
                       {cyan,pink,0,0,0,0,0,green,green,orange},
                       {cyan,0,0,0,0,0,0,0,green,green}};
        for(int i=0;i<4;i++)for(int j=0;j<10;j++) if(stack[i][j]!=0) cube(j*24,139-i*24,stack[i][j]);
        for (int y=0;y<5;y++) {
            rect(0x9585f0,87,12+y*4,2,2);rect(0x9585f0,125,2+y*4,2,2);
            rect(0x9585f0,101,9+y*4,2,2);
        }
        for(int i=0;i<3;i++)cube(68+i*24,38,GOLD);
        cube(92,62,GOLD);glint(MILK,69,39,6);glint(0xffffff,152,88,4);glint(AQUA,50,83,4);
        glint(MILK,214,114,5);glint(MILK,25,95,4);
        write("games/TVTetris/cover");
    }
    static void hill(int x,int y,int c,int hi) {
        poly(c,x-46,y+40,x-32,y+17,x-13,y-24,x,y-32,x+15,y-28,x+39,y+18,x+55,y+40);
        poly(hi,x-43,y+36,x-13,y-24,x,y-32,x+10,y-28,x-7,y-9,x-20,y+32);
    }
    static void mineTile(int x,int y,int value) {
        rect(0x223256,x,y,34,34);
        int base=value>0?0xa5cee0:0x6995bf;
        rect(base,x+1,y+1,32,32);
        poly(0xe4fcf5,x+1,y+1,x+33,y+1,x+28,y+6,x+6,y+28,x+1,y+33);
        poly(0x436286,x+33,y+1,x+33,y+33,x+1,y+33,x+6,y+28,x+28,y+6);
        rect(base,x+5,y+5,24,23);
        if(value==1) {
            rect(0x2155c2,x+14,y+8,6,18);rect(0x2155c2,x+10,y+12,4,4);rect(0x2155c2,x+10,y+23,14,3);
        } else if(value==2) {
            int c=0x167361;
            rect(c,x+10,y+8,14,4);rect(c,x+20,y+11,4,6);rect(c,x+10,y+15,14,4);
            rect(c,x+10,y+17,4,8);rect(c,x+10,y+22,14,4);
        }
    }
    static void mines() throws Exception {
        begin(240,160);sky(0x147ccb,0x99ebff,0,90);
        for(int i=0;i<6;i++) {
            int x=n(260)-30,y=n(43)+18;
            for(int j=0;j<7;j++)rect(0xe1fafb,x+n(30),y+n(4)*3,10+n(26),5);
        }
        for(int i=0;i<6;i++)hill(54*i,80+n(20),0x328ea8,0x64bec2);
        for(int i=0;i<6;i++)hill(52*i,99+n(20),0x1d776a,0x65b651);
        for(int x=0;x<240;x+=3)circle(0x135553,x,n(14)+108,11);
        for(int x=0;x<240;x+=2)circle(0x72bd4b,x,n(13)+114,9);
        for(int x=0;x<7;x++) {
            mineTile(1+x*34,129,new int[]{2,0,1,0,0,2,1}[x]);
            if (x<2 || x>=5) mineTile(1+x*34,95,x==1 || x==6?1:0);
        }
        // 红旗和金属探雷球
        rect(0x192944,148,22,8,106);rect(0xe9e1b6,149,22,3,100);
        circle(INK,152,20,6);circle(GOLD,152,20,4);
        poly(0xa21c38,155,27,174,22,199,29,222,24,216,48,222,65,200,70,173,61,155,68);
        poly(0xff373e,155,27,174,22,199,29,222,24,214,44,219,60,199,63,174,55,155,60);
        poly(0xff7354,155,27,174,22,199,29,217,26,196,35,174,29,155,34);
        poly(0xd62338,172,36,187,42,190,57,173,53);
        int x=105,y=81;
        for(int j=0;j<8;j++) {
            double a=j*Math.PI/4;
            int u=x+(int)(47*Math.cos(a)),v=y+(int)(47*Math.sin(a));
            rect(INK,u-8,v-8,16,16);rect(0x3a4767,u-6,v-6,12,11);
            rect(0x7083a5,u-6,v-6,12,4);
        }
        circle(0x11223c,x,y,45);circle(0x35426c,x,y-1,41);
        circle(0x637b9f,x-5,y-5,35);circle(0x17233d,x+4,y+4,36);
        circle(0x0b172c,x+6,y+8,30);circle(0x293959,x+1,y,20);
        circle(0x07172c,x+2,y,16);circle(0xcf2640,x+2,y,12);circle(0xff5039,x,y-3,9);
        rect(0xffcab8,x-6,y-9,8,5);rect(0xdaf6ff,77,58,9,6);rect(0xdaf6ff,84,53,8,5);
        glint(MILK,75,57,5);glint(MILK,31,75,3);glint(MILK,186,83,4);
        write("games/TVMinesweeper/cover");
    }
    public static void main(String[] args) throws Exception {
        night();branding();blocks();mines();
    }
}
