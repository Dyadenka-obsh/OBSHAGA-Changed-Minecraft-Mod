package net.ltxprogrammer.changed.entity;

import java.util.List;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class BasicPlayerInfo {
    private Color3 hairColor = new Color3(0.36F, 0.28F, 0.26F);
    private Color3 irisLeftColor = new Color3(0.0F, 0.5F, 1.0F);
    private Color3 irisRightColor = new Color3(0.0F, 0.5F, 1.0F);
    private Color3 scleraColor = Color3.WHITE;
    private boolean overrideIrisOnDarkLatex = false;
    private EyeStyle eyeStyle = EyeStyle.V2;
    private boolean overrideOthersToMatchStyle = false;
    private float size = 1.0F;

    public static final List<Color3> HAIR_COLORS = List.of(
        new Color3(0.98F, 0.85F, 0.48F),
        new Color3(0.77F, 0.49F, 0.28F),
        new Color3(0.36F, 0.28F, 0.26F),
        new Color3(0.39F, 0.4F, 0.4F),
        new Color3(0.63F, 0.26F, 0.15F),
        new Color3(0.53F, 0.22F, 0.26F),
        new Color3(0.08F, 0.08F, 0.08F),
        new Color3(0.15F, 0.15F, 0.15F)
    );

    public static final List<Color3> IRIS_COLORS = List.of(
        new Color3(0.0F, 0.5F, 1.0F),
        new Color3(0.42F, 0.63F, 0.76F),
        new Color3(0.47F, 0.54F, 0.95F),
        new Color3(0.0F, 1.0F, 0.25F),
        new Color3(0.44F, 0.85F, 0.0F),
        new Color3(0.14F, 0.9F, 0.64F),
        new Color3(0.12F, 0.74F, 0.74F),
        new Color3(0.38F, 0.22F, 0.14F),
        new Color3(0.64F, 0.7F, 0.54F),
        new Color3(1.0F, 0.76F, 0.0F),
        new Color3(1.0F, 0.92F, 0.01F),
        new Color3(1.0F, 0.63F, 0.0F),
        new Color3(0.82F, 0.31F, 0.16F),
        new Color3(0.85F, 0.0F, 1.0F),
        new Color3(1.0F, 0.0F, 0.4F),
        new Color3(1.0F, 0.15F, 0.0F),
        new Color3(0.88F, 0.07F, 0.0F),
        new Color3(0.75F, 0.55F, 0.9F)
    );

    public static float getSizeMinimum(LivingEntity entity) {
        try {
            return EntityUtil.maybeGetUnderlying(entity) instanceof Player
                ? (float) Math.min(Changed.config.server.bpiSizeMinimum.get(), Changed.config.server.bpiSizeMaximum.get())
                : (float) Math.min(Changed.config.server.bpiSizeMinimumNPC.get(), Changed.config.server.bpiSizeMaximumNPC.get());
        } catch (Exception e) {
            return 0.95F;
        }
    }

    public static float getSizeMaximum(LivingEntity entity) {
        try {
            return EntityUtil.maybeGetUnderlying(entity) instanceof Player
                ? (float) Math.max(Changed.config.server.bpiSizeMinimum.get(), Changed.config.server.bpiSizeMaximum.get())
                : (float) Math.max(Changed.config.server.bpiSizeMinimumNPC.get(), Changed.config.server.bpiSizeMaximumNPC.get());
        } catch (Exception e) {
            return 1.05F;
        }
    }

    public BasicPlayerInfo() {
    }

    public BasicPlayerInfo(CompoundTag tag) {
        this.load(tag);
    }

    public static BasicPlayerInfo random(RandomSource random, LivingEntity entity) {
        BasicPlayerInfo info = new BasicPlayerInfo();
        info.hairColor = Util.getRandom(HAIR_COLORS, random);
        info.irisLeftColor = Util.getRandom(IRIS_COLORS, random);
        info.irisRightColor = random.nextFloat() > 0.05F ? info.irisLeftColor : Util.getRandom(IRIS_COLORS, random);
        info.eyeStyle = Util.getRandom(EyeStyle.values(), random);
        info.overrideOthersToMatchStyle = false;
        float min = getSizeMinimum(entity);
        float max = getSizeMaximum(entity);
        info.size = random.nextFloat() * (max - min) + min;
        return info;
    }

    public void setHairColor(Color3 hairColor) {
        this.hairColor = hairColor;
    }

    public void setLeftIrisColor(Color3 irisColor) {
        this.irisLeftColor = irisColor;
    }

    public void setRightIrisColor(Color3 irisColor) {
        this.irisRightColor = irisColor;
    }

    public void setScleraColor(Color3 scleraColor) {
        this.scleraColor = scleraColor;
    }

    public void setOverrideIrisOnDarkLatex(boolean overrideIrisOnDarkLatex) {
        this.overrideIrisOnDarkLatex = overrideIrisOnDarkLatex;
    }

    public void setOverrideOthersToMatchStyle(boolean overrideOthersToMatchStyle) {
        this.overrideOthersToMatchStyle = overrideOthersToMatchStyle;
    }

    public void setEyeStyle(EyeStyle eyeStyle) {
        this.eyeStyle = eyeStyle;
    }

    public void setSize(float size) {
        this.size = size;
    }

    public Color3 getHairColor() {
        return this.hairColor;
    }

    public Color3 getLeftIrisColor() {
        return this.irisLeftColor;
    }

    public Color3 getRightIrisColor() {
        return this.irisRightColor;
    }

    public Color3 getScleraColor() {
        return this.scleraColor;
    }

    public boolean isOverrideIrisOnDarkLatex() {
        return this.overrideIrisOnDarkLatex;
    }

    public boolean isOverrideOthersToMatchStyle() {
        return this.overrideOthersToMatchStyle;
    }

    public EyeStyle getEyeStyle() {
        return this.eyeStyle;
    }

    public float getSize(LivingEntity entity) {
        return Mth.clamp(this.size, getSizeMinimum(entity), getSizeMaximum(entity));
    }

    public double getSizeValueForConfiguration(LivingEntity entity) {
        float min = getSizeMinimum(entity);
        float max = getSizeMaximum(entity);
        return (this.size - min) / (max - min);
    }

    public void copyFrom(BasicPlayerInfo other) {
        CompoundTag tag = new CompoundTag();
        other.save(tag);
        this.load(tag);
    }

    public void save(CompoundTag tag) {
        tag.putInt("hair", this.hairColor.toInt());
        tag.putInt("irisLeft", this.irisLeftColor.toInt());
        tag.putInt("irisRight", this.irisRightColor.toInt());
        tag.putInt("sclera", this.scleraColor.toInt());
        tag.putBoolean("overrideIrisOnDarkLatex", this.overrideIrisOnDarkLatex);
        tag.putInt("eyeStyle", this.eyeStyle.ordinal());
        tag.putBoolean("overrideOthersToMatchStyle", this.overrideOthersToMatchStyle);
        tag.putFloat("scale", this.size);
    }

    public void load(CompoundTag tag) {
        this.hairColor = Color3.fromInt(tag.getInt("hair"));
        if (tag.contains("iris")) {
            this.irisLeftColor = Color3.fromInt(tag.getInt("iris"));
            this.irisRightColor = this.irisLeftColor;
        } else {
            this.irisLeftColor = Color3.fromInt(tag.getInt("irisLeft"));
            this.irisRightColor = Color3.fromInt(tag.getInt("irisRight"));
        }

        this.scleraColor = Color3.fromInt(tag.getInt("sclera"));
        this.overrideIrisOnDarkLatex = tag.getBoolean("overrideIrisOnDarkLatex");
        int styleOrd = tag.getInt("eyeStyle");
        EyeStyle[] styles = EyeStyle.values();
        this.eyeStyle = styleOrd >= 0 && styleOrd < styles.length ? styles[styleOrd] : EyeStyle.V2;
        this.overrideOthersToMatchStyle = tag.getBoolean("overrideOthersToMatchStyle");
        if (tag.contains("scale")) {
            this.size = tag.getFloat("scale");
        }

        if (Float.isNaN(this.size) || Float.isInfinite(this.size)) {
            this.size = 1.0F;
        }
    }
}
