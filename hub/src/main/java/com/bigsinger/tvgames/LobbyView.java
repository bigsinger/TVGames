package com.bigsinger.tvgames;

import android.annotation.SuppressLint;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.LruCache;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.SoundEffectConstants;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@SuppressLint("ViewConstructor")
final class LobbyView extends View {
    static final class Entry {
        final String id,title,subtitle,activity;
        Entry(JSONObject data) throws JSONException {
            id=data.getString("id");
            title=data.getString("title");
            subtitle=data.getString("subtitle");
            activity=data.getString("activity");
        }
    }

    private static final int INK=0x070e23, GOLD=0xffcd43, WHITE=0xfff9e9, DIM=0xadc2e1;
    private static final int CARD=360, GAP=32, TOP=177, HEIGHT=372;
    private final LobbyActivity host;
    private final List<Entry> games=new ArrayList<>();
    private final Shelf shelf;
    private final Bitmap background,logo;
    private final LruCache<String,Bitmap> covers=new LruCache<>(6);
    private final Paint brush=new Paint(),font=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds=new RectF();
    private float scale,left,top,pressX,pressY;
    private int pressed=-1;
    private boolean touch,overview,confirmPressed;
    private int confirmDevice;
    void cancelPress(int id){if(confirmDevice==id)confirmPressed=false;}
    private String last;

    LobbyView(LobbyActivity context,String recent) {
        super(context);
        host=context;
        AssetManager assets=getResources().getAssets();
        int initial=0;
        try (BufferedReader in=new BufferedReader(new InputStreamReader(assets.open("games.json"),"UTF-8"))) {
            JSONArray records=new JSONArray(in.readLine());
            for (int i=0;i<records.length();i++) {
                Entry item=new Entry(records.getJSONObject(i));
                if (recent.equals(item.id)) initial=i;
                games.add(item);
            }
        } catch (IOException | JSONException e) { throw new IllegalStateException("游戏目录不可用",e); }
        shelf=new Shelf(games.size(),initial);
        last=recent;
        background=BitmapFactory.decodeResource(getResources(),R.drawable.arcade_night);
        logo=BitmapFactory.decodeResource(getResources(),R.drawable.arcade_logo);
        Configuration config=getResources().getConfiguration();
        touch=(config.uiMode & Configuration.UI_MODE_TYPE_MASK)!=Configuration.UI_MODE_TYPE_TELEVISION &&
                config.touchscreen!=Configuration.TOUCHSCREEN_NOTOUCH;
        setFocusableInTouchMode(true);
        setClickable(true);
        updateSelection();
    }

    void returned(String recent) {
        confirmPressed=false;
        last=recent; pressed=-1; invalidate();
    }

    private void updateSelection() {
        Entry game=games.get(shelf.selected);
        setContentDescription((overview?"游戏总览":"电视游戏厅")+"，第 "+(shelf.selected+1)+" 款，共 "+games.size()+" 款。"
                +game.title+"。"+game.subtitle+"。方向选择，确认进入，长按确认切换总览。");
        invalidate();
    }

    private Bitmap cover(Entry game) {
        Bitmap cached=covers.get(game.id);
        if (cached!=null) return cached;
        try (InputStream in=getResources().getAssets().open(game.id+".png")) {
            cached=BitmapFactory.decodeStream(in);
            covers.put(game.id,cached);
            return cached;
        } catch (IOException e) { throw new IllegalStateException("封面缺失 "+game.id,e); }
    }

    private void choose(int step,boolean changePage) {
        if (changePage && overview) shelf.gridRow(step);
        else if (changePage) shelf.page(step);
        else shelf.move(step);
        playSoundEffect(step<0 ? SoundEffectConstants.NAVIGATION_LEFT:SoundEffectConstants.NAVIGATION_RIGHT);
        updateSelection();
    }

    private void toggle(){
        overview=!overview; pressed=-1;confirmPressed=false;
        playSoundEffect(SoundEffectConstants.CLICK);
        updateSelection();
    }

