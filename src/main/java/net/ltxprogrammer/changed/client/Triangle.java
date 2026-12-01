package net.ltxprogrammer.changed.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import javax.annotation.Nullable;
import net.minecraft.client.model.geom.ModelPart.Vertex;
import net.minecraft.client.model.geom.builders.UVPair;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class Triangle {
   public final Vertex[] vertices;
   public final Vector3f normal;

   public Triangle(Vertex[] vertices, Vector3f normal) {
      this.vertices = vertices;
      this.normal = normal;
   }

   public void compile(Pose pose, VertexConsumer consumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      Matrix4f matrix4f = pose.pose();
      Matrix3f matrix3f = pose.normal();
      Vector3f vector3f = new Vector3f(this.normal);
      vector3f.mul(matrix3f);
      float nx = vector3f.x();
      float ny = vector3f.y();
      float nz = vector3f.z();

      for (Vertex vertex : this.vertices) {
         float f3 = vertex.pos.x() / 16.0F;
         float f4 = vertex.pos.y() / 16.0F;
         float f5 = vertex.pos.z() / 16.0F;
         Vector4f vector4f = new Vector4f(f3, f4, f5, 1.0F);
         vector4f.mul(matrix4f);
         int color = net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, red, green, blue);
         consumer.addVertex(
            vector4f.x(), vector4f.y(), vector4f.z(), color, vertex.u, vertex.v, packedOverlay, packedLight, nx, ny, nz
         );
         if (vertex == this.vertices[2]) {
            consumer.addVertex(
               vector4f.x(), vector4f.y(), vector4f.z(), color, vertex.u, vertex.v, packedOverlay, packedLight, nx, ny, nz
            );
         }
      }
   }

   public static class Definition {
      @Nullable
      private final String comment;
      public Vector3f p1;
      public Vector3f p2;
      public Vector3f p3;
      private final UVPair uv1;
      private final UVPair uv2;
      private final UVPair uv3;

      public Definition(@Nullable String comment, Vector3f p1, Vector3f p2, Vector3f p3, UVPair uv1, UVPair uv2, UVPair uv3) {
         this.comment = comment;
         this.p1 = p1;
         this.p2 = p2;
         this.p3 = p3;
         this.uv1 = uv1;
         this.uv2 = uv2;
         this.uv3 = uv3;
      }

      public Triangle bake(int textureWidth, int textureHeight) {
         Vertex[] vertices = new Vertex[]{
            new Vertex(this.p1, this.uv1.u() / (float)textureWidth, this.uv1.v() / (float)textureHeight),
            new Vertex(this.p2, this.uv2.u() / (float)textureWidth, this.uv2.v() / (float)textureHeight),
            new Vertex(this.p3, this.uv3.u() / (float)textureWidth, this.uv3.v() / (float)textureHeight)
         };
         Vector3f p1p2 = new Vector3f(this.p2);
         Vector3f p1p3 = new Vector3f(this.p3);
         p1p2.sub(this.p1);
         p1p3.sub(this.p1);
         p1p3.cross(p1p2);
         p1p3.normalize();
         return new Triangle(vertices, p1p3);
      }
   }
}
