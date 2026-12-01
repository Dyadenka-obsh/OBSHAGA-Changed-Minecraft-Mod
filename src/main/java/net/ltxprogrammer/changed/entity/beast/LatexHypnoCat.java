package net.ltxprogrammer.changed.entity.beast;

import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.SimpleAbilityInstance;
import net.ltxprogrammer.changed.entity.AttributePresets;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.Gender;
import net.ltxprogrammer.changed.entity.GenderedEntity;
import net.ltxprogrammer.changed.entity.PatronOC;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.level.Level;

public class LatexHypnoCat extends ChangedEntity implements GenderedEntity, PatronOC {
   protected final SimpleAbilityInstance hypnosis = this.registerAbility(
      ability -> this.wantToHypno(),
      new SimpleAbilityInstance((AbstractAbility<SimpleAbilityInstance>)ChangedAbilities.HYPNOSIS.get(), IAbstractChangedEntity.forEntity(this))
   );

   public LatexHypnoCat(EntityType<? extends LatexHypnoCat> type, Level level) {
      super(type, level);
   }

   @Override
   protected void setAttributes(AttributeMap attributes) {
      super.setAttributes(attributes);
      AttributePresets.catLike(attributes);
   }

   public int getTicksRequiredToFreeze() {
      return 200;
   }

   @Override
   public Gender getGender() {
      return Gender.MALE;
   }

   @Override
   public TransfurMode getTransfurMode() {
      return TransfurMode.REPLICATION;
   }

   public boolean wantToHypno() {
      return this.getTarget() != null;
   }

   @Override
   public Color3 getTransfurColor(TransfurCause cause) {
      return Color3.getColor("#333333");
   }
}
