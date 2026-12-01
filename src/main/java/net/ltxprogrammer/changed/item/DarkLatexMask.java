package net.ltxprogrammer.changed.item;

import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class DarkLatexMask extends Item implements ExtendedItemProperties {
    public DarkLatexMask() {
        super(new Item.Properties());
    }

    @Override
    public EquipmentSlot getEquipmentSlot(ItemStack stack) {
        return EquipmentSlot.HEAD;
    }

    public void fillItemList(Predicate<TransfurVariant<?>> predicate, CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        TransfurVariant.getPublicTransfurVariants()
                .filter(variant -> variant.is(ChangedTags.TransfurVariants.MASKED))
                .filter(predicate).forEach(variant -> {
                    output.accept(Syringe.setOwner(
                            Syringe.setPureVariant(new ItemStack(this), variant.getFormId()),
                            UniversalDist.getLocalPlayer()));
                });
    }

    @Override
    public void wearTick(ItemStack itemStack, LivingEntity wearer) {
        TransfurVariant<?> variant = Syringe.getVariant(itemStack);
        if (variant == null)
            variant = ChangedTransfurVariants.DARK_LATEX_WOLF_MALE.get();
        if (TransfurVariant.getEntityVariant(wearer) == ChangedTransfurVariants.DARK_LATEX_WOLF_PARTIAL.get()) {
            if (wearer.getRandom().nextFloat() > 0.005f || wearer.level().isClientSide)
                return;

            ChangedSounds.broadcastSound(ProcessTransfur.changeTransfur(wearer, variant), ChangedSounds.DARK_LATEX_MASK_COMPLETE_TRANSFUR, 1.0f, 1.0f);
            itemStack.shrink(1);
            return;
        }

        if (ProcessTransfur.progressTransfur(wearer, LatexAssimilationDecision.fromBlockOrItem(variant, TransfurContext.hazard(TransfurCause.FACE_HAZARD), 11.0f)))
            itemStack.shrink(1);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag tooltipFlag) {
        Syringe.addVariantTooltip(stack, tooltip);
    }

    @Override
    public boolean customWearRenderer(ItemStack itemStack) {
        return true;
    }

    @Override
    public boolean allowedToWear(ItemStack itemStack, LivingEntity wearer, EquipmentSlot slot) {
        if (TransfurVariant.getEntityVariant(wearer) == ChangedTransfurVariants.DARK_LATEX_WOLF_PARTIAL.get())
            return true;

        if (wearer instanceof ChangedEntity)
            return false;
        else if (wearer instanceof Player player && ProcessTransfur.isPlayerTransfurred(player))
            return false;
        else if (wearer instanceof AgeableMob ageableMob && ageableMob.isBaby())
            return false;
        else
            return true;
    }
}
