package net.ltxprogrammer.changed.client;

import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.util.RandomSource;

public interface ModelPartExtender {
   void addTriangle(Triangle var1);

   Cube getRandomCubeWeighted(RandomSource var1);
}
