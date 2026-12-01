package net.ltxprogrammer.changed.world.features.structures;

import com.mojang.serialization.MapCodec;
import net.ltxprogrammer.changed.init.ChangedFeatures;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;

public class HangingBlockFixerProcessor extends StructureProcessor {
   public static final MapCodec<HangingBlockFixerProcessor> CODEC = MapCodec.unit(() -> HangingBlockFixerProcessor.INSTANCE);
   public static final HangingBlockFixerProcessor INSTANCE = new HangingBlockFixerProcessor();

   private HangingBlockFixerProcessor() {
   }

   protected StructureProcessorType<?> getType() {
      return (StructureProcessorType<?>)ChangedFeatures.HANGING_BLOCK_FIXER_PROCESSOR.get();
   }
}
