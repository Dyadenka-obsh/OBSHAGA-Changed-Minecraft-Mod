package net.ltxprogrammer.changed.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import java.util.Arrays;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;

public enum TransfurCause implements StringRepresentable {
    @Deprecated
    ATTACK_REPLICATE_LEFT(
        "attack_replicate_left",
        LimbCoverTransition.COVER_START,
        TransfurCause::secondHalfLimb,
        LimbCoverTransition.COVER_FROM_LEFT_ARM,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_ATTACK,
        TransfurCause::firstLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondHalfLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb
    ),
    @Deprecated
    ATTACK_REPLICATE_RIGHT(
        "attack_replicate_right",
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_FROM_LEFT_ARM,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_ATTACK,
        TransfurCause::firstLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb
    ),
    GRAB_REPLICATE(
        "grab_replicate",
        LimbCoverTransition.COVER_START,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_ATTACK,
        TransfurCause::firstLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondLimb
    ),
    GRAB_ABSORB(
        "grab_absorb",
        LimbCoverTransition.COVER_START,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_ATTACK,
        TransfurCause::firstLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondLimb
    ),
    FOOT_HAZARD_LEFT(
        "foot_hazard_left",
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_FROM_LEFT_LEG,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_END,
        TransfurCause::firstLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondHalfLimb
    ),
    FOOT_HAZARD_RIGHT(
        "foot_hazard_right",
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_FROM_RIGHT_LEG,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondHalfLimb,
        LimbCoverTransition.COVER_END,
        TransfurCause::firstLimb
    ),
    WALL_HAZARD_LEFT(
        "wall_hazard_left",
        LimbCoverTransition.COVER_START,
        TransfurCause::secondHalfLimb,
        LimbCoverTransition.COVER_FROM_LEFT_ARM,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_END,
        TransfurCause::firstLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondHalfLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb
    ),
    WALL_HAZARD_RIGHT(
        "wall_hazard_right",
        LimbCoverTransition.COVER_START,
        TransfurCause::secondHalfLimb,
        LimbCoverTransition.COVER_FROM_RIGHT_ARM,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondHalfLimb,
        LimbCoverTransition.COVER_END,
        TransfurCause::firstLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb
    ),
    CEILING_HAZARD(
        "ceiling_hazard",
        LimbCoverTransition.COVER_END,
        TransfurCause::firstLimb,
        LimbCoverTransition.COVER_FROM_HEAD,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondHalfLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondHalfLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb
    ),
    WAIST_HAZARD(
        "waist_hazard",
        LimbCoverTransition.COVER_START,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_FROM_LEGS,
        TransfurCause::firstLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::firstLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::firstLimb
    ),
    FLOOR_HAZARD(
        "floor_hazard",
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_FROM_LEGS,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_END,
        TransfurCause::firstLimb,
        LimbCoverTransition.COVER_END,
        TransfurCause::firstLimb
    ),
    FACE_HAZARD(
        "face_hazard",
        LimbCoverTransition.COVER_ATTACK,
        TransfurCause::firstLimb,
        LimbCoverTransition.COVER_FROM_HEAD,
        TransfurCause::secondLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondHalfLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::secondHalfLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb,
        LimbCoverTransition.COVER_START,
        TransfurCause::thirdLimb
    ),
    CRYSTAL("crystal", FOOT_HAZARD_RIGHT),
    LATEX_PUDDLE("latex_puddle", FLOOR_HAZARD),
    LATEX_SYRINGE_FLOOR("latex_syringe_floor", FOOT_HAZARD_RIGHT),
    LATEX_WALL_SPLOTCH("latex_wall_splotch", WALL_HAZARD_RIGHT),
    SQUID_DOG_INKBALL("squid_dog_inkball", GRAB_REPLICATE),
    SYRINGE("syringe", ATTACK_REPLICATE_LEFT),
    SYRINGE_LEFT_HAND("syringe_left_hand", ATTACK_REPLICATE_RIGHT),
    PINK_SHORTS("pink_shorts", WAIST_HAZARD),
    BENIGN_SHORTS("benign_shorts", WAIST_HAZARD),
    WHITE_LATEX("white_latex", GRAB_REPLICATE),
    STASIS_CHAMBER("stasis_chamber", GRAB_REPLICATE, 30.0F),
    ATE_LATEX("ate_latex", FACE_HAZARD),
    LATEX_CONTAINER_FELL("latex_container_fell", CEILING_HAZARD);

    public static final TransfurCause DEFAULT = ATTACK_REPLICATE_LEFT;
    public static final Codec<TransfurCause> CODEC = Codec.STRING.comapFlatMap(TransfurCause::fromSerial, TransfurCause::getSerializedName);
    private final String serialName;
    private final LimbCoverTransition headTransition;
    private final LimbCoverTransition torsoTransition;
    private final LimbCoverTransition leftArmTransition;
    private final LimbCoverTransition rightArmTransition;
    private final LimbCoverTransition leftLegTransition;
    private final LimbCoverTransition rightLegTransition;
    private final Float2FloatFunction headTiming;
    private final Float2FloatFunction torsoTiming;
    private final Float2FloatFunction leftArmTiming;
    private final Float2FloatFunction rightArmTiming;
    private final Float2FloatFunction leftLegTiming;
    private final Float2FloatFunction rightLegTiming;
    @Nullable
    private final TransfurCause inherits;
    private final float duration;

    @Override
    public String getSerializedName() {
        return this.serialName;
    }

