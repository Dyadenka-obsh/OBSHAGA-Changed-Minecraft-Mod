package net.ltxprogrammer.changed.entity.ai;

import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.function.Predicate;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.util.Cacheable;
import net.ltxprogrammer.changed.util.CollectionUtil;
import net.minecraft.world.entity.ai.goal.Goal;

public class UseAbilityGoal extends Goal {
   private final Cacheable<Map<AbstractAbility<?>, Pair<Predicate<AbstractAbilityInstance>, AbstractAbilityInstance>>> abilitiesCache;
   private final ChangedEntity latex;
   public AbstractAbility<?> selectedAbility = null;

   public UseAbilityGoal(Cacheable<Map<AbstractAbility<?>, Pair<Predicate<AbstractAbilityInstance>, AbstractAbilityInstance>>> abilities, ChangedEntity latex) {
      this.abilitiesCache = abilities;
      this.latex = latex;
   }

   public AbstractAbilityInstance getSelectedAbility() {
      Map<AbstractAbility<?>, Pair<Predicate<AbstractAbilityInstance>, AbstractAbilityInstance>> abilities = this.abilitiesCache.get();
      return abilities.containsKey(this.selectedAbility) ? (AbstractAbilityInstance)abilities.get(this.selectedAbility).getSecond() : null;
   }

   public boolean canUse() {
      return !this.abilitiesCache.get().isEmpty();
   }

   public AbstractAbilityInstance reselectNewAbility() {
      Map<AbstractAbility<?>, Pair<Predicate<AbstractAbilityInstance>, AbstractAbilityInstance>> abilities = this.abilitiesCache.get();
      AbstractAbilityInstance selected = this.getSelectedAbility();
      if (selected != null && (selected.getController().isCoolingDown() || !((Predicate)abilities.get(this.selectedAbility).getFirst()).test(selected))) {
         this.selectedAbility = null;
         selected.getUseType().check(false, selected.getController().exchangeKeyState(false), true, selected.getController());
      }

      if (this.selectedAbility == null) {
         CollectionUtil.shuffle(abilities.entrySet().stream(), this.latex.level().random)
            .forEach(
               entry -> {
                  if (this.selectedAbility == null
                     && ((Predicate)entry.getValue().getFirst()).test((AbstractAbilityInstance)entry.getValue().getSecond())
                     && !((AbstractAbilityInstance)entry.getValue().getSecond()).getController().isCoolingDown()) {
                     this.selectedAbility = entry.getKey();
                  }
               }
            );
         selected = this.getSelectedAbility();
      }

      return selected;
   }

   public void tick() {
      super.tick();
      this.abilitiesCache.get().forEach((ability, instance) -> ((AbstractAbilityInstance)instance.getSecond()).getController().tickCoolDown());
      AbstractAbilityInstance selected = this.reselectNewAbility();
      if (selected != null) {
         AbstractAbility.Controller controller = selected.getController();
         selected.getUseType().check(true, controller.exchangeKeyState(true), true, controller);
      }
   }
}
