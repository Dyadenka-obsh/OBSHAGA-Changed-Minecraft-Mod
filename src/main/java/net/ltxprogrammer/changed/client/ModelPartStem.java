package net.ltxprogrammer.changed.client;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.client.model.geom.ModelPart;

public class ModelPartStem {
   public final ImmutableList<ModelPart> stem;

   @Nullable
   private static ModelPart findParentOfLeaf(ModelPart root, ModelPart leaf) {
      if (root.children.containsValue(leaf)) {
         return root;
      } else {
         for (ModelPart child : root.children.values()) {
            ModelPart attempt = findParentOfLeaf(child, leaf);
            if (attempt != null) {
               return attempt;
            }
         }

         return null;
      }
   }

   public ModelPartStem(ImmutableList<ModelPart> stem) {
      this.stem = stem;
   }

   public ModelPartStem(ModelPart single) {
      this.stem = ImmutableList.<ModelPart>builder().add(single).build();
   }

   public ModelPartStem(ModelPartStem stem, ModelPart immediateChild) {
      Builder<ModelPart> builder = ImmutableList.<ModelPart>builder().addAll(stem.stem);
      builder.add(immediateChild);
      this.stem = builder.build();
   }

   public ModelPartStem(ModelPart immediateParent, ModelPartStem stem) {
      Builder<ModelPart> builder = ImmutableList.<ModelPart>builder().add(immediateParent);
      builder.addAll(stem.stem);
      this.stem = builder.build();
   }

   public ModelPartStem(ModelPart root, ModelPart leaf) {
      Builder<ModelPart> builder = ImmutableList.<ModelPart>builder().add(root);
      ArrayList<ModelPart> parentList = new ArrayList<>();

      while (leaf != root) {
         parentList.add(leaf);
         leaf = findParentOfLeaf(root, leaf);
         if (leaf == null) {
            throw new IllegalStateException("Stem part does not exist within root part");
         }
      }

      Collections.reverse(parentList);
      builder.addAll(parentList);
      this.stem = builder.build();
   }

   public void translateAndRotate(PoseStack poseStack) {
      this.stem.forEach(part -> part.translateAndRotate(poseStack));
   }

   public ModelPartStem withNext(ModelPart child) {
      return new ModelPartStem(this, child);
   }

   public ModelPartStem withParent(ModelPart parent) {
      return new ModelPartStem(parent, this);
   }

   public ModelPart getRoot() {
      return (ModelPart)this.stem.get(0);
   }

   public ModelPart getLeaf() {
      return (ModelPart)this.stem.get(this.stem.size() - 1);
   }

   public static Stream<ModelPartStem> streamFromRoot(ModelPart root) {
      return Stream.concat(
         Stream.of(new ModelPartStem(root)), root.children.values().stream().flatMap(ModelPartStem::streamFromRoot).map(stem -> stem.withParent(root))
      );
   }
}
