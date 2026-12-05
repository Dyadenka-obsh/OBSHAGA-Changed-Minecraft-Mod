package net.ltxprogrammer.changed.mixin;

import com.google.common.collect.Lists;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.ltxprogrammer.changed.world.features.structures.HangingBlockFixerProcessor;
import net.ltxprogrammer.changed.world.features.structures.StructureTemplateExtender;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.RandomSource;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({StructureTemplate.class})
public abstract class StructureTemplateMixin implements StructureTemplateExtender {
   @Unique
   private final List<StructureTemplateExtender.LatexCoverPalette> changed$latexCoverPalettes = Lists.newArrayList();
   @Unique
   private Map<BlockPos, StructureTemplateExtender.StructureLatexCoverInfo> changed$cachedProcessedInfo = null;

   @Shadow
   protected abstract ListTag newIntegerList(int... var1);

   @WrapMethod(
      method = {"load"}
   )
   public void updateWithCDFU(HolderGetter<Block> registry, CompoundTag tag, Operation<Void> original) {
      if (Changed.dataFixer != null) {
         Changed.dataFixer.updateCompoundTag(DataFixTypes.STRUCTURE, tag);
      }

      original.call(new Object[]{registry, tag});
      this.changed$latexCoverPalettes.clear();
      ListTag listtag1 = tag.getList("latexCovers", 10);
      HolderGetter<LatexType> typeRegistry = ChangedRegistry.LATEX_TYPE.asLookup();
      if (tag.contains("latexCoverPalettes", 9)) {
         ListTag listtag2 = tag.getList("latexCoverPalettes", 9);

         for (int i = 0; i < listtag2.size(); i++) {
            this.loadCoverPalette(typeRegistry, listtag2.getList(i), listtag1);
         }
      } else {
         this.loadCoverPalette(typeRegistry, tag.getList("latexCoverPalette", 10), listtag1);
      }
   }

   @Unique
   public void loadCoverPalette(HolderGetter<LatexType> registry, ListTag latexCoverPalette, ListTag latexCovers) {
      StructureTemplateExtender.SimpleCoverPalette palette = new StructureTemplateExtender.SimpleCoverPalette();

      for (int i = 0; i < latexCoverPalette.size(); i++) {
         palette.addMapping(LatexType.readLatexCoverState(registry, latexCoverPalette.getCompound(i)), i);
      }

      List<StructureTemplateExtender.StructureLatexCoverInfo> list2 = Lists.newArrayList();

      for (int j = 0; j < latexCovers.size(); j++) {
         CompoundTag compoundtag = latexCovers.getCompound(j);
         ListTag listtag = compoundtag.getList("pos", 3);
         BlockPos coverPos = new BlockPos(listtag.getInt(0), listtag.getInt(1), listtag.getInt(2));
         LatexCoverState coverState = palette.stateFor(compoundtag.getInt("state"));
         list2.add(new StructureTemplateExtender.StructureLatexCoverInfo(coverPos, coverState));
      }

      List<StructureTemplateExtender.StructureLatexCoverInfo> list3 = buildLatexCoverInfoList(list2);
      this.changed$latexCoverPalettes.add(new StructureTemplateExtender.LatexCoverPalette(list3));
   }

