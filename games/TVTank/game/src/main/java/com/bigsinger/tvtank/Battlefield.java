package com.bigsinger.tvtank;

import java.io.Serializable;
import java.util.Arrays;

/** 坐标以格心为整数，只有砖、钢、水和指挥部阻挡车体。 */
final class Battlefield implements Serializable {
    private static final long serialVersionUID = 1L;
    static final int W = 17, H = 13, HOME = 12 * W + 8;
    static final int ROAD = 0, BRICK = 1, STEEL = 2, WATER = 3, TREE = 4, ICE = 5, CORE = 6;
    static final int[] WALL = { HOME-1, HOME+1, HOME-W-1, HOME-W, HOME-W+1 };
    final int[] land = new int[W * H];
    final int[] bricks = new int[W * H];
    // 每组只定义九列，沿中央展开。上下通道留给出生点、道具和基地。
    private static final String[][] MAPS = {
        { ".##...#..", ".##.T.#..", "....T...S", "S..##.##.", "...#.....",
          ".~~..T.S.", ".....T...", ".##..##.#", "..S......", "T...S.#.." },
        { "..#.T..#.", "S...#..#.", "..#.#....", ".T....~~.", ".T.##....",
          "...S..##.", ".##..T...", "....~..#S", "#.T.~....", "...#..S.." },
        { ".T..##...", ".S#....S.", "....==.#.", "##..==...", "..T...##.",
          "..#.#...T", ".~..#.S.T", ".~....#..", "...##...#", "S.....T.." },
        { ".#.S...T.", "...S.#.T.", ".#...#...", ".#.~~..##", "...T.....",
          "S..T.#.S.", ".#...#...", ".#.##..~.", "....T..~.", "..S...#.." },
        { "..T...#..", ".##..#..S", "....#....", ".S....TT.", "...##..#.",
          "==....#..", "==.S....~", "...#.#..~", ".#...T...", "T..#...S." },
        { ".S...T...", "...##T.#.", "##.....#.", "...~.#...", ".T.~...S.",
          ".T...#...", "...S.##.#", ".##.....#", "....~.T..", ".S..~...." },
        { ".#..S..#.", ".#.==..#.", "...==.T..", ".S....T.S", "...##....",
          ".#....##.", ".#.~~....", "...~~.S..", "T.....#..", "T.#..T..." },
        { ".#...##..", "...T....#", "S..T.#...", "..##...S.", ".....T...",
          "~~.S.T.##", ".....#...", ".##..#.T.", "..#....T.", "....S.#.." }
    };

    Battlefield(int mode, int level) {
        int n = level - 1 + 3 * mode;
        String[] map = MAPS[n % MAPS.length];
        for (int y = 1; y <= 10; y++) {
            String row = map[(n / 8 % 2 == 0) ? y - 1 : 10 - y];
            for (int x = 0; x < W; x++) {
                int tile = ".#S~T=".indexOf(row.charAt(Math.min(x, W - 1 - x)));
                if (mode == Game.DUEL && tile == WATER) tile = ICE;
                if (mode == Game.BOSS && y <= 2 && x >= 6 && x <= 10) tile = ROAD;
                land[y * W + x] = tile;
            }
        }
        // 后续轮次只添加可破坏、可穿行的地形，保留跨图路线。
        for (int i = 0; i < n / 16 % 9; i++) {
            int cell = W + (n * 37 + i * 53) % (W * 10);
            if (land[cell] == ROAD) land[cell] = (i % 2 == 0 ? BRICK : TREE);
        }
        for (int x : new int[] {1, 8, 15}) land[W+x] = ROAD;
        land[11*W+2] = land[11*W+14] = BRICK;
        if (mode == Game.GUARD || mode == Game.FLAGS) {
            land[HOME] = CORE;
            if (mode == Game.GUARD) for (int p : WALL) land[p] = BRICK;
        }
        if (mode == Game.FLAGS) for (int p : Game.FLAG_CELLS) land[p] = ROAD;
        if (mode==Game.BOSS) {
            for (int y=0;y<=3;y++) for (int x=0;x<W;x++) land[y*W+x]=ROAD;
            for (int y=4;y<H;y++) for (int x:new int[]{3,4,12,13}) land[y*W+x]=ROAD;
        }
        if (mode==Game.TEAM || mode==Game.PAIR) {
            for (int y=0;y<4;y++) for (int x=0;x<W;x++) land[y*W+x]=ROAD;
            for (int x=0;x<W;x++) land[4*W+x]=(x==0||x==16)?ROAD:x%4==2?STEEL:BRICK;
            for (int y=5;y<12;y++) for(int x:new int[]{3,8,13})
                land[y*W+x]=y==7?BRICK:ROAD;
            for (int p:Game.FORTS) land[p]=CORE;
        }
        Arrays.fill(bricks, 15);
    }

    static int cell(float x, float y) {
        return Math.round(x) + W * Math.round(y);
    }

    static boolean inside(int x, int y) {
        return x >= 0 && x < W && y >= 0 && y < H;
    }

    boolean blocks(int p) {
        int t = land[p];
        return t == BRICK || t == STEEL || t == WATER || t == CORE;
    }

    void hit(int p, int direction, int power) {
        if (land[p] == STEEL && power < 3) return;
        int mask = direction == 0 ? 12 : direction == 1 ? 5 : direction == 2 ? 3 : 10;
        if ((bricks[p] & mask) == 0 || power >= 2) bricks[p] = 0;
        else bricks[p] &= ~mask;
        if (land[p] == STEEL || bricks[p] == 0) land[p] = ROAD;
    }
}