    public static DataResult<TransfurCause> fromSerial(String name) {
        return Arrays.stream(values())
            .filter(type -> type.serialName.equals(name))
            .findFirst()
            .map(DataResult::success)
            .orElseGet(() -> DataResult.error(() -> name + " is not a valid cause"));
    }

    private static float firstLimb(float totalProgress) {
        return Mth.clamp(Mth.map(totalProgress, 0.0F, 0.33333F, 0.0F, 1.0F), 0.0F, 1.0F);
    }

    private static float secondLimb(float totalProgress) {
        return Mth.clamp(Mth.map(totalProgress, 0.33333F, 0.66667F, 0.0F, 1.0F), 0.0F, 1.0F);
    }

    private static float secondHalfLimb(float totalProgress) {
        return Mth.clamp(Mth.map(totalProgress, 0.5F, 0.83333F, 0.0F, 1.0F), 0.0F, 1.0F);
    }

    private static float thirdLimb(float totalProgress) {
        return Mth.clamp(Mth.map(totalProgress, 0.66667F, 1.0F, 0.0F, 1.0F), 0.0F, 1.0F);
    }

    TransfurCause(String serialName, TransfurCause inherit) {
        this(serialName, inherit, 6.0F);
    }

    TransfurCause(String serialName, TransfurCause inherit, float duration) {
        this.serialName = serialName;
        this.headTiming = inherit.headTiming;
        this.torsoTiming = inherit.torsoTiming;
        this.leftArmTiming = inherit.leftArmTiming;
        this.rightArmTiming = inherit.rightArmTiming;
        this.leftLegTiming = inherit.leftLegTiming;
        this.rightLegTiming = inherit.rightLegTiming;
        this.headTransition = inherit.headTransition;
        this.torsoTransition = inherit.torsoTransition;
        this.leftArmTransition = inherit.leftArmTransition;
        this.rightArmTransition = inherit.rightArmTransition;
        this.leftLegTransition = inherit.leftLegTransition;
        this.rightLegTransition = inherit.rightLegTransition;
        this.inherits = inherit;
        this.duration = duration;
    }

    TransfurCause(
        String serialName,
        LimbCoverTransition headTransition,
        Float2FloatFunction headTiming,
        LimbCoverTransition torsoTransition,
        Float2FloatFunction torsoTiming,
        LimbCoverTransition leftArmTransition,
        Float2FloatFunction leftArmTiming,
        LimbCoverTransition rightArmTransition,
        Float2FloatFunction rightArmTiming,
        LimbCoverTransition leftLegTransition,
        Float2FloatFunction leftLegTiming,
        LimbCoverTransition rightLegTransition,
        Float2FloatFunction rightLegTiming
    ) {
        this(
            serialName,
            headTransition,
            headTiming,
            torsoTransition,
            torsoTiming,
            leftArmTransition,
            leftArmTiming,
            rightArmTransition,
            rightArmTiming,
            leftLegTransition,
            leftLegTiming,
            rightLegTransition,
            rightLegTiming,
            6.0F
        );
    }

    TransfurCause(
        String serialName,
        LimbCoverTransition headTransition,
        Float2FloatFunction headTiming,
        LimbCoverTransition torsoTransition,
        Float2FloatFunction torsoTiming,
        LimbCoverTransition leftArmTransition,
        Float2FloatFunction leftArmTiming,
        LimbCoverTransition rightArmTransition,
        Float2FloatFunction rightArmTiming,
        LimbCoverTransition leftLegTransition,
        Float2FloatFunction leftLegTiming,
        LimbCoverTransition rightLegTransition,
        Float2FloatFunction rightLegTiming,
        float duration
    ) {
        this.serialName = serialName;
        this.headTiming = headTiming;
        this.torsoTiming = torsoTiming;
        this.leftArmTiming = leftArmTiming;
        this.rightArmTiming = rightArmTiming;
        this.leftLegTiming = leftLegTiming;
        this.rightLegTiming = rightLegTiming;
        this.headTransition = headTransition;
        this.torsoTransition = torsoTransition;
        this.leftArmTransition = leftArmTransition;
        this.rightArmTransition = rightArmTransition;
        this.leftLegTransition = leftLegTransition;
        this.rightLegTransition = rightLegTransition;
        this.inherits = null;
        this.duration = duration;
    }

    public Optional<TransfurCause> getParent() {
        return Optional.ofNullable(this.inherits);
    }

    public float getHeadProgress(float totalProgress) {
        return this.headTiming.get(totalProgress);
    }

    public float getTorsoProgress(float totalProgress) {
        return this.torsoTiming.get(totalProgress);
    }

    public float getLeftArmProgress(float totalProgress) {
        return this.leftArmTiming.get(totalProgress);
    }

    public float getRightArmProgress(float totalProgress) {
        return this.rightArmTiming.get(totalProgress);
    }

    public float getLeftLegProgress(float totalProgress) {
        return this.leftLegTiming.get(totalProgress);
    }

    public float getRightLegProgress(float totalProgress) {
        return this.rightLegTiming.get(totalProgress);
    }

    public LimbCoverTransition getHeadTransition() {
        return this.headTransition;
    }

    public LimbCoverTransition getTorsoTransition() {
        return this.torsoTransition;
    }

    public LimbCoverTransition getLeftArmTransition() {
        return this.leftArmTransition;
    }

    public LimbCoverTransition getRightArmTransition() {
        return this.rightArmTransition;
    }

    public LimbCoverTransition getLeftLegTransition() {
        return this.leftLegTransition;
    }

    public LimbCoverTransition getRightLegTransition() {
        return this.rightLegTransition;
    }

    public float getDuration() {
        return this.duration;
    }
}
