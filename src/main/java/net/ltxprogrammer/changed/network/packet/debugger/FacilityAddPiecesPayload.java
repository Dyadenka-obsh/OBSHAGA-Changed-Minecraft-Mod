package net.ltxprogrammer.changed.network.packet.debugger;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.network.packet.DebuggerPacket;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.ltxprogrammer.changed.world.data.ActiveFacilityInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class FacilityAddPiecesPayload extends DebuggerPacket.Payload {
   public static final ResourceLocation IDENTIFIER = Changed.modResource("facility/add_pieces");
   public final ResourceLocation dimensionType;
   public final List<ActiveFacilityInstance.PieceGenerationInfo> pieces;

   public FacilityAddPiecesPayload(ServerLevel level, List<ActiveFacilityInstance.PieceGenerationInfo> pieces) {
      super(IDENTIFIER);
      this.dimensionType = level.registryAccess().registryOrThrow(Registries.DIMENSION_TYPE).getKey(level.dimensionType());
      this.pieces = pieces;
   }

   public FacilityAddPiecesPayload(RegistryFriendlyByteBuf buffer) {
      super(IDENTIFIER);
      this.dimensionType = buffer.readResourceLocation();
      this.pieces = buffer.readList(
         elementBuffer -> new ActiveFacilityInstance.PieceGenerationInfo(
               elementBuffer.readResourceLocation(),
               new BoundingBox(
                  elementBuffer.readInt(),
                  elementBuffer.readInt(),
                  elementBuffer.readInt(),
                  elementBuffer.readInt(),
                  elementBuffer.readInt(),
                  elementBuffer.readInt()
               ),
               ChangedRegistry.FACILITY_ZONES.readRegistryObject(elementBuffer)
            )
      );
   }

   @Override
   public void write(RegistryFriendlyByteBuf buffer) {
      buffer.writeResourceLocation(this.dimensionType);
      buffer.writeCollection(this.pieces, (elementBuffer, piece) -> {
         elementBuffer.writeResourceLocation(piece.pieceName());
         elementBuffer.writeInt(piece.region().minX());
         elementBuffer.writeInt(piece.region().minY());
         elementBuffer.writeInt(piece.region().minZ());
         elementBuffer.writeInt(piece.region().maxX());
         elementBuffer.writeInt(piece.region().maxY());
         elementBuffer.writeInt(piece.region().maxZ());
         ChangedRegistry.FACILITY_ZONES.writeRegistryObject(elementBuffer, piece.zone());
      });
   }

   @Override
   public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
      if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
         return levelFuture.thenAccept(level -> {
            DimensionType dimensiontype = level.registryAccess().registryOrThrow(Registries.DIMENSION_TYPE).get(this.dimensionType);
            net.ltxprogrammer.changed.util.UniversalDist.addFacilityPieces(dimensiontype, this.pieces);
         });
      } else {
         return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
      }
   }
}
