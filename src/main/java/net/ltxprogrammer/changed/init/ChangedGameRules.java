package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameRules.BooleanValue;
import net.minecraft.world.level.GameRules.Category;
import net.minecraft.world.level.GameRules.IntegerValue;
import net.minecraft.world.level.GameRules.Key;

public class ChangedGameRules {
    public static final Key<BooleanValue> RULE_KEEP_BRAIN = GameRules.register("changed:keepConscious", Category.PLAYER, BooleanValue.create(false));
    public static final Key<BooleanValue> RULE_DO_PALE = GameRules.register("changed:doPale", Category.UPDATES, BooleanValue.create(false));
    public static final Key<BooleanValue> RULE_KEEP_FORM = GameRules.register("changed:keepForm", Category.PLAYER, BooleanValue.create(false));
    public static final Key<BooleanValue> RULE_NPC_WANT_FUSE_PLAYER = GameRules.register(
        "changed:npcWantFusePlayer", Category.PLAYER, BooleanValue.create(true)
    );
    public static final Key<BooleanValue> RULE_DO_TRANSFUR_ANIMATION = GameRules.register(
        "changed:doTransfurAnimation", Category.PLAYER, BooleanValue.create(true)
    );
    public static final Key<IntegerValue> RULE_LATEX_GROWTH_RATE = GameRules.register("changed:latexGrowthRate", Category.UPDATES, IntegerValue.create(100));
    public static final Key<IntegerValue> RULE_FUSABILITY_DURATION_PLAYER = GameRules.register(
        "changed:fusabilityDurationPlayer", Category.PLAYER, IntegerValue.create(6000)
    );
}
