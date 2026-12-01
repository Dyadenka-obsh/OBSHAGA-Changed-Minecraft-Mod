package net.ltxprogrammer.changed.world.features.structures;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public interface LatexAwareProcessor {
   @Nullable
   StructureTemplateExtender.StructureLatexCoverInfo process(
      LevelReader var1,
      BlockPos var2,
      BlockPos var3,
      StructureTemplateExtender.StructureLatexCoverInfo var4,
      StructureTemplateExtender.StructureLatexCoverInfo var5,
      StructurePlaceSettings var6,
      @Nullable StructureTemplate var7
   );

   List<StructureTemplateExtender.StructureLatexCoverInfo> finalizeProcessing(
      ServerLevelAccessor var1,
      BlockPos var2,
      BlockPos var3,
      List<StructureTemplateExtender.StructureLatexCoverInfo> var4,
      List<StructureTemplateExtender.StructureLatexCoverInfo> var5,
      StructurePlaceSettings var6
   );
}
