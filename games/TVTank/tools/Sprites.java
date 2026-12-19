import java.awt.Graphics2D;

/** 8 列，单格 32 像素。 */
public class Sprites extends Artwork {
    static final int DARK=0x101a2b, WHITE=0xfff4ce, GOLD=0xffce41, RED=0xf95552,
            GREEN=0x62da75, BLUE=0x46d5f2, VIOLET=0xc493ff;
    static Graphics2D sheet;
    static void tile(int i) {
        g=(Graphics2D)sheet.create(i%8*32,i/8*32,32,32);
    }
    static void bevel(int x,int y,int w,int h,int c) {
        box(mix(c,DARK,.55),x,y,w,h);
        box(c,x+1,y,w-2,h-2);
        box(mix(c,0xffffff,.38),x+1,y,w-2,2);
        box(mix(c,0xffffff,.19),x,y+1,2,h-3);
    }
    static void terrain() {
        for(int j:new int[]{0,7,15}) {
            tile(j);
            int top=j==7?0x88c36b:j==15?0x233056:0x303a47;
            box(top,0,0,32,32);
            box(mix(top,DARK,.2),0,31,32,1);
            box(mix(top,DARK,.2),31,0,1,32);
            for(int i=0;i<14;i++) box(mix(top,i%2==0?0xffffff:0,.085),r(31),r(31),r(3)+1,1+r(2));
            if(j==7) {
                box(0x508e56,7,12,6,2);box(0x508e56,8,9,1,3);box(0x508e56,11,10,2,2);
            }
            if(j==15) {box(0x416096,0,0,4,1);box(0x416096,0,0,1,4);}
        }
        tile(1);box(0x5e3536,0,0,32,32);
        for(int i=0;i<4;i++) for(int j=-1;j<2;j++) {
            int x=j*16+(i%2)*8,y=i*8;
            int c=new int[]{0xc8603b,0xe47745,0xd56a40}[r(3)];
            box(c,x,y,15,7);box(0xffae68,x,y,15,1);box(0xfa9153,x,y+1,1,5);
            box(0x9b4334,x,y+6,15,1);box(0x974237,x+14,y,1,7);
        }
        tile(2);box(DARK,0,0,32,32);
        for(int j=0;j<4;j++) {
            int x=16*(j%2),y=16*(j/2);
            bevel(x,y,15,15,0x93a7ba);
            box(0x617289,x+4,y+4,8,7);box(0x7c8fa6,x+5,y+5,7,6);
            box(0xe1f6f6,x+4,y+11,8,1);
        }
        for(int k:new int[]{3,14}) {
            tile(k); box(0x176099,0,0,32,32);
            for(int i=0;i<4;i++) {
                int x=(i*9+(k==3?5:14))%20;
                box(0x177eb1,0,i*8,32,6);
                box(0x2199c4,x,i*8+2,12,3);box(0x58d8ea,x+3,i*8+2,6,1);
                box(0x34aecf,x-8,i*8+5,7,1);
            }
        }
        tile(4);
        for(int j=-1;j<3;j++) for(int i=-1;i<3;i++) {
            int x=i*15+6+r(6),y=j*15+6+r(5);
            disc(0x133739,x,y,10);disc(0x1c6448,x,y-2,8);disc(0x33894f,x-1,y-4,6);
            box(0x6ab752,x-4,y-8,5,3);box(0x9ad965,x-2,y-9,3,2);
            box(0x15553b,x-6,y,5,2);box(0x60a454,x+2,y-3,3,2);
        }
        tile(5);bevel(0,0,32,32,0x86c6dc);
        poly(0xc8f1f2,0,15,15,0,21,0,0,21);poly(0xa4e0ec,8,29,32,5,32,14,16,30);
        line(0xf5ffff,5,26,27,4);
        tile(6);box(DARK,1,8,30,23);bevel(3,10,26,19,0x3374b0);
        bevel(7,5,18,22,0x339ed8);bevel(11,1,10,6,BLUE);
        star(WHITE,16,16,9);box(WHITE,2,6,3,4);box(WHITE,27,6,3,4);
    }

