package net.ltxprogrammer.changed.client.animations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.Pair;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.neoforged.fml.common.asm.enumextension.IExtensibleEnum;
import org.apache.commons.lang3.NotImplementedException;
import org.joml.Vector3f;

public class AnimationChannel {
   private final AnimationChannel.Target target;
   private final List<Keyframe> keyframes;
   public static Codec<AnimationChannel> CODEC = RecordCodecBuilder.create(
      builder -> builder.group(
               AnimationChannel.Target.CODEC.fieldOf("target").forGetter(channel -> channel.target),
               Codec.list(Keyframe.CODEC).fieldOf("keyframes").forGetter(channel -> channel.keyframes)
            )
            .apply(builder, AnimationChannel::new)
   );

   public AnimationChannel.Target getTarget() {
      return this.target;
   }

   public AnimationChannel(AnimationChannel.Target target, Keyframe... keyframes) {
      this.target = target;
      this.keyframes = Arrays.asList(keyframes);
      this.keyframes.sort((k1, k2) -> Float.compare(k1.getTime(), k2.getTime()));
   }

   public AnimationChannel(AnimationChannel.Target target, List<Keyframe> keyframes) {
      this.target = target;
      this.keyframes = new ArrayList<>(keyframes);
      this.keyframes.sort((k1, k2) -> Float.compare(k1.getTime(), k2.getTime()));
   }

   private Pair<Pair<Keyframe, Keyframe>, Pair<Keyframe, Keyframe>> getKeyframePair(float time) {
      Keyframe k1 = null;
      Keyframe k2 = null;
      Keyframe k3 = null;
      Keyframe k4 = null;
      float dt1 = -9999.0F;
      float dt2 = 9999.0F;

      for (Keyframe k : this.keyframes) {
         float dt = k.getTime() - time;
         if (dt <= 0.0F) {
            if (k2 == null || dt > dt1) {
               k1 = k2;
               k2 = k;
               dt1 = dt;
            }
         } else if (k3 == null || dt < dt2) {
            k3 = k;
            dt2 = dt;
         } else if (k4 == null) {
            k4 = k;
         }
      }

      return Pair.of(Pair.of(k1, k2), Pair.of(k3, k4));
   }

   public boolean isDone(float time) {
      return this.keyframes.stream().map(Keyframe::getTime).allMatch(keyTime -> keyTime < time);
   }

   public Vector3f getValue(AnimationDefinition definition, float time) {
      Pair<Pair<Keyframe, Keyframe>, Pair<Keyframe, Keyframe>> p = this.getKeyframePair(time);
      Keyframe p1 = (Keyframe)((Pair)p.left()).left();
      Keyframe p2 = (Keyframe)((Pair)p.left()).right();
      Keyframe p3 = (Keyframe)((Pair)p.right()).left();
      Keyframe p4 = (Keyframe)((Pair)p.right()).right();
      Vector3f v1 = p1 != null ? new Vector3f(p1.getValue()) : new Vector3f(0.0F);
      Vector3f v2 = p2 != null ? new Vector3f(p2.getValue()) : new Vector3f(0.0F);
      Vector3f v3 = p3 != null ? new Vector3f(p3.getValue()) : new Vector3f(0.0F);
      Vector3f v4 = p4 != null ? new Vector3f(p4.getValue()) : new Vector3f(0.0F);
      AtomicReference<Vector3f> atomic = new AtomicReference<>(new Vector3f(0.0F));
      AnimationChannel.Float4Consumer float4Consumer = (b1, b2, b3, b4) -> {
         v1.mul(b1, b1, b1);
         v2.mul(b2, b2, b2);
         v3.mul(b3, b3, b3);
         v4.mul(b4, b4, b4);
         v1.add(v2);
         v1.add(v3);
         v1.add(v4);
         atomic.set(v1);
      };
      if (p2 != null && p3 != null) {
         p2.getInterpolation().accept(Mth.map(time, p2.getTime(), p3.getTime(), 0.0F, 1.0F), float4Consumer);
      } else if (p2 != null) {
         p2.getInterpolation().accept(Mth.map(time, p2.getTime(), definition.length, 0.0F, 1.0F), float4Consumer);
      } else if (p3 != null) {
         p3.getInterpolation().accept(Mth.map(time, 0.0F, p3.getTime(), 0.0F, 1.0F), float4Consumer);
      }

      return atomic.getAcquire();
   }

