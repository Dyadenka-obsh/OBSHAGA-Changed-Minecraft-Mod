package net.ltxprogrammer.changed.util;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class KeyStatesTracker<K> {
   private final Map<K, KeyStatesTracker.KeyState> keyStates;
   private final List<KeyStatesTracker.KeyFlips<K>> keyFlips = new ArrayList<>();

   public KeyStatesTracker(Set<K> keys, boolean initialState) {
      Builder<K, KeyStatesTracker.KeyState> mapBuilder = ImmutableMap.builder();

      for (K key : keys) {
         mapBuilder.put(key, new KeyStatesTracker.KeyState(initialState));
      }

      this.keyStates = mapBuilder.build();
   }

   public KeyStatesTracker(Set<K> keys) {
      this(keys, false);
   }

   public void copyFrom(KeyStatesTracker<K> otherKeyStates) {
      this.keyStates.forEach((key, keyState) -> {
         KeyStatesTracker.KeyState copyState = otherKeyStates.keyStates.get(key);
         keyState.isDown = copyState.isDown;
         keyState.isDownO = copyState.isDownO;
      });
      this.keyFlips.clear();
      otherKeyStates.keyFlips.forEach(keyFlips -> this.keyFlips.add(new KeyStatesTracker.KeyFlips<>((KeyStatesTracker.KeyFlips<K>)keyFlips)));
   }

   public void reset(boolean initialState) {
      this.keyStates.forEach((key, keyState) -> {
         keyState.isDown = initialState;
         keyState.isDownO = initialState;
      });
      this.keyFlips.clear();
   }

   public boolean isEffectivelyDown(K key) {
      int flips = this.getFlipCount(key);
      return (flips + (this.keyStates.get(key).isDown ? 1 : 0)) % 2 == 1;
   }

   public int getFlipCount(K key) {
      return this.keyFlips.stream().filter(keyFlips -> keyFlips.key.equals(key)).mapToInt(KeyStatesTracker.KeyFlips::getFlips).sum();
   }

   public boolean queueKeyState(K key, boolean isDown) {
      if (this.isEffectivelyDown(key) == isDown) {
         return false;
      } else {
         if (this.keyFlips.isEmpty() || !this.keyFlips.get(this.keyFlips.size() - 1).key.equals(key)) {
            this.keyFlips.add(new KeyStatesTracker.KeyFlips<>(key));
         }

         this.keyFlips.get(this.keyFlips.size() - 1).flips++;
         return true;
      }
   }

   public int handleStateUpdates(KeyStatesTracker.KeyStateConsumer<K> consumer) {
      if (this.keyFlips.isEmpty()) {
         this.keyStates.forEach((key, keyState) -> consumer.accept((K)key, keyState.isDown, keyState.isDownO, true));
         return this.keyStates.size();
      } else {
         Object2IntArrayMap<K> handleCounts = new Object2IntArrayMap(this.keyStates.size());
         this.keyStates.keySet().forEach(key -> handleCounts.put(key, 0));
         this.keyFlips.forEach(keyFlip -> {
            KeyStatesTracker.KeyState keyState = this.keyStates.get(keyFlip.key);

            do {
               if (keyFlip.flips > 0) {
                  keyFlip.flips--;
                  keyState.isDown = !keyState.isDown;
               }

               int handleCount = handleCounts.getInt(keyFlip.key);
               consumer.accept(keyFlip.key, keyState.isDown, keyState.isDownO, handleCount == 0);
               handleCounts.put(keyFlip.key, handleCount + 1);
               keyState.isDownO = keyState.isDown;
            } while (keyFlip.flips > 0);
         });
         this.keyStates.forEach((key, keyState) -> {
            if (handleCounts.getInt(key) <= 0) {
               consumer.accept((K)key, keyState.isDown, keyState.isDownO, true);
               handleCounts.put(key, 1);
            }
         });
         this.keyFlips.clear();
         return handleCounts.values().intStream().sum();
      }
   }

   private static class KeyFlips<K> {
      final K key;
      int flips;

      private KeyFlips(KeyStatesTracker.KeyFlips<K> copyFrom) {
         this.key = copyFrom.key;
         this.flips = copyFrom.flips;
      }

      private KeyFlips(K key, int flips) {
         this.key = key;
         this.flips = flips;
      }

      private KeyFlips(K key) {
         this(key, 0);
      }

      int getFlips() {
         return this.flips;
      }
   }

   private static class KeyState {
      boolean isDown;
      boolean isDownO;

      KeyState(boolean initialState) {
         this.isDown = initialState;
         this.isDownO = initialState;
      }
   }

   public interface KeyStateConsumer<K> {
      void accept(K var1, boolean var2, boolean var3, boolean var4);
   }
}