   @WrapMethod(
      method = {"save"}
   )
   public CompoundTag saveWithExtra(CompoundTag tag, Operation<CompoundTag> original) {
      tag = (CompoundTag)original.call(new Object[]{tag});
      List<StructureTemplateExtender.SimpleCoverPalette> coverPalettes = Lists.newArrayList();
      StructureTemplateExtender.SimpleCoverPalette simplePalette = new StructureTemplateExtender.SimpleCoverPalette();
      coverPalettes.add(simplePalette);

      for (int i = 1; i < this.changed$latexCoverPalettes.size(); i++) {
         coverPalettes.add(new StructureTemplateExtender.SimpleCoverPalette());
      }

      ListTag listtag1 = new ListTag();
      List<StructureTemplateExtender.StructureLatexCoverInfo> list1 = this.changed$latexCoverPalettes.get(0).latexCovers();

      for (int j = 0; j < list1.size(); j++) {
         StructureTemplateExtender.StructureLatexCoverInfo structuretemplate$structureblockinfo = list1.get(j);
         CompoundTag compoundtag = new CompoundTag();
         compoundtag.put(
            "pos",
            this.newIntegerList(
               structuretemplate$structureblockinfo.pos().getX(),
               structuretemplate$structureblockinfo.pos().getY(),
               structuretemplate$structureblockinfo.pos().getZ()
            )
         );
         int k = simplePalette.idFor(structuretemplate$structureblockinfo.state());
         compoundtag.putInt("state", k);
         listtag1.add(compoundtag);

         for (int l = 1; l < this.changed$latexCoverPalettes.size(); l++) {
            StructureTemplateExtender.SimpleCoverPalette structuretemplate$simplepalette1 = coverPalettes.get(l);
            structuretemplate$simplepalette1.addMapping(this.changed$latexCoverPalettes.get(l).latexCovers().get(j).state(), k);
         }
      }

      tag.put("latexCovers", listtag1);
      if (coverPalettes.size() == 1) {
         ListTag paletteContents = new ListTag();

         for (LatexCoverState coverState : simplePalette) {
            paletteContents.add(LatexType.writeLatexCoverState(coverState));
         }

         tag.put("latexCoverPalette", paletteContents);
      } else {
         ListTag palletList = new ListTag();

         for (StructureTemplateExtender.SimpleCoverPalette palette : coverPalettes) {
            ListTag paletteContents = new ListTag();

            for (LatexCoverState coverState : palette) {
               paletteContents.add(LatexType.writeLatexCoverState(coverState));
            }

            palletList.add(paletteContents);
         }

         tag.put("latexCoverPalettes", palletList);
      }

      return tag;
   }

