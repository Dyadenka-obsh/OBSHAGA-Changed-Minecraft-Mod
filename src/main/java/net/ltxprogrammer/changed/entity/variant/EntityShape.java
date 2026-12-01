package net.ltxprogrammer.changed.entity.variant;

import java.util.Optional;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.common.asm.enumextension.IExtensibleEnum;
import org.jetbrains.annotations.NotNull;

public enum EntityShape implements EntityShapeProvider, IExtensibleEnum, StringRepresentable {
    ANTHRO("anthro", ClothingShape.Head.ANTHRO, ClothingShape.Torso.ANTHRO, ClothingShape.Legs.BIPEDAL, ClothingShape.Feet.BIPEDAL),
    FERAL("feral", ClothingShape.Head.NONE, ClothingShape.Torso.NONE, ClothingShape.Legs.NONE, ClothingShape.Feet.NONE),
    TAUR("taur", ClothingShape.Head.ANTHRO, ClothingShape.Torso.ANTHRO, ClothingShape.Legs.QUADRUPEDAL, ClothingShape.Feet.QUADRUPEDAL),
    NAGA("naga", ClothingShape.Head.ANTHRO, ClothingShape.Torso.ANTHRO, ClothingShape.Legs.TAIL, ClothingShape.Feet.TAIL),
    MER("mer", ClothingShape.Head.ANTHRO, ClothingShape.Torso.ANTHRO, ClothingShape.Legs.TAIL, ClothingShape.Feet.TAIL);

    private final String serialName;
    public final ClothingShape.Head headShape;
    public final ClothingShape.Torso torsoShape;
    public final ClothingShape.Legs legsShape;
    public final ClothingShape.Feet feetShape;

    EntityShape(
        String serialName, ClothingShape.Head headShape, ClothingShape.Torso torsoShape, ClothingShape.Legs legsShape, ClothingShape.Feet feetShape
    ) {
        this.serialName = serialName;
        this.headShape = headShape;
        this.torsoShape = torsoShape;
        this.legsShape = legsShape;
        this.feetShape = feetShape;
    }

    @Override
    @NotNull
    public String getSerializedName() {
        return this.serialName;
    }

    @Override
    public ClothingShape.Head getHeadShape() {
        return this.headShape;
    }

    @Override
    public ClothingShape.Torso getTorsoShape() {
        return this.torsoShape;
    }

    @Override
    public ClothingShape.Legs getLegsShape() {
        return this.legsShape;
    }

    @Override
    public ClothingShape.Feet getFeetShape() {
        return this.feetShape;
    }

    public boolean isLegless() {
        return this.legsShape == ClothingShape.Legs.TAIL && this.feetShape == ClothingShape.Feet.TAIL;
    }

    public static Optional<EntityShape> getShapeOf(LivingEntity livingEntity) {
        return IAbstractChangedEntity.forEitherSafe(livingEntity)
            .map(IAbstractChangedEntity::getChangedEntity)
            .map(ChangedEntity::getEntityShape)
            .or(() -> livingEntity instanceof EntityShape.Provider provider ? Optional.of(provider.getEntityShape()) : Optional.empty());
    }

    public interface Provider {
        EntityShape getEntityShape();
    }
}
