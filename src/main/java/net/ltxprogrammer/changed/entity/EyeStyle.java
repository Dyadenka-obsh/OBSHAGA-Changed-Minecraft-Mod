package net.ltxprogrammer.changed.entity;

import net.ltxprogrammer.changed.Changed;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.common.asm.enumextension.IExtensibleEnum;

public enum EyeStyle implements IExtensibleEnum {
    V1(Changed.modResource("v1")),
    V2(Changed.modResource("v2")),
    TALL(Changed.modResource("tall"));

    private final ResourceLocation id;
    private final ResourceLocation irisLeft;
    private final ResourceLocation irisRight;
    private final ResourceLocation sclera;
    private final ResourceLocation eyeBrows;
    private final ResourceLocation eyeLashes;
    private final Component textName;

    EyeStyle(ResourceLocation id) {
        this.id = id;
        this.irisLeft = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "textures/eyes/" + id.getPath() + "_iris_left.png");
        this.irisRight = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "textures/eyes/" + id.getPath() + "_iris_right.png");
        this.sclera = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "textures/eyes/" + id.getPath() + "_sclera.png");
        this.eyeBrows = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "textures/eyes/" + id.getPath() + "_eyebrows.png");
        this.eyeLashes = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "textures/eyes/" + id.getPath() + "_eyelashes.png");
        this.textName = Component.translatable("eyestyle." + id.getNamespace() + "." + id.getPath());
    }

    public ResourceLocation getLeftIris() {
        return this.irisLeft;
    }

    public ResourceLocation getRightIris() {
        return this.irisRight;
    }

    public ResourceLocation getSclera() {
        return this.sclera;
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public Component getName() {
        return this.textName;
    }

    public ResourceLocation getEyeBrows() {
        return this.eyeBrows;
    }

    public ResourceLocation getEyeLashes() {
        return this.eyeLashes;
    }
}
