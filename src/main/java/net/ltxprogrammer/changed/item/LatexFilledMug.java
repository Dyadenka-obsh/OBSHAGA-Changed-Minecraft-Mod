package net.ltxprogrammer.changed.item;

import java.util.function.Supplier;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.ai.ImmediateTransfurDecision;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class LatexFilledMug extends FilledMug {
    protected final Supplier<? extends LatexType> latexType;

    public LatexFilledMug(Supplier<? extends LatexType> latexType, Properties properties) {
        super(properties);
        this.latexType = latexType;
    }

    @Override
    protected void onDrink(ItemStack stack, Level level, LivingEntity user) {
        ProcessTransfur.transfur(user,
                ImmediateTransfurDecision.unsafe(latexType.get().getTransfurVariant(TransfurCause.ATE_LATEX, user.getRandom()), TransfurCause.ATE_LATEX));
    }
}
