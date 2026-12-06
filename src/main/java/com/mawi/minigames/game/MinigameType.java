package com.mawi.minigames.game;

import java.util.Locale;

public enum MinigameType {
    RED_LIGHT_GREEN_LIGHT,
    MUSICAL_CHAIRS,
    TNT_RUN,
    TNT_TAG,
    BLOCK_PARTY;

    public static MinigameType fromInput(String input) {
        return valueOf(input.trim().toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_'));
    }
}
