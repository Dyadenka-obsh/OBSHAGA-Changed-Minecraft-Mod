package net.ltxprogrammer.changed.client.latexparticles;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.ltxprogrammer.changed.Changed;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public interface LatexParticleRenderType extends ParticleRenderType {
   ResourceLocation LOCATION_PARTICLES = Changed.modResource("textures/atlas/latex_particles.png");
   ParticleRenderType LATEX_PARTICLE_SHEET_OPAQUE = new ParticleRenderType() {
      @Nullable
      @Override
      public BufferBuilder begin(Tesselator tesselator, TextureManager textureManager) {
         RenderSystem.disableBlend();
         RenderSystem.depthMask(true);
         RenderSystem.setShader(GameRenderer::getParticleShader);
         RenderSystem.setShaderTexture(0, LatexParticleRenderType.LOCATION_PARTICLES);
         return tesselator.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE);
      }

      @Override
      public String toString() {
         return "LATEX_PARTICLE_SHEET_OPAQUE";
      }
   };
   LatexParticleRenderType LATEX_PARTICLE_SHEET_3D_OPAQUE = new LatexParticleRenderType() {
      @Nullable
      @Override
      public BufferBuilder begin(Tesselator tesselator, TextureManager textureManager) {
         RenderSystem.disableBlend();
         RenderSystem.depthMask(true);
         RenderSystem.setShader(GameRenderer::getRendertypeEntityCutoutShader);
         RenderSystem.setShaderTexture(0, LOCATION_PARTICLES);
         return tesselator.begin(Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
      }

      @Override
      public String toString() {
         return "LATEX_PARTICLE_SHEET_3D_OPAQUE";
      }
   };
   LatexParticleRenderType LATEX_PARTICLE_SHEET_3D_TRANSLUCENT = new LatexParticleRenderType() {
      @Nullable
      @Override
      public BufferBuilder begin(Tesselator tesselator, TextureManager textureManager) {
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
         RenderSystem.depthMask(true);
         RenderSystem.setShader(GameRenderer::getRendertypeEntityTranslucentShader);
         RenderSystem.setShaderTexture(0, LOCATION_PARTICLES);
         return tesselator.begin(Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
      }

      @Override
      public String toString() {
         return "LATEX_PARTICLE_SHEET_3D_TRANSLUCENT";
      }
   };
}
