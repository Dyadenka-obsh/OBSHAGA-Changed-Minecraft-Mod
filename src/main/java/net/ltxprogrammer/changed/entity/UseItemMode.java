package net.ltxprogrammer.changed.entity;

import net.minecraft.world.InteractionHand;

public enum UseItemMode {
    NORMAL(true, true, true, true, true),
    MOUTH(true, true, false, true, true),
    NONE(false, false, false, false, false);

    public final boolean showHotbar;
    public final boolean holdMainHand;
    public final boolean holdOffHand;
    public final boolean interactWithBlocks;
    public final boolean breakBlocks;

    UseItemMode(boolean showHotbar, boolean holdMainHand, boolean holdOffHand, boolean interactWithBlocks, boolean breakBlocks) {
        this.showHotbar = showHotbar;
        this.holdMainHand = holdMainHand;
        this.holdOffHand = holdOffHand;
        this.interactWithBlocks = interactWithBlocks;
        this.breakBlocks = breakBlocks;
    }

    public boolean canUseHand(InteractionHand hand) {
        return switch (hand) {
            case MAIN_HAND -> this.holdMainHand;
            case OFF_HAND -> this.holdOffHand;
        };
    }
}
