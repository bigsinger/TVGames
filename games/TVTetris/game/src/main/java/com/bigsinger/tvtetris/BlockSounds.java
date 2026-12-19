package com.bigsinger.tvtetris;

/** 新旧棋盘共享同一套短音与响度。四种消行提示按行数分别使用。 */
final class BlockSounds {
    static final int[] CLIPS={
        R.raw.blocks_shift, R.raw.blocks_turn, R.raw.blocks_lock, R.raw.blocks_lock,
        R.raw.blocks_one, R.raw.blocks_two, R.raw.blocks_finish, R.raw.blocks_win,
        R.raw.blocks_four, R.raw.blocks_three, R.raw.blocks_start, R.raw.blocks_pause
    };
    static final float[] GAIN={.19f,.27f,.48f,.26f,.42f,.42f,.38f,.40f,.43f,.42f,.32f,.25f};
    private BlockSounds(){}
}
