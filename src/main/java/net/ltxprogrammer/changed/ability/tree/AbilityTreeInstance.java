package net.ltxprogrammer.changed.ability.tree;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.minecraft.resources.ResourceLocation;

public class AbilityTreeInstance {
    public static final int POINTS_PER_LEVEL = 10;
    private final Set<AbilityTreeInstance.AccountedTree> trees = new HashSet<>();

    public Set<AbilityTreeInstance.AccountedTree> getTrees() {
        return ImmutableSet.copyOf(this.trees);
    }

    public Set<AbilityTreeInstance.AccountedTree> getTrees(TransfurVariant<?> forVariant) {
        return this.trees.stream().filter(tree -> tree.appliesTo(forVariant)).collect(Collectors.toSet());
    }

    public void updateTrees() {
        Set<AbilityTree> treeDefinitions = AbilityTrees.INSTANCE.getTrees();
        if (this.trees.size() != treeDefinitions.size()
            || !this.trees.stream().allMatch(accountedTree -> treeDefinitions.stream().anyMatch(accountedTree.tree::matchLocation))) {
            Set<AbilityTreeInstance.AccountedTree> newAccountedTrees = new HashSet<>();
            this.trees.forEach(accountedTree -> {
                Optional<AbilityTree> newTree = treeDefinitions.stream().filter(accountedTree.tree::matchLocation).findFirst();
                if (newTree.isPresent()) {
                    AbilityTreeInstance.AccountedTree newAccountedTree = new AbilityTreeInstance.AccountedTree(
                        newTree.get(), accountedTree.purchasedNodes, accountedTree.pointStores
                    );
                    newAccountedTree.refundInvalidNodes();
                    newAccountedTrees.add(newAccountedTree);
                }
            });
            treeDefinitions.forEach(abilityTree -> {
                if (newAccountedTrees.stream().noneMatch(accountedTree -> accountedTree.tree == abilityTree)) {
                    newAccountedTrees.add(new AbilityTreeInstance.AccountedTree(abilityTree));
                }
            });
            this.trees.clear();
            this.trees.addAll(newAccountedTrees);
        }
    }

    public void applyEffects(AbilityCounter counter) {
        this.trees.forEach(tree -> {
            if (tree.appliesTo(counter.variantInstance.getParent())) {
                tree.applyEffects(counter);
            }
        });
    }

    public record AccountedPurchase(ResourceLocation nodeName, TransfurVariant<?> variant, int price) {
        @Override
        public boolean equals(Object obj) {
            if (obj == this) {
                return true;
            }
            if (!(obj instanceof AbilityTreeInstance.AccountedPurchase other)) {
                return false;
            }
            return other.nodeName.equals(this.nodeName) && other.variant.equals(this.variant) && other.price == this.price;
        }
    }

    public static class AccountedTree {
        private final AbilityTree tree;
        private final Set<AbilityTreeInstance.AccountedPurchase> purchasedNodes = new HashSet<>();
        private final Map<TransfurVariant<?>, Integer> pointStores = new HashMap<>();

        public AccountedTree(AbilityTree tree) {
            this.tree = tree;
        }

        public AccountedTree(AbilityTree tree, Set<AbilityTreeInstance.AccountedPurchase> purchasedNodes, Map<TransfurVariant<?>, Integer> pointStores) {
            this.tree = tree;
            this.purchasedNodes.addAll(purchasedNodes);
            this.pointStores.putAll(pointStores);
        }

        public boolean makePurchase(ResourceLocation nodeName, TransfurVariant<?> variant, int price) {
            if (this.tree.getNode(nodeName) == null) {
                return false;
            }
            if (this.purchasedNodes.stream().anyMatch(purchase -> purchase.nodeName.equals(nodeName) && purchase.variant == variant)) {
                return false;
            }
            this.purchasedNodes.add(new AbilityTreeInstance.AccountedPurchase(nodeName, variant, price));
            return true;
        }

