import com.bigsinger.arcade.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.geom.*;
import javax.imageio.ImageIO;
import java.io.*;

/** 用游戏本身的插画例程制作独立图标、电视横幅和大厅封面。 */
public final class Illustrate extends P {
    Graphics2D g;
    java.util.Stack<AffineTransform> stack=new java.util.Stack<>();
    void ink(int c){g.setColor(new Color(c));}
    public void grad(int c,int z){g.setPaint(new GradientPaint(0,0,new Color(c),0,640,new Color(z)));g.fillRect(-800,-100,2400,900);}
    public void box(float x,float y,float w,float h,int c,float r){
        ink(c);g.fill(new RoundRectangle2D.Float(x,y,w,h,r*2,r*2));
    }
    public void oval(float x,float y,float u,float v,int c){ink(c);g.fill(new Ellipse2D.Float(x-u,y-v,u*2,v*2));}
    public void line(float x,float y,float u,float v,float w,int c){
        ink(c);g.setStroke(new BasicStroke(w,1,1));g.draw(new Line2D.Float(x,y,u,v));
    }
    public void poly(int c,float... xy){
        Path2D.Float p=new Path2D.Float();p.moveTo(xy[0],xy[1]);
        for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);
        p.closePath();ink(c);g.fill(p);
    }
    public void push(float x,float y,float s,float r){
        stack.push(g.getTransform());g.translate(x,y);g.scale(s,s);g.rotate(Math.toRadians(r));
    }
    public void pop(){g.setTransform(stack.pop());}
    public void word(String s,float x,float y,float h,int c,float max,int align){
        ink(c);g.setFont(new Font("Microsoft YaHei",Font.BOLD,(int)h));
        int w=g.getFontMetrics().stringWidth(s);
        if(w>max){g.setFont(g.getFont().deriveFont(h*max/w));w=g.getFontMetrics().stringWidth(s);}
        g.drawString(s,x-(1+align)*w*.5f,y+(g.getFontMetrics().getAscent()-g.getFontMetrics().getDescent())*.5f);
    }
    void render(int w,int h,Game game,String path)throws Exception{
        BufferedImage img=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        g=img.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        float s=Math.max(w/720f,h/480f);
        at((w-720*s)/2,(h-480*s)/2,s);
        game.cover(this);pop();
        if(!stack.isEmpty()) throw new IllegalStateException("封面绘制未还原画布 "+path);
        if(w==320){
            rect(0,129,320,51,Game.INK);rect(0,129,320,3,game.color);
            word(game.title,160,154,25,0xfff6e5,300,0);
        }
        g.dispose();File out=new File(path);out.getParentFile().mkdirs();ImageIO.write(img,"png",out);
    }
    public static void main(String[] args)throws Exception{
        for(String id:args){
            Game game=(Game)Class.forName("com.bigsinger."+id.toLowerCase(java.util.Locale.ROOT)+".Play").getDeclaredConstructor().newInstance();
            String root="games/"+id+"/",res=root+"src/main/res/drawable-nodpi/";
            Illustrate i=new Illustrate();
            i.render(540,360,game,root+"cover.png");
            if(id.equals("TVTetris")||id.equals("TVMinesweeper"))continue;
            i.render(320,180,game,res+"banner.png");
            i.render(192,192,game,res+"icon.png");
        }
    }
}
