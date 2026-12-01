package net.ltxprogrammer.changed.tutorial;

import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.init.ChangedKeyMappings;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import net.minecraft.client.gui.components.toasts.TutorialToast.Icons;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.tutorial.Tutorial;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class UseAbilityTutorialStep implements ChangedTutorialInstance {
   private static final int HINT_DELAY = 0;
   private static final Component TITLE = Component.translatable("changed.tutorial.use_ability.title");
   private static final Component DESCRIPTION = Component.translatable(
      "changed.tutorial.use_ability.description", new Object[]{ChangedTutorial.key(ChangedKeyMappings.USE_ABILITY)}
   );
   private final Tutorial tutorial;
   private TutorialToast toast;
   private int timeWaiting;

   public UseAbilityTutorialStep(Tutorial tutorial) {
      this.tutorial = tutorial;
   }

   public void tick() {
      this.timeWaiting++;
      LocalPlayer player = Minecraft.getInstance().player;
      if (!ProcessTransfur.isPlayerTransfurred(player)) {
         this.tutorial.setStep(TutorialSteps.NONE);
      } else {
         if (this.timeWaiting >= 0 && this.toast == null) {
            this.toast = new TutorialToast(Icons.MOUSE, TITLE, DESCRIPTION, false);
            this.tutorial.getMinecraft().getToasts().addToast(this.toast);
         }
      }
   }

   @Override
   public void onUseAbility(AbstractAbilityInstance abilityInstance) {
      ((ChangedTutorial)this.tutorial).setStep(ChangedTutorialSteps.NONE);
   }

   public void clear() {
      if (this.toast != null) {
         this.toast.hide();
         this.toast = null;
      }
   }
}
