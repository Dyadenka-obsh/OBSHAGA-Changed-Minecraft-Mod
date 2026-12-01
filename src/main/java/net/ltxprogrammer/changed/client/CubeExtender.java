package net.ltxprogrammer.changed.client;

import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

public interface CubeExtender {
   Vector3f getVisualMin();

   Vector3f getVisualMax();

   @Deprecated
   void copyUVStarts(Set<Pair<Direction, Direction>> var1);

   void overrideFaceTexOffs(Map<Direction, Pair<Integer, Integer>> var1, float var2, float var3);

   Polygon[] getPolygons();

   Polygon getRandomPolygonWeighted(RandomSource var1);
}
