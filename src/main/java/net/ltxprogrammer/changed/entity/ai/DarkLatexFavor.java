package net.ltxprogrammer.changed.entity.ai;

import com.mojang.serialization.DataResult;
import java.util.Arrays;
import net.minecraft.util.StringRepresentable;

public enum DarkLatexFavor implements StringRepresentable {
    NONE("none"),
    FISHING("fishing"),
    CAVING("caving"),
    SUIT_OWNER("suit_owner");

    private final String serializedName;

    DarkLatexFavor(String serializedName) {
        this.serializedName = serializedName;
    }

    @Override
    public String getSerializedName() {
        return this.serializedName;
    }

    public static DataResult<DarkLatexFavor> fromSerial(String serializedName) {
        return Arrays.stream(values())
            .filter(value -> value.serializedName.equals(serializedName))
            .findAny()
            .map(DataResult::success)
            .orElse(DataResult.error(() -> "Invalid favor " + serializedName));
    }
}
