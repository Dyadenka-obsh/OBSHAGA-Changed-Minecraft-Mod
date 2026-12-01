package net.ltxprogrammer.changed.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.ltxprogrammer.changed.util.CollectionUtil;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

public class DelayLoadedModel {
   private final int textureWidth;
   private final int textureHeight;
   private final Map<UUID, DelayLoadedModel.Part> parts;
   private final DelayLoadedModel.Outline outline;
   protected static final Vector3f HEAD_OFFSET = new Vector3f(0.0F, 26.5F, 0.0F);
   protected static final Vector3f TORSO_OFFSET = new Vector3f(0.0F, 25.5F, 0.0F);
   protected static final Vector3f RIGHT_ARM_OFFSET = new Vector3f(5.0F, 24.5F, 0.0F);
   protected static final Vector3f LEFT_ARM_OFFSET = new Vector3f(-5.0F, 24.5F, 0.0F);
   protected static final Vector3f NO_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
   public static final BiFunction<Function<UUID, DelayLoadedModel.Outline>, Pair<DelayLoadedModel.Part, DelayLoadedModel.Outline>, Vector3f> HUMANOID_PART_FIXER = (getOutline, pair) -> {
      if (((DelayLoadedModel.Outline)pair.getSecond()).name.equals("RightArm")) {
         return RIGHT_ARM_OFFSET;
      } else if (((DelayLoadedModel.Outline)pair.getSecond()).name.equals("LeftArm")) {
         return LEFT_ARM_OFFSET;
      } else if (((DelayLoadedModel.Outline)pair.getSecond()).name.equals("Head")) {
         return HEAD_OFFSET;
      } else {
         return ((DelayLoadedModel.Outline)pair.getSecond()).name.equals("Torso") ? TORSO_OFFSET : NO_OFFSET;
      }
   };
   public static final BiFunction<Function<UUID, DelayLoadedModel.Outline>, DelayLoadedModel.Outline, Vector3f> HUMANOID_GROUP_FIXER = (getOutline, outline) -> {
      if (outline.parent == null) {
         return NO_OFFSET;
      } else {
         DelayLoadedModel.Outline parent = getOutline.apply(outline.parent.uuid);
         if (parent == null) {
            return NO_OFFSET;
         } else if (parent.name.equals("RightArm")) {
            return RIGHT_ARM_OFFSET;
         } else if (parent.name.equals("LeftArm")) {
            return LEFT_ARM_OFFSET;
         } else if (parent.name.equals("Head")) {
            return HEAD_OFFSET;
         } else {
            return parent.name.equals("Torso") ? TORSO_OFFSET : NO_OFFSET;
         }
      }
   };
   public static final BiFunction<Function<UUID, DelayLoadedModel.Outline>, Pair<DelayLoadedModel.Part, DelayLoadedModel.Outline>, Vector3f> PART_NO_FIX = (getOutline, pair) -> NO_OFFSET;
   public static final BiFunction<Function<UUID, DelayLoadedModel.Outline>, DelayLoadedModel.Outline, Vector3f> GROUP_NO_FIX = (getOutline, outline) -> NO_OFFSET;

   private static Vector3f vec3fFromJson(JsonArray triple) {
      return new Vector3f(triple.get(0).getAsFloat(), triple.get(1).getAsFloat(), triple.get(2).getAsFloat());
   }

   public DelayLoadedModel(Map<UUID, DelayLoadedModel.Part> parts, DelayLoadedModel.Outline outline, int tWidth, int tHeight) {
      this.textureWidth = tWidth;
      this.textureHeight = tHeight;
      this.parts = parts;
      this.outline = outline;
   }

   public static DelayLoadedModel parse(JsonObject root) {
      JsonObject resolution = root.get("resolution").getAsJsonObject();
      int textureWidth = resolution.get("width").getAsInt();
      int textureHeight = resolution.get("height").getAsInt();
      JsonArray elements = root.get("elements").getAsJsonArray();
      Map<UUID, DelayLoadedModel.Part> parts = new HashMap<>();
      elements.forEach(element -> {
         DelayLoadedModel.Part nPart = DelayLoadedModel.Part.parse(element.getAsJsonObject());
         parts.put(nPart.uuid(), nPart);
      });
      return new DelayLoadedModel(parts, DelayLoadedModel.Outline.parse(null, root), textureWidth, textureHeight);
   }

