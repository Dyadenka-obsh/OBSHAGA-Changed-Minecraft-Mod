package net.ltxprogrammer.changed.world.features.structures;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.init.ChangedFeatures;
import net.ltxprogrammer.changed.util.TagUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class ChestLootTableProcessor extends StructureProcessor {
   public static final MapCodec<ChestLootTableProcessor> CODEC = ResourceLocation.CODEC
      .fieldOf("blocks")
      .xmap(ChestLootTableProcessor::new, processor -> processor.table);
   private final ResourceLocation table;

   ChestLootTableProcessor(ResourceLocation table) {
      this.table = table;
   }

   public static StructureProcessor of(ResourceLocation lootTable) {
      return new ChestLootTableProcessor(lootTable);
   }

   @Nullable
   public StructureBlockInfo processBlock(
      LevelReader level, BlockPos blockPos, BlockPos p_74057_, StructureBlockInfo p_74058_, StructureBlockInfo info, StructurePlaceSettings settings
   ) {
      if (info.state().getBlock() instanceof ChestBlock) {
         TagUtil.putResourceLocation(info.nbt(), "LootTable", this.table);
         info.nbt().putLong("LootTableSeed", settings.getRandom(info.pos()).nextLong());
      }

      return info;
   }

   protected StructureProcessorType<?> getType() {
      return (StructureProcessorType<?>)ChangedFeatures.CHEST_LOOT_TABLE_PROCESSOR.get();
   }
}
