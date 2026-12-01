package net.ltxprogrammer.changed.world.features.structures;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.ltxprogrammer.changed.init.ChangedStructureTypes;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationStub;
import net.minecraft.world.level.levelgen.structure.Structure.StructureSettings;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

public class Beehive extends Structure {
   public static final MapCodec<Beehive> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(settingsCodec(instance), ResourceLocation.CODEC.fieldOf("piece").forGetter(Beehive::getPiece)).apply(instance, Beehive::new)
   );
   private final ResourceLocation piece;

   public Beehive(StructureSettings settings, ResourceLocation piece) {
      super(settings);
      this.piece = piece;
   }

   public ResourceLocation getPiece() {
      return this.piece;
   }

   private void generatePieces(StructurePiecesBuilder builder, GenerationContext context) {
      builder.addPiece(new SurfaceNBTPiece(this.getPiece(), null, context));
   }

   protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
      int i = context.chunkPos().getBlockX(9);
      int j = context.chunkPos().getBlockZ(9);

      for (Holder<Biome> holder : context.biomeSource().getBiomesWithin(i, context.chunkGenerator().getSeaLevel(), j, 6, context.randomState().sampler())) {
         if (holder.is(BiomeTags.IS_OCEAN) || holder.is(BiomeTags.IS_RIVER)) {
            return Optional.empty();
         }
      }

      return onTopOfChunkCenter(context, Types.WORLD_SURFACE_WG, builder -> this.generatePieces(builder, context));
   }

   public StructureType<?> type() {
      return (StructureType<?>)ChangedStructureTypes.BEEHIVE.get();
   }
}
