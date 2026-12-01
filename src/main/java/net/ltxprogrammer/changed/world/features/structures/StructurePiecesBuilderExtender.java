package net.ltxprogrammer.changed.world.features.structures;

import java.util.List;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

public interface StructurePiecesBuilderExtender {
   boolean removePiece(StructurePiece var1);

   int pieceCount();

   List<StructurePiece> getPieces();
}
