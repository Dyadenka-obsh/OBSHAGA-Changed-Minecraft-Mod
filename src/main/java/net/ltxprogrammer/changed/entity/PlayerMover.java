package net.ltxprogrammer.changed.entity;

import net.ltxprogrammer.changed.block.DuctBlock;
import net.ltxprogrammer.changed.entity.latex.LatexSwimMover;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.util.InputWrapper;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public abstract class PlayerMover<T extends PlayerMoverInstance<?>> {
    public static final DeferredRegister<PlayerMover<?>> REGISTRY = ChangedRegistry.PLAYER_MOVER.createDeferred("changed");
    public static final DeferredHolder<PlayerMover<?>, PlayerMover.DefaultMover> DEFAULT_MOVER = REGISTRY.register("default", PlayerMover.DefaultMover::new);
    public static final DeferredHolder<PlayerMover<?>, DuctBlock.DuctMover> DUCT_MOVER = REGISTRY.register("duct", DuctBlock.DuctMover::new);
    public static final DeferredHolder<PlayerMover<?>, LatexSwimMover> LATEX_SWIM = REGISTRY.register("latex_swim", LatexSwimMover::new);

    public abstract T createInstance();

    private static class DefaultMover extends PlayerMover<PlayerMover.DefaultMover.DefaultInstance> {
        @Override
        public PlayerMover.DefaultMover.DefaultInstance createInstance() {
            return new PlayerMover.DefaultMover.DefaultInstance(this);
        }

        private static class DefaultInstance extends PlayerMoverInstance<PlayerMover.DefaultMover> {
            public DefaultInstance(PlayerMover.DefaultMover parent) {
                super(parent);
            }

            @Override
            public void aiStep(Player player, InputWrapper input, LogicalSide side) {
            }

            @Override
            public void serverAiStep(Player player, InputWrapper input, LogicalSide side) {
            }

            @Override
            public boolean shouldRemoveMover(Player player, InputWrapper input, LogicalSide side) {
                return true;
            }
        }
    }
}
