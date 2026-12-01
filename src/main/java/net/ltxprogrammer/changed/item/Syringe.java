package net.ltxprogrammer.changed.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedDamageSources;
import net.ltxprogrammer.changed.init.ChangedDataComponents;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.process.Pale;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import org.jetbrains.annotations.NotNull;

public class Syringe extends Item implements SpecializedAnimations {
   public Syringe(Properties p_41383_) {
      super(p_41383_);
   }

   public static ItemStack setPureVariant(ItemStack itemStack, ResourceLocation variant) {
      setVariant(itemStack, variant);
      itemStack.set(ChangedDataComponents.SAFE, true);
      return itemStack;
   }

   public static ItemStack setUnpureVariant(ItemStack itemStack, ResourceLocation variant) {
      setVariant(itemStack, variant);
      itemStack.set(ChangedDataComponents.SAFE, false);
      return itemStack;
   }

   public static ItemStack setVariant(ItemStack itemStack, ResourceLocation variant) {
      itemStack.set(ChangedDataComponents.FORM, variant);
      return itemStack;
   }

   public static ItemStack setOwner(ItemStack itemStack, @Nullable Player player) {
      if (player == null) {
         return itemStack;
      } else {
         itemStack.set(ChangedDataComponents.OWNER, player.getUUID());
         return itemStack;
      }
   }

   public static void addOwnerTooltip(@Nullable Level level, ItemStack stack, List<Component> builder) {
      UUID owner = stack.get(ChangedDataComponents.OWNER);
      if (owner != null) {
         Player player = level != null ? level.getPlayerByUUID(owner) : null;
         if (player != null) {
            builder.add(Component.translatable("text.changed.syringe.owner", new Object[]{player.getName()}));
         } else {
            builder.add(Component.translatable("text.changed.syringe.no_owner"));
         }
      }
   }

   public static void addVariantTooltip(ItemStack stack, List<Component> builder) {
      if (stack.has(ChangedDataComponents.FORM)) {
         builder.add(Component.translatable(getVariantDescriptionId(stack)));
      }
   }

   public static String getVariantDescriptionId(ItemStack stack) {
      ResourceLocation form = stack.get(ChangedDataComponents.FORM);
      TransfurVariant<?> variant = form != null ? ChangedRegistry.TRANSFUR_VARIANT.getValue(form) : null;
      return variant == null
         ? "entity." + (form != null ? form.toString().replace("form_", "").replace(':', '.').replace('/', '_') : "unknown")
         : variant.getEntityType().getDescriptionId();
   }

   public static TransfurVariant<?> getVariant(ItemStack p_43364_) {
      ResourceLocation form = p_43364_.get(ChangedDataComponents.FORM);
      return form != null
         ? ChangedRegistry.TRANSFUR_VARIANT.getValue(form)
         : ChangedTransfurVariants.FALLBACK_VARIANT.get();
   }

