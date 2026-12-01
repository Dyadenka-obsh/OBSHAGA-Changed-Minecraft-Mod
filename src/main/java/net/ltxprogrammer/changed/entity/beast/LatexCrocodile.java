package net.ltxprogrammer.changed.entity.beast;

import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForgeMod;

public class LatexCrocodile extends ChangedEntity {
   public LatexCrocodile(EntityType<? extends LatexCrocodile> p_19870_, Level p_19871_) {
      super(p_19870_, p_19871_);
   }

   @Override
   protected void setAttributes(AttributeMap attributes) {
      super.setAttributes(attributes);
      attributes.getInstance(Attributes.MOVEMENT_SPEED).setBaseValue(0.925);
      attributes.getInstance(NeoForgeMod.SWIM_SPEED).setBaseValue(1.1);
      attributes.getInstance(Attributes.MAX_HEALTH).setBaseValue(32.0);
      attributes.getInstance(ChangedAttributes.AIR_CAPACITY).setBaseValue(60.0);
   }

   @Override
   public TransfurMode getTransfurMode() {
      return TransfurMode.REPLICATION;
   }

   @Override
   public Color3 getTransfurColor(TransfurCause cause) {
      return Color3.getColor("#2b86a3");
   }
}
