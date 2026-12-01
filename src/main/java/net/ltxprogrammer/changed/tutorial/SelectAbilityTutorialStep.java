package net.ltxprogrammer.changed.tutorial;

import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedKeyMappings;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.world.inventory.AbilityRadialMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import net.minecraft.client.gui.components.toasts.TutorialToast.Icons;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.tutorial.Tutorial;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SelectAbilityTutorialStep implements ChangedTutorialInstance {
   private static final int HINT_DELAY = 300;
   private static final Component TITLE = Component.translatable("changed.tutorial.select_ability.title");
   private static final Component DESCRIPTION = Component.translatable(
      "changed.tutorial.select_ability.description", new Object[]{ChangedTutorial.key(ChangedKeyMappings.SELECT_ABILITY)}
   );
   private final Tutorial tutorial;
   private TutorialToast toast;
   private int timeWaiting;

   public SelectAbilityTutorialStep(Tutorial tutorial) {
      this.tutorial = tutorial;
   }

   public void tick() {
      LocalPlayer player = Minecraft.getInstance().player;
      if (ProcessTransfur.isPlayerTransfurred(player)) {
         TransfurVariantInstance<?> variant = ProcessTransfur.getPlayerTransfurVariant(player);
         if (variant != null && !variant.isTemporaryFromSuit()) {
            this.timeWaiting++;
            if (player.containerMenu instanceof AbilityRadialMenu) {
               ((ChangedTutorial)this.tutorial).setStep(ChangedTutorialSteps.USE_ABILITY);
            } else {
               if (this.timeWaiting >= 300 && this.toast == null) {
                  this.toast = new TutorialToast(Icons.MOUSE, TITLE, DESCRIPTION, false);
                  this.tutorial.getMinecraft().getToasts().addToast(this.toast);
               }
            }
         }
      }
   }

   public void clear() {
      if (this.toast != null) {
         this.toast.hide();
         this.toast = null;
      }
   }
}