   public void animate(AnimationDefinition definition, ModelPart part, float time) {
      Vector3f result = this.getValue(definition, time);
      switch (this.target) {
         case POSITION:
            part.x = result.x();
            part.y = -result.y();
            part.z = result.z();
            break;
         case ROTATION:
            part.xRot = result.x();
            part.yRot = result.y();
            part.zRot = result.z();
      }
   }

   public PartPose animate(AnimationDefinition definition, PartPose part, float time) {
      Vector3f result = this.getValue(definition, time);

      return switch (this.target) {
         case POSITION -> PartPose.offsetAndRotation(result.x(), -result.y(), result.z(), part.xRot, part.yRot, part.zRot);
         case ROTATION -> PartPose.offsetAndRotation(part.x, part.y, part.z, result.x(), result.y(), result.z());
         default -> part;
      };
   }

   public interface Float4Consumer {
      void accept(float var1, float var2, float var3, float var4);
   }

   public static enum Interpolation implements BiConsumer<Float, AnimationChannel.Float4Consumer>, StringRepresentable {
      LINEAR("linear", (u, consumer) -> consumer.accept(0.0F, 1.0F - u, u, 0.0F)),
      CATMULLROM("catmullrom", (u, consumer) -> {
         float T = 0.5F;
         float u2 = u * u;
         float u3 = u2 * u;
         consumer.accept(-0.5F * u + 1.0F * u2 - 0.5F * u3, 1.0F + -2.5F * u2 + 1.5F * u3, 0.5F * u + 2.0F * u2 + -1.5F * u3, -0.5F * u2 + 0.5F * u3);
      });

      public static final Codec<AnimationChannel.Interpolation> CODEC = Codec.STRING
         .comapFlatMap(AnimationChannel.Interpolation::fromSerial, AnimationChannel.Interpolation::getSerializedName);
      private final String serialName;
      private final BiConsumer<Float, AnimationChannel.Float4Consumer> fn;

      private Interpolation(String serialName, BiConsumer<Float, AnimationChannel.Float4Consumer> fn) {
         this.serialName = serialName;
         this.fn = fn;
      }

      public String getSerializedName() {
         return this.serialName;
      }

      public static DataResult<AnimationChannel.Interpolation> fromSerial(String name) {
         return Arrays.stream(values())
            .filter(type -> type.serialName.equals(name))
            .findFirst()
            .<DataResult<AnimationChannel.Interpolation>>map(DataResult::success)
            .orElseGet(() -> DataResult.error(() -> name + " is not a known interpolation"));
      }

      public void accept(Float aFloat, AnimationChannel.Float4Consumer float4Consumer) {
         this.fn.accept(aFloat, float4Consumer);
      }
   }

   public static enum Target implements StringRepresentable, IExtensibleEnum {
      POSITION("position"),
      ROTATION("rotation"),
      TRANSFUR("transfur");

      public static final Codec<AnimationChannel.Target> CODEC = Codec.STRING
         .comapFlatMap(AnimationChannel.Target::fromSerial, AnimationChannel.Target::getSerializedName);
      private final String serialName;

      private Target(String serialName) {
         this.serialName = serialName;
      }

      public String getSerializedName() {
         return this.serialName;
      }

      public static DataResult<AnimationChannel.Target> fromSerial(String name) {
         return Arrays.stream(values())
            .filter(type -> type.serialName.equals(name))
            .findFirst()
            .<DataResult<AnimationChannel.Target>>map(DataResult::success)
            .orElseGet(() -> DataResult.error(() -> name + " is not a valid target"));
      }

      public static AnimationChannel.Target create(String name, String serialName) {
         throw new NotImplementedException("Enum not extended");
      }
   }
}
