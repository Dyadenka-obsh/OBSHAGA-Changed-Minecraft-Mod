package net.ltxprogrammer.changed.ability.tree.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.function.BiPredicate;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.data.RegistryElementPredicate;
import net.minecraft.util.StringRepresentable;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class InFluidCondition extends AbstractCondition {
    public final RegistryElementPredicate<FluidType> fluid;
    public final InFluidCondition.Qualification qualification;
    public static final MapCodec<InFluidCondition> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                RegistryElementPredicate.codec(NeoForgeRegistries.FLUID_TYPES).fieldOf("fluid").forGetter(condition -> condition.fluid),
                InFluidCondition.Qualification.CODEC.fieldOf("qualification").forGetter(condition -> condition.qualification)
            )
            .apply(instance, InFluidCondition::new)
    );

    public InFluidCondition(RegistryElementPredicate<FluidType> fluid, InFluidCondition.Qualification qualification) {
        this.fluid = fluid;
        this.qualification = qualification;
    }

    @Override
    public boolean test(IAbstractChangedEntity entity) {
        return this.qualification.test(entity, this.fluid);
    }

    @Override
    public MapCodec<? extends AbstractCondition> getCodec() {
        return CODEC;
    }

    public enum Qualification implements StringRepresentable, BiPredicate<IAbstractChangedEntity, RegistryElementPredicate<FluidType>> {
        TOUCHING("touching", (entity, fluidType) -> entity.getEntity().isInFluidType((testFluidType, height) -> fluidType.test(testFluidType))),
        SUBMERGED("submerged", (entity, fluidType) -> fluidType.test(entity.getEntity().getEyeInFluidType()));

        public static final Codec<InFluidCondition.Qualification> CODEC = Codec.STRING
            .comapFlatMap(InFluidCondition.Qualification::fromSerial, InFluidCondition.Qualification::getSerializedName);
        public final String serialName;
        public final BiPredicate<IAbstractChangedEntity, RegistryElementPredicate<FluidType>> predicate;

        Qualification(String serialName, BiPredicate<IAbstractChangedEntity, RegistryElementPredicate<FluidType>> predicate) {
            this.serialName = serialName;
            this.predicate = predicate;
        }

        @Override
        public boolean test(IAbstractChangedEntity entity, RegistryElementPredicate<FluidType> fluidType) {
            return this.predicate.test(entity, fluidType);
        }

        @Override
        public String getSerializedName() {
            return this.serialName;
        }

        public static DataResult<InFluidCondition.Qualification> fromSerial(String name) {
            return Arrays.stream(values())
                .filter(type -> type.serialName.equals(name))
                .findFirst()
                .map(DataResult::success)
                .orElseGet(() -> DataResult.error(() -> name + " is not a valid Qualification"));
        }
    }
}
