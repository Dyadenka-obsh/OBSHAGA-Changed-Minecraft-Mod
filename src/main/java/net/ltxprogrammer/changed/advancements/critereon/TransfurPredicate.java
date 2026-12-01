package net.ltxprogrammer.changed.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.resources.ResourceLocation;

public class TransfurPredicate {
    public static final TransfurPredicate ANY = new TransfurPredicate();

    public static final Codec<TransfurPredicate> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            ResourceLocation.CODEC.listOf().optionalFieldOf("forms").forGetter(p -> p.forms == null
                ? Optional.empty()
                : Optional.of(p.forms.stream().map(TransfurVariant::getFormId).toList())),
            ResourceLocation.CODEC.optionalFieldOf("type").forGetter(p -> p.type == null
                ? Optional.empty()
                : Optional.ofNullable(ChangedRegistry.LATEX_TYPE.getKey(p.type))),
            Codec.BOOL.optionalFieldOf("flying", false).forGetter(p -> p.flying),
            Codec.BOOL.optionalFieldOf("swimming", false).forGetter(p -> p.swimming),
            Codec.BOOL.optionalFieldOf("legless", false).forGetter(p -> p.legless)
        ).apply(instance, TransfurPredicate::fromCodec)
    );

    @Nullable
    private final Set<TransfurVariant<?>> forms;
    @Nullable
    private final LatexType type;
    private final boolean flying;
    private final boolean swimming;
    private final boolean legless;

    private static TransfurPredicate fromCodec(
        Optional<List<ResourceLocation>> forms,
        Optional<ResourceLocation> type,
        boolean flying,
        boolean swimming,
        boolean legless
    ) {
        if (type.isPresent()) {
            return new TransfurPredicate(ChangedRegistry.LATEX_TYPE.getValue(type.get()));
        }
        if (forms.isPresent() && !forms.get().isEmpty()) {
            Set<TransfurVariant<?>> set = forms.get().stream()
                .<TransfurVariant<?>>map(ChangedRegistry.TRANSFUR_VARIANT::getValue)
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
            if (!set.isEmpty()) {
                return new TransfurPredicate(set);
            }
        }
        return !flying && !swimming && !legless ? ANY : new TransfurPredicate(flying, swimming, legless);
    }

    public TransfurPredicate() {
        this.forms = null;
        this.type = null;
        this.flying = false;
        this.swimming = false;
        this.legless = false;
    }

    public TransfurPredicate(LatexType type) {
        this.forms = null;
        this.type = type;
        this.flying = false;
        this.swimming = false;
        this.legless = false;
    }

    public TransfurPredicate(Set<TransfurVariant<?>> forms) {
        this.forms = forms;
        this.type = null;
        this.flying = false;
        this.swimming = false;
        this.legless = false;
    }

    public TransfurPredicate(boolean flying, boolean swimming, boolean legless) {
        this.forms = null;
        this.type = null;
        this.flying = flying;
        this.swimming = swimming;
        this.legless = legless;
    }

    public boolean matches(TransfurVariantInstance<?> form) {
        if (this == ANY) {
            return true;
        }
        if (this.forms != null) {
            for (TransfurVariant<?> setForm : this.forms) {
                if (setForm.getFormId().equals(form.getFormId())) {
                    return true;
                }
            }
        }
        if (this.type != null) {
            return form.getLatexType() == this.type;
        }
        if (form.getParent().canGlide && this.flying) {
            return true;
        }
        if (form.getParent().getBreatheMode().canBreatheWater() && this.swimming) {
            return true;
        }
        return form.getEntityShape().isLegless() && this.legless;
    }
}