   @Inject(
      method = {"lambda$addEntitiesToWorld$5"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;moveTo(DDDFF)V",
         shift = Shift.AFTER
      )}
   )
   private static void fixPaintingPlacement(
      StructurePlaceSettings placementIn, Vec3 vec31, ServerLevelAccessor level, Entity entity, CallbackInfo ci
   ) {
      if (!placementIn.getProcessors().stream().noneMatch(HangingBlockFixerProcessor.INSTANCE::equals)) {
         if (entity instanceof Painting painting) {
            MutableBlockPos pos = new MutableBlockPos();
            pos.set(painting.getPos());
            PaintingVariant variant = (PaintingVariant)painting.getVariant().value();
            int width = variant.width();
            int height = variant.height();
            Direction direction = painting.getDirection();
            if (height % 2 == 0) {
               pos.move(0, -1, 0);
            }

            if (width % 2 == 0 && (direction == Direction.WEST || direction == Direction.SOUTH)) {
               Vec3i moveTo = direction.getClockWise().getNormal();
               pos.move(moveTo);
            }

            painting.setPos(pos.getCenter());
         }
      }
   }

   @WrapMethod(
      method = {"fillFromWorld"}
   )
   private void andReadLatexCovers(Level level, BlockPos origin, Vec3i size, boolean saveEntities, Block ignoreBlock, Operation<Void> original) {
      original.call(new Object[]{level, origin, size, saveEntities, ignoreBlock});
      if (size.getX() >= 1 && size.getY() >= 1 && size.getZ() >= 1) {
         BlockPos blockpos = origin.offset(size).offset(-1, -1, -1);
         List<StructureTemplateExtender.StructureLatexCoverInfo> coverInfos = Lists.newArrayList();
         BlockPos minimum = new BlockPos(
            Math.min(origin.getX(), blockpos.getX()),
            Math.min(origin.getY(), blockpos.getY()),
            Math.min(origin.getZ(), blockpos.getZ())
         );
         BlockPos maximum = new BlockPos(
            Math.max(origin.getX(), blockpos.getX()),
            Math.max(origin.getY(), blockpos.getY()),
            Math.max(origin.getZ(), blockpos.getZ())
         );

         for (BlockPos worldPos : BlockPos.betweenClosed(minimum, maximum)) {
            BlockPos relativePos = worldPos.subtract(minimum);
            LatexCoverState coverState = LatexCoverState.getAt(level, worldPos);
            BlockState blockState = level.getBlockState(worldPos);
            if (ignoreBlock == null || !blockState.is(ignoreBlock)) {
               coverInfos.add(new StructureTemplateExtender.StructureLatexCoverInfo(relativePos, coverState));
            }
         }

         List<StructureTemplateExtender.StructureLatexCoverInfo> sortedInfos = buildLatexCoverInfoList(coverInfos);
         this.changed$latexCoverPalettes.clear();
         this.changed$latexCoverPalettes.add(new StructureTemplateExtender.LatexCoverPalette(sortedInfos));
      }
   }

   @Unique
   private static List<StructureTemplateExtender.StructureLatexCoverInfo> buildLatexCoverInfoList(List<StructureTemplateExtender.StructureLatexCoverInfo> root) {
      Comparator<StructureTemplateExtender.StructureLatexCoverInfo> comparator = Comparator.<StructureTemplateExtender.StructureLatexCoverInfo>comparingInt(
            p_74641_ -> p_74641_.pos().getY()
         )
         .thenComparingInt(p_74637_ -> p_74637_.pos().getX())
         .thenComparingInt(p_74572_ -> p_74572_.pos().getZ());
      root.sort(comparator);
      List<StructureTemplateExtender.StructureLatexCoverInfo> list = Lists.newArrayList();
      list.addAll(root);
      return list;
   }

   @WrapMethod(
      method = {"placeInWorld"}
   )
   public boolean prepCoverPlaceInfo(
      ServerLevelAccessor level,
      BlockPos templatePos,
      BlockPos bottomCenterPos,
      StructurePlaceSettings settings,
      RandomSource random,
      int setBlockFlags,
      Operation<Boolean> original
   ) {
      this.changed$cachedProcessedInfo = null;
      if (!this.changed$latexCoverPalettes.isEmpty()) {
         List<StructureTemplateExtender.StructureLatexCoverInfo> coverStates = this.getRandomCoverPalette(
               settings, this.changed$latexCoverPalettes, templatePos
            )
            .latexCovers();
         List<StructureTemplateExtender.StructureLatexCoverInfo> processedInfo = StructureTemplateExtender.processCoverInfos(
            level, templatePos, bottomCenterPos, settings, coverStates, (StructureTemplate)(Object)this
         );
         if (!processedInfo.isEmpty()) {
            this.changed$cachedProcessedInfo = new HashMap<>(processedInfo.size());
            processedInfo.forEach(coverInfo -> this.changed$cachedProcessedInfo.put(coverInfo.pos(), coverInfo));
         }
      }

      Boolean didWork = (Boolean)original.call(new Object[]{level, templatePos, bottomCenterPos, settings, random, setBlockFlags});
      this.changed$cachedProcessedInfo = null;
      return didWork;
   }

   @WrapOperation(
      method = {"placeInWorld"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/ServerLevelAccessor;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z",
         ordinal = 1
      )}
   )
   public boolean andWriteLatexCovers(
      ServerLevelAccessor level,
      BlockPos blockPos,
      BlockState blockState,
      int setBlockFlags,
      Operation<Boolean> original,
      @Local(argsOnly = true) StructurePlaceSettings settings,
      @Local BoundingBox placeRegion
   ) {
      Boolean blockUpdated = (Boolean)original.call(new Object[]{level, blockPos, blockState, setBlockFlags});
      if (this.changed$cachedProcessedInfo == null || this.changed$cachedProcessedInfo.isEmpty()) {
         return blockUpdated;
      } else if (!this.changed$cachedProcessedInfo.containsKey(blockPos)) {
         return blockUpdated;
      } else {
         StructureTemplateExtender.StructureLatexCoverInfo coverInfo = this.changed$cachedProcessedInfo.get(blockPos);
         BlockPos blockpos = coverInfo.pos();
         if (placeRegion == null || placeRegion.isInside(blockpos)) {
            LatexCoverState coverState = coverInfo.state().mirror(settings.getMirror()).rotate(settings.getRotation());
            if (LatexCoverState.setAt(level, blockpos, coverState, setBlockFlags)) {
               return true;
            }
         }

         return blockUpdated;
      }
   }

   @Unique
   public StructureTemplateExtender.LatexCoverPalette getRandomCoverPalette(
      StructurePlaceSettings settings, List<StructureTemplateExtender.LatexCoverPalette> p_74388_, @Nullable BlockPos blockPos
   ) {
      int i = p_74388_.size();
      if (i == 0) {
         throw new IllegalStateException("No palettes");
      } else {
         return p_74388_.get(settings.getRandom(blockPos).nextInt(i));
      }
   }
}
