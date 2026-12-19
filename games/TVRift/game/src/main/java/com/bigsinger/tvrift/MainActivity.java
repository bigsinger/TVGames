package com.bigsinger.tvrift;

public final class MainActivity extends com.bigsinger.arcade.PlayActivity {
    @Override public Play create(){return new Play();}
    private static final int[] CLIPS={
        R.raw.tvrift_tick,R.raw.tvrift_shot,R.raw.tvrift_impact,R.raw.tvrift_blast,
        R.raw.tvrift_pickup,R.raw.tvrift_hurt,R.raw.tvrift_lost,R.raw.tvrift_win,
        R.raw.tvrift_cannon,R.raw.tvrift_leap,R.raw.tvrift_start,R.raw.tvrift_pause,
        R.raw.tvrift_rocket,R.raw.tvrift_laser,R.raw.tvrift_spread,R.raw.tvrift_break,
        R.raw.tvrift_rescue,R.raw.tvrift_board,R.raw.tvrift_slide,R.raw.tvrift_land,
        R.raw.tvrift_shell,R.raw.tvrift_siren,R.raw.tvrift_burst,R.raw.tvrift_march,R.raw.tvrift_siege
    };
    private static final float[] VOLUME={
        .20f,.19f,.15f,.39f,.36f,.40f,.48f,.43f,.25f,.22f,.36f,.27f,
        .26f,.19f,.25f,.31f,.46f,.41f,.22f,.18f,.44f,.33f,.13f,.145f,.15f};
    @Override public int[] soundBank(){return CLIPS;}
    @Override public float soundGain(int effect){return VOLUME[effect];}
}