    static void vehicle(int j,int c) {
        tile(j);
        int shade=mix(c,DARK,.45), high=mix(c,0xffffff,.57);
        box(DARK,2,5,28,26);box(DARK,10,3,12,4);
        for(int x:new int[]{3,23}) {
            box(0x3d4757,x,6,6,23);
            for(int i=0;i<6;i++) {
                box(shade,x,6+i*4,6,3);
                box(c,x,6+i*4,5,1);
                box(high,x,6+i*4,1,2);
            }
        }
        bevel(9,7,14,22,c);
        box(shade,10,24,12,4);
        for(int i=0;i<3;i++) box(DARK,11+4*i,24,2,3);
        box(DARK,8,10,16,13);box(DARK,10,8,12,16);
        if(j==10) {
            poly(c,16,6,24,19,16,24,8,19);
            box(high,12,16,7,3);
        } else {
            bevel(10,11,12,11,c);box(c,12,10,8,2);
            box(shade,13,15,7,5);box(high,13,14,6,4);
        }
        if(j>=11) {
            for(int x:new int[]{4,22}) {
                bevel(x,7,6,15,c);box(WHITE,x+1,9,4,3);
                box(DARK,x+1,15,4,2);
            }
        }
        box(DARK,13,0,6,13);box(c,14,1,4,12);box(high,14,1,1,12);
        box(shade,14,4,4,2);box(WHITE,14,1,4,2);
        if (j==13) {box(RED,11,15,10,3);box(WHITE,14,15,4,2);}
    }

    static void heart(int x,int y,int c) {
        poly(c,x-11,y-7,x-8,y-10,x-3,y-10,x,y-6,x+4,y-10,x+9,y-10,x+11,y-7,
                x+11,y-1,x,y+10,x-11,y-1);
        box(WHITE,x-8,y-7,4,3);
    }

    static void badge(int j,int color) {
        tile(j);
        box(DARK,3,1,26,30);box(DARK,1,3,30,26);
        bevel(3,3,26,26,color);box(0x20324b,5,6,22,19);
        box(0x20324b,7,5,18,21);
    }
    static void icons() {
        badge(16,GOLD);star(GOLD,16,16,11);
        badge(17,BLUE);poly(BLUE,8,9,16,7,24,9,23,18,16,24,9,18);
        poly(WHITE,10,11,16,9,16,21,11,17);
        badge(18,VIOLET);disc(WHITE,16,16,9);box(DARK,15,9,2,8);box(DARK,15,16,6,2);
        badge(19,RED);disc(RED,15,17,7);box(WHITE,11,13,4,3);box(WHITE,18,9,3,3);box(GOLD,21,7,3,3);
        badge(20,GREEN);heart(16,16,RED);
        badge(21,0xf89242);bevel(7,10,8,6,0xe57447);bevel(16,10,8,6,0xe57447);bevel(11,17,10,6,0xe57447);
        tile(22);box(DARK,5,2,5,29);box(WHITE,6,3,2,26);box(DARK,3,27,12,4);
        poly(DARK,9,3,30,3,26,11,30,19,9,19);poly(RED,9,5,27,5,23,11,27,17,9,17);star(WHITE,16,11,5);
        tile(23);heart(16,17,RED);
        tile(24);
        poly(DARK,2,6,16,1,30,6,28,21,16,32,4,21);
        poly(0xe57928,4,7,16,3,28,7,26,20,16,29,6,20);
        poly(GOLD,4,7,16,3,16,29,6,20);star(DARK,16,15,10);star(WHITE,16,14,7);
        tile(25);box(DARK,4,1,4,29);box(WHITE,5,2,2,26);box(DARK,2,27,11,4);
        poly(DARK,7,2,31,2,26,11,31,20,7,20);
        poly(GREEN,8,4,28,4,24,11,28,18,8,18);star(WHITE,16,11,6);
        tile(26);box(DARK,14,3,4,8);disc(BLUE,16,4,3);box(DARK,2,8,28,21);box(DARK,0,13,32,10);
        bevel(4,10,24,17,BLUE);box(DARK,6,14,20,8);box(WHITE,9,15,4,5);box(WHITE,19,15,4,5);
        tile(27);poly(DARK,14,0,30,0,20,11,30,11,8,32,11,20,2,20);
        poly(0xff9246,15,2,26,2,16,13,25,13,11,28,14,18,5,18);
        poly(GOLD,15,2,26,2,12,15,5,18);
        tile(28);disc(DARK,16,14,14);box(DARK,8,21,16,10);
        disc(RED,16,14,12);box(RED,10,20,12,9);
        poly(DARK,6,11,15,15,13,19,7,18);poly(DARK,26,11,17,15,19,19,25,18);
        box(DARK,13,24,2,5);box(DARK,17,24,2,5);box(0xffaf80,11,4,10,2);
        tile(29);star(GOLD,16,16,15);
    }
    public static void main(String[] args) throws Exception {
        start(256,128);sheet=g;
        terrain();
        int[] paint={0xffc324,0xf6644f,0x65c5ee,0xbc94ff,0xf059b0,0xf98839};
        for(int i=0;i<6;i++) vehicle(8+i,paint[i]);
        icons();g=sheet;save("sprites");
    }
}
