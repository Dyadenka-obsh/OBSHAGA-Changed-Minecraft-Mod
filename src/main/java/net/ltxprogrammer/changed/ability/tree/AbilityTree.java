package net.ltxprogrammer.changed.ability.tree;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.data.RegistryElementPredicate;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class AbilityTree {
   public static final Codec<AbilityTree> CODEC = RecordCodecBuilder.create(
      builder -> builder.group(
               Codec.list(RegistryElementPredicate.codec(ChangedRegistry.TRANSFUR_VARIANT.get()))
                  .fieldOf("variants")
                  .forGetter(tree -> List.copyOf(tree.variants)),
               Codec.unboundedMap(ResourceLocation.CODEC, AbilityTree.Node.CODEC).fieldOf("nodes").forGetter(tree -> tree.nodes)
            )
            .apply(builder, AbilityTree::new)
   );
   public static final ResourceLocation ROOT_NAME = Changed.modResource("root");
   private final Set<RegistryElementPredicate<TransfurVariant<?>>> variants;
   private final Map<ResourceLocation, AbilityTree.Node> nodes;
   private ResourceLocation treeLocation;

   public AbilityTree(List<RegistryElementPredicate<TransfurVariant<?>>> variants, Map<ResourceLocation, AbilityTree.Node> nodes) {
      this.variants = Set.copyOf(variants);
      this.nodes = nodes;
   }

   public void setTreeLocation(ResourceLocation treeLocation) {
      this.treeLocation = treeLocation;
   }

   public ResourceLocation getTreeLocation() {
      return this.treeLocation;
   }

   public boolean matchLocation(AbilityTree other) {
      return this.treeLocation.equals(other.treeLocation);
   }

   public boolean appliesTo(TransfurVariant<?> variant) {
      return this.variants.stream().anyMatch(predicate -> predicate.test(variant));
   }

   @Nullable
   public AbilityTree.Node getNode(ResourceLocation name) {
      return this.nodes.get(name);
   }

   @NotNull
   public Optional<AbilityTree.Node> getNodeSafe(ResourceLocation name) {
      return Optional.ofNullable(this.nodes.get(name));
   }

   public Stream<Pair<ResourceLocation, AbilityTree.Node>> getNodes() {
      return this.nodes.entrySet().stream().map(entry -> Pair.of(entry.getKey(), entry.getValue()));
   }

   public static class Node {
      public static final Codec<AbilityTree.Node> CODEC = RecordCodecBuilder.create(
         builder -> builder.group(
                  ResourceLocation.CODEC.fieldOf("parent").forGetter(node -> node.parentNode),
                  Codec.list(ResourceLocation.CODEC).fieldOf("occludes").orElseGet(List::of).forGetter(node -> node.occludes),
                  Codec.STRING.fieldOf("titleId").forGetter(node -> node.titleId),
                  Codec.STRING.fieldOf("descriptionId").forGetter(node -> node.descriptionId),
                  Codec.INT.fieldOf("price").forGetter(node -> node.price),
                  Codec.INT.fieldOf("groupDiscount").orElse(0).forGetter(node -> node.groupDiscount),
                  Codec.list(AbilityTree.NodeEffect.EFFECT_CODEC).fieldOf("acquiredEffects").orElseGet(List::of).forGetter(node -> node.acquiredEffects),
                  Codec.list(AbilityTree.NodeEffect.EFFECT_CODEC).fieldOf("missingEffects").orElseGet(List::of).forGetter(node -> node.missingEffects)
               )
               .apply(builder, AbilityTree.Node::new)
      );
      public final ResourceLocation parentNode;
      public final List<ResourceLocation> occludes;
      public final String titleId;
      public final String descriptionId;
      public final int price;
      public final int groupDiscount;
      public final List<AbilityTree.NodeEffect> acquiredEffects;
      public final List<AbilityTree.NodeEffect> missingEffects;

      public Node(
         ResourceLocation parentNode,
         List<ResourceLocation> occludes,
         String titleId,
         String descriptionId,
         int price,
         int groupDiscount,
         List<AbilityTree.NodeEffect> acquiredEffects,
         List<AbilityTree.NodeEffect> missingEffects
      ) {
         this.parentNode = parentNode;
         this.occludes = occludes;
         this.titleId = titleId;
         this.descriptionId = descriptionId;
         this.price = price;
         this.groupDiscount = groupDiscount;
         this.acquiredEffects = acquiredEffects;
         this.missingEffects = missingEffects;
      }

      public Component getTitle() {
         return Component.translatable(this.titleId);
      }

      public Component getDescription() {
         return Component.translatable(this.descriptionId);
      }
   }

   public abstract static class NodeEffect {
      public static final Codec<AbilityTree.NodeEffect> EFFECT_CODEC = ChangedRegistry.ABILITY_NODE_EFFECTS
         .get()
         .byNameCodec()
         .dispatch("type", AbilityTree.NodeEffect::getCodec, Function.identity());

      public abstract void applyEffect(AbilityCounter var1);

      public abstract MapCodec<? extends AbilityTree.NodeEffect> getCodec();
   }

   public abstract static class NodeEffectInstance {
      public abstract void saveTo(CompoundTag var1);

      public abstract void readFrom(CompoundTag var1);
   }

   public static class TreeView {
      private final AbilityTree.Node node;
      private final Set<AbilityTree.TreeView> children;

      public TreeView(ResourceLocation thisName, AbilityTree.Node node, Map<ResourceLocation, AbilityTree.Node> pool) {
         this.node = node;
         this.children = pool.entrySet()
            .stream()
            .filter(entry -> entry.getValue().parentNode.equals(thisName))
            .map(entry -> new AbilityTree.TreeView(entry.getKey(), entry.getValue(), pool))
            .collect(Collectors.toSet());
      }
   }
}
