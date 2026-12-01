package net.ltxprogrammer.changed.process;

import java.util.concurrent.atomic.AtomicInteger;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.init.ChangedDamageSources;
import net.ltxprogrammer.changed.init.ChangedGameRules;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public class Pale {
   public static int THRESHOLD_IMMUNE_MAX = 1200;
   public static int THRESHOLD_MINIMAL_DAMAGE = 24000;
   public static int THRESHOLD_SMALL_DAMAGE = 48000;
   public static int THRESHOLD_LARGE_DAMAGE = 60000;
   public static int THRESHOLD_DEATH = 72000;

   public static void setPaleExposure(Player player, int level) {
      if (player instanceof PlayerDataExtension ext) {
         ext.setPaleExposure(level);
      }
   }

   public static int getPaleExposure(Player player) {
      return player instanceof PlayerDataExtension ext ? ext.getPaleExposure() : 0;
   }

   public static boolean isCured(Player player) {
      return ProcessTransfur.isPlayerTransfurred(player) && getPaleExposure(player) < 0;
   }

   public static boolean tryCure(Player player) {
      if (ProcessTransfur.isPlayerTransfurred(player)) {
         setPaleExposure(player, -2000);
         return true;
      } else {
         return false;
      }
   }

   public static void tickPaleExposure(Player player) {
      if (!isCured(player) && player.level().getGameRules().getBoolean(ChangedGameRules.RULE_DO_PALE) && !player.isCreative() && !player.isSpectator()) {
         int exposure = getPaleExposure(player);
         boolean wearingMask = false;
         AtomicInteger localExposure = new AtomicInteger(0);
         player.level().getEntitiesOfClass(LivingEntity.class, new AABB(player.blockPosition()).inflate(1.5)).forEach(livingEntity -> {
            if (player != livingEntity) {
               if (livingEntity.getType().is(ChangedTags.EntityTypes.PALE_SMALL_EXPOSURE)) {
                  localExposure.addAndGet(wearingMask ? 0 : 1);
               } else if (livingEntity.getType().is(ChangedTags.EntityTypes.PALE_LARGE_EXPOSURE)) {
                  localExposure.addAndGet(wearingMask ? 1 : 2);
               } else if (livingEntity instanceof Player otherPlayer) {
                  int otherExposure = getPaleExposure(otherPlayer);
                  if (otherExposure < THRESHOLD_IMMUNE_MAX) {
                     return;
                  }

                  localExposure.addAndGet(1);
                  if (otherExposure >= THRESHOLD_SMALL_DAMAGE) {
                     localExposure.addAndGet(1);
                  }

                  if (otherExposure >= THRESHOLD_LARGE_DAMAGE) {
                     localExposure.addAndGet(1);
                  }
               }
            }
         });
         exposure += localExposure.getAcquire();
         if (exposure >= 0 && exposure < THRESHOLD_IMMUNE_MAX) {
            exposure--;
         }

         if (exposure >= THRESHOLD_IMMUNE_MAX) {
            exposure++;
         }

         setPaleExposure(player, exposure);
         if (!ProcessTransfur.isPlayerTransfurred(player)) {
            if (exposure >= THRESHOLD_MINIMAL_DAMAGE && exposure < THRESHOLD_SMALL_DAMAGE) {
               if (exposure % 1200 < 5) {
                  player.hurt(ChangedDamageSources.PALE.source(player.level().registryAccess()), 1.0F);
               }
            } else if (exposure >= THRESHOLD_SMALL_DAMAGE && exposure < THRESHOLD_LARGE_DAMAGE) {
               if (exposure % 600 < 5) {
                  player.hurt(ChangedDamageSources.PALE.source(player.level().registryAccess()), 1.0F);
               }
            } else if (exposure >= THRESHOLD_LARGE_DAMAGE && exposure < THRESHOLD_DEATH) {
               if (exposure % 300 < 5) {
                  player.hurt(ChangedDamageSources.PALE.source(player.level().registryAccess()), 2.0F);
               }
            } else if (exposure >= THRESHOLD_DEATH) {
               player.hurt(ChangedDamageSources.PALE.source(player.level().registryAccess()), 2.0F);
            }
         }
      }
   }
}
