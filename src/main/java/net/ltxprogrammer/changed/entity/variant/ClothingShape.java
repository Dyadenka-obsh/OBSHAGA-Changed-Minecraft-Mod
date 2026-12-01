package net.ltxprogrammer.changed.entity.variant;

import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.armortrim.ArmorTrim;

public abstract class ClothingShape {
    public enum Feet implements StringRepresentable {
        NONE("none", null, false),
        BIPEDAL("bipedal", null, false),
        QUADRUPEDAL("quadrupedal", "quadrupedal_armor", false),
        TAIL("tail", "abdomen_armor", true);

        public static final ClothingShape.Feet DEFAULT = BIPEDAL;
        private final String serialName;
        private final BiFunction<ArmorTrim, Holder<ArmorMaterial>, ResourceLocation> trimTexture;

        Feet(String serialName, String trimPrefix, boolean innerArmorModel) {
            this.serialName = serialName;
            this.trimTexture = trimPrefix == null
                ? null
                : Util.memoize(
                    (trim, material) -> (innerArmorModel ? trim.innerTexture(material) : trim.outerTexture(material))
                        .withPath(original -> original.replace("armor", trimPrefix))
                );
        }

        @Override
        public String getSerializedName() {
            return this.serialName;
        }

        @Nullable
        public ResourceLocation getEmptyArmorSlot() {
            return this != NONE && this != BIPEDAL ? Changed.modResource("item/empty_armor_slot_" + this.serialName + "_feet") : null;
        }

        @Nullable
        public ResourceLocation getTrimTexture(ArmorTrim trim, Holder<ArmorMaterial> material) {
            return this.trimTexture == null ? null : this.trimTexture.apply(trim, material);
        }
    }

    public enum Head implements StringRepresentable {
        NONE("none", null, false),
        ANTHRO("anthro", null, false);

        public static final ClothingShape.Head DEFAULT = ANTHRO;
        private final String serialName;
        private final BiFunction<ArmorTrim, Holder<ArmorMaterial>, ResourceLocation> trimTexture;

        Head(String serialName, String trimPrefix, boolean innerArmorModel) {
            this.serialName = serialName;
            this.trimTexture = trimPrefix == null
                ? null
                : Util.memoize(
                    (trim, material) -> (innerArmorModel ? trim.innerTexture(material) : trim.outerTexture(material))
                        .withPath(original -> original.replace("armor", trimPrefix))
                );
        }

        @Override
        public String getSerializedName() {
            return this.serialName;
        }

        @Nullable
        public ResourceLocation getEmptyArmorSlot() {
            return this != NONE && this != ANTHRO ? Changed.modResource("item/empty_armor_slot_" + this.serialName + "_head") : null;
        }

        @Nullable
        public ResourceLocation getTrimTexture(ArmorTrim trim, Holder<ArmorMaterial> material) {
            return this.trimTexture == null ? null : this.trimTexture.apply(trim, material);
        }
    }

    public enum Legs implements StringRepresentable {
        NONE("none", null, true),
        BIPEDAL("bipedal", null, true),
        QUADRUPEDAL("quadrupedal", "quadrupedal_armor", true),
        TAIL("tail", "abdomen_armor", false);

        public static final ClothingShape.Legs DEFAULT = BIPEDAL;
        private final String serialName;
        private final BiFunction<ArmorTrim, Holder<ArmorMaterial>, ResourceLocation> trimTexture;

        Legs(String serialName, String trimPrefix, boolean innerArmorModel) {
            this.serialName = serialName;
            this.trimTexture = trimPrefix == null
                ? null
                : Util.memoize(
                    (trim, material) -> (innerArmorModel ? trim.innerTexture(material) : trim.outerTexture(material))
                        .withPath(original -> original.replace("armor", trimPrefix))
                );
        }

        @Override
        public String getSerializedName() {
            return this.serialName;
        }

        @Nullable
        public ResourceLocation getEmptyArmorSlot() {
            return this != NONE && this != BIPEDAL ? Changed.modResource("item/empty_armor_slot_" + this.serialName + "_legs") : null;
        }

        @Nullable
        public ResourceLocation getTrimTexture(ArmorTrim trim, Holder<ArmorMaterial> material) {
            return this.trimTexture == null ? null : this.trimTexture.apply(trim, material);
        }
    }

    public enum Torso implements StringRepresentable {
        NONE("none", null, false),
        ANTHRO("anthro", null, false);

        public static final ClothingShape.Torso DEFAULT = ANTHRO;
        private final String serialName;
        private final BiFunction<ArmorTrim, Holder<ArmorMaterial>, ResourceLocation> trimTexture;

        Torso(String serialName, String trimPrefix, boolean innerArmorModel) {
            this.serialName = serialName;
            this.trimTexture = trimPrefix == null
                ? null
                : Util.memoize(
                    (trim, material) -> (innerArmorModel ? trim.innerTexture(material) : trim.outerTexture(material))
                        .withPath(original -> original.replace("armor", trimPrefix))
                );
        }

        @Override
        public String getSerializedName() {
            return this.serialName;
        }

        @Nullable
        public ResourceLocation getEmptyArmorSlot() {
            return this != NONE && this != ANTHRO ? Changed.modResource("item/empty_armor_slot_" + this.serialName + "_torso") : null;
        }

        @Nullable
        public ResourceLocation getTrimTexture(ArmorTrim trim, Holder<ArmorMaterial> material) {
            return this.trimTexture == null ? null : this.trimTexture.apply(trim, material);
        }
    }
}
