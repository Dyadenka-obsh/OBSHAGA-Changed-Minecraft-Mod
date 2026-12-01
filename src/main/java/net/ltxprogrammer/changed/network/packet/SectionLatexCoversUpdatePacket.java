package net.ltxprogrammer.changed.network.packet;

import it.unimi.dsi.fastutil.shorts.ShortIterator;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class SectionLatexCoversUpdatePacket implements ChangedPacket {
   public static final CustomPacketPayload.Type<SectionLatexCoversUpdatePacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("section_latex_covers_update"));
   private static final int POS_IN_SECTION_BITS = 12;
   private final SectionPos sectionPos;
   private final short[] positions;
   private final LatexCoverState[] states;

   public SectionLatexCoversUpdatePacket(SectionPos sectionPos, ShortSet positions, LevelChunkSection section) {
      this.sectionPos = sectionPos;
      int i = positions.size();
      this.positions = new short[i];
      this.states = new LatexCoverState[i];
      int j = 0;

      for (ShortIterator var6 = positions.iterator(); var6.hasNext(); j++) {
         short short1 = var6.next();
         this.positions[j] = short1;
         this.states[j] = LatexCoverState.getAt(section, SectionPos.sectionRelativeX(short1), SectionPos.sectionRelativeY(short1), SectionPos.sectionRelativeZ(short1));
      }
   }

   public SectionLatexCoversUpdatePacket(RegistryFriendlyByteBuf buffer) {
      this.sectionPos = SectionPos.of(buffer.readLong());
      int i = buffer.readVarInt();
      this.positions = new short[i];
      this.states = new LatexCoverState[i];

      for (int j = 0; j < i; j++) {
         long k = buffer.readVarLong();
         this.positions[j] = (short)((int)(k & 4095L));
         this.states[j] = ChangedLatexTypes.getLatexCoverStateIDMap().byId((int)(k >>> 12));
      }
   }

   @NotNull
   @Override
   public CustomPacketPayload.Type<SectionLatexCoversUpdatePacket> type() {
      return TYPE;
   }

   @Override
   public void write(RegistryFriendlyByteBuf buffer) {
      buffer.writeLong(this.sectionPos.asLong());
      buffer.writeVarInt(this.positions.length);

      for (int i = 0; i < this.positions.length; i++) {
         buffer.writeVarLong((long)ChangedLatexTypes.getLatexCoverStateIDMap().getId(this.states[i]) << 12 | (long)this.positions[i]);
      }
   }

   @Override
   public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
      if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
         return levelFuture.thenAccept(level -> {
            MutableBlockPos blockpos$mutableblockpos = new MutableBlockPos();

            for (int i = 0; i < this.positions.length; i++) {
               short short1 = this.positions[i];
               blockpos$mutableblockpos.set(this.sectionPos.relativeToBlockX(short1), this.sectionPos.relativeToBlockY(short1), this.sectionPos.relativeToBlockZ(short1));
               LatexCoverState.setServerVerifiedAt(level, blockpos$mutableblockpos, this.states[i], 19);
            }
         });
      } else {
         return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
      }
   }
}
