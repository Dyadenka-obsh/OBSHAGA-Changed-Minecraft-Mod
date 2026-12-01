package net.ltxprogrammer.changed.entity.beast;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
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
import org.jetbrains.annotations.Nullable;

public class HeadlessKnight extends WhiteLatexKnight implements LatexTaur<HeadlessKnight> {
   public static final String SADDLE_LOCATION = Changed.modResourceStr("saddle");

   public HeadlessKnight(EntityType<? extends HeadlessKnight> p_19870_, Level p_19871_) {
      super(p_19870_, p_19871_);
   }

   @Override
   protected void setAttributes(AttributeMap attributes) {
      super.setAttributes(attributes);
      attributes.getInstance(Attributes.FOLLOW_RANGE).setBaseValue(8.0);
      attributes.getInstance(Attributes.MOVEMENT_SPEED).setBaseValue(1.15);
      attributes.getInstance(NeoForgeMod.SWIM_SPEED).setBaseValue(0.9);
   }

   @Override
   public TransfurMode getTransfurMode() {
      return TransfurMode.ABSORPTION;
   }

   @Override
   public boolean isSaddleable() {
      return false;
   }

   @Override
   public TransfurVariant<?> getSelfVariant() {
      return null;
   }

   @Override
   protected TransfurVariant<?> getTransfurVariant() {
      return (TransfurVariant<?>)ChangedTransfurVariants.WHITE_LATEX_CENTAUR.get();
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
      return super.getPassengerAttachmentPoint(entity, dimensions, partialTick).add(0.0, 0.8, 0.0);
   }

   public InteractionResult mobInteract(Player p_30713_, InteractionHand p_30714_) {
      if (this.isSaddled()) {
         this.doPlayerRide(p_30713_);
         return InteractionResult.sidedSuccess(this.level().isClientSide);
      } else {
         return InteractionResult.PASS;
      }
   }
}
