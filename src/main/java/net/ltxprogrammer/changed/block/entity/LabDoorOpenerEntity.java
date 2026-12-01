package net.ltxprogrammer.changed.block.entity;

import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.block.AbstractLabDoor;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

public class LabDoorOpenerEntity extends BlockEntity {
   private final OpenableDoor door;
   private final Map<BlockState, AABB> detectionSize = new HashMap<>();

   public LabDoorOpenerEntity(BlockPos pos, BlockState state, OpenableDoor door) {
      super((BlockEntityType)ChangedBlockEntities.LAB_DOOR_OPENER.get(), pos, state);
      this.door = door;
   }

   public static boolean canOpenDoor(@Nullable LivingEntity entity) {
      if (entity == null) {
         return false;
      } else if (entity instanceof Player player) {
         return !player.isSpectator();
      } else if (entity.getType().is(ChangedTags.EntityTypes.CANNOT_OPEN_LAB_DOORS)) {
         return false;
      } else {
         return entity instanceof ChangedEntity ? true : entity.getType().is(ChangedTags.EntityTypes.CAN_OPEN_LAB_DOORS);
      }
   }

   private void tick(Level level, BlockPos pos, BlockState state) {
      boolean wantedState = !level.getEntitiesOfClass(
            LivingEntity.class, this.detectionSize.computeIfAbsent(state, s -> this.door.getDetectionSize(s, level, pos)), LabDoorOpenerEntity::canOpenDoor
         )
         .isEmpty();
      if (wantedState != this.door.isOpen(state, level, pos)) {
         if (wantedState) {
            this.door.openDoor(state, level, pos);
         } else {
            this.door.closeDoor(state, level, pos);
         }
      }
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, LabDoorOpenerEntity blockEntity) {
      if (!state.getProperties().contains(BlockStateProperties.POWERED) || (Boolean)state.getValue(AbstractLabDoor.POWERED)) {
         blockEntity.tick(level, pos, state);
      }
   }
}