   public int getTexX(DelayLoadedModel.Part part) {
      return part.mirrored ? part.faces.get(Direction.WEST).right : part.faces.get(Direction.EAST).left;
   }

   public int getTexY(DelayLoadedModel.Part part) {
      return part.faces.get(Direction.DOWN).top;
   }

   public boolean significantRotation(Vector3f rotation) {
      return Math.abs(rotation.x()) > 1.0E-4F || Math.abs(rotation.y()) > 1.0E-4F || Math.abs(rotation.z()) > 1.0E-4F;
   }

   public float degToRad(float f) {
      return f * 0.017453289F;
   }

   protected void getAllGroups(List<DelayLoadedModel.Outline> list, DelayLoadedModel.Outline outline) {
      outline.childrenOutline.forEach(nextOutline -> {
         list.add(nextOutline);
         this.getAllGroups(list, nextOutline);
      });
   }

   protected List<DelayLoadedModel.Outline> getAllGroups() {
      List<DelayLoadedModel.Outline> list = new ArrayList<>();
      this.getAllGroups(list, this.outline);
      return list;
   }

   public LayerDefinition createBodyLayer(
      BiFunction<Function<UUID, DelayLoadedModel.Outline>, Pair<DelayLoadedModel.Part, DelayLoadedModel.Outline>, Vector3f> partFixer,
      BiFunction<Function<UUID, DelayLoadedModel.Outline>, DelayLoadedModel.Outline, Vector3f> groupFixer
   ) {
      return this.createBodyLayer(partFixer, groupFixer, 0.0F);
   }

