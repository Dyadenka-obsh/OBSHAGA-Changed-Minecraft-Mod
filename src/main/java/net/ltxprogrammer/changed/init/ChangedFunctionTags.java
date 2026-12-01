package net.ltxprogrammer.changed.init;

import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.world.entity.Entity;

public class ChangedFunctionTags {
   public static final ChangedFunctionTags.TargettedFunctionTag ON_TRANSFUR = createTargettedTag("on_transfur");

   private static ChangedFunctionTags.TargettedFunctionTag createTargettedTag(String name) {
      return new ChangedFunctionTags.TargettedFunctionTag(Changed.modResource(name));
   }

   public static class FunctionTag {
      public final ResourceLocation tagId;

      public FunctionTag(ResourceLocation tagId) {
         this.tagId = tagId;
      }

      public void execute(@Nullable MinecraftServer server) {
         if (server != null) {
            ServerFunctionManager functions = server.getFunctions();
            functions.getTag(this.tagId).forEach(fn -> functions.execute(fn, functions.getGameLoopSender()));
         }
      }
   }

   public static class TargettedFunctionTag {
      public final ResourceLocation tagId;

      public TargettedFunctionTag(ResourceLocation tagId) {
         this.tagId = tagId;
      }

      public void execute(@Nullable MinecraftServer server, Entity source) {
         if (server != null) {
            ServerFunctionManager functions = server.getFunctions();
            functions.getTag(this.tagId).forEach(fn -> functions.execute(fn, functions.getGameLoopSender().withEntity(source)));
         }
      }
   }
}
