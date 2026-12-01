package net.ltxprogrammer.changed.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.function.BiPredicate;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ReputationEventHandler;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerDataHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({Villager.class})
public abstract class VillagerMixin extends AbstractVillager implements ReputationEventHandler, VillagerDataHolder {
   protected VillagerMixin(EntityType<? extends AbstractVillager> p_21368_, Level p_21369_) {
      super(p_21368_, p_21369_);
   }

   @WrapMethod(
      method = {"getPlayerReputation"}
   )
   protected int andApplyPenalty(Player player, Operation<Integer> original) {
      int total = (Integer)original.call(new Object[]{player});
      if (player.isCreative()) {
         return total;
      } else {
         int penalty = ProcessTransfur.getPlayerTransfurVariantSafe(player)
               .filter(
                  variant -> variant.getParent().scares == null
                        ? false
                        : ((BiPredicate<ChangedEntity, PathfinderMob>)variant.getParent().scares).test(variant.getChangedEntity(), this)
               )
               .isPresent()
            ? -120
            : 0;
         return total + penalty;
      }
   }
}
