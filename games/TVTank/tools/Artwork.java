import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Random;
import javax.imageio.ImageIO;

/** 在桌面 JDK 下重新绘制游戏使用的像素风景、徽标及图集。 */
public class Artwork {
    static BufferedImage img;
    static Graphics2D g;
    static Random rand=new Random(71);
    static final String DIR="game/src/main/res/drawable-nodpi/tank_";
    static void start(int w,int h) {
        img=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        g=img.createGraphics();
    }
    static void save(String name) throws Exception {
        ImageIO.write(img,"png",new File((name.equals("tv_banner") || name.equals("app_icon") ? "src/main/res/drawable-nodpi/" : DIR)+name+".png"));
        g.dispose();
    }
    static int r(int n){ return rand.nextInt(n); }
    static void box(int c,int x,int y,int w,int h) {
        g.setColor(new Color(c)); g.fillRect(x,y,w,h);
    }
    static void poly(int c,int... points) {
        Polygon p=new Polygon();
        for (int i=0;i<points.length;i+=2) p.addPoint(points[i],points[i+1]);
        g.setColor(new Color(c)); g.fillPolygon(p);
    }
    static void line(int c,int x,int y,int a,int b) {
        g.setColor(new Color(c)); g.drawLine(x,y,a,b);
    }
    static void disc(int c,int x,int y,int radius) {
        for (int i=-radius;i<=radius;i++) {
            int w=(int)Math.sqrt(radius*radius-i*i);
            box(c,x-w,y+i,2*w+1,1);
        }
    }
    static int mix(int x,int y,double t) {
        int v=0;
        for(int s=0;s<=16;s+=8) v|=(int)(((x>>s)&255)*(1-t)+((y>>s)&255)*t)<<s;
        return v;
    }
    static void pine(int c,int x,int y,int h) {
        box(c,x-1,y-h,2,h);
        for (int i=2;i<h-3;i+=2) {
            int w=(int)(i*.20)+r(3);
            poly(c,x,y-h+i-i/3-1,x+w,y-h+i,x-w,y-h+i);
        }
    }
    static void landscape() {
        for(int i=0;i<240;i+=3) {
            int color=i<98?mix(0x244e85,0xf18a76,i/98.):mix(0xf18a76,0xffd77d,Math.min(1,(i-98)/76.));
            box(color,0,i,640,3);
        }
        for(int i=0;i<65;i++) box(0xffebbe,r(640),r(82),1,1);
        for(int i=0;i<36;i++) {
            int x=r(660)-30,y=r(136)+4;
            for(int j=0;j<12;j++) {
                int dy=r(6)*2;
                int c=dy<8?mix(0x496397,0xef8773,y/141.):mix(0xc58591,0xffca84,y/141.);
                box(c,x+r(63),y+dy,r(43)+5,2);
            }
        }
        disc(0xffc579,272,160,57);
        disc(0xffe099,272,160,52);
        disc(0xfff1b3,272,160,48);
        for (int i=0;i<22;i++) {
            int y=122+r(63);
            box(0xffbc76,183+r(168),y,r(53)+10,1+r(2));
        }
        for (int layer=0;layer<3;layer++) {
            int c=new int[]{0xbb6873,0x794f72,0x43466a}[layer];
            int light=new int[]{0xeb8b70,0xab5c6e,0x685278}[layer];
            double rough=0;
            for (int x=0;x<640;x+=2) {
                rough=rough*.92+r(5)-2;
                int y=155+layer*27+(int)(rough+Math.sin(x*.026+layer*5)*13+Math.sin(x*.08)*4+Math.cos((x-270)*.018)*18);
                box(c,x,y,2,244-y);
                if (Math.sin(x*.026+layer*5)<.4 && r(4)!=0) box(light,x,y,2,r(5)+1);
                if (layer==2 && r(2)==0) pine(c,x,y+6,r(14)+6);
            }
        }
        for (int x=0;x<640;x+=5) {
            int h=6+r(15);
            box(0x483e60,x,226-h,5,h);
            if (r(3)==0) box(0xfba963,x+2,230-h,2,1);
        }
        int tower=0x383651;
        for(int k=0;k<5;k++) {
            int y=167+k*10;
            line(tower,333-k,y,334+k,y+10);
            line(tower,333+k,y,332-k,y+10);
        }
        line(tower,333,156,327,220); line(tower,333,156,339,220);
        box(tower,332,153,2,20); box(0xffecd0,332,151,2,2);
        line(tower,333,166,304,219); line(tower,333,166,360,219);
        box(0x61557a,0,226,640,47);
        for(int i=0;i<400;i++) box(i%3==0?0xfeac71:0x95607b,224+r(97),225+r(41),3+r(29),1);
        for(int i=0;i<2;i++) {
            int c=i==0?0x223454:0x12253e;
            for(int x=0;x<640;x+=3) {
                int y=(int)(221+29*i+39*Math.cos((x-257)*.018)+r(9));
                box(c,x,y,3,360-y);
                if (r(2)==0) pine(c,x,y+6,r(39)+12);
            }
        }
        for(int x:new int[]{5,27,348,382,610,623}) pine(0x112039,x,294,92+r(58));
        poly(0x0e1a2f,0,260,46,280,174,292,265,281,376,302,640,277,640,360,0,360);
        for(int i=0;i<680;i++) {
            int x=r(640),y=277+r(37);
            int c=y<288?0x625158:0x2a3447;
            box(c,x,y,3+r(14),1+r(3));
        }
    }

