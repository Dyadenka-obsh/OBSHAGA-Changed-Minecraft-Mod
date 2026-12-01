package net.ltxprogrammer.changed.item;

import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.ai.ImmediateTransfurDecision;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedDataComponents;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.process.Pale;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class LatexFlask extends Item implements VariantHoldingBase {
   public LatexFlask(Properties properties) {
      super(properties);
   }

   @Override
   public Item getOriginalItem() {
      return ChangedBlocks.ERLENMEYER_FLASK.get().asItem();
   }

   @Override
   public void fillItemList(Predicate<TransfurVariant<?>> predicate, ItemDisplayParameters parameters, Output output) {
      TransfurVariant.getPublicTransfurVariants()
         .filter(predicate)
         .forEach(
            variant -> output.accept(Syringe.setOwner(Syringe.setPureVariant(new ItemStack(this), variant.getFormId()), UniversalDist.getLocalPlayer()))
         );
   }

   public Rarity getRarity(ItemStack stack) {
      return Rarity.UNCOMMON;
   }

   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      Syringe.addOwnerTooltip(context.level(), stack, tooltip);
      Syringe.addVariantTooltip(stack, tooltip);
   }

   @Override
   public String getDescriptionId(ItemStack stack) {
      return this.getOrCreateDescriptionId();
   }

   @NotNull
   @Override
   public ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity) {
      Player player = entity instanceof Player ? (Player)entity : null;
      if (player instanceof ServerPlayer serverPlayer) {
         CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
      }

      if (player != null) {
         Boolean safe = stack.get(ChangedDataComponents.SAFE);
         ResourceLocation formLocation = stack.get(ChangedDataComponents.FORM);
         if (safe != null && ProcessTransfur.isPlayerTransfurred(player)) {
            if (safe) {
               Pale.tryCure(player);
            }
         } else if (formLocation != null) {
            if (formLocation.equals(TransfurVariant.SPECIAL_LATEX)) {
               formLocation = Changed.modResource("special/form_" + entity.getUUID());
            }

            ProcessTransfur.transfur(
               entity,
               ImmediateTransfurDecision.unsafe(ChangedRegistry.TRANSFUR_VARIANT.getValue(formLocation), TransfurCause.FACE_HAZARD)
            );
         } else {
            ProcessTransfur.transfur(
               entity, ImmediateTransfurDecision.unsafe(ChangedTransfurVariants.FALLBACK_VARIANT.get(), TransfurCause.FACE_HAZARD)
            );
         }

         player.awardStat(Stats.ITEM_USED.get(this));
         if (!player.getAbilities().instabuild) {
            stack.shrink(1);
         }

         stack = new ItemStack(ChangedBlocks.ERLENMEYER_FLASK.get());
      }

      return stack;
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 32;
   }

   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.DRINK;
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      return ItemUtils.startUsingInstantly(level, player, hand);
   }
}
