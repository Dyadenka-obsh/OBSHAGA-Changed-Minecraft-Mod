package net.ltxprogrammer.changed.ability;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

public class SwitchHandsAbilityInstance extends AbstractAbilityInstance {
    public ItemStack extraLeftHand = ItemStack.EMPTY;
    public ItemStack extraRightHand = ItemStack.EMPTY;

    public SwitchHandsAbilityInstance(AbstractAbility<?> ability, IAbstractChangedEntity entity) {
        super(ability, entity);
    }

    @Override
    public void onRemove() {
        super.onRemove();
        this.entity.addItem(this.extraLeftHand);
        this.entity.addItem(this.extraRightHand);
    }

    @Override
    public boolean canUse() {
        return true;
    }

    @Override
    public boolean canKeepUsing() {
        return false;
    }

    @Override
    public void startUsing() {
        boolean isRightHanded = this.entity.getEntity().getMainArm() == HumanoidArm.RIGHT;
        ItemStack mainHand = this.entity.getEntity().getMainHandItem();
        ItemStack offHand = this.entity.getEntity().getOffhandItem();
        this.entity.getEntity().setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        this.entity.getEntity().setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        this.entity.getEntity().setItemInHand(InteractionHand.MAIN_HAND, isRightHanded ? this.extraRightHand : this.extraLeftHand);
        this.entity.getEntity().setItemInHand(InteractionHand.OFF_HAND, isRightHanded ? this.extraLeftHand : this.extraRightHand);
        this.extraRightHand = isRightHanded ? mainHand : offHand;
        this.extraLeftHand = isRightHanded ? offHand : mainHand;
        if (!this.entity.getLevel().isClientSide) {
            this.ability.setDirty(this.entity);
        }
    }

    @Override
    public void tick() {
    }

    @Override
    public void stopUsing() {
    }

    @Override
    public void saveData(CompoundTag tag) {
        super.saveData(tag);
        HolderLookup.Provider registries = this.entity.getLevel().registryAccess();
        tag.put("extraLeftHand", this.extraLeftHand.saveOptional(registries));
        tag.put("extraRightHand", this.extraRightHand.saveOptional(registries));
    }

    @Override
    public void readData(CompoundTag tag) {
        super.readData(tag);
        HolderLookup.Provider registries = this.entity.getLevel().registryAccess();
        if (tag.contains("extraLeftHand")) {
            this.extraLeftHand = ItemStack.parseOptional(registries, tag.getCompound("extraLeftHand"));
        }
        if (tag.contains("extraRightHand")) {
            this.extraRightHand = ItemStack.parseOptional(registries, tag.getCompound("extraRightHand"));
        }

        CompoundTag persistentData = this.entity.getPersistentData();
        if (persistentData.contains("changed:extra_hands_rh")) {
            this.extraRightHand = ItemStack.parseOptional(registries, persistentData.getCompound("changed:extra_hands_rh"));
        }
        if (persistentData.contains("changed:extra_hands_lh")) {
            this.extraLeftHand = ItemStack.parseOptional(registries, persistentData.getCompound("changed:extra_hands_lh"));
        }
        persistentData.remove("changed:extra_hands_rh");
        persistentData.remove("changed:extra_hands_lh");
    }
}
