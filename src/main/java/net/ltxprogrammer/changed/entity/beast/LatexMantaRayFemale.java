package net.ltxprogrammer.changed.entity.beast;

import net.ltxprogrammer.changed.entity.Gender;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;

public class LatexMantaRayFemale extends AbstractLatexMantaRay {
   public LatexMantaRayFemale(EntityType<? extends LatexMantaRayFemale> p_19870_, Level p_19871_) {
      super(p_19870_, p_19871_);
   }

   @Override
   protected void setAttributes(AttributeMap attributes) {
      super.setAttributes(attributes);
      attributes.getInstance(Attributes.MOVEMENT_SPEED).setBaseValue(0.34);
      attributes.getInstance(NeoForgeMod.SWIM_SPEED).setBaseValue(5.58);
      attributes.getInstance(Attributes.MAX_HEALTH).setBaseValue(28.0);
   }

   @Override
   public Gender getGender() {
      return Gender.FEMALE;
   }

   @Override
   public TransfurMode getTransfurMode() {
      return TransfurMode.ABSORPTION;
   }

   @Override
   public boolean isVisuallySwimming() {
      return this.getUnderlyingPlayer() != null && this.getUnderlyingPlayer().isEyeInFluidType((FluidType)NeoForgeMod.WATER_TYPE.value())
         ? true
         : super.isVisuallySwimming();
   }

   @Override
   public Color3 getTransfurColor(TransfurCause cause) {
      return Color3.getColor("#d2d9e1");
   }

   @NotNull
   @Override
   public EntityShape getEntityShape() {
      return EntityShape.MER;
   }
}
