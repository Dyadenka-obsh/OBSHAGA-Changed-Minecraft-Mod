package net.ltxprogrammer.changed.entity.beast;

import java.util.List;
import java.util.function.Predicate;
import net.ltxprogrammer.changed.block.AbstractLatexBlock;
import net.ltxprogrammer.changed.entity.beast.boss.BehemothHead;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public abstract class WhiteLatexEntity extends WhiteLatexWolfMale {
   public static final Predicate<WhiteLatexEntity> IS_STANDING_ON_WHITE_LATEX = whiteLatexEntity -> !whiteLatexEntity.onGround()
         ? false
         : AbstractLatexBlock.isSurfaceOfType(
            whiteLatexEntity.level(), whiteLatexEntity.blockPosition(), Direction.DOWN, (LatexType)ChangedLatexTypes.WHITE_LATEX.get()
         );

   public WhiteLatexEntity(EntityType<? extends WhiteLatexEntity> p_19870_, Level p_19871_) {
      super(p_19870_, p_19871_);
   }

   @Nullable
   @Override
   protected Goal makeHurtByTargetGoal() {
      return new HurtByTargetGoal(this, new Class[]{WhiteLatexEntity.class}).setAlertOthers(new Class[0]);
   }

   @Override
   public void onDamagedBy(LivingEntity source) {
      super.onDamagedBy(source);
      if (source instanceof Player player && player.isCreative()) {
         return;
      }

      double d0 = this.getAttributeValue(Attributes.FOLLOW_RANGE);
      AABB aabb = AABB.unitCubeFromLowerCorner(this.position()).inflate(d0, 10.0, d0);
      this.level().getEntitiesOfClass(WhiteLatexEntity.class, aabb, EntitySelector.NO_SPECTATORS).forEach(nearby -> {
         if (nearby.getTarget() == null && !nearby.isAlliedTo(source)) {
            nearby.setTarget(source);
         }
      });
   }

   @Override
   public LatexType getLatexType() {
      return (LatexType)ChangedLatexTypes.WHITE_LATEX.get();
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide && !this.isDeadOrDying() && this.tickCount % 20 == 0) {
         List<WhiteLatexEntity> entities = this.level()
            .getEntitiesOfClass(WhiteLatexEntity.class, new AABB(this.blockPosition()).inflate(2.0), IS_STANDING_ON_WHITE_LATEX);
         if (entities.size() > 12) {
            BehemothHead behemoth = (BehemothHead)((EntityType)ChangedEntities.BEHEMOTH_HEAD.get()).create(this.level());
            if (behemoth != null) {
               behemoth.moveTo(this.position());
               if (this.level().addFreshEntity(behemoth)) {
                  entities.forEach(Entity::discard);
                  ChangedSounds.broadcastSound(behemoth, ChangedSounds.ENTITY_ENTER_LATEX, 1.0F, 1.0F);
               }
            }
         }
      }
   }

   @Override
   protected void setAttributes(AttributeMap attributes) {
      super.setAttributes(attributes);
      attributes.getInstance(Attributes.FOLLOW_RANGE).setBaseValue(16.0);
   }
}
