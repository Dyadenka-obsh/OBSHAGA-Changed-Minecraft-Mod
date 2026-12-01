package net.ltxprogrammer.changed.item;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.animation.AnimationEvent;
import net.ltxprogrammer.changed.entity.animation.StunAnimationParameters;
import net.ltxprogrammer.changed.init.ChangedAnimationEvents;
import net.ltxprogrammer.changed.init.ChangedEffects;
import net.ltxprogrammer.changed.init.ChangedParticles;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.util.Cacheable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TscWeapon extends Item {
   private static final ResourceLocation BASE_ENTITY_RANGE_ID = Changed.modResource("weapon_entity_reach");
   private final Cacheable<ItemAttributeModifiers> defaultModifiers = new Cacheable<>() {
      @Override
      protected ItemAttributeModifiers initialGet() {
         return ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, TscWeapon.this.attackDamage(), Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, TscWeapon.this.attackSpeed(), Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(BASE_ENTITY_RANGE_ID, TscWeapon.this.attackRange(), Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.MAINHAND)
            .build();
      }
   };

   public TscWeapon(Properties properties) {
      super(properties);
   }

   @Override
   public boolean canAttackBlock(BlockState blockState, Level level, BlockPos blockPos, Player player) {
      return !player.isCreative();
   }

   public int attackStun() {
      return 0;
   }

   public abstract double attackDamage();

   public abstract double attackSpeed();

   public double attackRange() {
      return 1.0;
   }

   @Override
   public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
      return this.defaultModifiers.get();
   }

   public static void sweepWeapon(LivingEntity source, double attackRange) {
      double d0 = -Mth.sin(source.getYRot() * (float) (Math.PI / 180.0)) * attackRange;
      double d1 = Mth.cos(source.getYRot() * (float) (Math.PI / 180.0)) * attackRange;
      if (source.level() instanceof ServerLevel serverLevel) {
         serverLevel.sendParticles(
            (SimpleParticleType)ChangedParticles.TSC_SWEEP_ATTACK.get(),
            source.getX() + d0,
            source.getY(0.5),
            source.getZ() + d1,
            0,
            d0,
            0.0,
            d1,
            0.0
         );
      }
   }

   public static void applyShock(LivingEntity enemy, int attackStun) {
      if (!enemy.level().isClientSide) {
         ChangedSounds.broadcastSound(enemy, ChangedSounds.TSC_WEAPON_SHOCK, 1.0F, 1.0F);
         enemy.addEffect(new MobEffectInstance(ChangedEffects.SHOCK, attackStun, 0, false, false, true));
         ChangedAnimationEvents.broadcastEntityAnimation(
            enemy, (AnimationEvent<StunAnimationParameters>)ChangedAnimationEvents.SHOCK_STUN.get(), StunAnimationParameters.INSTANCE
         );
      }
   }
}
