package net.ltxprogrammer.changed.data;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class OnlineTexture extends AbstractTexture {
    private final Resource resource;

    public OnlineTexture(Resource resource) {
        this.resource = resource;
    }

    public static OnlineTexture of(Resource resource) {
        return new OnlineTexture(resource);
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
        NativeImage nativeimage;
        try (InputStream stream = this.resource.open()) {
            nativeimage = NativeImage.read(stream);
        }

        TextureMetadataSection metadata = this.resource
            .metadata()
            .getSection(TextureMetadataSection.SERIALIZER)
            .orElse(null);

        boolean blur = metadata != null && metadata.isBlur();
        boolean clamp = metadata != null && metadata.isClamp();

        if (!RenderSystem.isOnRenderThreadOrInit()) {
            RenderSystem.recordRenderCall(() -> this.doLoadAndClose(nativeimage, blur, clamp));
        } else {
            this.doLoadAndClose(nativeimage, blur, clamp);
        }
    }

    private void doLoadAndClose(NativeImage image, boolean blur, boolean clamp) {
        try {
            TextureUtil.prepareImage(this.getId(), 0, image.getWidth(), image.getHeight());
            image.upload(0, 0, 0, 0, 0, image.getWidth(), image.getHeight(), blur, clamp, false, true);
        } finally {
            image.close();
        }
    }
}
