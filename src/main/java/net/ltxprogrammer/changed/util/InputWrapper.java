package net.ltxprogrammer.changed.util;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;

public interface InputWrapper {
    float getLeftImpulse();

    float getForwardImpulse();

    boolean getUp();

    boolean getDown();

    boolean getLeft();

    boolean getRight();

    boolean getJumping();

    boolean getShiftKeyDown();

    boolean getSprintKeyDown();

    default Vec2 getMoveVector() {
        return new Vec2(this.getLeftImpulse(), this.getForwardImpulse());
    }

    default boolean hasForwardImpulse() {
        return this.getForwardImpulse() > 1.0E-5F;
    }

    default boolean hasLeftImpulse() {
        return this.getLeftImpulse() > 1.0E-5F;
    }

    static InputWrapper from(Player player) {
        return UniversalDist.isLocalPlayer(player) ? new InputWrapper.InputHolder(player) : new InputWrapper.Empty();
    }

    class Empty implements InputWrapper {
        @Override
        public float getLeftImpulse() {
            return 0.0F;
        }

        @Override
        public float getForwardImpulse() {
            return 0.0F;
        }

        @Override
        public boolean getUp() {
            return false;
        }

        @Override
        public boolean getDown() {
            return false;
        }

        @Override
        public boolean getLeft() {
            return false;
        }

        @Override
        public boolean getRight() {
            return false;
        }

        @Override
        public boolean getJumping() {
            return false;
        }

        @Override
        public boolean getShiftKeyDown() {
            return false;
        }

        @Override
        public boolean getSprintKeyDown() {
            return false;
        }
    }

    class InputHolder implements Supplier<Input>, InputWrapper {
        private final Input input;
        private final Options options;

        public InputHolder(Player player) {
            this.input = ((LocalPlayer) player).input;
            this.options = Minecraft.getInstance().options;
        }

        public InputHolder(Input input, Options options) {
            this.input = input;
            this.options = options;
        }

        @Override
        public Input get() {
            return this.input;
        }

        @Override
        public float getLeftImpulse() {
            return this.input.leftImpulse;
        }

        @Override
        public float getForwardImpulse() {
            return this.input.forwardImpulse;
        }

        @Override
        public boolean getUp() {
            return this.input.up;
        }

        @Override
        public boolean getDown() {
            return this.input.down;
        }

        @Override
        public boolean getLeft() {
            return this.input.left;
        }

        @Override
        public boolean getRight() {
            return this.input.right;
        }

        @Override
        public boolean getJumping() {
            return this.input.jumping;
        }

        @Override
        public boolean getShiftKeyDown() {
            return this.input.shiftKeyDown;
        }

        @Override
        public boolean getSprintKeyDown() {
            return this.options.keySprint.isDown();
        }
    }
}
