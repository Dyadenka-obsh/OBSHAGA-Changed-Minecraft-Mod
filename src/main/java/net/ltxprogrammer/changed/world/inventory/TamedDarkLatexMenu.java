package net.ltxprogrammer.changed.world.inventory;

import net.ltxprogrammer.changed.entity.ai.DarkLatexFavor;
import net.ltxprogrammer.changed.entity.beast.AbstractDarkLatexEntity;
import net.ltxprogrammer.changed.init.ChangedMenus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;

import org.jetbrains.annotations.Nullable;

public class TamedDarkLatexMenu extends AbstractContainerMenu implements UpdateableMenu {
   public AbstractDarkLatexEntity tamedDarkLatex;
   public final Player player;

   public TamedDarkLatexMenu(int id, Inventory inventory, AbstractDarkLatexEntity tamedDarkLatex) {
      super((MenuType)ChangedMenus.TAMED_DARK_LATEX.get(), id);
      this.tamedDarkLatex = tamedDarkLatex;
      this.player = inventory.player;
   }

   public TamedDarkLatexMenu(int id, Inventory inv, FriendlyByteBuf extraData) {
      super((MenuType)ChangedMenus.TAMED_DARK_LATEX.get(), id);
      this.player = inv.player;
      if (extraData != null) {
         this.tamedDarkLatex = (AbstractDarkLatexEntity)inv.player.level().getEntity(extraData.readInt());
      }
   }

   public ItemStack quickMoveStack(Player viewer, int slotIndex) {
      return ItemStack.EMPTY;
   }

   public boolean stillValid(Player viewer) {
      if (this.tamedDarkLatex.isRemoved()) {
         return false;
      } else {
         return this.tamedDarkLatex.getOwner() != viewer ? false : !(viewer.distanceToSqr(this.tamedDarkLatex) > 64.0);
      }
   }

   @Override
   public int getId() {
      return this.containerId;
   }

   @Override
   public Player getPlayer() {
      return this.player;
   }

   @Override
   public void update(CompoundTag payload, LogicalSide receiver, @Nullable ServerPlayer origin) {
      if (receiver == LogicalSide.SERVER && origin == this.tamedDarkLatex.getOwner()) {
         String var4 = payload.getString("command");
         switch (var4) {
            case "view_inventory":
               ((ServerPlayer)this.player).openMenu(
                  new SimpleMenuProvider(
                     (id, inv, viewer) -> new TamedDarkLatexInventoryMenu(id, this.player, this.tamedDarkLatex), this.tamedDarkLatex.getDisplayName()
                  ),
                  extraData -> extraData.writeInt(this.tamedDarkLatex.getId())
               );
               break;
            case "cycle_follow":
               this.tamedDarkLatex.setFollowOwner(!this.tamedDarkLatex.isFollowingOwner());
               this.tamedDarkLatex.setJumping(false);
               this.tamedDarkLatex.getNavigation().stop();
               break;
            case "cycle_target_type":
               this.tamedDarkLatex.setTargetType(this.tamedDarkLatex.getTargetType().cycle());
               this.tamedDarkLatex.setTarget(null);
               break;
            case "cycle_attack_type":
               this.tamedDarkLatex.setAttackType(this.tamedDarkLatex.getAttackType().cycle());
               this.tamedDarkLatex.updateHeldItemChoice();
               break;
            case "cycle_attack_condition":
               this.tamedDarkLatex.setAttackCondition(this.tamedDarkLatex.getAttackCondition().cycle());
               this.tamedDarkLatex.setTarget(null);
               break;
            case "favor_fishing":
               this.tamedDarkLatex.setFavor(this.tamedDarkLatex.getCurrentFavor() != DarkLatexFavor.FISHING ? DarkLatexFavor.FISHING : DarkLatexFavor.NONE);
               break;
            case "favor_caving":
               this.tamedDarkLatex.setFavor(this.tamedDarkLatex.getCurrentFavor() != DarkLatexFavor.CAVING ? DarkLatexFavor.CAVING : DarkLatexFavor.NONE);
               break;
            case "favor_suit_owner":
               this.tamedDarkLatex
                  .setFavor(this.tamedDarkLatex.getCurrentFavor() != DarkLatexFavor.SUIT_OWNER ? DarkLatexFavor.SUIT_OWNER : DarkLatexFavor.NONE);
         }
      }
   }
}
