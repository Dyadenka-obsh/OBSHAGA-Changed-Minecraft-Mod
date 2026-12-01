package net.ltxprogrammer.changed.world.features.structures.facility;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public abstract class FacilityPieceInstance extends StructurePiece {
   protected static final WeightedRandomList<WeightedPieceNeighborSupplier> NO_NEIGHBORS = WeightedRandomList.create();
   private Rotation rotation;

   protected FacilityPieceInstance(StructurePieceType type, int genDepth, BoundingBox boundingBox) {
      super(type, genDepth, boundingBox);
      this.setOrientation(Direction.NORTH);
      this.setRotation(Direction.NORTH);
   }

   public FacilityPieceInstance(StructurePieceType type, CompoundTag tag) {
      super(type, tag);
      this.setRotation(Rotation.values()[tag.getInt("R")]);
   }

   protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
      tag.putInt("R", this.rotation.ordinal());
   }

   public abstract List<StructureBlockInfo> getGluBlocks();

   public abstract void addSteps(@Nullable FacilityGenerationStack var1, List<GenStep> var2);

   public abstract boolean setupBoundingBox(StructurePiecesBuilder var1, StructureBlockInfo var2, RandomSource var3, BoundingBox var4);

   public abstract void setupBoundingBox(BlockPos var1);

   public void setupBoundingBoxOnBottomCenter(BlockPos center) {
      this.setupBoundingBox(BlockPos.ZERO);
      BlockPos offset = new BlockPos(this.boundingBox.maxX() / 2 + center.getX(), center.getY(), this.boundingBox.maxZ() / 2 + center.getZ());
      this.setupBoundingBox(offset);
   }

   public Rotation getRotation() {
      return this.rotation;
   }

   public void setRotation(Rotation rotation) {
      this.rotation = rotation;
   }

   public void setRotation(@Nullable Direction direction) {
      if (direction == null) {
         this.rotation = Rotation.NONE;
      } else {
         switch (direction) {
            case SOUTH:
               this.rotation = Rotation.CLOCKWISE_180;
               break;
            case WEST:
               this.rotation = Rotation.COUNTERCLOCKWISE_90;
               break;
            case EAST:
               this.rotation = Rotation.CLOCKWISE_90;
               break;
            default:
               this.rotation = Rotation.NONE;
         }
      }
   }

   public BlockPos getRandomStart(RandomSource random) {
      List<StructureBlockInfo> gluBlocks = this.getGluBlocks();
      return ((StructureBlockInfo)Util.getRandom(gluBlocks, random)).pos();
   }
}
