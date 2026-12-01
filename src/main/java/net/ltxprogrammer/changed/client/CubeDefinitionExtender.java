package net.ltxprogrammer.changed.client;

import com.mojang.datafixers.util.Pair;
import java.util.Map;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

public interface CubeDefinitionExtender {
   void removeFaces(Direction... var1);

   @Deprecated
   void copyFaceUVStart(Direction var1, Direction var2);

   void overrideFaceTexOffs(Direction var1, int var2, int var3);

   @Nullable
   Map<Direction, Pair<Integer, Integer>> getOverrideFaceTexOffs();
}