   @NotNull
   public InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
      return ItemUtils.startUsingInstantly(level, player, hand);
   }

   @NotNull
   public ItemStack usedOnPlayer(@NotNull ItemStack stack, @NotNull Level level, @NotNull Player player, @NotNull Player sourcePlayer, boolean ignoreMovement) {
      if (!ignoreMovement && player.getDeltaMovement().lengthSqr() > 0.01F) {
         return stack;
      } else if (ProcessTransfur.isPlayerLatex(player) && player != sourcePlayer) {
         return stack;
      } else {
         player.hurt(ChangedDamageSources.BLOODLOSS.source(player.level().registryAccess()), 1.0F);
         player.awardStat(Stats.ITEM_USED.get(this));
         if (!player.getAbilities().instabuild) {
            stack.shrink(1);
         }

         ProcessTransfur.ifPlayerTransfurred(player, variant -> {
            ResourceLocation form = variant.getFormId();
            if (TransfurVariant.getPublicTransfurVariants().noneMatch(variant.getParent()::equals)) {
               form = TransfurVariant.SPECIAL_LATEX;
            }

            ItemStack nStack = new ItemStack((ItemLike)ChangedItems.LATEX_SYRINGE.get());
            nStack.set(ChangedDataComponents.OWNER, player.getUUID());
            nStack.set(ChangedDataComponents.SAFE, Pale.isCured(player));
            nStack.set(ChangedDataComponents.FORM, form);
            if (!player.addItem(nStack)) {
               player.drop(nStack, false);
            }
         }, () -> {
            ItemStack nStack = new ItemStack((ItemLike)ChangedItems.BLOOD_SYRINGE.get());
            nStack.set(ChangedDataComponents.OWNER, player.getUUID());
            if (!player.addItem(nStack)) {
               player.drop(nStack, false);
            }
         });
         return stack;
      }
   }

   @NotNull
   public ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity) {
      Player player = entity instanceof Player ? (Player)entity : null;
      if (player instanceof ServerPlayer) {
         CriteriaTriggers.CONSUME_ITEM.trigger((ServerPlayer)player, stack);
      }

      ChangedSounds.broadcastSound(entity, ChangedSounds.SYRINGE_PRICK, 1.0F, 1.0F);
      return player != null ? this.usedOnPlayer(stack, level, player, player, false) : stack;
   }

   @Override
   public int getUseDuration(@NotNull ItemStack p_43001_, @NotNull LivingEntity entity) {
      return 16;
   }

   public InteractionResult useOn(UseOnContext context) {
      BlockState clickedState = context.getLevel().getBlockState(context.getClickedPos());
      return Changed.postModEvent(new Syringe.UsedOnBlock(context.getClickedPos(), clickedState, context.getLevel(), context.getPlayer(), context.getItemInHand()))
         ? InteractionResult.sidedSuccess(context.getLevel().isClientSide)
         : super.useOn(context);
   }

   public InteractionResult interactLivingEntity(ItemStack itemStack, Player player, LivingEntity livingEntity, InteractionHand hand) {
      if (livingEntity instanceof Player interactPlayer) {
         this.usedOnPlayer(itemStack, interactPlayer.level(), interactPlayer, player, false);
         return InteractionResult.sidedSuccess(player.level().isClientSide);
      } else {
         return Changed.postModEvent(new Syringe.UsedOnEntity(livingEntity, player.level(), player, itemStack))
            ? InteractionResult.sidedSuccess(player.level().isClientSide)
            : super.interactLivingEntity(itemStack, player, livingEntity, hand);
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

   public static class SyringeAnimation extends SpecializedAnimations.AnimationHandler {
      public SyringeAnimation(Item item) {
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
         model.pointArmAt(
            arm, new Vec3(arm == HumanoidArm.RIGHT ? -1.0 : 1.0, -0.2, 0.35), Mth.clamp(1.0F - (float)Math.pow(1.0 - (double)progress, 27.0), 0.0F, 1.0F)
         );
      }

      @Override
      public boolean changesFirstPersonAnimation() {
         return true;
      }

      @Override
      public void setupFirstPersonUseAnimation(
         ItemStack itemStack, SpecializedAnimations.AnimationHandler.EntityStateContext entity, HumanoidArm arm, PoseStack pose, float progress
      ) {
         super.setupFirstPersonUseAnimation(itemStack, entity, arm, pose, progress);
         float relativeProgress = progress * (float)itemStack.getUseDuration(entity.livingEntity);
         if (progress > 0.2F) {
            pose.translate(0.0, (double)Mth.abs(Mth.cos(relativeProgress / 4.0F * (float) Math.PI) * 0.025F), 0.0);
         }

         float f3 = 1.0F - (float)Math.pow(1.0 - (double)progress, 27.0);
         int i = arm == HumanoidArm.RIGHT ? 1 : -1;
         pose.translate((double)(f3 * 0.3F * (float)i), (double)(f3 * -0.5F), (double)(f3 * 0.0F));
         pose.mulPose(Axis.YP.rotationDegrees((float)i * f3 * 90.0F));
         pose.mulPose(Axis.XP.rotationDegrees(f3 * 10.0F));
         pose.mulPose(Axis.ZP.rotationDegrees((float)i * f3 * 30.0F));
      }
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
