package net.ltxprogrammer.changed.entity.beast;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import java.util.Map;
import java.util.Objects;
import net.ltxprogrammer.changed.block.WhiteLatexTransportInterface;
import net.ltxprogrammer.changed.entity.AccessoryEntities;
import net.ltxprogrammer.changed.entity.AttributePresets;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.ModifiableEntity;
import net.ltxprogrammer.changed.entity.ModificationVector;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CustomLatexEntity extends ChangedEntity implements LatexTaur<CustomLatexEntity>, ModifiableEntity {
   public static final EntityDataAccessor<Integer> DATA_FORM_FLAGS = SynchedEntityData.defineId(CustomLatexEntity.class, EntityDataSerializers.INT);
   private int formFlagsLast = -1;
   private final Map<String, ModificationVector> modificationVectors;

   public void updateShape() {
      this.setAttributes(this.getAttributes());
      this.refreshDimensions();
      ProcessTransfur.ifPlayerTransfurred(this.getUnderlyingPlayer(), variant -> {
         variant.breatheMode = switch (this.getTailType()) {
            case SHARK -> TransfurVariant.BreatheMode.ANY;
            default -> TransfurVariant.BreatheMode.NORMAL;
         };
         if (this.getLegType() == CustomLatexEntity.LegType.MERMAID) {
            variant.breatheMode = TransfurVariant.BreatheMode.ANY;
         }

         variant.refreshAttributes();
      });
      AccessoryEntities.INSTANCE.forceReloadAccessories(this.maybeGetUnderlying());
      this.formFlagsLast = this.getRawFormFlags();
   }

   public EntityType<?> getEntityTypeForAccessories() {
      switch (this.getLegType()) {
         case CENTAUR:
            return (EntityType<?>)ChangedEntities.WHITE_LATEX_CENTAUR.get();
         case MERMAID:
            return (EntityType<?>)ChangedEntities.LATEX_SIREN.get();
         default:
            return (EntityType<?>)ChangedEntities.WHITE_WOLF_MALE.get();
      }
   }

   protected EntityDimensions getDimensionsForForm() {
      return switch (this.getLegType()) {
         case CENTAUR -> EntityDimensions.scalable(1.1F, 2.0F);
         case MERMAID -> EntityDimensions.scalable(0.7F, 1.58625F);
         default -> EntityDimensions.scalable(0.7F, 1.93F);
      };
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      EntityDimensions core = this.getDimensionsForForm();
      if (WhiteLatexTransportInterface.isEntityInWhiteLatex(this.maybeGetUnderlying())) {
         return EntityDimensions.scalable(core.width(), core.width());
      } else {
         return (switch ((Pose)Objects.requireNonNullElse(this.overridePose, pose)) {
            case STANDING -> core;
            case SLEEPING -> SLEEPING_DIMENSIONS;
            case FALL_FLYING, SWIMMING, SPIN_ATTACK -> EntityDimensions.scalable(core.width(), core.width());
            case CROUCHING -> EntityDimensions.scalable(core.width(), core.height() - 0.3F);
            case DYING -> EntityDimensions.fixed(0.2F, 0.2F);
            default -> core;
         }).scale(this.getBasicPlayerInfo().getSize(this) * this.getScale());
      }
   }

   public int getRawFormFlags() {
      return (Integer)this.entityData.get(DATA_FORM_FLAGS);
   }

   public void setRawFormFlags(int flags) {
      this.entityData.set(DATA_FORM_FLAGS, flags);
      this.updateShape();
   }

   public CustomLatexEntity.TorsoType getTorsoType() {
      return CustomLatexEntity.TorsoType.fromFlags((Integer)this.entityData.get(DATA_FORM_FLAGS));
   }

   public CustomLatexEntity.HairType getHairType() {
      return CustomLatexEntity.HairType.fromFlags((Integer)this.entityData.get(DATA_FORM_FLAGS));
   }

   public CustomLatexEntity.EarType getEarType() {
      return CustomLatexEntity.EarType.fromFlags((Integer)this.entityData.get(DATA_FORM_FLAGS));
   }

   public CustomLatexEntity.TailType getTailType() {
      return CustomLatexEntity.TailType.fromFlags((Integer)this.entityData.get(DATA_FORM_FLAGS));
   }

   public CustomLatexEntity.LegType getLegType() {
      return CustomLatexEntity.LegType.fromFlags((Integer)this.entityData.get(DATA_FORM_FLAGS));
   }

   public CustomLatexEntity.ArmType getArmType() {
      return CustomLatexEntity.ArmType.fromFlags((Integer)this.entityData.get(DATA_FORM_FLAGS));
   }

   public CustomLatexEntity.ScaleType getScaleType() {
      return CustomLatexEntity.ScaleType.fromFlags((Integer)this.entityData.get(DATA_FORM_FLAGS));
   }

   public void setTorsoType(CustomLatexEntity.TorsoType type) {
      int flags = (Integer)this.entityData.get(DATA_FORM_FLAGS);
      flags ^= flags & 15;
      flags |= type.ordinal();
      this.entityData.set(DATA_FORM_FLAGS, flags);
      this.updateShape();
   }

   public void setHairType(CustomLatexEntity.HairType type) {
      int flags = (Integer)this.entityData.get(DATA_FORM_FLAGS);
      flags ^= flags & 240;
      flags |= type.ordinal() << 4;
      this.entityData.set(DATA_FORM_FLAGS, flags);
      this.updateShape();
   }

   public void setEarType(CustomLatexEntity.EarType type) {
      int flags = (Integer)this.entityData.get(DATA_FORM_FLAGS);
      flags ^= flags & 3840;
      flags |= type.ordinal() << 8;
      this.entityData.set(DATA_FORM_FLAGS, flags);
      this.updateShape();
   }

   public void setTailType(CustomLatexEntity.TailType type) {
      int flags = (Integer)this.entityData.get(DATA_FORM_FLAGS);
      flags ^= flags & 61440;
      flags |= type.ordinal() << 12;
      this.entityData.set(DATA_FORM_FLAGS, flags);
      this.updateShape();
   }

   public void setLegType(CustomLatexEntity.LegType type) {
      int flags = (Integer)this.entityData.get(DATA_FORM_FLAGS);
      flags ^= flags & 983040;
      flags |= type.ordinal() << 16;
      this.entityData.set(DATA_FORM_FLAGS, flags);
      this.updateShape();
   }

   public void setArmType(CustomLatexEntity.ArmType type) {
      int flags = (Integer)this.entityData.get(DATA_FORM_FLAGS);
      flags ^= flags & 15728640;
      flags |= type.ordinal() << 20;
      this.entityData.set(DATA_FORM_FLAGS, flags);
      this.updateShape();
   }

   public void setScaleType(CustomLatexEntity.ScaleType type) {
      int flags = (Integer)this.entityData.get(DATA_FORM_FLAGS);
      flags ^= flags & 251658240;
      flags |= type.ordinal() << 24;
      this.entityData.set(DATA_FORM_FLAGS, flags);
      this.updateShape();
   }

   protected void buildModificationVectors(Builder<String, ModificationVector> builder) {
      builder.put(
         "torsoType", ModificationVector.simpleEnum(CustomLatexEntity.TorsoType.class, this::getTorsoType, this::setTorsoType, "changed.stasis.modify.torso")
      );
      builder.put(
         "hairType", ModificationVector.simpleEnum(CustomLatexEntity.HairType.class, this::getHairType, this::setHairType, "changed.stasis.modify.hair")
      );
      builder.put("earType", ModificationVector.simpleEnum(CustomLatexEntity.EarType.class, this::getEarType, this::setEarType, "changed.stasis.modify.ears"));
      builder.put(
         "tailType", ModificationVector.simpleEnum(CustomLatexEntity.TailType.class, this::getTailType, this::setTailType, "changed.stasis.modify.tail")
      );
      builder.put("legType", ModificationVector.simpleEnum(CustomLatexEntity.LegType.class, this::getLegType, this::setLegType, "changed.stasis.modify.legs"));
      builder.put("armType", ModificationVector.simpleEnum(CustomLatexEntity.ArmType.class, this::getArmType, this::setArmType, "changed.stasis.modify.arms"));
      builder.put(
         "scaleType", ModificationVector.simpleEnum(CustomLatexEntity.ScaleType.class, this::getScaleType, this::setScaleType, "changed.stasis.modify.scale")
      );
   }

   @Override
   public Map<String, ModificationVector> getModificationVectors() {
      return this.modificationVectors;
   }

   public CustomLatexEntity(EntityType<? extends ChangedEntity> type, Level level) {
      super(type, level);
      Builder<String, ModificationVector> builder = ImmutableMap.builder();
      this.buildModificationVectors(builder);
      this.modificationVectors = builder.build();
   }

   @Override
   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_FORM_FLAGS, 0);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("RawFormFlags", this.getRawFormFlags());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("RawFormFlags")) {
         this.setRawFormFlags(tag.getInt("RawFormFlags"));
      }
   }

   @Override
   public CompoundTag savePlayerVariantData() {
      CompoundTag tag = super.savePlayerVariantData();
      tag.putInt("RawFormFlags", this.getRawFormFlags());
      return tag;
   }

   @Override
   public void readPlayerVariantData(CompoundTag tag) {
      super.readPlayerVariantData(tag);
      if (tag.contains("RawFormFlags")) {
         this.setRawFormFlags(tag.getInt("RawFormFlags"));
      }
   }

   @Override
   public Color3 getHairColor(int layer) {
      return null;
   }

   @Override
   public TransfurMode getTransfurMode() {
      return TransfurMode.ABSORPTION;
   }

   public float getScale() {
      return this.getScaleType().bbScale * super.getScale();
   }

   @NotNull
   @Override
   public EntityShape getEntityShape() {
      return switch (this.getLegType()) {
         case BIPEDAL -> EntityShape.ANTHRO;
         case CENTAUR -> EntityShape.TAUR;
         case MERMAID -> EntityShape.MER;
      };
   }

   @Override
   protected void setAttributes(AttributeMap attributes) {
      super.setAttributes(attributes);
      attributes.getInstance(Attributes.STEP_HEIGHT).setBaseValue(computeStepHeightOffset(0.7));
      switch (this.getLegType()) {
         case CENTAUR:
            attributes.getInstance(Attributes.MOVEMENT_SPEED).setBaseValue(1.2);
            attributes.getInstance(NeoForgeMod.SWIM_SPEED).setBaseValue(0.9);
            attributes.getInstance(Attributes.MAX_HEALTH).setBaseValue(30.0);
            attributes.getInstance(Attributes.STEP_HEIGHT).setBaseValue(computeStepHeightOffset(1.1));
            attributes.getInstance(ChangedAttributes.JUMP_STRENGTH).setBaseValue(1.25);
            break;
         case MERMAID:
            attributes.getInstance(Attributes.MOVEMENT_SPEED).setBaseValue(0.34);
            attributes.getInstance(NeoForgeMod.SWIM_SPEED).setBaseValue(5.58);
            attributes.getInstance(Attributes.MAX_HEALTH).setBaseValue(28.0);
            break;
         default:
            switch (this.getTailType()) {
               case WOLF:
                  AttributePresets.wolfLike(attributes);
                  break;
               case CAT:
                  AttributePresets.catLike(attributes);
                  break;
               case DRAGON:
                  AttributePresets.dragonLike(attributes);
                  break;
               case SHARK:
                  AttributePresets.sharkLike(attributes);
                  break;
               default:
                  AttributePresets.playerLike(attributes);
            }
      }
   }

   @Override
   public void variantTick(Level level) {
      super.variantTick(level);
      if (this.getRawFormFlags() != this.formFlagsLast) {
         this.updateShape();
      }
   }

   public void equipSaddle(@Nullable SoundSource source) {
      this.equipSaddle(this, source);
   }

   public boolean isSaddled() {
      return this.isSaddled(this);
   }

   protected void doPlayerRide(Player player) {
      this.doPlayerRide(this, player);
   }

   @Override
   public Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
      return super.getPassengerAttachmentPoint(entity, dimensions, partialTick).add(0.0, this.getTorsoYOffset(this) - 0.125, 0.0);
   }

   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (this.isSaddled()) {
         this.doPlayerRide(player);
         return InteractionResult.sidedSuccess(this.level().isClientSide);
      } else {
         return InteractionResult.PASS;
      }
   }

   public static enum ArmType implements StringRepresentable {
      GENERIC("generic"),
      WYVERN("wyvern"),
      SHARK("shark");

      public final String serialName;

      private ArmType(String serialName) {
         this.serialName = serialName;
      }

      public String getSerializedName() {
         return this.serialName;
      }

      public CustomLatexEntity.ArmType cycle() {
         return values()[this.ordinal() + 1 >= values().length ? 0 : this.ordinal() + 1];
      }

      public static CustomLatexEntity.ArmType fromFlags(int flags) {
         int type = flags >> 20 & 15;
         return type >= values().length ? GENERIC : values()[type];
      }

      public int setFlags(int flags) {
         flags ^= flags & 15728640;
         return flags | this.ordinal() << 20;
      }
   }

   public static enum EarType implements StringRepresentable {
      WOLF("wolf"),
      CAT("cat"),
      DRAGON("dragon"),
      SHARK("shark");

      public final String serialName;

      private EarType(String serialName) {
         this.serialName = serialName;
      }

      public String getSerializedName() {
         return this.serialName;
      }

      public CustomLatexEntity.EarType cycle() {
         return values()[this.ordinal() + 1 >= values().length ? 0 : this.ordinal() + 1];
      }

      public static CustomLatexEntity.EarType fromFlags(int flags) {
         int type = flags >> 8 & 15;
         return type >= values().length ? WOLF : values()[type];
      }

      public int setFlags(int flags) {
         flags ^= flags & 3840;
         return flags | this.ordinal() << 8;
      }
   }

   public static enum HairType implements StringRepresentable {
      BALD("bald"),
      SHORT("short"),
      LONG("long");

      public final String serialName;

      private HairType(String serialName) {
         this.serialName = serialName;
      }

      public String getSerializedName() {
         return this.serialName;
      }

      public CustomLatexEntity.HairType cycle() {
         return values()[this.ordinal() + 1 >= values().length ? 0 : this.ordinal() + 1];
      }

      public static CustomLatexEntity.HairType fromFlags(int flags) {
         int type = flags >> 4 & 15;
         return type >= values().length ? BALD : values()[type];
      }

      public int setFlags(int flags) {
         flags ^= flags & 240;
         return flags | this.ordinal() << 4;
      }
   }

   public static enum LegType implements StringRepresentable {
      BIPEDAL("bipedal"),
      CENTAUR("centaur"),
      MERMAID("mermaid");

      public final String serialName;

      private LegType(String serialName) {
         this.serialName = serialName;
      }

      public String getSerializedName() {
         return this.serialName;
      }

      public CustomLatexEntity.LegType cycle() {
         return values()[this.ordinal() + 1 >= values().length ? 0 : this.ordinal() + 1];
      }

      public static CustomLatexEntity.LegType fromFlags(int flags) {
         int type = flags >> 16 & 15;
         return type >= values().length ? BIPEDAL : values()[type];
      }

      public int setFlags(int flags) {
         flags ^= flags & 983040;
         return flags | this.ordinal() << 16;
      }
   }

   public static enum ScaleType implements StringRepresentable {
      NORMAL("normal", 1.0F, 1.0F, 1.0F),
      BUFF("buff", 1.125F, 1.0F, 1.15F),
      SMALL("small", 0.85F, 1.0F, 0.85F);

      public final String serialName;
      public final float bodyScale;
      public final float headScale;
      public final float bbScale;

      private ScaleType(String serialName, float bodyScale, float headScale, float bbScale) {
         this.serialName = serialName;
         this.bodyScale = bodyScale;
         this.headScale = headScale;
         this.bbScale = bbScale;
      }

      public String getSerializedName() {
         return this.serialName;
      }

      public CustomLatexEntity.ScaleType cycle() {
         return values()[this.ordinal() + 1 >= values().length ? 0 : this.ordinal() + 1];
      }

      public static CustomLatexEntity.ScaleType fromFlags(int flags) {
         int type = flags >> 24 & 15;
         return type >= CustomLatexEntity.TailType.values().length ? NORMAL : values()[type];
      }

      public int setFlags(int flags) {
         flags ^= flags & 251658240;
         return flags | this.ordinal() << 24;
      }
   }

   public static enum TailType implements StringRepresentable {
      WOLF("wolf"),
      CAT("cat"),
      DRAGON("dragon"),
      SHARK("shark");

      public final String serialName;

      private TailType(String serialName) {
         this.serialName = serialName;
      }

      public String getSerializedName() {
         return this.serialName;
      }

      public CustomLatexEntity.TailType cycle() {
         return values()[this.ordinal() + 1 >= values().length ? 0 : this.ordinal() + 1];
      }

      public static CustomLatexEntity.TailType fromFlags(int flags) {
         int type = flags >> 12 & 15;
         return type >= values().length ? WOLF : values()[type];
      }

      public int setFlags(int flags) {
         flags ^= flags & 61440;
         return flags | this.ordinal() << 12;
      }
   }

   public static enum TorsoType implements StringRepresentable {
      GENERIC("generic"),
      CHISELED("chiseled"),
      FEMALE("female"),
      HEAVY("heavy");

      public final String serialName;

      private TorsoType(String serialName) {
         this.serialName = serialName;
      }

      public String getSerializedName() {
         return this.serialName;
      }

      public CustomLatexEntity.TorsoType cycle() {
         return values()[this.ordinal() + 1 >= values().length ? 0 : this.ordinal() + 1];
      }

      public static CustomLatexEntity.TorsoType fromFlags(int flags) {
         int type = flags & 15;
         return type >= values().length ? GENERIC : values()[type];
      }

      public int setFlags(int flags) {
         flags ^= flags & 15;
         return flags | this.ordinal();
      }
   }
}
