package net.ltxprogrammer.changed.client.latexparticles;

import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class LatexParticleType<T extends LatexParticle> {
   public static final DeferredRegister<LatexParticleType<?>> REGISTRY = ChangedRegistry.LATEX_PARTICLE_TYPE.createDeferred("changed");
   public static final DeferredHolder<LatexParticleType<?>, LatexParticleType<LatexDripParticle>> LATEX_DRIP_PARTICLE = REGISTRY.register(
      "dripping_latex_new", LatexParticleType::new
   );
}
