package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.entity.latex.SpreadingLatexType;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.core.IdMapper;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedLatexTypes {
    public static final DeferredRegister<LatexType> REGISTRY = ChangedRegistry.LATEX_TYPE.createDeferred(Changed.MODID);

    public static final DeferredHolder<LatexType, LatexType.None> NONE = REGISTRY.register("none", LatexType.None::new);
    public static final DeferredHolder<LatexType, SpreadingLatexType.DarkLatex> DARK_LATEX = REGISTRY.register("dark_latex", SpreadingLatexType.DarkLatex::new);
    public static final DeferredHolder<LatexType, SpreadingLatexType.WhiteLatex> WHITE_LATEX = REGISTRY.register("white_latex", SpreadingLatexType.WhiteLatex::new);

    public static final ChangedRegistry.ClearableObjectIntIdentityMap<LatexCoverState> LATEXCOVERSTATE_TO_ID =
        new ChangedRegistry.ClearableObjectIntIdentityMap<>();

    public static IdMapper<LatexCoverState> getLatexCoverStateIDMap() {
        return LATEXCOVERSTATE_TO_ID;
    }
}
