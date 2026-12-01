package net.ltxprogrammer.changed.entity.beast;

import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForgeMod;

public class LatexBee extends ChangedEntity {
   private static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(LatexBee.class, EntityDataSerializers.BYTE);

   public LatexBee(EntityType<? extends LatexBee> p_19870_, Level p_19871_) {
      super(p_19870_, p_19871_);
   }

   @Override
   protected void setAttributes(AttributeMap attributes) {
      super.setAttributes(attributes);
      attributes.getInstance(Attributes.MOVEMENT_SPEED).setBaseValue(1.05);
      attributes.getInstance(NeoForgeMod.SWIM_SPEED).setBaseValue(0.75);
      attributes.getInstance(ChangedAttributes.AIR_CAPACITY).setBaseValue(7.5);
      attributes.getInstance(ChangedAttributes.FALL_RESISTANCE).setBaseValue(2.5);
   }

   public int getTicksRequiredToFreeze() {
      return 240;
   }

   @Override
   public TransfurMode getTransfurMode() {
      return TransfurMode.ABSORPTION;
   }

   @Override
   public Color3 getTransfurColor(TransfurCause cause) {
      return Color3.getColor("#fdbf77");
   }
}
