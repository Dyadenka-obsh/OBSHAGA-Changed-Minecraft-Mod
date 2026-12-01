package net.ltxprogrammer.changed.util;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.datafixers.util.Either;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.TugCameraPacket;
import net.minecraft.Util;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.util.TriConsumer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class CameraUtil {
    @NotNull
    private static Matrix4f viewSpaceToWorldSpaceMatrix = Util.make(new Matrix4f(), Matrix4f::identity);

    public static CameraUtil.TugData getTugData(Player player) {
        return player instanceof PlayerDataExtension ext ? ext.getTugData() : null;
    }

    public static void resetTugData(Player player) {
        if (player instanceof PlayerDataExtension ext) {
            ext.setTugData(null);
        }
    }

    public static void tugEntityLookDirection(LivingEntity livingEntity, Vec3 direction, double strength) {
        if (livingEntity instanceof Player player && player instanceof PlayerDataExtension ext) {
            CameraUtil.TugData tug = new CameraUtil.TugData(Either.left(direction), strength, 10);
            ext.setTugData(tug);
            if (player instanceof ServerPlayer serverPlayer) {
                ChangedPackets.sendToPlayer(serverPlayer, new TugCameraPacket(tug));
            }
            return;
        }

        float xRotO = livingEntity.xRotO;
        float yRotO = livingEntity.yRotO;
        direction = livingEntity.getLookAngle().lerp(direction, strength);
        livingEntity.lookAt(Anchor.EYES, livingEntity.getEyePosition().add(direction));
        livingEntity.xRotO = xRotO;
        livingEntity.yRotO = yRotO;
    }

    public static void tugEntityLookDirection(LivingEntity livingEntity, LivingEntity lookAt, double strength) {
        if (livingEntity instanceof Player player && player instanceof PlayerDataExtension ext) {
            CameraUtil.TugData tug = new CameraUtil.TugData(Either.right(lookAt.getId()), strength, 10);
            ext.setTugData(tug);
            if (player instanceof ServerPlayer serverPlayer) {
                ChangedPackets.sendToPlayer(serverPlayer, new TugCameraPacket(tug));
            }
            return;
        }

        Vec3 direction = lookAt.getEyePosition().subtract(livingEntity.getEyePosition()).normalize();
        float xRotO = livingEntity.xRotO;
        float yRotO = livingEntity.yRotO;
        direction = livingEntity.getLookAngle().lerp(direction, strength);
        livingEntity.lookAt(Anchor.EYES, livingEntity.getEyePosition().add(direction));
        livingEntity.xRotO = xRotO;
        livingEntity.yRotO = yRotO;
    }

    public static void setViewSpaceToWorldSpaceMatrix(@NotNull Matrix4f matrix) {
        viewSpaceToWorldSpaceMatrix = matrix;
    }

    public static Vector4f toWorldSpace(Vector4f localSpace, Pose localToModel) {
        RenderSystem.assertOnRenderThread();
        Vector4f modelSpace = new Vector4f();
        localSpace.mul(localToModel.pose(), modelSpace);
        Matrix4f cameraMatrix = RenderSystem.getModelViewMatrix();
        Vector4f viewSpace = new Vector4f();
        modelSpace.mul(cameraMatrix, viewSpace);
        Vector4f worldSpace = new Vector4f();
        viewSpace.mul(viewSpaceToWorldSpaceMatrix, worldSpace);
        return worldSpace;
    }

    public static void decomposeZYX(Matrix3fc rotationMatrix, TriConsumer<Float, Float, Float> componentConsumer) {
        if (rotationMatrix.m02() > -1.0F && rotationMatrix.m02() < 1.0F) {
            float y = (float) Math.asin(-rotationMatrix.m02());
            float z = (float) Math.atan2(rotationMatrix.m01(), rotationMatrix.m00());
            float x = (float) Math.atan2(rotationMatrix.m12(), rotationMatrix.m22());
            componentConsumer.accept(x, y, z);
        } else {
            int sign = Mth.sign(rotationMatrix.m02());
            float y = (float) sign * (float) (-Math.PI / 2);
            float z = (float) sign * (float) Math.atan2(-rotationMatrix.m21(), rotationMatrix.m11());
            float x = 0.0F;
            componentConsumer.accept(x, y, z);
        }
    }

    public static void decomposeZYX(Matrix3fc rotationMatrix, ModelPart part) {
        decomposeZYX(rotationMatrix, (xRot, yRot, zRot) -> {
            part.xRot = xRot;
            part.yRot = yRot;
            part.zRot = zRot;
        });
    }

    public static class TugData {
        public final Either<Vec3, Integer> lookAt;
        public final double strength;
        public int ticksExpire;
        private LivingEntity cachedEntity = null;

        public TugData(Either<Vec3, Integer> lookAt, double strength, int ticksExpire) {
            this.lookAt = lookAt;
            this.strength = strength;
            this.ticksExpire = ticksExpire;
        }

        public static CameraUtil.TugData readFromBuffer(FriendlyByteBuf buffer) {
            Either<Vec3, Integer> either;
            if (buffer.readBoolean()) {
                either = Either.right(buffer.readInt());
            } else {
                either = Either.left(new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()));
            }

            double strength = buffer.readDouble();
            int ticksExpire = buffer.readInt();
            return new CameraUtil.TugData(either, strength, ticksExpire);
        }

        public void writeToBuffer(FriendlyByteBuf buffer) {
            this.lookAt.ifRight(id -> {
                buffer.writeBoolean(true);
                buffer.writeInt(id);
            }).ifLeft(vec3 -> {
                buffer.writeBoolean(false);
                buffer.writeDouble(vec3.x);
                buffer.writeDouble(vec3.y);
                buffer.writeDouble(vec3.z);
            });
            buffer.writeDouble(this.strength);
            buffer.writeInt(this.ticksExpire);
        }

        @Nullable
        protected LivingEntity getEntity(Level level) {
            if (this.lookAt.left().isPresent()) {
                return null;
            }
            if (this.cachedEntity == null) {
                this.cachedEntity = level.getEntity(this.lookAt.right().orElseThrow()) instanceof LivingEntity living ? living : null;
            }
            return this.cachedEntity;
        }

        public Vec3 getDirection(LivingEntity source, float partialTicks) {
            if (this.lookAt.left().isPresent()) {
                return this.lookAt.left().get();
            }
            LivingEntity targetEntity = this.getEntity(source.level());
            return targetEntity == null
                ? source.getLookAngle()
                : targetEntity.getEyePosition().subtract(source.getEyePosition(partialTicks)).normalize();
        }

        public boolean shouldExpire(LivingEntity source) {
            LivingEntity targetEntity = this.getEntity(source.level());
            if (!this.lookAt.right().isPresent() || (targetEntity != null && !targetEntity.isDeadOrDying())) {
                if (source instanceof Player player && (player.isCreative() || player.isSpectator())) {
                    return true;
                }
                return this.ticksExpire <= 0;
            }
            return true;
        }
    }
}
