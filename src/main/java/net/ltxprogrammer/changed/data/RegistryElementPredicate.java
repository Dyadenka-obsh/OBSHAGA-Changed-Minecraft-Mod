package net.ltxprogrammer.changed.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public abstract class RegistryElementPredicate<T> implements Predicate<T> {
    protected final Registry<T> registry;

    protected RegistryElementPredicate(Registry<T> registry) {
        this.registry = registry;
    }

    public abstract boolean testHolder(Holder<T> holder);

    @Override
    public abstract String toString();

    public abstract void throwIfMissing();

    public Stream<T> getValues() {
        return this.registry.stream().filter(this);
    }

    public static <T> RegistryElementPredicate<T> parseString(Registry<T> registry, String string) {
        if (string.isEmpty()) {
            return new RegistryElementPredicate.AllSpec<>(registry);
        } else if (string.startsWith("#")) {
            return new RegistryElementPredicate.TagSpec<>(registry, ResourceLocation.parse(string.substring(1)));
        } else {
            return string.startsWith("@")
                ? new RegistryElementPredicate.NamespaceSpec<>(registry, string.substring(1))
                : new RegistryElementPredicate.FullNameSpec<>(registry, ResourceLocation.parse(string));
        }
    }

    public static <T> RegistryElementPredicate<T> forAll(Registry<T> registry) {
        return new RegistryElementPredicate.AllSpec<>(registry);
    }

    public static <T> RegistryElementPredicate<T> forTag(Registry<T> registry, ResourceLocation name) {
        return new RegistryElementPredicate.TagSpec<>(registry, name);
    }

    public static <T> RegistryElementPredicate<T> forTag(Registry<T> registry, TagKey<T> tag) {
        return new RegistryElementPredicate.TagSpec<>(registry, tag);
    }

    public static <T> RegistryElementPredicate<T> forNamespace(Registry<T> registry, String string) {
        return new RegistryElementPredicate.NamespaceSpec<>(registry, string);
    }

    public static <T> RegistryElementPredicate<T> forID(Registry<T> registry, ResourceLocation name) {
        return new RegistryElementPredicate.FullNameSpec<>(registry, name);
    }

    private static boolean validNamespaceChar(char ch) {
        return ch == '_' || ch == '-' || (ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9') || ch == '.';
    }

    private static boolean isValidNamespace(String ns) {
        for (int i = 0; i < ns.length(); i++) {
            if (!validNamespaceChar(ns.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidSyntax(String string) {
        if (string.isEmpty()) {
            return true;
        } else if (string.startsWith("#")) {
            return ResourceLocation.tryParse(string.substring(1)) != null;
        } else {
            return string.startsWith("@") ? isValidNamespace(string.substring(1)) : ResourceLocation.tryParse(string) != null;
        }
    }

    public static boolean isValidSyntax(Object obj) {
        return obj instanceof String s && isValidSyntax(s);
    }

    public static <T> RegistryElementPredicate<T> forAll(ResourceKey<? extends Registry<T>> registryKey) {
        Registry<T> reg = ServerLifecycleHooks.getCurrentServer() != null
            ? ServerLifecycleHooks.getCurrentServer().registryAccess().registryOrThrow(registryKey)
            : null;
        return new RegistryElementPredicate.AllSpec<>(reg);
    }

    public static <T> Codec<RegistryElementPredicate<T>> codec(ResourceKey<? extends Registry<T>> registryKey) {
        return Codec.STRING.comapFlatMap(string -> {
            try {
                Registry<T> reg = ServerLifecycleHooks.getCurrentServer() != null
                    ? ServerLifecycleHooks.getCurrentServer().registryAccess().registryOrThrow(registryKey)
                    : null;
                return DataResult.success(parseString(reg, string));
            } catch (Exception e) {
                return DataResult.error(e::getMessage);
            }
        }, RegistryElementPredicate::toString);
    }

    public static <T> Codec<RegistryElementPredicate<T>> codec(Registry<T> registry) {
        return Codec.STRING.comapFlatMap(string -> {
            try {
                return DataResult.success(parseString(registry, string));
            } catch (Exception e) {
                return DataResult.error(e::getMessage);
            }
        }, RegistryElementPredicate::toString);
    }

    protected static class AllSpec<T> extends RegistryElementPredicate<T> {
        protected AllSpec(Registry<T> registry) {
            super(registry);
        }

        @Override
        public boolean test(T t) {
            return true;
        }

        @Override
        public boolean testHolder(Holder<T> holder) {
            return true;
        }

        @Override
        public void throwIfMissing() {
        }

        @Override
        public String toString() {
            return "";
        }
    }

    protected static class FullNameSpec<T> extends RegistryElementPredicate<T> {
        private final ResourceLocation id;

        public FullNameSpec(Registry<T> registry, ResourceLocation id) {
            super(registry);
            this.id = id;
        }

        @Override
        public boolean test(T t) {
            return this.id.equals(this.registry.getKey(t));
        }

        @Override
        public boolean testHolder(Holder<T> holder) {
            return holder.is(this.id);
        }

        @Override
        public void throwIfMissing() {
            this.registry.getHolder(this.id).orElseThrow(() -> new IllegalArgumentException("Full registry object name not present in registry"));
        }

        @Override
        public String toString() {
            return this.id.toString();
        }
    }

    protected static class NamespaceSpec<T> extends RegistryElementPredicate<T> {
        private final String namespace;

        public NamespaceSpec(Registry<T> registry, String namespace) {
            super(registry);
            this.namespace = namespace;
        }

        @Override
        public boolean test(T t) {
            ResourceLocation regName = this.registry.getKey(t);
            return regName != null && regName.getNamespace().equals(this.namespace);
        }

        @Override
        public boolean testHolder(Holder<T> holder) {
            return holder.is(key -> key.location().getNamespace().equals(this.namespace));
        }

        @Override
        public void throwIfMissing() {
        }

        @Override
        public String toString() {
            return "@" + this.namespace;
        }
    }

    protected static class TagSpec<T> extends RegistryElementPredicate<T> {
        private final TagKey<T> tag;

        public TagSpec(Registry<T> registry, ResourceLocation tag) {
            super(registry);
            this.tag = TagKey.create(registry.key(), tag);
        }

        public TagSpec(Registry<T> registry, TagKey<T> tag) {
            super(registry);
            this.tag = tag;
        }

        @Override
        public boolean test(T t) {
            return this.registry.wrapAsHolder(t).is(this.tag);
        }

        @Override
        public boolean testHolder(Holder<T> holder) {
            return holder.is(this.tag);
        }

        @Override
        public void throwIfMissing() {
        }

        @Override
        public String toString() {
            return "#" + this.tag.location();
        }
    }
}
