package net.ltxprogrammer.changed.ability;

import net.ltxprogrammer.changed.init.ChangedAccessorySlots;
import net.ltxprogrammer.changed.init.ChangedGameRules;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class AccessChestAbilityInstance extends AbstractAbilityInstance implements Container, MenuProvider {
    final NonNullList<ItemStack> itemStacks = NonNullList.withSize(18, ItemStack.EMPTY);

    public AccessChestAbilityInstance(AbstractAbility<AccessChestAbilityInstance> ability, IAbstractChangedEntity entity) {
        super(ability, entity);
    }

    @Override
    public boolean canUse() {
        return this.entity
            .getAccessorySlots()
            .flatMap(slots -> slots.getItem(ChangedAccessorySlots.LOWER_BODY_SIDE.get()))
            .map(stack -> !stack.isEmpty())
            .orElse(false);
    }

    @Override
    public boolean canKeepUsing() {
        return this.entity.isStillLatex()
            && this.entity
                .getAccessorySlots()
                .flatMap(slots -> slots.getItem(ChangedAccessorySlots.LOWER_BODY_SIDE.get()))
                .map(stack -> !stack.isEmpty())
                .orElse(false);
    }

    @Override
    public void startUsing() {
        this.entity.openMenu(this);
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
        ContainerHelper.saveAllItems(tag, this.itemStacks, this.entity.getLevel().registryAccess());
    }

    @Override
    public void readData(CompoundTag tag) {
        super.readData(tag);
        ContainerHelper.loadAllItems(tag, this.itemStacks, this.entity.getLevel().registryAccess());
    }

    @Override
    public void onRemove() {
        super.onRemove();
        if (this.entity.isDeadOrDying() && this.entity.getLevel().getGameRules().getBoolean(ChangedGameRules.RULE_KEEP_FORM)) {
            this.clearContent();
        } else {
            this.itemStacks.forEach(itemStack -> this.entity.drop(itemStack, false, true));
            this.clearContent();
        }
    }

    @Override
    public int getContainerSize() {
        return this.itemStacks.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemstack : this.itemStacks) {
            if (!itemstack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.itemStacks.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        return ContainerHelper.removeItem(this.itemStacks, slot, count);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack itemstack = this.itemStacks.get(slot);
        if (itemstack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        this.itemStacks.set(slot, ItemStack.EMPTY);
        return itemstack;
    }

    @Override
    public void setItem(int slot, ItemStack itemStack) {
        this.itemStacks.set(slot, itemStack);
        if (!itemStack.isEmpty() && itemStack.getCount() > this.getMaxStackSize()) {
            itemStack.setCount(this.getMaxStackSize());
        }
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(Player player) {
        return this.canKeepUsing();
    }

    @Override
    public void clearContent() {
        this.itemStacks.clear();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.changed.access_chest");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new ChestMenu(MenuType.GENERIC_9x2, id, inv, this, 2);
    }
}
