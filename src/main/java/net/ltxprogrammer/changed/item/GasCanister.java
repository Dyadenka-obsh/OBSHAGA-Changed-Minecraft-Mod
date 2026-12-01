package net.ltxprogrammer.changed.item;

import java.util.function.Supplier;
import net.ltxprogrammer.changed.entity.projectile.GasParticle;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.fluid.TransfurGas;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.minecraft.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class GasCanister extends FluidCanister implements SpecializedAnimations {
   public static final int CAPACITY = 800;
   @Nullable
   private final Supplier<? extends TransfurGas> gas;

   public GasCanister(Block block, @Nullable Supplier<? extends TransfurGas> gas) {
      super(block, new Properties().durability(800), gas);
      this.gas = gas;
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 72000;
   }

   public InteractionResult useOn(UseOnContext context) {
      return context.getPlayer() != null && context.getPlayer().isUsingItem() ? InteractionResult.PASS : super.useOn(context);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack itemstack = player.getItemInHand(hand);
      player.startUsingItem(hand);
      return InteractionResultHolder.consume(itemstack);
   }

   public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int ticks) {
      super.onUseTick(level, entity, stack, ticks);
      if (stack.getDamageValue() >= stack.getMaxDamage() - 1) {
         entity.stopUsingItem();
      } else if (!level.isClientSide) {
         GasParticle nParticle = new GasParticle((EntityType<? extends GasParticle>)ChangedEntities.GAS_PARTICLE.get(), level);
         if (this.gas != null && !this.gas.get().variants.isEmpty()) {
            nParticle.setVariant((TransfurVariant<?>)((Supplier)Util.getRandom(this.gas.get().variants, level.random)).get());
         }

         float randX = (level.random.nextFloat() * 90.0F - 45.0F) * 0.5F;
         float randY = (level.random.nextFloat() * 90.0F - 45.0F) * 0.5F;
         Vec3 frontVector = entity.getViewVector(0.5F);
         Vec3 rightVector = frontVector.cross(entity.getUpVector(0.5F));
         float dir = (entity.getUsedItemHand() == InteractionHand.MAIN_HAND == (entity.getMainArm() == HumanoidArm.RIGHT) ? 1.0F : -1.0F) * 0.33F;
         nParticle.setPos(
            entity.getEyePosition()
               .add(frontVector.multiply(0.75, 0.75, 0.75))
               .add(rightVector.multiply((double)dir, (double)dir, (double)dir))
               .add(0.0, -0.5, 0.0)
         );
         nParticle.setColor(this.gas.get().getColor());
         nParticle.shootFromRotation(entity, entity.getXRot() + randX, entity.getYRot() + randY, 0.0F, 0.5F, 1.0F);
         level.addFreshEntity(nParticle);
         stack.hurtAndBreak(1, entity, EquipmentSlot.MAINHAND);
      }
   }

   @Nullable
   @Override
   public SpecializedAnimations.AnimationHandler getAnimationHandler() {
      return ANIMATION_CACHE.computeIfAbsent(this, GasCanister.GasCanisterAnimator::new);
   }

   public static class GasCanisterAnimator extends SpecializedAnimations.AnimationHandler {
      public GasCanisterAnimator(Item item) {
         super(item);
      }

      @Override
      public void setupUsingAnimation(
         ItemStack itemStack,
         SpecializedAnimations.AnimationHandler.EntityStateContext entity,
         SpecializedAnimations.AnimationHandler.UpperModelContext model,
         HumanoidArm arm,
         float progress
      ) {
         super.setupUsingAnimation(itemStack, entity, model, arm, progress);
         model.rightArm.xRot = model.head.xRot - 1.570796F - (entity.livingEntity.isCrouching() ? (float) (Math.PI / 12) : 0.0F);
         model.rightArm.yRot = model.head.yRot;
      }
   }
}
