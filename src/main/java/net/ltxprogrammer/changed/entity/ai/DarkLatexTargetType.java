package net.ltxprogrammer.changed.entity.ai;

import com.mojang.serialization.DataResult;
import java.util.Arrays;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.beast.AbstractDarkLatexEntity;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import org.jetbrains.annotations.NotNull;

public enum DarkLatexTargetType implements BiPredicate<AbstractDarkLatexEntity, LivingEntity>, StringRepresentable {
    TRANSFURABLE_ENTITIES(
        "transfurable_entities",
        (self, target) -> {
            if (target != self.getOwner() && self.getOwner() != null) {
                LatexType targetLatexType = LatexType.getEntityLatexType(target);
                return (targetLatexType != null && self.getLatexType().isHostileTo(targetLatexType))
                    || target.getType().is(ChangedTags.EntityTypes.HUMANOIDS)
                    || target instanceof ChangedEntity;
            }
            return false;
        }
    ),
    MONSTERS(
        "monsters",
        (self, target) -> {
            if (target != self.getOwner() && self.getOwner() != null) {
                LatexType targetLatexType = LatexType.getEntityLatexType(target);
                return (targetLatexType != null && self.getLatexType().isHostileTo(targetLatexType))
                    || target.getType().getCategory() == MobCategory.MONSTER;
            }
            return false;
        }
    ),
    HOSTILE_TO_OWNER(
        "hostile_to_owner",
        (self, target) -> {
            if (target == self.getOwner() || self.getOwner() == null) {
                return false;
            }
            return target instanceof Mob mob ? mob.getTarget() == self.getOwner() : self.getOwner().getLastAttacker() == target;
        }
    );

    private final String serializedName;
    private final BiPredicate<AbstractDarkLatexEntity, LivingEntity> predicate;

    DarkLatexTargetType(String serializedName, BiPredicate<AbstractDarkLatexEntity, LivingEntity> predicate) {
        this.serializedName = serializedName;
        this.predicate = predicate;
    }

    @Override
    public boolean test(AbstractDarkLatexEntity self, LivingEntity possibleTarget) {
        return this.predicate.test(self, possibleTarget);
    }

    public Predicate<LivingEntity> forEntity(AbstractDarkLatexEntity self) {
        return target -> this.test(self, target);
    }

    @Override
    @NotNull
    public String getSerializedName() {
        return this.serializedName;
    }

    public static DataResult<DarkLatexTargetType> fromSerial(String serializedName) {
        return Arrays.stream(values())
            .filter(value -> value.serializedName.equals(serializedName))
            .findAny()
            .map(DataResult::success)
            .orElse(DataResult.error(() -> "Invalid target type " + serializedName));
    }

    public Component getDisplayText() {
        return Component.translatable("changed.tamed_dark_latex.targeting." + this.serializedName);
    }

    public DarkLatexTargetType cycle() {
        return this.ordinal() + 1 == values().length ? values()[0] : values()[this.ordinal() + 1];
    }
}
