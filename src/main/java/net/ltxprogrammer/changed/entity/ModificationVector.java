package net.ltxprogrammer.changed.entity;

import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Nullable;

public interface ModificationVector {
    Component getDisplayText();

    @Nullable
    Component getTooltipText();

    Tag writeAsTag();

    boolean readFromTag(Tag var1);

    static <T extends Enum<T> & StringRepresentable> ModificationVector simpleEnum(
        Class<T> clazz, Supplier<T> getCurrentValue, Consumer<T> setValue, String displayId
    ) {
        return simpleEnum(clazz, getCurrentValue, setValue, displayId, displayId + ".tooltip");
    }

    static <T extends Enum<T> & StringRepresentable> ModificationVector simpleEnum(
        Class<T> clazz, Supplier<T> getCurrentValue, Consumer<T> setValue, String displayId, @Nullable String tooltipId
    ) {
        return simpleEnum(Arrays.stream(clazz.getEnumConstants()).toList(), getCurrentValue, setValue, displayId, tooltipId);
    }

    static <T extends StringRepresentable> ModificationVector simpleEnum(
        List<T> values, Supplier<T> getCurrentValue, Consumer<T> setValue, String displayId, @Nullable String tooltipId
    ) {
        return new ModificationVector.SimpleEnumVector<>(values, getCurrentValue, setValue, displayId, tooltipId);
    }

    static <T> ModificationVector simpleEnum(Registry<T> registry, Supplier<T> getCurrentValue, Consumer<T> setValue, String displayId) {
        return simpleEnum(registry, getCurrentValue, setValue, displayId, displayId + ".tooltip");
    }

    static <T> ModificationVector simpleEnum(
        Registry<T> registry, Supplier<T> getCurrentValue, Consumer<T> setValue, String displayId, @Nullable String tooltipId
    ) {
        return new ModificationVector.SimpleRegistryVector<>(registry, getCurrentValue, setValue, displayId, tooltipId);
    }

    static ModificationVector simpleLinear(double minimum, double maximum, Supplier<Double> getCurrentValue, Consumer<Double> setValue, String displayId) {
        return simpleLinear(minimum, maximum, getCurrentValue, setValue, displayId, displayId + ".tooltip");
    }

    static ModificationVector simpleLinear(
        double minimum, double maximum, Supplier<Double> getCurrentValue, Consumer<Double> setValue, String displayId, @Nullable String tooltipId
    ) {
        return new ModificationVector.SimpleLinearVector(minimum, maximum, getCurrentValue, setValue, displayId, tooltipId);
    }

    static ModificationVector simpleBoolean(Supplier<Boolean> getCurrentValue, Consumer<Boolean> setValue, String displayId) {
        return simpleBoolean(getCurrentValue, setValue, displayId, displayId + ".tooltip");
    }

    static ModificationVector simpleBoolean(Supplier<Boolean> getCurrentValue, Consumer<Boolean> setValue, String displayId, @Nullable String tooltipId) {
        return new ModificationVector.SimpleBooleanVector(getCurrentValue, setValue, displayId, tooltipId);
    }

    interface BooleanVector extends ModificationVector {
        boolean getState();

        void acceptState(boolean var1);
    }

    interface EnumVector extends ModificationVector {
        void cycleForward();

        void cycleBackward();
    }

    interface LinearVector extends ModificationVector {
        double getValue();

        void acceptValue(double var1);
    }

    class SimpleBooleanVector implements ModificationVector.BooleanVector {
        private final Supplier<Boolean> getCurrentValue;
        private final Consumer<Boolean> setValue;
        private final String displayId;
        @Nullable
        private final String tooltipId;

        public SimpleBooleanVector(Supplier<Boolean> getCurrentValue, Consumer<Boolean> setValue, String displayId, @Nullable String tooltipId) {
            this.getCurrentValue = getCurrentValue;
            this.setValue = setValue;
            this.displayId = displayId;
            this.tooltipId = tooltipId;
        }

        @Override
        public boolean getState() {
            return this.getCurrentValue.get();
        }

        @Override
        public void acceptState(boolean state) {
            this.setValue.accept(state);
        }

        @Override
        public Component getDisplayText() {
            return Component.translatable(this.displayId, this.getCurrentValue.get());
        }

        @Nullable
        @Override
        public Component getTooltipText() {
            return this.tooltipId == null ? null : Component.translatable(this.tooltipId);
        }

        @Override
        public Tag writeAsTag() {
            return ByteTag.valueOf(this.getCurrentValue.get());
        }

        @Override
        public boolean readFromTag(Tag tag) {
            boolean newValue = ((ByteTag) tag).getAsByte() != 0;
            if (newValue == this.getCurrentValue.get()) {
                return false;
            }
            this.setValue.accept(newValue);
            return true;
        }
    }

    class SimpleEnumVector<T extends StringRepresentable> implements ModificationVector.EnumVector {
        private final List<T> values;
        private final Supplier<T> getCurrentValue;
        private final Consumer<T> setValue;
        private final String displayId;
        @Nullable
        private final String tooltipId;

        public SimpleEnumVector(List<T> values, Supplier<T> getCurrentValue, Consumer<T> setValue, String displayId, @Nullable String tooltipId) {
            this.values = List.copyOf(values);
            this.getCurrentValue = getCurrentValue;
            this.setValue = setValue;
            this.displayId = displayId;
            this.tooltipId = tooltipId;
        }

        @Override
        public void cycleForward() {
            T current = this.getCurrentValue.get();
            int index = this.values.indexOf(current);
            this.setValue.accept(this.values.get((index + 1) % this.values.size()));
        }