    static void tank() {
        int ink=0x10192b,black=0x091122,edge=0xffdb80,light=0xffb545,orange=0xd77628,
            green=0x657264,hi=0x919568,shade=0x374554,steel=0x72818a;
        // 车体下方的履带与负重轮
        poly(black,25,289,82,267,250,265,304,286,282,296,39,296);
        poly(ink,40,234,270,234,267,261,241,289,70,289,40,263);
        poly(steel,45,238,263,238,258,258,237,284,73,284,45,259);
        poly(black,48,242,259,242,254,258,235,279,75,279,48,256);
        for(int i=0;i<24;i++) {
            box(ink,72+7*i,280,3,7);
            box(shade,75+7*i,283,4,3);
        }
        for(int i=0;i<5;i++) {
            int x=82+i*35,y=262;
            disc(ink,x,y,19);disc(0x4a5360,x,y,16);disc(0x212939,x,y+2,15);
            disc(0x0d1c31,x,y+2,11);disc(green,x,y,8);
            disc(shade,x,y+2,7);disc(ink,x,y,4);box(steel,x-2,y-3,4,3);
        }
        for(int x:new int[]{55,247}) {
            disc(ink,x,250,13); disc(0x434959,x,250,10); disc(ink,x,250,6);
        }
        for(int i=0;i<5;i++) {
            box(ink,240+5*i,277-5*i,6,4);
            box(ink,64-5*i,277-5*i,6,4);
        }
        // 天线、舱盖和长炮管
        line(ink,123,186,101,125); line(ink,122,186,100,125); box(ink,99,122,3,5);
        box(ink,114,156,39,13);box(hi,116,156,34,3);box(shade,118,160,32,4);
        box(ink,146,149,26,9);box(edge,149,149,20,2);box(green,149,151,20,4);
        poly(ink,183,181,304,144,311,162,200,200);
        poly(green,187,182,305,146,309,158,197,193);
        poly(edge,187,182,305,146,306,149,191,185);
        poly(shade,190,190,308,154,309,159,195,194);
        for(int x:new int[]{229,267,290}) {
            int y=168-(x-229)*3/10;
            poly(ink,x,y,x+6,y-2,x+12,y+16,x+6,y+18);
            poly(hi,x+1,y,x+5,y-1,x+8,y+8,x+4,y+9);
        }
        poly(ink,294,145,301,137,327,129,335,154,304,164,298,161);
        poly(orange,297,146,303,140,324,134,330,151,305,159,301,158);
        poly(edge,298,146,303,140,324,134,325,138);
        poly(shade,301,155,330,147,330,152,305,159);
        for(int i=0;i<3;i++) box(ink,305+6*i,145-i*2,3,6);
        // 金色炮塔
        poly(ink,75,214,80,181,116,161,174,158,203,171,218,196,202,214);
        poly(orange,84,205,86,182,119,164,172,162,198,174,212,196,196,209);
        poly(light,86,183,119,164,172,162,196,174,175,193,90,197);
        poly(edge,86,183,119,164,172,162,196,174,164,168,120,170);
        poly(0x95502a,84,201,145,196,175,193,199,174,210,196,190,208,84,208);
        box(ink,87,182,23,23); box(shade,90,185,17,16); box(hi,90,185,17,3);
        box(ink,158,172,18,8); box(0x6fd6db,161,174,12,3);
        star(0xfff1bb,135,184,11);
        poly(ink,181,187,192,171,207,170,220,192,211,205,193,205);
        poly(green,185,186,194,174,205,174,216,192,208,200,195,200);
        poly(hi,185,187,194,174,205,174,208,179,194,179,189,191);
        poly(shade,190,193,212,184,216,193,209,200,195,200);
        for(int x=116;x<177;x+=12) box(ink,x,199,3,3);
        // 装甲裙板、前灯、高光
        poly(ink,29,246,34,220,55,207,220,203,265,218,281,245,264,252,41,252);
        poly(green,34,239,40,221,58,211,219,207,262,221,273,242,40,245);
        poly(hi,40,221,58,211,219,207,262,221,207,217);
        poly(edge,58,211,219,207,260,220,218,211);
        box(shade,41,224,211,16);box(ink,35,239,238,5);
        for(int i=0;i<5;i++) {
            int x=43+i*37;
            poly(ink,x-3,220,x+34,220,x+30,247,x-7,247);
            poly(orange,x,222,x+31,222,x+27,243,x-4,243);
            poly(light,x,222,x+31,222,x+29,235,x-2,235);
            box(edge,x,222,30,3);box(ink,x+3,227,3,3);box(ink,x+22,227,3,3);
            box(0x92532d,x-3,240,30,3);
        }
        poly(ink,236,223,265,223,272,239,239,239);
        box(orange,243,226,18,10);box(0xffed9e,245,226,14,7);box(0xffffe1,245,226,11,4);
        for(int i=0;i<340;i++) {
            int x=r(350),y=286+r(30);
            int c=y<291?0x604349:0x202e43;
            if (r(5)==0 && (x<63 || x>243)) {
                line(0x101c30,x,y,x+r(15)-7,y-r(19));
                line(0xd88244,x,y-5,x+3,y-12);
            } else box(c,x,y,r(14)+2,2);
        }
        for(int x:new int[]{16,31,296,313,322,342}) {
            int h=8+r(19);
            poly(ink,x-4,302,x-6,298-h,x,291,x+7,302-h,x+3,302);
        }
    }

