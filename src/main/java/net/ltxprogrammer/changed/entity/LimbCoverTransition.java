package net.ltxprogrammer.changed.entity;

import com.mojang.serialization.Codec;
import net.ltxprogrammer.changed.Changed;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public enum LimbCoverTransition {
    INSTANT(Changed.modResource("instant")),
    FADE(Changed.modResource("fade")),
    COVER_START(Changed.modResource("cover_start"), true, false, true, true),
    COVER_END(Changed.modResource("cover_end"), true, false, true, true),
    COVER_ATTACK(Changed.modResource("cover_attack"), true, true, true, true),
    COVER_FROM_HEAD(Changed.modResource("cover_from_head"), false, true, false, false),
    COVER_FROM_LEFT_ARM(Changed.modResource("cover_from_left_arm"), false, true, false, false),
    COVER_FROM_RIGHT_ARM(Changed.modResource("cover_from_right_arm"), false, true, false, false),
    COVER_FROM_LEFT_LEG(Changed.modResource("cover_from_left_leg"), false, true, false, false),
    COVER_FROM_RIGHT_LEG(Changed.modResource("cover_from_right_leg"), false, true, false, false),
    COVER_FROM_ARMS(Changed.modResource("cover_from_arms"), false, true, false, false),
    COVER_FROM_LEGS(Changed.modResource("cover_from_legs"), false, true, false, false);

    public static final Codec<LimbCoverTransition> CODEC = ResourceLocation.CODEC
        .xmap(LimbCoverTransition::getFromTransition, LimbCoverTransition::getTransition);
    public static final ResourceLocation FULL_COVER = Changed.modResource("textures/models/latex_cover/full.png");
    public static final ResourceLocation LATEX_CUBE = Changed.modResource("textures/models/latex_cover/latex_cube.png");
    private static final int FRAME_COUNT = 8;
    private final ResourceLocation transition;
    private final boolean validForHead;
    private final boolean validForTorso;
    private final boolean validForArm;
    private final boolean validForLeg;

    LimbCoverTransition(ResourceLocation transition) {
        this(transition, true, true, true, true);
    }

    LimbCoverTransition(ResourceLocation transition, boolean validForHead, boolean validForTorso, boolean validForArm, boolean validForLeg) {
        this.transition = transition;
        this.validForArm = validForArm;
        this.validForTorso = validForTorso;
        this.validForHead = validForHead;
        this.validForLeg = validForLeg;
    }

    public ResourceLocation getTransition() {
        return this.transition;
    }

    public static LimbCoverTransition getFromTransition(ResourceLocation transition) {
        for (LimbCoverTransition t : values()) {
            if (t.transition.equals(transition)) {
                return t;
            }
        }
        return null;
    }

    public boolean isValidForHead() {
        return this.validForHead;
    }

    public boolean isValidForTorso() {
        return this.validForTorso;
    }

    public boolean isValidForArm() {
        return this.validForArm;
    }

    public boolean isValidForLeg() {
        return this.validForLeg;
    }

    public ResourceLocation getTextureForProgress(float progress) {
        if (progress >= 1.0F || this == INSTANT || this == FADE) {
            return FULL_COVER;
        }
        int index = Mth.floor(progress * 8.0F);
        return ResourceLocation.fromNamespaceAndPath(
            this.transition.getNamespace(), "textures/models/latex_cover/" + this.transition.getPath() + "/" + index + ".png"
        );
    }

    public float getAlphaForProgress(float progress) {
        return this == FADE ? progress : 1.0F;
    }
}