   public LayerDefinition createBodyLayer(
      BiFunction<Function<UUID, DelayLoadedModel.Outline>, Pair<DelayLoadedModel.Part, DelayLoadedModel.Outline>, Vector3f> partFixer,
      BiFunction<Function<UUID, DelayLoadedModel.Outline>, DelayLoadedModel.Outline, Vector3f> groupFixer,
      float deformation
   ) {
      List<DelayLoadedModel.Outline> allGroups = this.getAllGroups();
      if (this.outline.childrenParts.size() > 0) {
         allGroups.add(
            new DelayLoadedModel.Outline(
               null, "bb_main", UUID.randomUUID(), new Vector3f(0.0F, 0.0F, 0.0F), new Vector3f(0.0F, 0.0F, 0.0F), this.outline.childrenParts, Set.of(), false
            )
         );
      }

      List.copyOf(allGroups)
         .forEach(
            group -> {
               List<DelayLoadedModel.Outline> subgroups = new ArrayList<>();
               AtomicInteger groupIndex = new AtomicInteger(allGroups.indexOf(group));
               group.childrenParts
                  .forEach(
                     partUUID -> {
                        DelayLoadedModel.Part cube = this.parts.get(partUUID);
                        if (this.significantRotation(cube.rotation)) {
                           DelayLoadedModel.Outline sub = CollectionUtil.find(subgroups, s -> {
                              if (!s.rotation.equals(cube.rotation)) {
                                 return false;
                              } else if (this.significantRotation(s.rotation)) {
                                 return s.origin.equals(cube.origin);
                              } else if (s.rotation.x() == 0.0F && s.origin.x() != cube.origin.x()) {
                                 return false;
                              } else {
                                 return s.rotation.y() == 0.0F && s.origin.y() != cube.origin.y()
                                    ? false
                                    : s.rotation.z() != 0.0F || s.origin.z() == cube.origin.z();
                              }
                           });
                           if (sub == null) {
                              sub = new DelayLoadedModel.Outline(
                                 group.asParent(),
                                 cube.name + "_" + cube.uuid,
                                 UUID.randomUUID(),
                                 cube.origin,
                                 cube.rotation,
                                 CollectionUtil.of(HashSet::new, cube.uuid),
                                 Set.of(),
                                 true
                              );
                              subgroups.add(sub);
                              groupIndex.getAndIncrement();
                              CollectionUtil.insert(allGroups, groupIndex.get(), sub);
                           }

                           sub.childrenParts.add(cube.uuid);
                        }
                     }
                  );
            }
         );
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      Map<UUID, PartDefinition> mappedParts = new HashMap<>();
      Function<UUID, DelayLoadedModel.Outline> getOutline = uuid -> {
         for (DelayLoadedModel.Outline group : allGroups) {
            if (group.uuid.equals(uuid)) {
               return group;
            }
         }

         return null;
      };
      allGroups.forEach(
         group -> {
            float rx = this.degToRad(-group.rotation.x());
            float ry = this.degToRad(-group.rotation.y());
            float rz = this.degToRad(group.rotation.z());
            Vector3f origin = new Vector3f(group.origin);
            if (group.parent != null) {
               origin.sub(group.parent.origin);
            }

            origin.mul(-1.0F, -1.0F, 1.0F);
            if (group.parent == null) {
               origin.add(0.0F, 24.0F, 0.0F);
            }

            Vector3f groupFix = groupFixer.apply(getOutline, group);
            float ox = origin.x() + groupFix.x();
            float oy = origin.y() + groupFix.y();
            float oz = origin.z() + groupFix.z();
            CubeListBuilder cubeListBuilder = CubeListBuilder.create();
            CollectionUtil.forEachReverse(
               group.childrenParts,
               uuid -> {
                  DelayLoadedModel.Part cube = this.parts.get(uuid);
                  if (!this.significantRotation(cube.rotation) || group.rotationSubgroup) {
                     Vector3f partFix = partFixer.apply(getOutline, Pair.of(cube, group));
                     cubeListBuilder.texOffs(this.getTexX(cube), this.getTexY(cube));
                     if (cube.mirrored) {
                        cubeListBuilder.mirror();
                     }

                     cubeListBuilder.addBox(
                        group.origin.x() - cube.to.x() + partFix.x(),
                        -cube.to.y() + group.origin.y() + partFix.y(),
                        cube.from.z() - group.origin.z() + partFix.z(),
                        cube.to.x() - cube.from.x(),
                        cube.to.y() - cube.from.y(),
                        cube.to.z() - cube.from.z(),
                        new CubeDeformation(cube.inflate + deformation)
                     );
                     if (cube.mirrored) {
                        cubeListBuilder.mirror(false);
                     }
                  }
               }
            );
            PartDefinition parentPart = group.parent != null ? mappedParts.get(group.parent.uuid) : partdefinition;
            mappedParts.put(
               group.uuid,
               parentPart.addOrReplaceChild(
                  group.name,
                  cubeListBuilder,
                  !this.significantRotation(group.rotation) ? PartPose.offset(ox, oy, oz) : PartPose.offsetAndRotation(ox, oy, oz, rx, ry, rz)
               )
            );
         }
      );
      return LayerDefinition.create(meshdefinition, this.textureWidth, this.textureHeight);
   }

