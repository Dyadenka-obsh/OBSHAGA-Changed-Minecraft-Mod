package net.ltxprogrammer.changed.util;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public record Color3(float red, float green, float blue) {
   public static final Codec<Color3> CODEC = Codec.INT.xmap(Color3::fromInt, Color3::toInt);
   public static final Map<String, Color3> NAMED_COLORS = new HashMap<>();
   public static final Color3 WHITE = named("white", 1.0F, 1.0F, 1.0F);
   public static final Color3 BLACK = named("black", 0.0F, 0.0F, 0.0F);
   public static final Color3 GRAY = named("gray", 0.588F, 0.588F, 0.588F);
   public static final Color3 DARK = named("dark", 0.224F, 0.224F, 0.224F);
   public static final Color3 BROWN = named("brown", 0.365F, 0.278F, 0.263F);
   public static final Color3 BLUE = named("blue", 0.318F, 0.396F, 0.616F);
   public static final Color3 SILVER = named("silver", 0.584F, 0.612F, 0.647F);
   public static final Color3 YELLOW = named("yellow", 1.0F, 0.824F, 0.004F);
   public static final Color3 GREEN = named("green", 0.749F, 0.949F, 0.596F);
   public static final Color3 TSC_BLUE = named("tsc_blue", 0.31F, 0.76F, 1.0F);

   public int toInt() {
      return (int)(this.red * 255.0F) << 16 | (int)(this.green * 255.0F) << 8 | (int)(this.blue * 255.0F) << 0;
   }

   public static Color3 named(String name, float red, float green, float blue) {
      Color3 color3 = new Color3(red, green, blue);
      NAMED_COLORS.put(name, color3);
      return color3;
   }

   public static Color3 fromInt(int num) {
      return new Color3((float)((num & 0xFF0000) >> 16) / 255.0F, (float)((num & 0xFF00) >> 8) / 255.0F, (float)((num & 0xFF) >> 0) / 255.0F);
   }

   @Nullable
   public static Color3 parseHex(String tag) {
      if (tag.length() > 0) {
         if (tag.charAt(0) == '#') {
            tag = tag.substring(1);
         }

         try {
            return fromInt(Integer.parseInt(tag, 16));
         } catch (Exception var2) {
         }
      }

      return null;
   }

   public String toHexCode() {
      StringBuilder s = new StringBuilder(Integer.toString(this.toInt(), 16).toUpperCase());

      while (s.length() < 6) {
         s.insert(0, "0");
      }

      return "#" + s;
   }

   public static Color3 getColor(String color) {
      return NAMED_COLORS.computeIfAbsent(color.toLowerCase(), Color3::parseHex);
   }

   public float brightness() {
      return 0.2126F * this.red + 0.7152F * this.green + 0.0722F * this.blue;
   }

   public Color3 add(float v) {
      return new Color3(this.red + v, this.green + v, this.blue + v);
   }

   public Color3 mul(float v) {
      return new Color3(this.red * v, this.green * v, this.blue * v);
   }

   public Color3 clamp() {
      return this.clamp(0.0F, 1.0F);
   }

   public Color3 clamp(float min, float max) {
      return new Color3(Mth.clamp(this.red, min, max), Mth.clamp(this.green, min, max), Mth.clamp(this.blue, min, max));
   }

   public float dot(Color3 color) {
      return this.red * color.red + this.green * color.green + this.blue * color.blue;
   }

   public Color3 lerp(float v, Color3 other) {
      return new Color3(Mth.lerp(v, this.red, other.red), Mth.lerp(v, this.green, other.green), Mth.lerp(v, this.blue, other.blue));
   }
}
