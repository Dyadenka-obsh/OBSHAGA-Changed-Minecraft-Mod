package net.ltxprogrammer.changed.data;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;

public class OnlineResource extends Resource {
   private static final HttpClient CLIENT = HttpClient.newHttpClient();

   public OnlineResource(PackResources packResources, URI onlineLocation) {
      super(packResources, () -> {
         HttpRequest request = HttpRequest.newBuilder(onlineLocation).GET().build();

         try {
            return CLIENT.send(request, BodyHandlers.ofInputStream()).body();
         } catch (InterruptedException | IOException var3) {
            var3.printStackTrace();
            return null;
         }
      });
   }

   public static Resource of(PackResources packResources, URI uri) {
      return new OnlineResource(packResources, uri);
   }
}
