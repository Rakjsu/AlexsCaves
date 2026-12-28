package com.github.alexmodguy.alexscaves.lib.server.world;

public interface ModifiableTickRateServer {

    void setGlobalTickLengthMs(long msPerTick);

    long getMasterMs();

    default void resetGlobalTickLengthMs(){
        setGlobalTickLengthMs(-1);
    }
}
