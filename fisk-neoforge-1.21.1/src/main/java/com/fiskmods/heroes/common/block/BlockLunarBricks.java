package com.fiskmods.heroes.common.block;

/** Port fiel de BlockLunarBricks (1.7.10). Varias variantes (default/polished/chiseled). */
public class BlockLunarBricks extends BlockSH {
   public static final String[] NAMES = new String[]{"default", "polished", "chiseled"};
   public static final String[] TEXTURE_NAMES = new String[]{null, "polished", "chiseled"};

   public BlockLunarBricks() {
      super(Material.rock);
   }

   public BlockLunarBricks(float hardness, float resistance) {
      super(Material.rock, hardness, resistance);
   }

   public int func_149692_a(int metadata) {
      return metadata;
   }
}