    boolean key(KeyEvent event) {
        int step;
        boolean page=false;
        switch(event.getKeyCode()) {
            case KeyEvent.KEYCODE_DPAD_LEFT: step=-1; break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: step=1; break;
            case KeyEvent.KEYCODE_DPAD_UP: step=-1; page=true; break;
            case KeyEvent.KEYCODE_DPAD_DOWN: step=1; page=true; break;
            case KeyEvent.KEYCODE_DPAD_CENTER: case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_BUTTON_A: case KeyEvent.KEYCODE_NUMPAD_ENTER:
                touch=false;
                if(event.getAction()==KeyEvent.ACTION_DOWN){
                    if(event.getRepeatCount()==0){confirmPressed=true;confirmDevice=event.getDeviceId();}
                    else if(confirmPressed && confirmDevice==event.getDeviceId() && (event.isLongPress()||event.getEventTime()-event.getDownTime()>=480))toggle();
                }
                if(event.getAction()==KeyEvent.ACTION_UP && confirmPressed && confirmDevice==event.getDeviceId()){
                    confirmPressed=false;
                    if(!event.isCanceled()){
                        if(event.getEventTime()-event.getDownTime()>=480)toggle();else performClick();
                    }
                }
                return true;
            case KeyEvent.KEYCODE_MENU:
                if(event.getAction()==KeyEvent.ACTION_DOWN && event.getRepeatCount()==0)toggle();
                return true;
            case KeyEvent.KEYCODE_BACK:
            case KeyEvent.KEYCODE_ESCAPE: case KeyEvent.KEYCODE_BUTTON_B:
                if(event.getAction()==KeyEvent.ACTION_DOWN && event.getRepeatCount()==0) {
                    if(overview)toggle();else host.finish();
                }
                return true;
            default: return false;
        }
        if(event.getAction()==KeyEvent.ACTION_DOWN && event.getRepeatCount()==0) {
            touch=false;
            choose(step,page);
        }
        return true;
    }

    @Override public boolean performClick() {
        super.performClick();
        host.launch(games.get(shelf.selected));
        return true;
    }

    private int cardX(int index) {
        int stride=CARD+GAP;
        return (1280-shelf.visible()*stride+GAP)/2 + index*stride;
    }

