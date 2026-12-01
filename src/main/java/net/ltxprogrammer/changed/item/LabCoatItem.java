package net.ltxprogrammer.changed.item;

import java.util.List;
import net.ltxprogrammer.changed.data.AccessorySlotContext;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

public class LabCoatItem extends ClothingItem {
    public LabCoatItem() {
        this.registerDefaultState(this.stateDefinition.any().setValue(CLOSED, false));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> builder, TooltipFlag tooltipFlag) {
        if (context.level() != null && context.level().isClientSide) {
            this.addInteractInstructions(builder::add);
        }

        super.appendHoverText(stack, context, builder, tooltipFlag);
    }

    @Override
    protected void createClothingStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<ClothingItem, ClothingState> builder) {
        super.createClothingStateDefinition(builder);
        builder.add(CLOSED);
    }

    @Override
    public void accessoryInteract(AccessorySlotContext<?> slotContext) {
        super.accessoryInteract(slotContext);
        this.setClothingState(slotContext.stack(), this.getClothingState(slotContext.stack()).cycle(CLOSED));
        Holder<SoundEvent> changeSound = this.getEquipSound(slotContext.stack());
        if (changeSound != null)
            slotContext.wearer().playSound(changeSound.value(), 1F, 1F);
    }

    @Nullable
    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (this.getClothingState(stack).getValue(CLOSED))
            return ResourceLocation.fromNamespaceAndPath(itemId.getNamespace(), String.format("textures/models/%s_closed.png", itemId.getPath()));
        else
            return ResourceLocation.fromNamespaceAndPath(itemId.getNamespace(), String.format("textures/models/%s.png", itemId.getPath()));
    }

    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack itemStack) {
        return ChangedSounds.COAT_EQUIP;
    }

    @Override
    public SoundEvent getBreakSound(ItemStack itemStack) {
        return ChangedSounds.COAT_BREAK.get();
    }
}
