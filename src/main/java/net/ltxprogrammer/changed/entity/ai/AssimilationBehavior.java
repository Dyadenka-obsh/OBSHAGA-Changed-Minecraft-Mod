package net.ltxprogrammer.changed.entity.ai;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.world.enchantments.LatexProtectionEnchantment;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public interface AssimilationBehavior {
   void stepAssimilate();

   boolean willAssimilate();

   AssimilationBehavior appendTransfurListener(Consumer<IAbstractChangedEntity> var1);

   static AssimilationBehavior progressPlayerThenTransfur(
      final Player player, final DamageSource source, final float transfurProgress, final Supplier<IAbstractChangedEntity> transfurLogic
   ) {
      return new AssimilationBehavior() {
         @Override
         public void stepAssimilate() {
            boolean justHit = player.invulnerableTime == 20 && player.hurtDuration == 10;
            if (!player.isSpectator() && !player.isCreative() && (player.invulnerableTime <= 10 || justHit)) {
               float scaledDamage = LatexProtectionEnchantment.getLatexProtection(player, transfurProgress);
               if (!(scaledDamage <= 0.0F)) {
                  player.invulnerableTime = 20;
                  player.hurtDuration = 10;
                  player.hurtTime = player.hurtDuration;
                  player.setLastHurtByMob(null);
                  float old = ProcessTransfur.getPlayerTransfurProgress(player);
                  float next = old + scaledDamage;
                  float max = (float)ProcessTransfur.getEntityTransfurTolerance(player);
                  ProcessTransfur.setPlayerTransfurProgress(player, next);
                  if (next >= max && old < max) {
                     transfurLogic.get();
                  } else {
                     player.level().broadcastDamageEvent(player, source);
                     player.playHurtSound(source);
                  }
               }
            }
         }

         @Override
         public boolean willAssimilate() {
            boolean justHit = player.invulnerableTime == 20 && player.hurtDuration == 10;
            if (player.isSpectator() || player.isCreative()) {
               return false;
            } else if (player.invulnerableTime > 10 && !justHit) {
               return false;
            } else {
               float scaledDamage = LatexProtectionEnchantment.getLatexProtection(player, transfurProgress);
               if (scaledDamage <= 0.0F) {
                  return false;
               } else {
                  float old = ProcessTransfur.getPlayerTransfurProgress(player);
                  float next = old + scaledDamage;
                  float max = (float)ProcessTransfur.getEntityTransfurTolerance(player);
                  return next >= max && old < max;
               }
            }
         }

         @Override
         public AssimilationBehavior appendTransfurListener(Consumer<IAbstractChangedEntity> nextTransfurLogic) {
            return AssimilationBehavior.progressPlayerThenTransfur(player, source, transfurProgress, () -> {
               IAbstractChangedEntity variant = transfurLogic.get();
               nextTransfurLogic.accept(variant);
               return variant;
            });
         }
      };
   }

   static AssimilationBehavior progressThenTransfur(
      final LivingEntity target, final DamageSource source, final float transfurProgress, final Supplier<IAbstractChangedEntity> transfurLogic
   ) {
      return target instanceof Player player ? progressPlayerThenTransfur(player, source, transfurProgress, transfurLogic) : new AssimilationBehavior() {
         @Override
         public void stepAssimilate() {
            if (!target.level().isClientSide) {
               float scaledDamage = LatexProtectionEnchantment.getLatexProtection(target, transfurProgress);
               float scale = 20.0F / Math.max(0.1F, (float)ProcessTransfur.getEntityTransfurTolerance(target));
               scaledDamage *= scale;
               float health = target.getHealth();
               if (health <= scaledDamage && health > 0.0F) {
                  transfurLogic.get();
               } else {
                  target.hurt(source, scaledDamage);
               }
            }
         }

         @Override
         public boolean willAssimilate() {
            float scaledDamage = LatexProtectionEnchantment.getLatexProtection(target, transfurProgress);
            float scale = 20.0F / Math.max(0.1F, (float)ProcessTransfur.getEntityTransfurTolerance(target));
            scaledDamage *= scale;
            float health = target.getHealth();
            return health <= scaledDamage && health > 0.0F;
         }

         @Override
         public AssimilationBehavior appendTransfurListener(Consumer<IAbstractChangedEntity> nextTransfurLogic) {
            return AssimilationBehavior.progressThenTransfur(target, source, transfurProgress, () -> {
               IAbstractChangedEntity variant = transfurLogic.get();
               nextTransfurLogic.accept(variant);
               return variant;
            });
         }
      };
   }

   static AssimilationBehavior instant(final Level level, final Supplier<IAbstractChangedEntity> transfurLogic) {
      return new AssimilationBehavior() {
         @Override
         public void stepAssimilate() {
            if (!level.isClientSide) {
               transfurLogic.get();
            }
         }

         @Override
         public boolean willAssimilate() {
            return true;
         }

         @Override
         public AssimilationBehavior appendTransfurListener(Consumer<IAbstractChangedEntity> nextTransfurLogic) {
            return AssimilationBehavior.instant(level, () -> {
               IAbstractChangedEntity variant = transfurLogic.get();
               nextTransfurLogic.accept(variant);
               return variant;
            });
         }
      };
   }
}