   public static record Outline(
      DelayLoadedModel.OutlineParent parent,
      String name,
      UUID uuid,
      Vector3f origin,
      Vector3f rotation,
      Set<UUID> childrenParts,
      Set<DelayLoadedModel.Outline> childrenOutline,
      boolean rotationSubgroup
   ) {
      public DelayLoadedModel.OutlineParent asParent() {
         return DelayLoadedModel.OutlineParent.of(this.origin, this.uuid);
      }

      public static DelayLoadedModel.Outline parse(DelayLoadedModel.OutlineParent parent, JsonObject object) {
         if (object.has("outliner")) {
            Set<UUID> childrenParts = new HashSet<>();
            Set<DelayLoadedModel.Outline> childrenOutline = new HashSet<>();
            object.get("outliner").getAsJsonArray().forEach(element -> {
               if (element.isJsonPrimitive()) {
                  childrenParts.add(UUID.fromString(element.getAsString()));
               } else {
                  childrenOutline.add(parse(null, element.getAsJsonObject()));
               }
            });
            return new DelayLoadedModel.Outline(
               parent, "ROOT", UUID.randomUUID(), new Vector3f(0.0F, 0.0F, 0.0F), new Vector3f(0.0F, 0.0F, 0.0F), childrenParts, childrenOutline, false
            );
         } else {
            String name = object.get("name").getAsString();
            Vector3f origin = DelayLoadedModel.vec3fFromJson(object.get("origin").getAsJsonArray());
            Vector3f rotation = object.has("rotation")
               ? DelayLoadedModel.vec3fFromJson(object.get("rotation").getAsJsonArray())
               : new Vector3f(0.0F, 0.0F, 0.0F);
            Set<UUID> childrenParts = new HashSet<>();
            Set<DelayLoadedModel.Outline> childrenOutline = new HashSet<>();
            UUID uuid = UUID.fromString(object.get("uuid").getAsString());
            DelayLoadedModel.OutlineParent thisAsParent = DelayLoadedModel.OutlineParent.of(origin, uuid);
            object.get("children").getAsJsonArray().forEach(element -> {
               if (element.isJsonPrimitive()) {
                  childrenParts.add(UUID.fromString(element.getAsString()));
               } else {
                  childrenOutline.add(parse(thisAsParent, element.getAsJsonObject()));
               }
            });
            return new DelayLoadedModel.Outline(parent, name, uuid, origin, rotation, childrenParts, childrenOutline, false);
         }
      }
   }

   protected static record OutlineParent(Vector3f origin, UUID uuid) {
      public static DelayLoadedModel.OutlineParent of(Vector3f origin, UUID uuid) {
         return new DelayLoadedModel.OutlineParent(origin, uuid);
      }
   }

   public static record Part(
      String name,
      Vector3f from,
      Vector3f to,
      float inflate,
      Vector3f rotation,
      Vector3f origin,
      boolean mirrored,
      Map<Direction, DelayLoadedModel.UV> faces,
      UUID uuid
   ) {
      public static DelayLoadedModel.Part parse(JsonObject object) {
         String name = object.get("name").getAsString();
         Vector3f from = DelayLoadedModel.vec3fFromJson(object.get("from").getAsJsonArray());
         Vector3f to = DelayLoadedModel.vec3fFromJson(object.get("to").getAsJsonArray());
         float inflate = object.has("inflate") ? object.get("inflate").getAsFloat() : 0.0F;
         Vector3f rotation = object.has("rotation") ? DelayLoadedModel.vec3fFromJson(object.get("rotation").getAsJsonArray()) : new Vector3f(0.0F);
         Vector3f origin = DelayLoadedModel.vec3fFromJson(object.get("origin").getAsJsonArray());
         Map<Direction, DelayLoadedModel.UV> faces = new HashMap<>();
         JsonObject facesJson = object.get("faces").getAsJsonObject();
         facesJson.keySet().forEach(face -> faces.put(Direction.byName(face), DelayLoadedModel.UV.parse(facesJson.get(face).getAsJsonObject())));
         UUID uuid = UUID.fromString(object.get("uuid").getAsString());
         return object.has("uv_offset")
            ? new DelayLoadedModel.Part(
               name,
               from,
               to,
               inflate,
               rotation,
               origin,
               object.get("uv_offset").getAsJsonArray().get(0).getAsInt() != faces.get(Direction.EAST).left,
               faces,
               uuid
            )
            : new DelayLoadedModel.Part(name, from, to, inflate, rotation, origin, false, faces, uuid);
      }
   }

   protected static record UV(int left, int top, int right, int bottom) {
      public static DelayLoadedModel.UV parse(JsonObject object) {
         JsonArray array = object.get("uv").getAsJsonArray();
         return new DelayLoadedModel.UV(array.get(0).getAsInt(), array.get(1).getAsInt(), array.get(2).getAsInt(), array.get(3).getAsInt());
      }
   }
}
