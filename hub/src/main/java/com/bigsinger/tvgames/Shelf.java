package com.bigsinger.tvgames;

/** 大厅使用稳定游戏 ID 恢复焦点，索引仅用于本次排列。 */
final class Shelf {
    static final int SIZE=3;
    static final int COLUMNS=5, GRID_SIZE=COLUMNS*7;
    final int count;
    int selected;

    Shelf(int count,int initial) {
        if (count<1) throw new IllegalArgumentException("游戏目录为空");
        this.count=count;
        selected=Math.max(0,Math.min(count-1,initial));
    }
    int first() {return (selected/SIZE)*SIZE;}
    int visible() {return Math.min(SIZE,count-first());}
    int pages() {return (count+SIZE-1)/SIZE;}
    void move(int step) {selected=(selected+count+step)%count;}
    int gridFirst(){return selected/GRID_SIZE*GRID_SIZE;}
    void gridRow(int step) {
        int rows=1+(count-1-selected%COLUMNS)/COLUMNS;
        selected=(selected/COLUMNS+step+rows)%rows*COLUMNS+selected%COLUMNS;
    }
    void page(int step) {
        if (pages()==1) {move(step);return;}
        int target=(selected/SIZE+pages()+step)%pages();
        selected=Math.min(count-1,target*SIZE+selected%SIZE);
    }
}
