package net.ltxprogrammer.changed.ability;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.SyncVariantAbilityPacket;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractAbility<Instance extends AbstractAbilityInstance> {
    private final BiFunction<AbstractAbility<Instance>, IAbstractChangedEntity, Instance> ctor;

    public AbstractAbility(BiFunction<AbstractAbility<Instance>, IAbstractChangedEntity, Instance> ctor) {
        this.ctor = ctor;
    }

    public Instance makeInstance(IAbstractChangedEntity entity) {
        return this.ctor.apply(this, entity);
    }

    @Nullable
    public Component getSelectedDisplayText(IAbstractChangedEntity entity) {
        return null;
    }

    public Component getAbilityName(IAbstractChangedEntity entity) {
        ResourceLocation key = ChangedRegistry.ABILITY.getKey(this);
        return Component.translatable("ability." + (key != null ? key.toString().replace(':', '.') : "unknown"));
    }

    public Collection<Component> getAbilityDescription(IAbstractChangedEntity entity) {
        return Collections.emptyList();
    }

    public AbstractAbility.UseType getUseType(IAbstractChangedEntity entity) {
        return AbstractAbility.UseType.INSTANT;
    }

    public int getChargeTime(IAbstractChangedEntity entity) {
        return 0;
    }

    public int getCoolDown(IAbstractChangedEntity entity) {
        return 0;
    }

    public boolean shouldApplyCoolDown(IAbstractChangedEntity entity) {
        return true;
    }

    public boolean canUse(IAbstractChangedEntity entity) {
        return false;
    }

    public boolean canKeepUsing(IAbstractChangedEntity entity) {
        return this.canUse(entity);
    }

    public void startUsing(IAbstractChangedEntity entity) {
    }

    public void tick(IAbstractChangedEntity entity) {
    }

    public void stopUsing(IAbstractChangedEntity entity) {
    }

    public void tickCharge(IAbstractChangedEntity entity, float ticks) {
    }

    public void onRemove(IAbstractChangedEntity entity) {
    }

    public void saveData(CompoundTag tag, IAbstractChangedEntity entity) {
    }

    public void readData(CompoundTag tag, IAbstractChangedEntity entity) {
    }

    public final void setDirty(IAbstractChangedEntity entity) {
        CompoundTag data = new CompoundTag();
        Instance inst = entity.getAbilityInstance(this);
        if (inst != null) {
            inst.saveData(data);
        }
        if (entity.getLevel().isClientSide) {
            ChangedPackets.sendToServer(new SyncVariantAbilityPacket(this, data));
        } else {
            ChangedPackets.sendToAllPlayers(new SyncVariantAbilityPacket(this, data, entity.getId()));
        }
    }

    @Nullable
    public static <T extends AbstractAbilityInstance> T getAbilityInstance(LivingEntity livingEntity, AbstractAbility<T> ability) {
        if (livingEntity == null) {
            return null;
        }
        if (livingEntity instanceof ChangedEntity latex) {
            return latex.getAbilityInstance(ability);
        }
        if (livingEntity instanceof Player player) {
            TransfurVariantInstance<?> latexInstance = ProcessTransfur.getPlayerTransfurVariant(player);
            return latexInstance == null ? null : latexInstance.getAbilityInstance(ability);
        }
        return null;
    }

    @NotNull
    public static <T extends AbstractAbilityInstance> Optional<T> getAbilityInstanceSafe(LivingEntity livingEntity, AbstractAbility<T> ability) {
        if (livingEntity == null) {
            return Optional.empty();
        }
        if (livingEntity instanceof ChangedEntity latex) {
            return Optional.ofNullable(latex.getAbilityInstance(ability));
        }
        return livingEntity instanceof Player player
            ? ProcessTransfur.getPlayerTransfurVariantSafe(player).map(instance -> instance.getAbilityInstance(ability))
            : Optional.empty();
    }

    public static class Controller {
        private final AbstractAbilityInstance abilityInstance;
        private boolean startedUsing = false;
        private int chargeTicks = 0;
        private int holdTicks = 0;
        private int coolDownTicksRemaining = 0;
        private boolean keyStateO = false;

        public Controller(AbstractAbilityInstance abilityInstance) {
            this.abilityInstance = abilityInstance;
        }

        public int getHoldTicks() {
            return this.holdTicks;
        }

        public void resetHoldTicks() {
            this.holdTicks = 0;
        }

        public void saveData(CompoundTag tag) {
            tag.putInt("Charge", this.chargeTicks);
            tag.putInt("Hold", this.holdTicks);
            tag.putInt("CoolDown", this.coolDownTicksRemaining);
        }

        public void readData(CompoundTag tag) {
            this.chargeTicks = tag.getInt("Charge");
            this.holdTicks = tag.getInt("Hold");
            this.coolDownTicksRemaining = tag.getInt("CoolDown");
        }

        public void activateAbility() {
            if (this.abilityInstance.canUse()) {
                this.abilityInstance.startUsing();
                this.startedUsing = true;
            } else {
                this.startedUsing = false;
            }
        }

        public boolean canKeepUsing() {
            return this.abilityInstance.canKeepUsing();
        }

        public void tickAbility(boolean uniqueTick) {
            if (this.startedUsing) {
                this.holdTicks += uniqueTick ? 1 : 0;
                this.abilityInstance.tick();
            }
        }

        public void tickCharge() {
            this.abilityInstance.ability.tickCharge(this.abilityInstance.entity, this.chargeTicks);
        }

        public void deactivateAbility() {
            this.holdTicks = 0;
            if (this.startedUsing) {
                this.abilityInstance.stopUsing();
                this.startedUsing = false;
            }
        }

        public void applyCoolDown() {
            if (this.abilityInstance.ability.shouldApplyCoolDown(this.abilityInstance.entity)) {
                this.coolDownTicksRemaining = this.abilityInstance.ability.getCoolDown(this.abilityInstance.entity);
            }
        }

        public void tickCoolDown() {
            if (this.coolDownTicksRemaining > 0) {
                this.coolDownTicksRemaining--;
            }
        }

        public void forceCooldown(int ticks) {
            this.coolDownTicksRemaining = ticks;
        }

        public boolean exchangeKeyState(boolean keyState) {
            boolean oState = this.keyStateO;
            this.keyStateO = keyState;
            return oState;
        }

        public boolean chargeAbility(boolean uniqueTick) {
            this.chargeTicks += uniqueTick ? 1 : 0;
            return this.chargeTicks >= this.abilityInstance.ability.getChargeTime(this.abilityInstance.entity);
        }

        public void resetCharge() {
            this.chargeTicks = 0;
        }

        public float chargePercent() {
            return (float) this.chargeTicks / (float) this.abilityInstance.ability.getChargeTime(this.abilityInstance.entity);
        }

        public float coolDownPercent() {
            int ttl = this.abilityInstance.ability.getCoolDown(this.abilityInstance.entity);
            return ttl > 0 ? 1.0F - (float) this.coolDownTicksRemaining / (float) ttl : 1.0F;
        }

        public float getProgressActive() {
            return this.abilityInstance.getUseType().activePercent(this.keyStateO, this);
        }

        public boolean isCoolingDown() {
            return this.coolDownTicksRemaining > 0;
        }
    }

    public interface UseActivate {
        void check(boolean keyState, boolean oldKeyState, boolean uniqueTick, AbstractAbility.Controller controller);
    }

    public interface UseProgressActive {
        float activePercent(boolean currentKeyState, AbstractAbility.Controller controller);
    }

    public enum UseType implements UseActivate, UseProgressActive {
        INSTANT((keyState, oldState, uniqueTick, controller) -> {
            if (!oldState && keyState) {
                controller.applyCoolDown();
                controller.activateAbility();
                controller.deactivateAbility();
            }
        }, (keyState, controller) -> keyState ? 1.0F : 0.0F),
        CHARGE_TIME((keyState, oldState, uniqueTick, controller) -> {
            if (keyState) {
                if (!controller.chargeAbility(uniqueTick)) {
                    return;
                }
                controller.applyCoolDown();
                controller.activateAbility();
                controller.deactivateAbility();
                controller.resetCharge();
            } else {
                controller.resetCharge();
            }
        }, (keyState, controller) -> controller.chargePercent()),
        CHARGE_RELEASE((keyState, oldState, uniqueTick, controller) -> {
            if (keyState) {
                controller.tickCharge();
            }
            if (!keyState && oldState) {
                controller.applyCoolDown();
                controller.activateAbility();
                controller.deactivateAbility();
            }
        }, (keyState, controller) -> keyState ? 1.0F : 0.0F),
        HOLD((keyState, oldState, uniqueTick, controller) -> {
            if (keyState && !oldState) {
                controller.activateAbility();
            } else if (keyState && controller.canKeepUsing()) {
                controller.tickAbility(uniqueTick);
            } else if (oldState) {
                controller.deactivateAbility();
                controller.applyCoolDown();
            }
        }, (keyState, controller) -> keyState ? 1.0F : 0.0F),
        MENU(INSTANT, INSTANT);

        private final UseActivate activate;
        private final UseProgressActive progressActive;

        UseType(UseActivate activate, UseProgressActive progressActive) {
            this.activate = activate;
            this.progressActive = progressActive;
        }

        @Override
        public void check(boolean keyState, boolean oldKeyState, boolean uniqueTick, AbstractAbility.Controller controller) {
            this.activate.check(keyState, oldKeyState, uniqueTick, controller);
        }

        @Override
        public float activePercent(boolean currentKeyState, AbstractAbility.Controller controller) {
            return this.progressActive.activePercent(currentKeyState, controller);
        }
    }
}
