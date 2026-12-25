package com.fiskmods.heroes.common.block;

/** Port fiel de BlockUnstableQM (1.7.10). Render por camadas na fase 4 (cliente). */
public class BlockUnstableQM extends BlockSH {
   public static int renderPass;

   public BlockUnstableQM() {
      super(Material.rock);
   }

   public BlockUnstableQM(float hardness, float resistance, float light) {
      super(Material.rock, hardness, resistance, light, Material.SOUND_METAL);
   }

   public int func_149692_a(int metadata) {
      return metadata;
   }
}
