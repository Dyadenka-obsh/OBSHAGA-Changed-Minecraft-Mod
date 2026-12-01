package net.ltxprogrammer.changed.util;

import java.util.Optional;
import java.util.function.Supplier;
import javax.annotation.Nullable;

public abstract class Cacheable<T> implements Supplier<T> {
   @Nullable
   private Optional<T> value = null;

   public void clear() {
      this.value = null;
   }

   protected abstract T initialGet();

   @Override
   public final T get() {
      if (this.value == null) {
         this.value = Optional.ofNullable(this.initialGet());
      }

      return this.value.orElse(null);
   }

   public void forceValue(@Nullable T v) {
      this.value = Optional.ofNullable(v);
   }

   public final boolean isResolved() {
      return this.value != null;
   }

   public final T getOrThrow() {
      T v = this.get();
      if (v != null) {
         return v;
      } else {
         throw new NullPointerException();
      }
   }

   public Cacheable<T> preResolved(T value) {
      Cacheable<T> nval = of(this);
      nval.forceValue(value);
      return nval;
   }

   public static <T> Cacheable<T> of(Supplier<T> supplier) {
      return new Cacheable.Impl<>(supplier);
   }

   protected static class Impl<T> extends Cacheable<T> {
      private final Supplier<T> init;

      protected Impl(Supplier<T> init) {
         this.init = init;
      }

      @Override
      protected T initialGet() {
         return this.init.get();
      }

      @Override
      public Cacheable<T> preResolved(T value) {
         Cacheable.Impl<T> nval = new Cacheable.Impl<>(this.init);
         nval.forceValue(value);
         return nval;
      }
   }
}
