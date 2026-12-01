package net.ltxprogrammer.changed.extension.sodium;

import com.mojang.datafixers.util.Pair;
import java.util.Map;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

public interface ModelCuboidExtender {
   @Nullable
   Map<Direction, ModelCuboidExtender.UVSet> getOverrideFaceTexOffs();

   void overrideFaceTexOffs(Map<Direction, Pair<Integer, Integer>> var1, float var2, float var3, float var4, float var5, float var6);

   public static record UVSet(float u0, float v0, float u1, float v1) {
   }
}
