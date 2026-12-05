package net.ltxprogrammer.changed.block;

import net.ltxprogrammer.changed.block.entity.GluBlockEntity;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.util.TagUtil;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.ltxprogrammer.changed.world.features.structures.facility.Zone;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class GluBlock extends Block implements EntityBlock, GameMasterBlock {
   public static final EnumProperty<FrontAndTop> ORIENTATION = BlockStateProperties.ORIENTATION;

   public GluBlock() {
      super(Properties.of().requiresCorrectToolForDrops().strength(-1.0F, 3600000.0F).noLootTable());
      this.registerDefaultState(this.stateDefinition.any().setValue(ORIENTATION, FrontAndTop.NORTH_UP));
   }

   public static BlockPos getConnection(BlockPos gluPos, BlockState gluState) {
      return gluPos.relative(gluState.getValue(ORIENTATION).front());
   }

   public static Zone getZone(CompoundTag nbt) {
      if (nbt == null || !nbt.contains("zone")) {
         return null;
      }
      return ChangedRegistry.FACILITY_ZONES.getValue(TagUtil.getResourceLocation(nbt, "zone"));
   }

   @Override
   public BlockState rotate(BlockState state, Rotation rotation) {
      return state.setValue(ORIENTATION, rotation.rotation().rotate(state.getValue(ORIENTATION)));
   }

   @Override
   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.setValue(ORIENTATION, mirror.rotation().rotate(state.getValue(ORIENTATION)));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Direction front = context.getClickedFace();
      Direction top;
      if (front.getAxis() == Axis.Y) {
         top = context.getHorizontalDirection().getOpposite();
      } else {
         top = Direction.UP;
      }

      return this.defaultBlockState().setValue(ORIENTATION, FrontAndTop.fromFrontAndTop(front, top));
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(ORIENTATION);
   }

   public static boolean canConnect(BlockState stateA, CompoundTag nbtA, BlockState stateB, CompoundTag nbtB) {
      if (stateA.getBlock() != stateB.getBlock()) {
         return false;
      } else if (stateA.getBlock() != ChangedBlocks.GLU_BLOCK.get()) {
         return false;
      } else {
         FrontAndTop orientA = stateA.getValue(ORIENTATION);
         FrontAndTop orientB = stateB.getValue(ORIENTATION);
         if (orientA.front().getAxis() == Axis.Y && orientA.front() != orientB.front().getOpposite()) {
            return false;
         } else if (orientA.front().getAxis() == Axis.Y && orientA.top() != orientB.top()) {
            return false;
         } else if (orientA.front().getAxis() != Axis.Y && orientA.front() != orientB.front().getOpposite()) {
            return false;
         } else {
            Zone zoneA = getZone(nbtA);
            Zone zoneB = getZone(nbtB);
            if (zoneA != null && zoneB != null && zoneA.canConnectTo(zoneB)) {
               GluBlockEntity.JointType jointA = GluBlockEntity.JointType.byName(nbtA.getString("joint")).orElseThrow();
               GluBlockEntity.JointType jointB = GluBlockEntity.JointType.byName(nbtB.getString("joint")).orElseThrow();
               if (!jointA.canConnectTo(jointB)) {
                  return false;
               } else {
                  return nbtA.getBoolean("door") && nbtB.getBoolean("door") ? false : nbtA.getInt("size") == nbtB.getInt("size");
               }
            } else {
               return false;
            }
         }
      }
   }

   @Override
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
      BlockEntity blockentity = level.getBlockEntity(pos);
      if (blockentity instanceof GluBlockEntity && player.canUseGameMasterBlocks()) {
         UniversalDist.openGluBlock(player, blockentity);
         return InteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return InteractionResult.PASS;
      }
   }

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new GluBlockEntity(pos, state);
   }
}
