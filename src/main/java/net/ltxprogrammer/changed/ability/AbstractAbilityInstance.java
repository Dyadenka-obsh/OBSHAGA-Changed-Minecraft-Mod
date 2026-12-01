package net.ltxprogrammer.changed.ability;

import java.util.Collection;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.AbilityPayloadPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public abstract class AbstractAbilityInstance {
    public final AbstractAbility<?> ability;
    public final IAbstractChangedEntity entity;
    private final AbstractAbility.Controller controller;

    public AbstractAbilityInstance(AbstractAbility<?> ability, IAbstractChangedEntity entity) {
        this.ability = ability;
        this.entity = entity;
        this.controller = new AbstractAbility.Controller(this);
    }

    public final AbstractAbility<?> getAbility() {
        return this.ability;
    }

    public abstract boolean canUse();

    public abstract boolean canKeepUsing();

    public abstract void startUsing();

    public abstract void tick();

    public abstract void stopUsing();

    public void tickIdle() {
    }

    public void onRemove() {
    }

    public void onSelected() {
    }

    public void saveData(CompoundTag tag) {
        this.ability.saveData(tag, this.entity);
        CompoundTag controllerTag = new CompoundTag();
        this.controller.saveData(controllerTag);
        tag.put("Controller", controllerTag);
    }

    public void readData(CompoundTag tag) {
        this.ability.readData(tag, this.entity);
        if (tag.contains("Controller")) {
            this.controller.readData(tag.getCompound("Controller"));
        }
    }

    public void acceptPayload(CompoundTag tag) {
    }

    public void sendPayload(CompoundTag tag) {
        AbilityPayloadPacket packet = new AbilityPayloadPacket(this.entity.getId(), this.ability, tag);
        if (this.entity.getLevel().isClientSide) {
            ChangedPackets.sendToServer(packet);
        } else {
            ChangedPackets.sendToPlayersTrackingEntityAndSelf(this.entity.getEntity(), packet);
        }
    }

    public void sendPayload(CompoundTag tag, Player destination) {
        if (destination instanceof ServerPlayer serverPlayer) {
            ChangedPackets.sendToPlayer(serverPlayer, new AbilityPayloadPacket(this.entity.getId(), this.ability, tag));
        }
    }

    public AbstractAbility.UseType getUseType() {
        return this.ability.getUseType(this.entity);
    }

    public AbstractAbility.Controller getController() {
        return this.controller;
    }

    public Component getAbilityName() {
        return this.ability.getAbilityName(this.entity);
    }

    public Collection<Component> getAbilityDescription() {
        return this.ability.getAbilityDescription(this.entity);
    }

    public boolean hasFoil() {
        return false;
    }

    public enum KeyReference {
        // Wired by ChangedKeyMappings in Stage 7
        ABILITY(KeyReference::getAbilityName, KeyReference::isAbilityDown),
        ATTACK(() -> Minecraft.getInstance().options.keyAttack.getTranslatedKeyMessage(), () -> Minecraft.getInstance().options.keyAttack.isDown()),
        USE(() -> Minecraft.getInstance().options.keyUse.getTranslatedKeyMessage(), () -> Minecraft.getInstance().options.keyUse.isDown()),
        MOVE_FORWARD(() -> Minecraft.getInstance().options.keyUp.getTranslatedKeyMessage(), () -> Minecraft.getInstance().options.keyUp.isDown()),
        MOVE_BACKWARD(() -> Minecraft.getInstance().options.keyDown.getTranslatedKeyMessage(), () -> Minecraft.getInstance().options.keyDown.isDown()),
        MOVE_LEFT(() -> Minecraft.getInstance().options.keyLeft.getTranslatedKeyMessage(), () -> Minecraft.getInstance().options.keyLeft.isDown()),
        MOVE_RIGHT(() -> Minecraft.getInstance().options.keyRight.getTranslatedKeyMessage(), () -> Minecraft.getInstance().options.keyRight.isDown());

        private static Supplier<Component> abilityNameSupplier = Component::empty;
        private static BooleanSupplier abilityDownSupplier = () -> false;

        public static void setUseAbilityKeySuppliers(Supplier<Component> nameSupplier, BooleanSupplier downSupplier) {
            abilityNameSupplier = nameSupplier;
            abilityDownSupplier = downSupplier;
        }

        private static Component getAbilityName() {
            return abilityNameSupplier.get();
        }

        private static boolean isAbilityDown() {
            return abilityDownSupplier.getAsBoolean();
        }

        private final Supplier<Component> getName;
        private final BooleanSupplier isDown;

        KeyReference(Supplier<Component> getName, BooleanSupplier isDown) {
            this.getName = getName;
            this.isDown = isDown;
        }

        public Component getName(Level level) {
            return level != null && level.isClientSide ? this.getName.get() : Component.empty();
        }

        public boolean isDown(Level level) {
            return level != null && level.isClientSide && this.isDown.getAsBoolean();
        }
    }
}
