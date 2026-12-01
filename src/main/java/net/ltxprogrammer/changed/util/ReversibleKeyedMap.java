package net.ltxprogrammer.changed.util;

import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

public class ReversibleKeyedMap<K, V> implements BiFunction<K, K, Pair<V, V>> {
   private final Map<K, Map<K, Pair<V, V>>> internal;

   public ReversibleKeyedMap() {
      this.internal = new HashMap<>();
   }

   public ReversibleKeyedMap(Map<K, Map<K, Pair<V, V>>> technology) {
      this.internal = technology;
   }

   public Pair<V, V> apply(K l, K r) {
      return this.get(l, r);
   }

   public Pair<V, V> get(Pair<K, K> keys) {
      return this.get((K)keys.getFirst(), (K)keys.getSecond());
   }

   public Pair<V, V> get(K l, K r) {
      if (this.internal.containsKey(l)) {
         return this.internal.get(l).get(r);
      } else {
         return this.internal.containsKey(r) ? this.internal.get(r).get(l).swap() : null;
      }
   }

   public Pair<V, V> put(K l, K r, Pair<V, V> value) {
      if (this.internal.containsKey(l)) {
         return this.internal.get(l).put(r, value);
      } else {
         return this.internal.containsKey(r)
            ? this.internal.get(r).put(l, value.swap())
            : this.internal.computeIfAbsent(l, key -> new HashMap<>()).put(r, value);
      }
   }

   public Pair<V, V> computeIfAbsent(K l, K r, BiFunction<K, K, Pair<V, V>> ifAbsent) {
      Pair<V, V> existing = this.get(l, r);
      if (existing != null) {
         return existing;
      } else {
         existing = ifAbsent.apply(l, r);
         if (existing != null) {
            this.put(l, r, existing);
            return existing;
         } else {
            return null;
         }
      }
   }
}
