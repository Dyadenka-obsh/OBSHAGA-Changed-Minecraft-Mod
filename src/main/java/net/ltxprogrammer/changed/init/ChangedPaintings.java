package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.decoration.PaintingVariant;

public class ChangedPaintings {
   public static final ResourceKey<PaintingVariant> A_LAZY_FOX_ON_THE_PAPER = register("a_lazy_fox_on_the_paper");
   public static final ResourceKey<PaintingVariant> CREATION_OF_LIN = register("creation_of_lin");
   public static final ResourceKey<PaintingVariant> DARK_LATEX_MASK = register("dark_latex_mask");
   public static final ResourceKey<PaintingVariant> DR_K = register("dr_k");
   public static final ResourceKey<PaintingVariant> EARTH_AND_MOON = register("earth_and_moon");
   public static final ResourceKey<PaintingVariant> KADE_TAIL = register("kade_tail");
   public static final ResourceKey<PaintingVariant> PURO_DOODLE = register("puro_doodle");
   public static final ResourceKey<PaintingVariant> PURO_PLACE = register("puro_place");
   public static final ResourceKey<PaintingVariant> PURO_POINT = register("puro_point");
   public static final ResourceKey<PaintingVariant> PURO_PORTRAIT = register("puro_portrait");
   public static final ResourceKey<PaintingVariant> SHARKS_GAZE = register("sharks_gaze");
   public static final ResourceKey<PaintingVariant> TSC_BUILDING = register("thunder_science_building");

   private static ResourceKey<PaintingVariant> register(String name) {
      return ResourceKey.create(Registries.PAINTING_VARIANT, Changed.modResource(name));
   }
}