    static void star(int c,int x,int y,int radius) {
        int[] a=new int[20];
        for(int i=0;i<10;i++) {
            double angle=Math.PI*i/5-Math.PI/2,rad=i%2==0?radius:radius*.48;
            a[i*2]=(int)Math.round(x+Math.cos(angle)*rad);
            a[i*2+1]=(int)Math.round(y+Math.sin(angle)*rad);
        }
        poly(c,a);
    }
    static final String[][] FONT={
        {"1111111","1111111","0011100","0011100","0011100","0011100","0011100","0011100","0011100"},
        {"1100011","1100011","1100011","1100011","1100011","1100011","0110110","0111110","0011100"},
        {"0111110","1111111","1100011","1100011","1111111","1111111","1100011","1100011","1100011"},
        {"1100011","1110011","1111011","1111011","1101111","1101111","1100111","1100011","1100011"},
        {"1100011","1100111","1101110","1111100","1111000","1111100","1101110","1100111","1100011"}
    };
    static void logo() {
        int[] letters={0,1,0,2,3,4};
        for(int layer=0;layer<5;layer++) {
            for(int i=0;i<6;i++) for(int y=0;y<54;y++) for(int x=0;x<7;x++) {
                if(FONT[letters[i]][y/6].charAt(x)=='0') continue;
                int dx=i*47+x*6+13-y/5+6,dy=6+y;
                int[] colors={0x11182b,0x11182b,i<2?0x32506e:0xa74721,
                        i<2?0x6b87a7:0xeb7625,
                        i<2?(y<3?0xffffff:y<31?0xfff9df:0xd5e4ec):(y<3?0xfff4a5:y<31?0xffd455:0xffad28)};
                int pad=new int[]{5,5,1,1,0}[layer],off=new int[]{8,0,7,3,0}[layer];
                box(colors[layer],dx-pad,dy+off-pad,6+pad*2,1+pad*2);
            }
        }
    }
    public static void main(String[] args) throws Exception {
        start(640,360);landscape();tank();
        if (args.length==1 && args[0].equals("cover")) {
            ImageIO.write(img.getSubimage(0,70,360,240),"png",new File("cover.png"));
            g.dispose();
            return;
        }
        BufferedImage scene=img; save("valley");
        start(306,74);logo();
        BufferedImage title=img;save("wordmark");
        start(320,180);
        g.drawImage(scene,0,0,320,180,0,0,360,312,null);
        g.drawImage(title,34,12,252,61,null);
        save("tv_banner");
        start(192,192);
        g.setClip(new java.awt.geom.RoundRectangle2D.Double(0,0,192,192,40,40));
        g.drawImage(scene,0,0,192,192,66,108,265,307,null);
        save("app_icon");
    }
}
