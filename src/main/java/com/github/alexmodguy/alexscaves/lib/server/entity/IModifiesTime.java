package com.github.alexmodguy.alexscaves.lib.server.entity;

import com.github.alexmodguy.alexscaves.lib.server.tick.modifier.TickRateModifier;

public interface IModifiesTime {

    boolean isTimeModificationValid(TickRateModifier modifier);

}
