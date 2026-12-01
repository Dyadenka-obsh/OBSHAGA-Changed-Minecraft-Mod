package net.ltxprogrammer.changed.entity.animation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Arrays;
import net.minecraft.util.StringRepresentable;

public enum AnimationCategory implements StringRepresentable {
    TRANSFUR("transfur"),
    IDLE("idle"),
    PROP("prop");

    private final String serialName;
    public static final Codec<AnimationCategory> CODEC = Codec.STRING
        .comapFlatMap(AnimationCategory::fromSerial, AnimationCategory::getSerializedName);

    AnimationCategory(String serialName) {
        this.serialName = serialName;
    }

    public static DataResult<AnimationCategory> fromSerial(String name) {
        return Arrays.stream(values())
            .filter(type -> type.serialName.equals(name))
            .findFirst()
            .map(DataResult::success)
            .orElseGet(() -> DataResult.error(() -> name + " is not a known AnimationCategory"));
    }

    @Override
    public String getSerializedName() {
        return this.serialName;
    }
}
