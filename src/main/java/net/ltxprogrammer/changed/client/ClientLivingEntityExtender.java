package net.ltxprogrammer.changed.client;

import java.util.Optional;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.client.animations.AnimationContainer;

public interface ClientLivingEntityExtender {
   Optional<AnimationContainer> getAnimations();

   AnimationContainer getAnimationsOrCreate(Supplier<AnimationContainer> var1);
}