        public int refundNodePurchases(ResourceLocation nodeName) {
            if (this.tree.getNode(nodeName) == null) {
                return 0;
            }
            if (this.purchasedNodes.stream().noneMatch(purchase -> purchase.nodeName.equals(nodeName))) {
                return 0;
            }
            List<AbilityTreeInstance.AccountedPurchase> toRemove = this.purchasedNodes.stream().filter(purchase -> purchase.nodeName.equals(nodeName)).toList();
            toRemove.forEach(purchase -> {
                this.purchasedNodes.remove(purchase);
                this.pointStores.compute(purchase.variant, (variant, points) -> points == null ? purchase.price : points + purchase.price);
            });
            return toRemove.size();
        }

        public AbilityTree getTree() {
            return this.tree;
        }

        public Stream<AbilityTreeInstance.AccountedPurchase> getPurchasesFor(ResourceLocation nodeName) {
            return this.purchasedNodes.stream().filter(purchase -> purchase.nodeName.equals(nodeName));
        }

        public boolean hasPrerequisites(ResourceLocation nodeName, TransfurVariant<?> forVariant) {
            AbilityTree.Node node = this.tree.getNode(nodeName);
            if (node == null) {
                return false;
            }
            return node.parentNode.equals(AbilityTree.ROOT_NAME)
                || this.getNodeStates(forVariant, pair -> pair.getFirst().equals(node.parentNode)).allMatch(AbilityTreeInstance.NodeState::unlocked);
        }

        public Stream<AbilityTreeInstance.NodeState> getNodeStates(TransfurVariant<?> forVariant) {
            return this.getNodeStates(forVariant, pair -> true);
        }

        public Stream<AbilityTreeInstance.NodeState> getNodeStates(
            TransfurVariant<?> forVariant, Predicate<Pair<ResourceLocation, AbilityTree.Node>> nodePredicate
        ) {
            return this.tree.getNodes().filter(nodePredicate).map(node -> {
                boolean unlocked = this.getPurchasesFor(node.getFirst())
                    .anyMatch(purchase -> purchase.variant == forVariant || node.getSecond().price + node.getSecond().groupDiscount <= 0);
                return new AbilityTreeInstance.NodeState(node.getFirst(), node.getSecond(), unlocked);
            });
        }

        public int getEffectivePrice(ResourceLocation nodeName, TransfurVariant<?> forVariant) {
            return this.tree.getNodeSafe(nodeName).map(node -> {
                boolean applyDiscount = this.getPurchasesFor(nodeName).anyMatch(purchase -> purchase.variant != forVariant && purchase.price >= node.price);
                return applyDiscount ? node.price + node.groupDiscount : node.price;
            }).orElseThrow(() -> new IllegalArgumentException("Unknown node by name " + nodeName));
        }

        public void refundInvalidNodes() {
            Set<AbilityTreeInstance.AccountedPurchase> invalid = new HashSet<>();
            this.purchasedNodes.forEach(purchase -> {
                if (this.tree.getNode(purchase.nodeName) == null) {
                    invalid.add(purchase);
                }
            });
            invalid.forEach(purchase -> {
                this.purchasedNodes.remove(purchase);
                this.pointStores.compute(purchase.variant, (variant, points) -> points == null ? purchase.price : points + purchase.price);
            });
        }

        public void applyEffects(AbilityCounter counter) {
            Set<ResourceLocation> occludedNodes = new HashSet<>();
            this.getNodeStates(counter.variantInstance.getParent())
                .filter(AbilityTreeInstance.NodeState::unlocked)
                .forEach(nodeState -> occludedNodes.addAll(nodeState.node.occludes));
            this.getNodeStates(counter.variantInstance.getParent()).forEach(nodeState -> {
                if (nodeState.unlocked) {
                    if (!occludedNodes.contains(nodeState.nodeName)) {
                        nodeState.node.acquiredEffects.forEach(nodeEffect -> nodeEffect.applyEffect(counter));
                    }
                } else {
                    nodeState.node.missingEffects.forEach(nodeEffect -> nodeEffect.applyEffect(counter));
                }
            });
        }

        public boolean appliesTo(TransfurVariant<?> variant) {
            return this.tree.appliesTo(variant);
        }
    }

    public record NodeState(ResourceLocation nodeName, AbilityTree.Node node, boolean unlocked) {
    }
}
