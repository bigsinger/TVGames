package com.bigsinger.tvrift;

public final class MainActivity extends com.bigsinger.arcade.PlayActivity {
    @Override public Play create(){return new Play();}
    private static final int[] CLIPS={
        R.raw.tvrift_tick,R.raw.tvrift_shot,R.raw.tvrift_impact,R.raw.tvrift_blast,
        R.raw.tvrift_pickup,R.raw.tvrift_hurt,R.raw.tvrift_lost,R.raw.tvrift_win,
        R.raw.tvrift_cannon,R.raw.tvrift_leap,R.raw.tvrift_start,R.raw.tvrift_pause
    };
    private static final float[] VOLUME={.21f,.15f,.21f,.45f,.40f,.43f,.48f,.43f,.28f,.23f,.37f,.27f};
    @Override public int[] soundBank(){return CLIPS;}
    @Override public float soundGain(int effect){return VOLUME[effect];}
}
