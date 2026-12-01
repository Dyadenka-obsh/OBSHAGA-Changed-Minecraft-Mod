package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.advancements.critereon.AquaticBreatheTrigger;
import net.ltxprogrammer.changed.advancements.critereon.BeehiveSleepTrigger;
import net.ltxprogrammer.changed.advancements.critereon.FlyingTrigger;
import net.ltxprogrammer.changed.advancements.critereon.TameLatexTrigger;
import net.ltxprogrammer.changed.advancements.critereon.TransfurTrigger;
import net.ltxprogrammer.changed.advancements.critereon.WhiteLatexFuseTrigger;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedCriteriaTriggers {
    public static final DeferredRegister<CriterionTrigger<?>> REGISTRY = DeferredRegister.create(Registries.TRIGGER_TYPE, Changed.MODID);

    public static final DeferredHolder<CriterionTrigger<?>, TransfurTrigger> TRANSFUR = REGISTRY.register("transfur", TransfurTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, TameLatexTrigger> TAME_LATEX = REGISTRY.register("tame_latex", TameLatexTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, AquaticBreatheTrigger> AQUATIC_BREATHE = REGISTRY.register("aquatic_breathe", AquaticBreatheTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, WhiteLatexFuseTrigger> WHITE_LATEX_FUSE = REGISTRY.register("white_latex_fuse", WhiteLatexFuseTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, BeehiveSleepTrigger> BEEHIVE_SLEEP = REGISTRY.register("beehive_sleep", BeehiveSleepTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, FlyingTrigger> FLYING = REGISTRY.register("flying", FlyingTrigger::new);
}
