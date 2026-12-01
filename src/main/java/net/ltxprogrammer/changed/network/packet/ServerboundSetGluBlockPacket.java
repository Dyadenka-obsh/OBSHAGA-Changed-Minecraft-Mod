package net.ltxprogrammer.changed.network.packet;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.block.entity.GluBlockEntity;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.world.features.structures.facility.Zone;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class ServerboundSetGluBlockPacket implements ChangedPacket {
   public static final CustomPacketPayload.Type<ServerboundSetGluBlockPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("serverbound_set_glu_block"));
   private final BlockPos pos;
   private final int size;
   private final boolean hasDoor;
   private final Zone zone;
   private final GluBlockEntity.JointType jointType;
   private final String finalState;

   public ServerboundSetGluBlockPacket(RegistryFriendlyByteBuf buffer) {
      this.pos = buffer.readBlockPos();
      this.size = buffer.readInt();
      this.hasDoor = buffer.readBoolean();
      this.zone = ChangedRegistry.FACILITY_ZONES.readRegistryObject(buffer);
      this.jointType = GluBlockEntity.JointType.byName(buffer.readUtf()).orElse(GluBlockEntity.JointType.ENTRANCE);
      this.finalState = buffer.readUtf();
   }

   public ServerboundSetGluBlockPacket(BlockPos pos, int size, boolean hasDoor, Zone zone, GluBlockEntity.JointType jointType, String finalState) {
      this.pos = pos;
      this.size = size;
      this.hasDoor = hasDoor;
      this.zone = zone;
      this.jointType = jointType;
      this.finalState = finalState;
   }

   @NotNull
   @Override
   public CustomPacketPayload.Type<ServerboundSetGluBlockPacket> type() {
      return TYPE;
   }

   @Override
   public void write(RegistryFriendlyByteBuf buffer) {
      buffer.writeBlockPos(this.pos);
      buffer.writeInt(this.size);
      buffer.writeBoolean(this.hasDoor);
      ChangedRegistry.FACILITY_ZONES.writeRegistryObject(buffer, this.zone);
      buffer.writeUtf(this.jointType.getSerializedName());
      buffer.writeUtf(this.finalState);
   }

   @Override
   public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
      if (context.flow().getReceptionSide() == LogicalSide.SERVER) {
         if (!(context.player() instanceof ServerPlayer sender) || !sender.canUseGameMasterBlocks()) {
            if (context.player() instanceof ServerPlayer sender) {
               sender.sendSystemMessage(Component.translatable("advMode.notAllowed"));
            }
            return CompletableFuture.failedFuture(new IllegalArgumentException("Sender cannot use game master blocks"));
         } else {
            return levelFuture.thenAcceptAsync(level -> {
               BlockState blockState = level.getBlockState(this.pos);
               if (level.getBlockEntity(this.pos) instanceof GluBlockEntity gluBlockEntity) {
                  gluBlockEntity.setSize(this.size);
                  gluBlockEntity.setHasDoor(this.hasDoor);
                  gluBlockEntity.setZone(this.zone);
                  gluBlockEntity.setJointType(this.jointType);
                  gluBlockEntity.setFinalState(this.finalState);
                  gluBlockEntity.setChanged();
                  level.sendBlockUpdated(this.pos, blockState, blockState, 3);
               } else {
                  throw new IllegalArgumentException("Specified block is not a Glu block");
               }
            }, sidedExecutor);
         }
      } else {
         return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.SERVER));
      }
   }
}