    private int hit(float x,float y) {
        if(x>951&&x<1250&&y>18&&y<103)return -2;
        if(overview){
            if(x<60||x>=1220||y<113||y>=596)return -1;
            int pos=shelf.gridFirst()+((int)y-113)/69*Shelf.COLUMNS+((int)x-60)/232;
            return pos<games.size()?pos:-1;
        }
        if (y<TOP || y>TOP+HEIGHT) return -1;
        for (int i=0;i<shelf.visible();i++) if (x>=cardX(i) && x<cardX(i)+CARD) return i+shelf.first();
        return -1;
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if (scale<=0) return true;
        float x=(e.getX()-left)/scale, y=(e.getY()-top)/scale;
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touch=true; pressX=x;pressY=y; pressed=hit(x,y);invalidate(); break;
            case MotionEvent.ACTION_POINTER_DOWN:
            case MotionEvent.ACTION_CANCEL:
                pressed=-1; pressX=Float.NaN; invalidate(); break;
            case MotionEvent.ACTION_UP:
                if (Math.abs(x-pressX)>64 && Math.abs(x-pressX)>Math.abs(y-pressY)) {
                    if(overview){shelf.move((x<pressX?1:-1)*Shelf.COLUMNS%games.size());updateSelection();}
                    else choose(x<pressX?1:-1,shelf.pages()>1);
                } else if (pressed!=-1 && pressed==hit(x,y) && Math.abs(y-pressY)<40) {
                    if(pressed==-2)toggle();
                    else{shelf.selected=pressed; updateSelection();performClick();}
                }
                pressed=-1;invalidate();break;
            default: break;
        }
        return true;
    }

    @Override protected void onSizeChanged(int w,int h,int oldW,int oldH) {
        scale=Math.min(w/1280f,h/720f);
        left=(w-1280*scale)/2; top=(h-720*scale)/2;
    }

    private void box(Canvas c,int x,int y,int w,int h,int color) {
        brush.setColor(0xff000000|color); c.drawRect(x,y,x+w,y+h,brush);
    }

    private void panel(Canvas c,int x,int y,int w,int h,int color) {
        box(c,x+8,y,w-16,h,color);box(c,x,y+8,w,h-16,color);
        box(c,x+4,y+4,w-8,h-8,color);
    }

    private void text(Canvas c,String s,int x,int y,int size,int color,boolean bold,int maxWidth) {
        font.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
        font.setFakeBoldText(bold);font.setTextSize(size);
        font.setColor(0xff000000|color);
        float width=font.measureText(s);
        if (width>maxWidth) font.setTextSize(size*maxWidth/width);
        c.drawText(s,x,y-(font.ascent()+font.descent())/2,font);
    }

    private void image(Canvas c,Bitmap bmp,int x,int y,int w,int h) {
        bounds.set(x,y,x+w,y+h);
        c.drawBitmap(bmp,null,bounds,null);
    }

    private void card(Canvas c,int i) {
        int index=i+shelf.first();
        Entry item=games.get(index);
        boolean focus=(pressed<0?shelf.selected:pressed)==index;
        int x=cardX(i),y=TOP-(focus?10:0);
        int accent=focus?GOLD:0x475e91;
        panel(c,x-10,y-10,CARD+20,HEIGHT+28,INK);
        panel(c,x-6,y-6,CARD+12,HEIGHT+16,focus?0xba6127:0x263656);
        panel(c,x-6,y-6,CARD+12,HEIGHT+12,accent);
        panel(c,x,y,CARD,HEIGHT,focus?0x1e2c48:0x14213d);
        image(c,cover(item),x,y,CARD,240);
        box(c,x,y+240,CARD,4,accent);
        if (last.equals(item.id)) {
            panel(c,x+12,y+12,105,34,INK);
            text(c,"最近玩过",x+25,y+28,19,GOLD,true,82);
        }
        text(c,item.title,x+22,y+286,34,focus?GOLD:WHITE,true,246);
        text(c,item.subtitle,x+22,y+337,21,DIM,false,320);
        int px=x+302,py=y+266;
        panel(c,px-8,py-3,50,50,focus?GOLD:0x293d62);
        for (int j=0;j<5;j++) box(c,px+10+j*4,py+8+j*3,4,28-j*6,focus?INK:0xa4b7d5);
        if (focus) {
            for(int j=0;j<4;j++) box(c,x+166+j*4,y-36+j*4,28-j*8,4,GOLD);
            box(c,x+4,y-6,CARD-8,3,0xfff09a);
        }
    }

    private void grid(Canvas c) {
        int start=shelf.gridFirst();
        panel(c,48,105,1183,503,INK);
        for(int i=0;i<Shelf.GRID_SIZE&&start+i<games.size();i++){
            int index=start+i;
            Entry item=games.get(index);
            int x=63+i%Shelf.COLUMNS*232,y=116+i/Shelf.COLUMNS*69;
            boolean focus=index==(pressed<0?shelf.selected:pressed);
            panel(c,x,y,224,61,focus?GOLD:0x1a2947);
            panel(c,x+9,y+11,41,39,focus?INK:0x293d62);
            text(c,(index<9?"0":"")+(index+1),x+16,y+31,22,
                    focus?GOLD:last.equals(item.id)?0x6adbdc:DIM,true,27);
            text(c,item.title,x+60,y+30,24,focus?INK:WHITE,focus,153);
            if(last.equals(item.id))box(c,x+13,y+51,33,4,0x6adbdc);
        }
    }

    @Override protected void onDraw(Canvas c) {
        c.drawColor(0xff080f26);
        c.save(); c.translate(left,top);c.scale(scale,scale);
        image(c,background,-Math.round(left/scale),0,1280+2*Math.round(left/scale),720);
        image(c,logo,50,30,372,64);
        box(c,446,44,2,38,0x566a9d);
        text(c,"电视游戏厅",472,62,27,WHITE,true,220);
        panel(c,962,32,265,57,pressed==-2?0x385076:0x152c4e);
        for(int i=0;i<4;i++) box(c,983+i%2*14,49+i/2*14,10,10,0x6adbdc);
        text(c,(overview?"封面":"总览")+"   ·   共 "+games.size()+" 款",1025,61,23,WHITE,true,185);
        if(overview) grid(c);
        else for(int i=0;i<shelf.visible();i++) card(c,i);
        if(!overview&&shelf.pages()>1) {
            String page=(1+shelf.selected/Shelf.SIZE)+" / "+shelf.pages();
            panel(c,577,578,126,41,INK);
            text(c,page,612,598,21,WHITE,true,75);
        }
        box(c,-Math.round(left/scale),630,1280+2*Math.round(left/scale),90,INK);
        box(c,0,630,1280,3,0x35466f);
        if (touch) {
            text(c,"轻触游戏进入",66,674,23,GOLD,true,245);
            text(c,overview?"点右上角切换封面":"左右滑动翻页，点右上角看总览",323,674,22,DIM,false,435);
        } else {
            panel(c,66,652,77,43,0x2a3d60);text(c,"← →",79,673,23,WHITE,true,56);
            text(c,"选择游戏",160,673,22,WHITE,true,105);
            panel(c,297,652,86,43,GOLD);text(c,"A / OK",306,673,21,INK,true,70);
            text(c,"进入游戏",397,673,22,WHITE,true,113);
            if (shelf.pages()>1) text(c,overview?"↑ ↓  换行":"↑ ↓  翻页",553,673,22,DIM,false,140);
            text(c,overview?"长按 A / OK 看封面":"长按 A / OK 看总览",752,673,22,0x6adbdc,true,201);
        }
        text(c,overview?"B / 返回看封面":"B / 返回退出大厅",1052,673,21,DIM,false,168);
        c.restore();
    }
}
