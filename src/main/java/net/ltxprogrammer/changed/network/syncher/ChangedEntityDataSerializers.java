package net.ltxprogrammer.changed.network.syncher;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.BasicPlayerInfo;
import net.ltxprogrammer.changed.entity.ai.DarkLatexAttackCondition;
import net.ltxprogrammer.changed.entity.ai.DarkLatexAttackType;
import net.ltxprogrammer.changed.entity.ai.DarkLatexFavor;
import net.ltxprogrammer.changed.entity.ai.DarkLatexTargetType;
import net.ltxprogrammer.changed.entity.decoration.WallSignVariant;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ChangedEntityDataSerializers {
    public static final DeferredRegister<EntityDataSerializer<?>> REGISTRY = DeferredRegister.create(
        NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, Changed.MODID
    );

    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<BasicPlayerInfo>> BASIC_PLAYER_INFO = REGISTRY.register(
        "basic_player_info",
        () -> new EntityDataSerializer<>() {
            private static final StreamCodec<RegistryFriendlyByteBuf, BasicPlayerInfo> CODEC = StreamCodec.of(
                (buffer, info) -> {
                    CompoundTag tag = new CompoundTag();
                    info.save(tag);
                    buffer.writeNbt(tag);
                },
                buffer -> {
                    BasicPlayerInfo info = new BasicPlayerInfo();
                    CompoundTag tag = buffer.readNbt();
                    if (tag != null) {
                        info.load(tag);
                    }
                    return info;
                }
            );

            @Override
            public StreamCodec<? super RegistryFriendlyByteBuf, BasicPlayerInfo> codec() {
                return CODEC;
            }

            @Override
            public BasicPlayerInfo copy(BasicPlayerInfo info) {
                BasicPlayerInfo newInfo = new BasicPlayerInfo();
                newInfo.copyFrom(info);
                return newInfo;
            }
        }
    );

    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<WallSignVariant>> WALL_SIGN_VARIANT = REGISTRY.register(
        "wall_sign_variant",
        () -> EntityDataSerializer.forValueType(StreamCodec.of(
            ChangedRegistry.WALL_SIGN_VARIANT::writeRegistryObject,
            ChangedRegistry.WALL_SIGN_VARIANT::readRegistryObject
        ))
    );
    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<DarkLatexTargetType>> DARK_LATEX_TARGET_TYPE = REGISTRY.register(
        "dark_latex_target_type",
        () -> EntityDataSerializer.forValueType(NeoForgeStreamCodecs.enumCodec(DarkLatexTargetType.class))
    );
    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<DarkLatexAttackType>> DARK_LATEX_ATTACK_TYPE = REGISTRY.register(
        "dark_latex_attack_type",
        () -> EntityDataSerializer.forValueType(NeoForgeStreamCodecs.enumCodec(DarkLatexAttackType.class))
    );
    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<DarkLatexAttackCondition>> DARK_LATEX_ATTACK_CONDITION = REGISTRY.register(
        "dark_latex_attack_condition",
        () -> EntityDataSerializer.forValueType(NeoForgeStreamCodecs.enumCodec(DarkLatexAttackCondition.class))
    );
    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<DarkLatexFavor>> DARK_LATEX_FAVOR = REGISTRY.register(
        "dark_latex_favor",
        () -> EntityDataSerializer.forValueType(NeoForgeStreamCodecs.enumCodec(DarkLatexFavor.class))
    );
}
