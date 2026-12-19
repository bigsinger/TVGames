package com.bigsinger.tvtank;

import java.io.Serializable;

/** 各模式进度与总积分始终在同一个快照中提交。 */
final class Profile implements Serializable {
    private static final long serialVersionUID = 1L;
    static final class Record implements Serializable {
        private static final long serialVersionUID = 1L;
        long id;
        int mode,score;
    }
    Game[] slots=new Game[Game.MODE_COUNT];
    private void readObject(java.io.ObjectInputStream in) throws java.io.IOException,ClassNotFoundException {
        in.defaultReadObject();
        if(slots.length<Game.MODE_COUNT)slots=java.util.Arrays.copyOf(slots,Game.MODE_COUNT);
        if(slots[Game.BOSS]!=null)slots[Game.BOSS].upgradeSiege();
    }
    final Record[] top=new Record[5];
    int selected, speed=1, active=-1, counted;
    long total, sequence=System.currentTimeMillis();
    boolean audio=true;
    // 兼容没有此字段的旧档。未设置时各输入设备均默认连发，已保存的手动选择优先。
    private Boolean autoFire;

    Game game() { return active<0?null:slots[active]; }

    boolean automatic() { return !Boolean.FALSE.equals(autoFire); }

    void toggleFire() { autoFire=!automatic(); }

    void step(int direction,boolean manualFire) {
        step(direction,manualFire,-1,false);
    }

    void step(int direction,boolean manualFire,int second,boolean secondFire) {
        game().step(direction,manualFire || automatic(),second,secondFire || automatic());
        update();
    }

    void open(boolean fresh) {
        if (active>=0) update();
        active=selected;
        if (fresh || game()==null || game().ended()) slots[active]=new Game(active,speed,++sequence);
        game().speed=speed;
        counted=game().score;
    }

    void update() {
        Game g=game();
        if (g==null || counted==g.score) return;
        total+=g.score-counted;
        counted=g.score;
        int n=0;
        while (n<top.length && top[n]!=null && top[n].id!=g.id) n++;
        if (n==top.length) {
            n--;
            if (top[n].score>=g.score) return;
        }
        Record r=new Record();
        r.id=g.id; r.mode=active; r.score=g.score;
        while (n>0 && top[n-1].score<g.score) {
            top[n]=top[n-1]; n--;
        }
        top[n]=r;
    }

    void menu() { update(); active=-1; }
}
