package net.ltxprogrammer.changed.entity.beast;

import net.ltxprogrammer.changed.entity.AttributePresets;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LatexGnollTaur extends WhiteLatexKnight implements LatexTaur<LatexGnollTaur> {
   public LatexGnollTaur(EntityType<? extends LatexGnollTaur> p_19870_, Level p_19871_) {
      super(p_19870_, p_19871_);
   }

   @Override
   protected void setAttributes(AttributeMap attributes) {
      super.setAttributes(attributes);
      AttributePresets.catLike(attributes);
      attributes.getInstance(Attributes.MOVEMENT_SPEED).setBaseValue(1.2);
      attributes.getInstance(NeoForgeMod.SWIM_SPEED).setBaseValue(0.9);
      attributes.getInstance(Attributes.MAX_HEALTH).setBaseValue(30.0);
      attributes.getInstance(Attributes.STEP_HEIGHT).setBaseValue(computeStepHeightOffset(1.1));
      attributes.getInstance(ChangedAttributes.JUMP_STRENGTH).setBaseValue(1.25);
      attributes.getInstance(ChangedAttributes.FALL_RESISTANCE).setBaseValue(2.5);
   }

   @Override
   public TransfurMode getTransfurMode() {
      return TransfurMode.ABSORPTION;
   }

   @Override
   protected TransfurVariant<?> getTransfurVariant() {
      return (TransfurVariant<?>)ChangedTransfurVariants.LATEX_GNOLL_TAUR.get();
   }

   @Override
   public Color3 getTransfurColor(TransfurCause cause) {
      return Color3.fromInt(16760693);
   }

   @Override
   public boolean isSaddleable() {
      return false;
   }

   public void equipSaddle(@Nullable SoundSource p_21748_) {
      this.equipSaddle(this, p_21748_);
   }

   public boolean isSaddled() {
      return this.isSaddled(this);
   }

   protected void doPlayerRide(Player player) {
      this.doPlayerRide(this, player);
   }

   @Override
   public Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
      return super.getPassengerAttachmentPoint(entity, dimensions, partialTick).add(0.0, this.getTorsoYOffset(this) - 0.125, 0.0);
   }

   public InteractionResult mobInteract(Player p_30713_, InteractionHand p_30714_) {
      if (this.isSaddled()) {
         this.doPlayerRide(p_30713_);
         return InteractionResult.sidedSuccess(this.level().isClientSide);
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   public boolean isAllowedToSwim() {
      return true;
   }

   @NotNull
   @Override
   public EntityShape getEntityShape() {
      return EntityShape.TAUR;
   }
}
