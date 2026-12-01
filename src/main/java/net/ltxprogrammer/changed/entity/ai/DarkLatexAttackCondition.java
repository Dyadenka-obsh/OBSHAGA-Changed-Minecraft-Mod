package net.ltxprogrammer.changed.entity.ai;

import com.mojang.serialization.DataResult;
import java.util.Arrays;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum DarkLatexAttackCondition implements StringRepresentable {
    NEVER("never"),
    ALWAYS("always"),
    OWNER_IS_HOSTILE("owner_is_hostile");

    private final String serializedName;

    private DarkLatexAttackCondition(String serializedName) {
        this.serializedName = serializedName;
    }

    public String getSerializedName() {
        return this.serializedName;
    }

    public static DataResult<DarkLatexAttackCondition> fromSerial(String serializedName) {
        return Arrays.stream(values())
                .filter(value -> value.serializedName.equals(serializedName))
                .findAny()
                .<DataResult<DarkLatexAttackCondition>>map(DataResult::success)
                .orElse(DataResult.error(() -> "Invalid attack condition " + serializedName));
    }

    public DarkLatexAttackCondition cycle() {
        return this.ordinal() + 1 == values().length ? values()[0] : values()[this.ordinal() + 1];
    }

    public Component getDisplayText() {
        return Component.translatable("changed.tamed_dark_latex.attack_condition." + this.serializedName);
    }
}
