package net.ltxprogrammer.changed.client;

import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.model.geom.builders.CubeDefinition;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

public interface CubeListBuilderExtender {
   CubeListBuilderExtender removeLastFaces(Direction... var1);

   @Deprecated
   CubeListBuilderExtender copyLastFaceUVStart(Direction var1, Direction var2);

   CubeListBuilderExtender overrideLastFaceTexOffs(Direction var1, int var2, int var3);

   CubeListBuilder finish();

   void addTriangle(String var1, Vector3f var2, UVPair var3, Vector3f var4, UVPair var5, Vector3f var6, UVPair var7);

   default void addTriangle(String comment, Vector3f p1, float u1, float v1, Vector3f p2, float u2, float v2, Vector3f p3, float u3, float v3) {
      this.addTriangle(comment, p1, new UVPair(u1, v1), p2, new UVPair(u2, v2), p3, new UVPair(u3, v3));
   }

   default void addTriangle(
      String comment,
      float x1,
      float y1,
      float z1,
      float u1,
      float v1,
      float x2,
      float y2,
      float z2,
      float u2,
      float v2,
      float x3,
      float y3,
      float z3,
      float u3,
      float v3
   ) {
      this.addTriangle(comment, new Vector3f(x1, y1, z1), u1, v1, new Vector3f(x2, y2, z2), u2, v2, new Vector3f(x3, y3, z3), u3, v3);
   }

   default void addTriangle(
      float x1, float y1, float z1, float u1, float v1, float x2, float y2, float z2, float u2, float v2, float x3, float y3, float z3, float u3, float v3
   ) {
      this.addTriangle(null, x1, y1, z1, u1, v1, x2, y2, z2, u2, v2, x3, y3, z3, u3, v3);
   }

   @Nullable
   List<Triangle.Definition> getTriangles();

   CubeListBuilderExtender texOffs(int var1, int var2);

   CubeListBuilderExtender mirror();

   CubeListBuilderExtender mirror(boolean var1);

   CubeListBuilderExtender addBox(String var1, float var2, float var3, float var4, int var5, int var6, int var7, CubeDeformation var8, int var9, int var10);

   CubeListBuilderExtender addBox(String var1, float var2, float var3, float var4, int var5, int var6, int var7, int var8, int var9);

   CubeListBuilderExtender addBox(float var1, float var2, float var3, float var4, float var5, float var6);

   CubeListBuilderExtender addBox(float var1, float var2, float var3, float var4, float var5, float var6, Set<Direction> var7);

   CubeListBuilderExtender addBox(String var1, float var2, float var3, float var4, float var5, float var6, float var7);

   CubeListBuilderExtender addBox(String var1, float var2, float var3, float var4, float var5, float var6, float var7, CubeDeformation var8);

   CubeListBuilderExtender addBox(float var1, float var2, float var3, float var4, float var5, float var6, boolean var7);

   CubeListBuilderExtender addBox(float var1, float var2, float var3, float var4, float var5, float var6, CubeDeformation var7, float var8, float var9);

   CubeListBuilderExtender addBox(float var1, float var2, float var3, float var4, float var5, float var6, CubeDeformation var7);

   List<CubeDefinition> getCubes();
}
