package net.ltxprogrammer.changed.world.features.structures.facility;

import net.ltxprogrammer.changed.world.data.ActiveFacilityInstance;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public abstract class FacilityPieceEvent {
   public abstract void onPlayerEnterPiece(ServerLevel var1, ServerPlayer var2, ActiveFacilityInstance.PieceInfo var3, Zone var4, Runnable var5);

   public abstract void onPlayerLeavePiece(ServerLevel var1, ServerPlayer var2, ActiveFacilityInstance.PieceInfo var3, Zone var4, Runnable var5);

   public abstract void onPieceTick(ServerLevel var1, ActiveFacilityInstance.PieceInfo var2, Zone var3, Runnable var4);
}
