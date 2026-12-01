package net.ltxprogrammer.changed.client;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.GrabEntityAbility;
import net.ltxprogrammer.changed.block.WhiteLatexTransportInterface;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LocalTransfurVariantInstance<T extends ChangedEntity> extends ClientTransfurVariantInstance<T> {
   private final LocalPlayer host;
   public final ResourceLocation sprintSpeedModifier = Changed.modResource("sprint_speed_boost");
   private static final ResourceLocation ENTITY_SPEED_MODIFIER_SPRINTING_ID = ResourceLocation.withDefaultNamespace("sprinting");

   public LocalTransfurVariantInstance(TransfurVariant<T> parent, LocalPlayer host) {
      super(parent, host);
      this.host = host;
   }

   @Override
   protected void tickTransfurProgress() {
      super.tickTransfurProgress();
      if (this.transfurProgression < 1.0F
         || this.ageAsVariant < 30
         || !this.getItemUseMode().holdMainHand
         || GrabEntityAbility.getControllingEntity(this.host) != this.host) {
         ((LocalPlayerAccessor)this.host).setHandsBusy(true);
      } else if (this.host.getVehicle() == null && this.host.isHandsBusy()) {
         ((LocalPlayerAccessor)this.host).setHandsBusy(false);
      }
   }

   public void handleSprintModifier(AttributeInstance movementSpeed) {
      if (movementSpeed.getModifier(ENTITY_SPEED_MODIFIER_SPRINTING_ID) != null) {
         double sprintMultiplier = this.host.getAttributeValue(ChangedAttributes.SPRINT_SPEED);
         double delta = sprintMultiplier * 0.3 - 0.3;
         AttributeModifier sprintModifier = movementSpeed.getModifier(this.sprintSpeedModifier);
         if (sprintModifier != null && sprintModifier.amount() == delta) {
            return;
         }

         if (sprintModifier == null && delta == 0.0) {
            return;
         }

         movementSpeed.removeModifier(this.sprintSpeedModifier);
         if (delta != 0.0) {
            movementSpeed.addTransientModifier(new AttributeModifier(this.sprintSpeedModifier, delta, Operation.ADD_MULTIPLIED_TOTAL));
         }
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (WhiteLatexTransportInterface.isEntityInWhiteLatex(this.host)) {
         ((LocalPlayerAccessor)this.host).setHandsBusy(true);
      }

      AttributeInstance movementSpeed = this.host.getAttribute(Attributes.MOVEMENT_SPEED);
      if (movementSpeed != null) {
         this.handleSprintModifier(movementSpeed);
      }
   }

   @Override
   public void unhookAll(Player player) {
      super.unhookAll(player);
      if (this.host.getVehicle() == null && this.host.isHandsBusy()) {
         ((LocalPlayerAccessor)this.host).setHandsBusy(false);
      }
   }
}
