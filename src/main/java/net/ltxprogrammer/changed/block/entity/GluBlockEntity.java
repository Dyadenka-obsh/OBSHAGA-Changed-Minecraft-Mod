package net.ltxprogrammer.changed.block.entity;

import java.util.Arrays;
import java.util.Optional;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.ltxprogrammer.changed.init.ChangedFacilityZones;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.util.TagUtil;
import net.ltxprogrammer.changed.world.features.structures.facility.Zone;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class GluBlockEntity extends BlockEntity {
   public static final String SIZE = "size";
   public static final String HAS_DOOR = "door";
   public static final String JOINT = "joint";
   public static final String ZONE = "zone";
   public static final String FINAL_STATE = "final_state";
   private int size = 3;
   private boolean hasDoor = false;
   private GluBlockEntity.JointType jointType = GluBlockEntity.JointType.ENTRANCE;
   private Zone zone = (Zone)ChangedFacilityZones.ENTRANCE_ZONE.get();
   private String finalState = "minecraft:air";

   public GluBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)ChangedBlockEntities.GLU.get(), pos, state);
   }

   public int getSize() {
      return this.size;
   }

   public boolean getHasDoor() {
      return this.hasDoor;
   }

   public GluBlockEntity.JointType getJointType() {
      return this.jointType;
   }

   public Zone getZone() {
      return this.zone;
   }

   public String getFinalState() {
      return this.finalState;
   }

   public void setSize(int size) {
      this.size = size;
   }

   public void setHasDoor(boolean hasDoor) {
      this.hasDoor = hasDoor;
   }

   public void setJointType(GluBlockEntity.JointType type) {
      this.jointType = type;
   }

   public void setZone(Zone zone) {
      this.zone = zone;
   }

   public void setFinalState(String state) {
      this.finalState = state;
   }

   @Override
   protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putInt("size", this.size);
      tag.putBoolean("door", this.hasDoor);
      tag.putString("joint", this.jointType.getSerializedName());
      TagUtil.putResourceLocation(tag, "zone", ChangedRegistry.FACILITY_ZONES.getKey(this.zone));
      tag.putString("final_state", this.finalState);
   }

   @Override
   protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.loadAdditional(tag, registries);
      this.size = tag.getInt("size");
      this.hasDoor = tag.getBoolean("door");
      this.jointType = GluBlockEntity.JointType.byName(tag.getString("joint")).orElse(GluBlockEntity.JointType.ENTRANCE);
      this.zone = ChangedRegistry.FACILITY_ZONES.getValue(TagUtil.getResourceLocation(tag, "zone"));
      this.finalState = tag.getString("final_state");
   }

   @Override
   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   public static enum JointType implements StringRepresentable {
      ENTRANCE("entrance"),
      EXIT("exit");

      private final String name;

      private JointType(String name) {
         this.name = name;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      public static Optional<GluBlockEntity.JointType> byName(String name) {
         return Arrays.stream(values()).filter(type -> type.getSerializedName().equals(name)).findFirst();
      }

      public Component getTranslatedName() {
         return Component.translatable("glu_block.joint." + this.name);
      }

      public GluBlockEntity.JointType next() {
         int nextOrdinal = this.ordinal() + 1;
         if (nextOrdinal >= values().length) {
            nextOrdinal = 0;
         }

         return values()[nextOrdinal];
      }

      public boolean canConnectTo(GluBlockEntity.JointType other) {
         return this != other;
      }
   }
}
