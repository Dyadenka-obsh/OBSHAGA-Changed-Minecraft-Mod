package net.ltxprogrammer.changed.world.features.structures;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedFeatures;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.commands.arguments.blocks.BlockStateParser.BlockResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class GluReplacementProcessor extends StructureProcessor {
   public static final MapCodec<GluReplacementProcessor> CODEC = MapCodec.unit(() -> GluReplacementProcessor.INSTANCE);
   public static final GluReplacementProcessor INSTANCE = new GluReplacementProcessor();

   private GluReplacementProcessor() {
   }

   @Nullable
   public StructureBlockInfo processBlock(
      LevelReader p_74127_, BlockPos p_74128_, BlockPos p_74129_, StructureBlockInfo p_74130_, StructureBlockInfo blockInfo, StructurePlaceSettings p_74132_
   ) {
      BlockState blockstate = blockInfo.state();
      if (blockstate.is((Block)ChangedBlocks.GLU_BLOCK.get())) {
         if (Changed.dataFixer != null && blockInfo.nbt() != null) {
            Changed.dataFixer.updateBlockEntity(blockInfo.nbt());
         }

         String s = blockInfo.nbt().getString("final_state");

         BlockState blockstate1;
         try {
            BlockResult blockstateparser$blockresult = BlockStateParser.parseForBlock(p_74127_.holderLookup(Registries.BLOCK), s, true);
            blockstate1 = blockstateparser$blockresult.blockState();
         } catch (CommandSyntaxException var11) {
            throw new RuntimeException(var11);
         }

         return blockstate1.is(Blocks.STRUCTURE_VOID) ? null : new StructureBlockInfo(blockInfo.pos(), blockstate1, (CompoundTag)null);
      } else {
         return blockInfo;
      }
   }

   protected StructureProcessorType<?> getType() {
      return (StructureProcessorType<?>)ChangedFeatures.GLU_REPLACEMENT_PROCESSOR.get();
   }
}
