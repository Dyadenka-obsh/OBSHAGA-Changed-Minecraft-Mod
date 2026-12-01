package net.ltxprogrammer.changed.item;

import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.block.entity.DroppedSyringeBlockEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.ai.ImmediateTransfurDecision;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedDataComponents;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.process.Pale;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import org.jetbrains.annotations.NotNull;

public class LatexSyringe extends ItemNameBlockItem implements SpecializedAnimations, VariantHoldingBase {
   public LatexSyringe(Properties properties) {
      super(ChangedBlocks.DROPPED_SYRINGE.get(), properties);
   }

   @Override
   public Item getOriginalItem() {
      return ChangedItems.BLOOD_SYRINGE.get();
   }

   @Override
   public void fillItemList(Predicate<TransfurVariant<?>> predicate, ItemDisplayParameters parameters, Output output) {
      TransfurVariant.getPublicTransfurVariants()
         .filter(predicate)
         .forEach(
            variant -> output.accept(Syringe.setOwner(Syringe.setPureVariant(new ItemStack(this), variant.getFormId()), UniversalDist.getLocalPlayer()))
         );
   }

   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      Syringe.addOwnerTooltip(context.level(), stack, tooltip);
      Syringe.addVariantTooltip(stack, tooltip);
   }

   @Override
   public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
      return 48;
   }

   @NotNull
   @Override
   public InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
      return ItemUtils.startUsingInstantly(level, player, hand);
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
         Boolean safe = stack.get(ChangedDataComponents.SAFE);
         ResourceLocation formLocation = stack.get(ChangedDataComponents.FORM);
         TransfurCause cause = player.getUsedItemHand() == InteractionHand.MAIN_HAND == (player.getMainArm() == HumanoidArm.RIGHT)
            ? TransfurCause.SYRINGE
            : TransfurCause.SYRINGE_LEFT_HAND;
         if (safe != null && ProcessTransfur.isPlayerTransfurred(player)) {
            if (safe) {
               Pale.tryCure(player);
            }
         } else if (formLocation != null) {
            if (formLocation.equals(TransfurVariant.SPECIAL_LATEX)) {
               formLocation = Changed.modResource("special/form_" + entity.getUUID());
            }

            ProcessTransfur.transfur(
               entity, ImmediateTransfurDecision.unsafe(ChangedRegistry.TRANSFUR_VARIANT.getValue(formLocation), cause)
            );
         } else {
            ProcessTransfur.transfur(entity, ImmediateTransfurDecision.unsafe(ChangedTransfurVariants.FALLBACK_VARIANT.get(), cause));
         }

         player.awardStat(Stats.ITEM_USED.get(this));
         if (!player.getAbilities().instabuild) {
            stack.shrink(1);
         }

         stack = new ItemStack(ChangedItems.SYRINGE.get());
      }

      return stack;
   }

   @NotNull
   public Rarity getRarity(ItemStack stack) {
      Boolean safe = stack.get(ChangedDataComponents.SAFE);
      if (safe == null) {
         return stack.has(ChangedDataComponents.FORM) ? Rarity.UNCOMMON : Rarity.COMMON;
      } else {
         return safe ? Rarity.RARE : Rarity.UNCOMMON;
      }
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
      if (Changed.postModEvent(
         new LatexSyringe.UsedOnBlock(
            context.getClickedPos(), clickedState, context.getLevel(), context.getPlayer(), context.getItemInHand(), Syringe.getVariant(context.getItemInHand())
         )
      )) {
         return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
      } else {
         return context.getPlayer() != null && context.getPlayer().isCrouching() ? super.useOn(context) : InteractionResult.PASS;
      }
   }

   @Override
   public InteractionResult interactLivingEntity(ItemStack itemStack, Player player, LivingEntity livingEntity, InteractionHand hand) {
      return Changed.postModEvent(new LatexSyringe.UsedOnEntity(livingEntity, player.level(), player, itemStack, Syringe.getVariant(itemStack)))
         ? InteractionResult.sidedSuccess(player.level().isClientSide)
         : super.interactLivingEntity(itemStack, player, livingEntity, hand);
   }

   @Override
   protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, @Nullable Player player, ItemStack stack, BlockState state) {
      boolean result = super.updateCustomBlockEntityTag(pos, level, player, stack, state);
      level.getBlockEntity(pos, (BlockEntityType<DroppedSyringeBlockEntity>)ChangedBlockEntities.DROPPED_SYRINGE.get())
         .ifPresent(droppedSyringeBlockEntity -> droppedSyringeBlockEntity.setVariant(Syringe.getVariant(stack)));
      return result;
   }

   public static class UsedOnBlock extends Event implements ICancellableEvent {
      public final BlockPos blockPos;
      public final BlockState blockState;
      public final Level level;
      public final Player player;
      public final ItemStack syringe;
      public final TransfurVariant<?> syringeVariant;

      public UsedOnBlock(BlockPos blockPos, BlockState blockState, Level level, Player player, ItemStack syringe, TransfurVariant<?> syringeVariant) {
         this.blockPos = blockPos;
         this.blockState = blockState;
         this.level = level;
         this.player = player;
         this.syringe = syringe;
         this.syringeVariant = syringeVariant;
      }
   }

   public static class UsedOnEntity extends Event implements ICancellableEvent {
      public final LivingEntity entity;
      public final Level level;
      public final Player player;
      public final ItemStack syringe;
      public final TransfurVariant<?> syringeVariant;

      public UsedOnEntity(LivingEntity entity, Level level, Player player, ItemStack syringe, TransfurVariant<?> syringeVariant) {
         this.entity = entity;
         this.level = level;
         this.player = player;
         this.syringe = syringe;
         this.syringeVariant = syringeVariant;
      }
   }
}
