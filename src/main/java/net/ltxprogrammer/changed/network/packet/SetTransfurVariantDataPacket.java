package net.ltxprogrammer.changed.network.packet;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class SetTransfurVariantDataPacket implements ChangedPacket {
   public static final CustomPacketPayload.Type<SetTransfurVariantDataPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("set_transfur_variant_data"));
   private final int id;
   @Nullable
   private final List<DataValue<?>> packedItems;

   private static void pack(List<DataValue<?>> items, RegistryFriendlyByteBuf buf) {
      for (DataValue<?> datavalue : items) {
         datavalue.write(buf);
      }

      buf.writeByte(255);
   }

   private static List<DataValue<?>> unpack(RegistryFriendlyByteBuf buf) {
      List<DataValue<?>> list = new ArrayList<>();

      int i;
      while ((i = buf.readUnsignedByte()) != 255) {
         list.add(DataValue.read(buf, i));
      }

      return list;
   }

   public SetTransfurVariantDataPacket(int id, List<DataValue<?>> data) {
      this.id = id;
      this.packedItems = data;
   }

   public SetTransfurVariantDataPacket(RegistryFriendlyByteBuf buffer) {
      this.id = buffer.readVarInt();
      this.packedItems = unpack(buffer);
   }

   @NotNull
   @Override
   public CustomPacketPayload.Type<SetTransfurVariantDataPacket> type() {
      return TYPE;
   }

   @Override
   public void write(RegistryFriendlyByteBuf buffer) {
      buffer.writeVarInt(this.id);
      pack(this.packedItems, buffer);
   }

   @Override
   public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
      if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
         return levelFuture.thenAccept(level -> {
            Entity player = level.getEntity(this.id);
            ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull(player), variant -> {
               if (this.packedItems != null) {
                  variant.getChangedEntity().getEntityData().assignValues(this.packedItems);
               }
            });
         });
      } else {
         return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
      }
   }

   public int getId() {
      return this.id;
   }
}
