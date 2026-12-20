package com.bigsinger.tvtetris;

import static com.bigsinger.tvtetris.GameEngine.*;

/** 自制靶场。星标所在行消掉才算命中，普通行可留下。每关有一条已回放的落子路线。 */
final class TargetCourse {
    static final int STAR=9;
    private static final String[][] MAPS={
        {"#*##..####","####..##*#"},
        {"###.######","#*#.######","###.######","###.####*#"},
        {"#...##...#","#.##*###.#"},
        {"..###...##","..##*#.#*#"},
        {"#...#...##","##..*..###"},
        {"###...####","####.###*#","*.....####","#..##.##*#"},
        {"#..###...#","#..#*###.#","####.###*#","####.#####","####.#####","##*#.#####"},
        {"#...##...#","##.##*##.#","*#..##...#","##..##.#*#",
         "*####....#","#...#...##","##..*..###"}
    };
    private static final int[][] OPEN={{O},{I},{L,J},{O,T},{Z,S},{T,O,J},{O,J,I},{T,J,O,L,I,Z,S}};
    static int count(){return MAPS.length;}
    static void load(int stage,int[] board,int[] queue){
        java.util.Arrays.fill(board,0);
        String[] map=MAPS[stage-1];
        int i=board.length-map.length*10;
        for(String row:map)for(int j=0;j<10;j++){
            char cell=row.charAt(j);
            board[i++]=cell=='.'?0:cell=='*'?STAR:8;
        }
        // 把本题需要的块提到首袋前方，袋内仍然每种形状各出现一次。
        int[] opening=OPEN[stage-1];
        for(int a=0;a<opening.length;a++){
            int b=a;
            while(queue[b]!=opening[a])b++;
            queue[b]=queue[a];queue[a]=opening[a];
        }
    }
}
