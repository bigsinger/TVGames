package com.bigsinger.tvtetris;

import android.content.Context;
import android.media.AudioManager;
import android.media.SoundPool;

/** 原版棋盘的声音也按新版音效表播放，消行和落地不会同时叠响。 */
final class GameSoundManager {
    private final int[] samples = new int[BlockSounds.CLIPS.length];
    private SoundPool pool;
    final boolean muted;
    private int played;

    @SuppressWarnings("deprecation")
    GameSoundManager(Context context) {
        // 每次从模式页进入原版时读取同一份音效开关。原版棋盘与排行榜仍独立保存。
        muted = context.getSharedPreferences(new Play().storage(), Context.MODE_PRIVATE)
                .getBoolean("mute", false);
        if (muted) return;
        try {
            pool = new SoundPool(4, AudioManager.STREAM_MUSIC, 0);
            for (int i=0; i<samples.length; i++) samples[i]=pool.load(context,BlockSounds.CLIPS[i],1);
        } catch (RuntimeException ignored) {
            release();
        }
    }
    int played() { return played; }
    void rotate() { play(1); }
    void start() { play(10); }
    void pause() { play(11); }
    void finish() { play(6); }
    void playPieceLand() { play(2); }
    void playLineClear(int rows) {
        if (rows>0 && rows<=4) play(rows==1?4:rows==2?5:rows==3?9:8);
    }
    void release() {
        if (pool!=null) { pool.release(); pool=null; }
    }
    private void play(int id) {
        if (pool==null || samples[id]==0) return;
        float volume=BlockSounds.GAIN[id];
        if (pool.play(samples[id],volume,volume,1,0,1f) != 0) played++;
    }
}
