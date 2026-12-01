package net.ltxprogrammer.changed.item;

import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.init.ChangedDataComponents;
import net.ltxprogrammer.changed.init.ChangedEffects;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import org.jetbrains.annotations.NotNull;

public class BloodSyringe extends Item implements SpecializedAnimations {
   public BloodSyringe(Properties properties) {
      super(properties);
   }

   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      Syringe.addOwnerTooltip(context.level(), stack, tooltip);
   }

   @NotNull
   @Override
   public InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
      return ItemUtils.startUsingInstantly(level, player, hand);
   }

   @Override
   public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
      return 16;
   }

   @NotNull
   @Override
   public ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity) {
      Player player = entity instanceof Player ? (Player)entity : null;
      if (player instanceof ServerPlayer serverPlayer) {
         CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
      }

      ChangedSounds.broadcastSound(entity, ChangedSounds.SYRINGE_PRICK, 1.0F, 1.0F);
      if (player != null) {
         UUID owner = stack.get(ChangedDataComponents.OWNER);
         if (!ProcessTransfur.isPlayerTransfurred(player) && (owner == null || !owner.equals(player.getUUID()))) {
            player.addEffect(new MobEffectInstance(ChangedEffects.HYPERCOAGULATION, 800));
         } else {
            player.heal(1.0F);
         }

         player.awardStat(Stats.ITEM_USED.get(this));
         if (!player.getAbilities().instabuild) {
            stack.shrink(1);
         }

         stack = new ItemStack(ChangedItems.SYRINGE.get());
      }

      return stack;
   }

   @Override
   public boolean isFoil(ItemStack stack) {
      return stack.has(ChangedDataComponents.OWNER);
   }

   @Nullable
   @Override
   public SpecializedAnimations.AnimationHandler getAnimationHandler() {
      return new Syringe.SyringeAnimation(this);
   }

   @Override
   public boolean triggerItemUseEffects(LivingEntity entity, ItemStack itemStack, int particleCount) {
      return true;
   }

   @Override
   public InteractionResult useOn(UseOnContext context) {
      BlockState clickedState = context.getLevel().getBlockState(context.getClickedPos());
      return Changed.postModEvent(new BloodSyringe.UsedOnBlock(context.getClickedPos(), clickedState, context.getLevel(), context.getPlayer(), context.getItemInHand()))
         ? InteractionResult.sidedSuccess(context.getLevel().isClientSide)
         : super.useOn(context);
   }

   @Override
   public InteractionResult interactLivingEntity(ItemStack itemStack, Player player, LivingEntity livingEntity, InteractionHand hand) {
      return Changed.postModEvent(new BloodSyringe.UsedOnEntity(livingEntity, player.level(), player, itemStack))
         ? InteractionResult.sidedSuccess(player.level().isClientSide)
         : super.interactLivingEntity(itemStack, player, livingEntity, hand);
   }

   public static class UsedOnBlock extends Event implements ICancellableEvent {
      public final BlockPos blockPos;
      public final BlockState blockState;
      public final Level level;
      public final Player player;
      public final ItemStack syringe;

      public UsedOnBlock(BlockPos blockPos, BlockState blockState, Level level, Player player, ItemStack syringe) {
         this.blockPos = blockPos;
         this.blockState = blockState;
         this.level = level;
         this.player = player;
         this.syringe = syringe;
      }
   }

   public static class UsedOnEntity extends Event implements ICancellableEvent {
      public final LivingEntity entity;
      public final Level level;
      public final Player player;
      public final ItemStack syringe;

      public UsedOnEntity(LivingEntity entity, Level level, Player player, ItemStack syringe) {
         this.entity = entity;
         this.level = level;
         this.player = player;
         this.syringe = syringe;
      }
   }
}
