package com.fiskmods.heroes.client.pack.json.stitcher;

import java.util.function.BiConsumer;

public enum TextureTransform implements BiConsumer<int[], int[]> {
   MIRROR_X((pos, size) -> pos[0] = size[0] - pos[0] - 1),
   MIRROR_Y((pos, size) -> pos[1] = size[1] - pos[1] - 1),
   ROTATE_180(MIRROR_X.andThen(MIRROR_Y)),
   ROTATE_RIGHT(rotate().andThen(MIRROR_X)),
   ROTATE_LEFT(rotate().andThen(MIRROR_Y));

   private final BiConsumer<int[], int[]> func;

   TextureTransform(BiConsumer<int[], int[]> c) {
      this.func = c;
   }

   public void accept(int[] pos, int[] size) {
      this.func.accept(pos, size);
   }

   private static final BiConsumer<int[], int[]> rotate() {
      return (pos, size) -> {
         int x = pos[0];
         int w = size[0];
         pos[0] = pos[1];
         pos[1] = x;
         size[0] = size[1];
         size[1] = w;
      };
   }
}
