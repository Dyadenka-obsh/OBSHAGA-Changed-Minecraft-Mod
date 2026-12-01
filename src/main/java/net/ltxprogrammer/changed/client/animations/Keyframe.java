package net.ltxprogrammer.changed.client.animations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.security.InvalidParameterException;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.Util;
import org.joml.Vector3f;

public class Keyframe {
   private final float time;
   private final Vector3f value;
   private final AnimationChannel.Interpolation interpolation;
   private static final Codec<Vector3f> VF3_CODEC = Codec.FLOAT
      .listOf()
      .comapFlatMap(
         p_231079_ -> Util.fixedSize(p_231079_, 3).map(floats -> new Vector3f((Float)floats.get(0), (Float)floats.get(1), (Float)floats.get(2))),
         vector -> List.of(vector.x(), vector.y(), vector.z())
      );
   public static final Codec<Keyframe> CODEC = RecordCodecBuilder.create(
      builder -> builder.group(
               Codec.FLOAT.fieldOf("time").forGetter(keyframe -> keyframe.time),
               VF3_CODEC.optionalFieldOf("degrees").forGetter(keyframe -> Optional.empty()),
               VF3_CODEC.optionalFieldOf("radians").forGetter(keyframe -> Optional.empty()),
               VF3_CODEC.optionalFieldOf("position").forGetter(keyframe -> Optional.empty()),
               VF3_CODEC.optionalFieldOf("value").forGetter(keyframe -> Optional.of(keyframe.value)),
               AnimationChannel.Interpolation.CODEC.fieldOf("interpolation").forGetter(option -> option.interpolation)
            )
            .apply(builder, (time, degrees, radians, position, value, interpolation) -> {
               Vector3f actual;
               if (degrees.isPresent()) {
                  actual = (Vector3f)degrees.get();
                  actual.mul((float) (Math.PI / 180.0), (float) (Math.PI / 180.0), (float) (Math.PI / 180.0));
               } else if (radians.isPresent()) {
                  actual = (Vector3f)radians.get();
               } else if (position.isPresent()) {
                  actual = (Vector3f)position.get();
               } else {
                  if (!value.isPresent()) {
                     throw new InvalidParameterException("At least one of degrees, radians, position, or value must be specified");
                  }

                  actual = (Vector3f)value.get();
               }

               return new Keyframe(time, actual, interpolation);
            })
   );

   public Keyframe(float time, Vector3f value, AnimationChannel.Interpolation interpolation) {
      this.time = time;
      this.value = value;
      this.interpolation = interpolation;
   }

   public float getTime() {
      return this.time;
   }

   public Vector3f getValue() {
      return this.value;
   }

   public BiConsumer<Float, AnimationChannel.Float4Consumer> getInterpolation() {
      return this.interpolation;
   }
}
