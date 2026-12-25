package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Port fiel de net.minecraft.block.material.Material (1.7.10) — classe removida no 1.21.1.
 * Constantes originais preservadas; props() converte para BlockBehaviour.Properties 1.21.1.
 * Os valores de hardness/resistance/lightLevel dos registros originais sao preservados integralmente.
 */
public class Material {
   public static final Material air = new Material();
   public static final Material grass = new Material();
   public static final Material ground = new Material();
   public static final Material wood = new Material();
   public static final Material rock = new Material();
   public static final Material iron = new Material();
   public static final Material water = new Material();
   public static final Material lava = new Material();
   public static final Material leaves = new Material();
   public static final Material plants = new Material();
   public static final Material vine = new Material();
   public static final Material sponge = new Material();
   public static final Material cloth = new Material();
   public static final Material fire = new Material();
   public static final Material sand = new Material();
   public static final Material circuits = new Material();
   public static final Material carpet = new Material();
   public static final Material glass = new Material();
   public static final Material redstoneLight = new Material();
   public static final Material tnt = new Material();
   public static final Material coral = new Material();
   public static final Material ice = new Material();
   public static final Material packedIce = new Material();
   public static final Material snow = new Material();
   public static final Material craftedSnow = new Material();
   public static final Material cactus = new Material();
   public static final Material clay = new Material();
   public static final Material gourd = new Material();
   public static final Material dragonEgg = new Material();
   public static final Material portal = new Material();
   public static final Material cake = new Material();
   public static final Material web = new Material();
   public static final Material piston = new Material();
   public static final Material barrier = new Material();

   // nomes SRG 1.7.10 usados pelo mod original
   public static final Material field_151579_a = air;
   public static final Material field_151576_e = rock;
   public static final Material field_151575_d = wood;
   public static final Material field_151573_f = ground;
   public static final Material field_151580_n = iron;
   public static final Material field_151585_k = glass;
   public static final Material field_151592_s = cloth;
   public static final Material field_151598_x = packedIce;
   public static final Material field_151594_q = plants;

   // Sons SRG 1.7.10 (Block.field_1497xx_x) -> SoundType 1.21.1
   public static final SoundType SOUND_STONE = SoundType.STONE;   // field_149777_j
   public static final SoundType SOUND_METAL = SoundType.METAL;   // field_149773_n
   public static final SoundType SOUND_WOOD = SoundType.WOOD;     // field_149766_f
   public static final SoundType SOUND_GLASS = SoundType.GLASS;   // field_149778_k
   public static final SoundType SOUND_GRASS = SoundType.GRASS;   // field_149779_h
   public static final SoundType SOUND_GRAVEL = SoundType.GRAVEL; // field_149767_g
   public static final SoundType SOUND_SNOW = SoundType.SNOW;     // field_149775_l
   public static final SoundType SOUND_WOOL = SoundType.WOOL;     // field_149771_k

   public static BlockBehaviour.Properties props(Material m) {
      return props(m, -1.0F, -1.0F, -1.0F, null);
   }

   public static BlockBehaviour.Properties props(Material m, float hardness) {
      return props(m, hardness, hardness, -1.0F, null);
   }

   public static BlockBehaviour.Properties props(Material m, float hardness, float resistance) {
      return props(m, hardness, resistance, -1.0F, null);
   }

   public static BlockBehaviour.Properties props(Material m, float hardness, float resistance, float light) {
      return props(m, hardness, resistance, light, null);
   }

   public static BlockBehaviour.Properties props(Material m, float hardness, float resistance, float light, SoundType sound) {
      BlockBehaviour.Properties p = BlockBehaviour.Properties.of();
      if (m == rock || m == iron) {
         p = p.sound(m == iron ? SoundType.METAL : SoundType.STONE);
      } else if (m == wood) {
         p = p.sound(SoundType.WOOD);
      } else if (m == glass) {
         p = p.sound(SoundType.GLASS).noOcclusion();
      } else if (m == cloth) {
         p = p.sound(SoundType.WOOL);
      } else if (m == grass || m == plants || m == leaves || m == vine) {
         p = p.sound(SoundType.GRASS);
      } else if (m == sand || m == ground || m == clay) {
         p = p.sound(SoundType.GRAVEL);
      } else if (m == ice || m == packedIce) {
         p = p.sound(SoundType.GLASS).friction(0.98F);
      } else if (m == snow || m == craftedSnow) {
         p = p.sound(SoundType.SNOW);
      } else if (m == cake) {
         p = p.sound(SoundType.WOOL).noCollission();
      } else if (m == circuits || m == carpet) {
         p = p.noCollission();
      } else if (m == air) {
         p = p.noCollission().noOcclusion();
      } else {
         p = p.sound(SoundType.STONE);
      }
      if (hardness >= 0.0F) {
         p = p.strength(hardness, resistance >= 0.0F ? resistance : hardness);
      }
      if (light >= 0.0F) {
         // fiel a setLightLevel(f) 1.7.10: luz = f * 15
         int lvl = (int)(light * 15.0F);
         p = p.lightLevel(state -> lvl);
      }
      if (sound != null) {
         p = p.sound(sound);
      }
      return p;
   }
}
