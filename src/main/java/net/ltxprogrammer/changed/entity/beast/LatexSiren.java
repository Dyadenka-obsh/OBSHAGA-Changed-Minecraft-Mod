package net.ltxprogrammer.changed.entity.beast;

import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.SirenSingAbilityInstance;
import net.ltxprogrammer.changed.entity.Gender;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;

public class LatexSiren extends AbstractAquaticGenderedEntity {
   protected final SirenSingAbilityInstance sing = this.registerAbility(
      ability -> this.wantsToSing(),
      new SirenSingAbilityInstance((AbstractAbility<?>)ChangedAbilities.SIREN_SING.get(), IAbstractChangedEntity.forEntity(this))
   );

   public LatexSiren(EntityType<? extends LatexSiren> type, Level level) {
      super(type, level);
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

   public boolean wantsToSing() {
      if (this.getTarget() == null) {
         return false;
      } else {
         LivingEntity target = this.getTarget();
         return !target.isEyeInFluidType(Fluids.WATER.getFluidType());
      }
   }

   @Override
   public boolean wantsToSurface() {
      return this.wantsToSing();
   }

   @Override
   public boolean isVisuallySwimming() {
      return this.getUnderlyingPlayer() != null && this.getUnderlyingPlayer().isEyeInFluidType((FluidType)NeoForgeMod.WATER_TYPE.value())
         ? true
         : super.isVisuallySwimming();
   }

   @Override
   public Color3 getTransfurColor(TransfurCause cause) {
      return Color3.getColor("#969696");
   }

   @NotNull
   @Override
   public EntityShape getEntityShape() {
      return EntityShape.MER;
   }
}
