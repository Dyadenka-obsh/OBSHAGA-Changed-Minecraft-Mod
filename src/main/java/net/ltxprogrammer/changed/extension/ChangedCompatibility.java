package net.ltxprogrammer.changed.extension;

import java.lang.reflect.Field;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/**
 * Compatibility hooks stubbed until Stage 8.
 */
public class ChangedCompatibility {
    public static void addDataListeners(AddReloadListenerEvent event) {
        // TODO(stage-8): wire OriginsHelper data listeners
    }

    public static void freezeIsFirstPersonRendering() {
        // TODO(stage-8): integrate FirstPersonModelCore compatibility
    }

    public static void freezeIsFirstPersonRendering(boolean value) {
        // TODO(stage-8): integrate FirstPersonModelCore compatibility
    }

    public static void thawIsFirstPersonRendering() {
        // TODO(stage-8): integrate FirstPersonModelCore compatibility
    }

    public static void forceIsFirstPersonRenderingToFrozen() {
        // TODO(stage-8): integrate FirstPersonModelCore compatibility
    }

    public static void forceIsFirstPersonRendering(boolean value) {
        // TODO(stage-8): integrate FirstPersonModelCore compatibility
    }

    public static final ChangedCompatibility.StaticField<java.util.Set<java.util.UUID>> com_simibubi_create_foundation_render_PlayerSkyhookRenderer$hangingPlayers = ChangedCompatibility.StaticField.of(
      "com.simibubi.create.foundation.render.PlayerSkyhookRenderer", "hangingPlayers"
   );

   public static boolean isFirstPersonRendering() {
        // TODO(stage-8): integrate FirstPersonModelCore compatibility
        return false;
    }

    public static boolean isPlayerUsedByOtherMod(Player player) {
        // TODO(stage-8): check DragonSurvival & Origins compatibility
        return false;
    }

    public static void shouldAccessoryDropOnDeath(AccessorySlots.DropItemEvent event) {
        // TODO(stage-8): check EnigmaticLegacy eternal_binding_curse compatibility
    }

    public static boolean isModPresent(String modId) {
        return FMLLoader.getLoadingModList().getModFileById(modId) != null;
    }

    public static double correctAttributeScaling(Holder<Attribute> attribute, double original) {
        // TODO(stage-8): handle AttributesLib scaling compatibility if present
        return original;
    }

    public static boolean shouldIgnoreWaveVisionRenderTypesOutsideOfWaveVision() {
        // TODO(stage-8): check Sodium/Embeddium/Rubidium compatibility
        return false;
    }

    private static Field findField(String className, String fieldName) {
        try {
            Class<?> clazz = Class.forName(className);
            Field tmp = clazz.getDeclaredField(fieldName);
            tmp.setAccessible(true);
            return tmp;
        } catch (Exception e) {
            return null;
        }
    }

    public static class StaticField<T> implements Supplier<T> {
        private final Field field;

        public StaticField(Field field) {
            this.field = field;
        }

        @Override
        @SuppressWarnings("unchecked")
        public T get() {
            try {
                return (T) (this.field != null ? this.field.get(null) : null);
            } catch (IllegalAccessException e) {
                return null;
            }
        }

        @SuppressWarnings("unchecked")
        public T getOr(T value) {
            try {
                return (T) (this.field != null ? this.field.get(null) : value);
            } catch (IllegalAccessException e) {
                return value;
            }
        }

        public static <T> StaticField<T> of(String className, String fieldName) {
            return new StaticField<>(findField(className, fieldName));
        }
    }
}
