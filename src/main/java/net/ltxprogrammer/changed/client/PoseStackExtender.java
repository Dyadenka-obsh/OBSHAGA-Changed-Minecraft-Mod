package net.ltxprogrammer.changed.client;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.function.Function;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public interface PoseStackExtender {
   <T> T popAndRepush(Function<Pose, T> var1);

   Pose first();

   void setPose(Pose var1);

   void setPose(Matrix4f var1, Matrix3f var2);

   Pose copyLast();
}
