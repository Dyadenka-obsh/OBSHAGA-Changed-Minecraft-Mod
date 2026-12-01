package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.fluid.AbstractLatexFluid;
import net.ltxprogrammer.changed.fluid.DarkLatexFluid;
import net.ltxprogrammer.changed.fluid.SkunkGas;
import net.ltxprogrammer.changed.fluid.TigerGas;
import net.ltxprogrammer.changed.fluid.TransfurGas;
import net.ltxprogrammer.changed.fluid.WhiteLatexFluid;
import net.ltxprogrammer.changed.fluid.WolfGas;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ChangedFluids {
    public static final DeferredRegister<FluidType> REGISTRY_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Changed.MODID);
    public static final DeferredRegister<Fluid> REGISTRY_FLUIDS = DeferredRegister.create(Registries.FLUID, Changed.MODID);

    public static final Collection<Runnable> APPLY_RENDER_LAYERS = new ArrayList<>();

    public static final DeferredHolder<FluidType, FluidType> DARK_LATEX_FLUID = REGISTRY_TYPES.register("dark_latex", DarkLatexFluid::createFluidType);
    public static final DeferredHolder<FluidType, FluidType> WHITE_LATEX_FLUID = REGISTRY_TYPES.register("white_latex", WhiteLatexFluid::createFluidType);

    public static final DeferredHolder<FluidType, FluidType> WOLF_TRANSFUR_GAS = REGISTRY_TYPES.register("wolf_transfur_gas", WolfGas::createFluidType);
    public static final DeferredHolder<FluidType, FluidType> TIGER_TRANSFUR_GAS = REGISTRY_TYPES.register("tiger_transfur_gas", TigerGas::createFluidType);
    public static final DeferredHolder<FluidType, FluidType> SKUNK_TRANSFUR_GAS = REGISTRY_TYPES.register("skunk_transfur_gas", SkunkGas::createFluidType);

    public static final DeferredHolder<Fluid, AbstractLatexFluid> DARK_LATEX = REGISTRY_FLUIDS.register("dark_latex", DarkLatexFluid.Source::new);
    public static final DeferredHolder<Fluid, AbstractLatexFluid> DARK_LATEX_FLOWING = REGISTRY_FLUIDS.register("dark_latex_flowing", DarkLatexFluid.Flowing::new);
    public static final DeferredHolder<Fluid, AbstractLatexFluid> WHITE_LATEX = REGISTRY_FLUIDS.register("white_latex", WhiteLatexFluid.Source::new);
    public static final DeferredHolder<Fluid, AbstractLatexFluid> WHITE_LATEX_FLOWING = REGISTRY_FLUIDS.register("white_latex_flowing", WhiteLatexFluid.Flowing::new);

    public static final DeferredHolder<Fluid, TransfurGas> WOLF_GAS = register("wolf_gas", WolfGas.Source::new, ChangedFluids::translucentRenderer);
    public static final DeferredHolder<Fluid, TransfurGas> WOLF_GAS_FLOWING = register("wolf_gas_flowing", WolfGas.Flowing::new, ChangedFluids::translucentRenderer);

    public static final DeferredHolder<Fluid, TransfurGas> TIGER_GAS = register("tiger_gas", TigerGas.Source::new, ChangedFluids::translucentRenderer);
    public static final DeferredHolder<Fluid, TransfurGas> TIGER_GAS_FLOWING = register("tiger_gas_flowing", TigerGas.Flowing::new, ChangedFluids::translucentRenderer);

    public static final DeferredHolder<Fluid, TransfurGas> SKUNK_GAS = register("skunk_gas", SkunkGas.Source::new, ChangedFluids::translucentRenderer);
    public static final DeferredHolder<Fluid, TransfurGas> SKUNK_GAS_FLOWING = register("skunk_gas_flowing", SkunkGas.Flowing::new, ChangedFluids::translucentRenderer);

    public static void cutoutRenderer(Fluid fluid) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ItemBlockRenderTypes.setRenderLayer(fluid, net.minecraft.client.renderer.RenderType.cutout());
        }
    }

    public static void translucentRenderer(Fluid fluid) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ItemBlockRenderTypes.setRenderLayer(fluid, net.minecraft.client.renderer.RenderType.translucent());
        }
    }

    public static <T extends Fluid, F extends T> DeferredHolder<Fluid, T> register(String name, Supplier<F> fluid) {
        return register(name, fluid, null);
    }

    public static <T extends Fluid, F extends T> DeferredHolder<Fluid, T> register(String name, Supplier<F> fluid, @Nullable Consumer<T> renderLayer) {
        DeferredHolder<Fluid, T> obj = REGISTRY_FLUIDS.register(name, fluid);
        if (renderLayer != null) {
            APPLY_RENDER_LAYERS.add(() -> renderLayer.accept(obj.get()));
        }
        return obj;
    }
}
