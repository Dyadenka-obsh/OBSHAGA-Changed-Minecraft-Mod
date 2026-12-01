package net.ltxprogrammer.changed.mixin.gui;

import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;

// TODO(stage-8): NeoForge 1.21.1 removed ForgeGui; port renderAir suppression to RenderGuiLayerEvent.Pre (VanillaGuiLayers.AIR_LEVEL)
@Mixin({Gui.class})
public abstract class ForgeIngameGuiMixin {
}
