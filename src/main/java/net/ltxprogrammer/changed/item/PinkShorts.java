package net.ltxprogrammer.changed.item;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

public class PinkShorts extends ClothingItem implements LatexFusingItem {
    @Nullable
    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        return Changed.modResource("textures/models/pink_shorts_" + Mth.clamp(stack.getDamageValue() - 1, 0, 4) + ".png");
    }

    @Override
    public TransfurVariant<?> getFusionVariant(TransfurVariant<?> currentVariant, LivingEntity livingEntity, ItemStack itemStack) {
        if (livingEntity.level().isClientSide)
            return currentVariant;

        if (currentVariant.is(ChangedTransfurVariants.LATEX_DEER))
            return ChangedTransfurVariants.LATEX_PINK_DEER.get();
        else if (currentVariant.is(ChangedTransfurVariants.LATEX_YUIN))
            return ChangedTransfurVariants.LATEX_PINK_YUIN_DRAGON.get();
        else {
            if (livingEntity.getRandom().nextBoolean()) {
                var newEntity = currentVariant.getEntityType().create(livingEntity.level());
                if (newEntity != null) {
                    newEntity.moveTo(livingEntity.position());
                    livingEntity.level().addFreshEntity(newEntity);
                }
                return ChangedTransfurVariants.LATEX_PINK_WYVERN.get();
            } else {
                var wyvern = ChangedEntities.LATEX_PINK_WYVERN.get().create(livingEntity.level());
                if (wyvern != null) {
                    wyvern.moveTo(livingEntity.position());
                    livingEntity.level().addFreshEntity(wyvern);
                }
                return currentVariant;
            }
        }
    }

    protected LatexAssimilationDecision<?> makeAssimilationDecision(LivingEntity target) {
        return LatexAssimilationDecision.fromBlockOrItem(ChangedTransfurVariants.LATEX_PINK_WYVERN.get(), TransfurContext.hazard(TransfurCause.PINK_SHORTS), 3.0f);
    }

    @Override
    public void wearTick(ItemStack itemStack, LivingEntity wearer) {
        int nextAge = itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt("age") + 1;
        CustomData.update(DataComponents.CUSTOM_DATA, itemStack, tag -> tag.putInt("age", nextAge));
        if (nextAge < 12000)
            return;
        if (ProcessTransfur.progressTransfur(wearer, this.makeAssimilationDecision(wearer)))
            itemStack.shrink(1);
    }

    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack itemStack) {
        return ChangedSounds.SHORTS_EQUIP;
    }

    @Override
    public SoundEvent getBreakSound(ItemStack itemStack) {
        return ChangedSounds.SHORTS_BREAK.get();
    }
}
