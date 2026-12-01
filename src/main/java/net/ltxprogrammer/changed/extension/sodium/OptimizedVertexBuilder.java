package net.ltxprogrammer.changed.extension.sodium;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.caffeinemc.mods.sodium.client.model.quad.properties.ModelQuadFacing;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.buffers.ChunkModelBuilder;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.builder.ChunkMeshBufferBuilder;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder.Vertex;

public class OptimizedVertexBuilder implements VertexConsumer {
   private final Vertex[] vertices;
   private final ChunkModelBuilder wrapped;
   private final Material material;
   private int index = -1;

   public OptimizedVertexBuilder(Vertex[] vertices, ChunkModelBuilder wrapped, Material material) {
      this.vertices = vertices;
      this.wrapped = wrapped;
      this.material = material;
   }

   @Override
   public VertexConsumer addVertex(float x, float y, float z) {
      if (this.index >= this.vertices.length - 1) {
         this.flush();
      }
      this.index++;
      Vertex vert = this.vertices[this.index];
      vert.x = x;
      vert.y = y;
      vert.z = z;
      return this;
   }

   @Override
   public VertexConsumer setColor(int r, int g, int b, int a) {
      Vertex vert = this.vertices[this.index];
      vert.color = a << 24 | b << 16 | g << 8 | r;
      return this;
   }

   @Override
   public VertexConsumer setUv(float u, float v) {
      Vertex vert = this.vertices[this.index];
      vert.u = u;
      vert.v = v;
      return this;
   }

   @Override
   public VertexConsumer setUv1(int u, int v) {
      return this;
   }

   @Override
   public VertexConsumer setUv2(int u, int v) {
      Vertex vert = this.vertices[this.index];
      vert.light = u | v << 16;
      return this;
   }

   @Override
   public VertexConsumer setNormal(float x, float y, float z) {
      return this;
   }

   public void flush() {
      if (this.index >= this.vertices.length - 1) {
         ChunkMeshBufferBuilder vertexBuffer = this.wrapped.getVertexBuffer(ModelQuadFacing.UNASSIGNED);
         vertexBuffer.push(this.vertices, this.material);
      }
      this.index = -1;
   }
}