        @Override
        public void cycleBackward() {
            T current = this.getCurrentValue.get();
            int index = this.values.indexOf(current);
            this.setValue.accept(this.values.get((index - 1 + this.values.size()) % this.values.size()));
        }

        @Override
        public Component getDisplayText() {
            return Component.translatable(this.displayId, this.getCurrentValue.get().getSerializedName());
        }

        @Nullable
        @Override
        public Component getTooltipText() {
            return this.tooltipId == null ? null : Component.translatable(this.tooltipId);
        }

        @Override
        public Tag writeAsTag() {
            return StringTag.valueOf(this.getCurrentValue.get().getSerializedName());
        }

        @Override
        public boolean readFromTag(Tag tag) {
            String serialized = tag.getAsString();
            for (T value : this.values) {
                if (value.getSerializedName().equals(serialized)) {
                    if (this.getCurrentValue.get() == value) {
                        return false;
                    }
                    this.setValue.accept(value);
                    return true;
                }
            }
            return false;
        }
    }

    class SimpleLinearVector implements ModificationVector.LinearVector {
        private final double minimumValue;
        private final double maximumValue;
        private final Supplier<Double> getCurrentValue;
        private final Consumer<Double> setValue;
        private final String displayId;
        @Nullable
        private final String tooltipId;

        public SimpleLinearVector(
            double minimumValue, double maximumValue, Supplier<Double> getCurrentValue, Consumer<Double> setValue, String displayId, @Nullable String tooltipId
        ) {
            this.minimumValue = Math.min(minimumValue, maximumValue);
            this.maximumValue = Math.max(minimumValue, maximumValue);
            this.getCurrentValue = getCurrentValue;
            this.setValue = setValue;
            this.displayId = displayId;
            this.tooltipId = tooltipId;
        }

        @Override
        public double getValue() {
            return Mth.inverseLerp(this.getCurrentValue.get(), this.minimumValue, this.maximumValue);
        }

        @Override
        public void acceptValue(double value) {
            this.setValue.accept(Mth.lerp(value, this.minimumValue, this.maximumValue));
        }

        @Override
        public Component getDisplayText() {
            return Component.translatable(this.displayId, this.getCurrentValue.get());
        }

        @Nullable
        @Override
        public Component getTooltipText() {
            return this.tooltipId == null ? null : Component.translatable(this.tooltipId);
        }

        @Override
        public Tag writeAsTag() {
            return DoubleTag.valueOf(this.getCurrentValue.get());
        }

        @Override
        public boolean readFromTag(Tag tag) {
            this.setValue.accept(((DoubleTag) tag).getAsDouble());
            return false;
        }
    }

    class SimpleRegistryVector<T> implements ModificationVector.EnumVector {
        private final Registry<T> registry;
        private final Supplier<T> getCurrentValue;
        private final Consumer<T> setValue;
        private final String displayId;
        @Nullable
        private final String tooltipId;

        public SimpleRegistryVector(Registry<T> registry, Supplier<T> getCurrentValue, Consumer<T> setValue, String displayId, @Nullable String tooltipId) {
            this.registry = registry;
            this.getCurrentValue = getCurrentValue;
            this.setValue = setValue;
            this.displayId = displayId;
            this.tooltipId = tooltipId;
        }

        @Override
        public void cycleForward() {
            T current = this.getCurrentValue.get();
            T firstValue = null;
            boolean forwardNext = false;

            for (Entry<ResourceKey<T>, T> entry : this.registry.entrySet()) {
                if (firstValue == null) {
                    firstValue = entry.getValue();
                }
                if (forwardNext) {
                    this.setValue.accept(entry.getValue());
                    return;
                }
                if (current == entry.getValue()) {
                    forwardNext = true;
                }
            }

            if (firstValue != null) {
                this.setValue.accept(firstValue);
            }
        }

        @Override
        public void cycleBackward() {
            T current = this.getCurrentValue.get();
            T firstValue = null;
            boolean forwardNext = false;
            List<Entry<ResourceKey<T>, T>> entryList = this.registry.entrySet().stream().toList();
            ListIterator<Entry<ResourceKey<T>, T>> it = entryList.listIterator(entryList.size());

            while (it.hasPrevious()) {
                Entry<ResourceKey<T>, T> entry = it.previous();
                if (firstValue == null) {
                    firstValue = entry.getValue();
                }
                if (forwardNext) {
                    this.setValue.accept(entry.getValue());
                    return;
                }
                if (current == entry.getValue()) {
                    forwardNext = true;
                }
            }

            if (firstValue != null) {
                this.setValue.accept(firstValue);
            }
        }

        @Override
        public Component getDisplayText() {
            return Component.translatable(this.displayId, String.valueOf(this.registry.getKey(this.getCurrentValue.get())));
        }

        @Nullable
        @Override
        public Component getTooltipText() {
            return this.tooltipId == null ? null : Component.translatable(this.tooltipId);
        }

        @Override
        public Tag writeAsTag() {
            return IntTag.valueOf(this.registry.getId(this.getCurrentValue.get()));
        }

        @Override
        public boolean readFromTag(Tag tag) {
            T value = tag instanceof IntTag intTag
                ? this.registry.byId(intTag.getAsInt())
                : this.registry.get(ResourceLocation.tryParse(tag.getAsString()));
            if (value == null || this.getCurrentValue.get() == value) {
                return false;
            }
            this.setValue.accept(value);
            return true;
        }
    }
}
