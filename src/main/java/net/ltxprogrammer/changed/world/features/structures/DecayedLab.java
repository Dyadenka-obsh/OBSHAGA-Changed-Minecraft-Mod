package net.ltxprogrammer.changed.world.features.structures;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.ltxprogrammer.changed.init.ChangedStructureTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationStub;
import net.minecraft.world.level.levelgen.structure.Structure.StructureSettings;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class DecayedLab extends Structure {
   public static final MapCodec<DecayedLab> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
               settingsCodec(instance),
               ResourceLocation.CODEC.fieldOf("piece").forGetter(DecayedLab::getPiece),
               ResourceLocation.CODEC.fieldOf("loot_table").forGetter(DecayedLab::getLootTable)
            )
            .apply(instance, DecayedLab::new)
   );
   private final ResourceLocation piece;
   private final ResourceLocation lootTable;

   public DecayedLab(StructureSettings settings, ResourceLocation piece, ResourceLocation lootTable) {
      super(settings);
      this.piece = piece;
      this.lootTable = lootTable;
   }

   public ResourceLocation getPiece() {
      return this.piece;
   }

   public ResourceLocation getLootTable() {
      return this.lootTable;
   }

   private void generatePieces(StructurePiecesBuilder builder, GenerationContext context) {
      builder.addPiece(new SurfaceNBTPiece(this.getPiece(), this.lootTable, context));
   }

   protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
      return onTopOfChunkCenter(context, Types.WORLD_SURFACE_WG, builder -> this.generatePieces(builder, context));
   }

   public StructureType<?> type() {
      return (StructureType<?>)ChangedStructureTypes.DECAYED_LAB.get();
   }
}
