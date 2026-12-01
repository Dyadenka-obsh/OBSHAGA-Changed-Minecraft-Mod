package net.ltxprogrammer.changed.world.features.structures;

import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.IdMapper;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public interface StructureTemplateExtender {
   static List<StructureTemplateExtender.StructureLatexCoverInfo> processCoverInfos(
      ServerLevelAccessor level,
      BlockPos structurePos,
      BlockPos bottomCenterPos,
      StructurePlaceSettings settings,
      List<StructureTemplateExtender.StructureLatexCoverInfo> coverInfos,
      @Nullable StructureTemplate template
   ) {
      List<StructureTemplateExtender.StructureLatexCoverInfo> preProcessedCoverInfos = new ArrayList<>();
      List<StructureTemplateExtender.StructureLatexCoverInfo> processedCoverInfos = new ArrayList<>();

      for (StructureTemplateExtender.StructureLatexCoverInfo coverInfo : coverInfos) {
         BlockPos blockpos = StructureTemplate.calculateRelativePosition(settings, coverInfo.pos).offset(structurePos);
         StructureTemplateExtender.StructureLatexCoverInfo processedCoverInfo = new StructureTemplateExtender.StructureLatexCoverInfo(blockpos, coverInfo.state);

         for (StructureProcessor processor : settings.getProcessors()) {
            if (processor instanceof LatexAwareProcessor aware) {
               processedCoverInfo = aware.process(level, structurePos, bottomCenterPos, coverInfo, processedCoverInfo, settings, template);
            }
         }

         if (processedCoverInfo != null) {
            processedCoverInfos.add(processedCoverInfo);
            preProcessedCoverInfos.add(coverInfo);
         }
      }

      for (StructureProcessor processorx : settings.getProcessors()) {
         if (processorx instanceof LatexAwareProcessor aware) {
            processedCoverInfos = aware.finalizeProcessing(level, structurePos, bottomCenterPos, preProcessedCoverInfos, processedCoverInfos, settings);
         }
      }

      return processedCoverInfos;
   }

   public static final class LatexCoverPalette {
      private final List<StructureTemplateExtender.StructureLatexCoverInfo> latexCovers;
      private final Map<LatexType, List<StructureTemplateExtender.StructureLatexCoverInfo>> cache = Maps.newHashMap();

      public LatexCoverPalette(List<StructureTemplateExtender.StructureLatexCoverInfo> latexCovers) {
         this.latexCovers = latexCovers;
      }

      public List<StructureTemplateExtender.StructureLatexCoverInfo> latexCovers() {
         return this.latexCovers;
      }

      public List<StructureTemplateExtender.StructureLatexCoverInfo> latexCovers(LatexType type) {
         return this.cache
            .computeIfAbsent(type, computeType -> this.latexCovers.stream().filter(info -> info.state.is(computeType)).collect(Collectors.toList()));
      }
   }

   public static class SimpleCoverPalette implements Iterable<LatexCoverState> {
      private final IdMapper<LatexCoverState> ids = new IdMapper(16);
      private int lastId;

      public int idFor(LatexCoverState p_74670_) {
         int i = this.ids.getId(p_74670_);
         if (i == -1) {
            i = this.lastId++;
            this.ids.addMapping(p_74670_, i);
         }

         return i;
      }

      @Nullable
      public LatexCoverState stateFor(int id) {
         LatexCoverState blockstate = (LatexCoverState)this.ids.byId(id);
         return blockstate == null ? ((LatexType.None)ChangedLatexTypes.NONE.get()).defaultCoverState() : blockstate;
      }

      @Override
      public Iterator<LatexCoverState> iterator() {
         return this.ids.iterator();
      }

      public void addMapping(LatexCoverState state, int id) {
         this.ids.addMapping(state, id);
      }
   }

   public static record StructureLatexCoverInfo(BlockPos pos, LatexCoverState state) {
      @Override
      public String toString() {
         return String.format(Locale.ROOT, "<StructureLatexCoverInfo | %s | %s>", this.pos, this.state);
      }
   }
}
