package com.fiskmods.heroes.common.block;

import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;

/**
 * Port fiel de BlockModSlab (1.7.10). BlockSlab -> SlabBlock 1.21.1.
 * Classes internas identicas (MoonBricks, MoonCobble, MoonshroomBricks, NexusBricks, QMBricks).
 */
public abstract class BlockModSlab extends SlabBlock {
   private final Block blockType;
   private final Supplier<Block> singleSlab;

   public BlockModSlab(boolean flag, Material material, Block block, Supplier<Block> slab, float hardness, float resistance, SoundType sound) {
      super(Material.props(material, hardness, resistance, -1.0F, sound));
      this.blockType = block;
      this.singleSlab = slab;
   }

   public BlockModSlab func_149711_c(float hardness) {
      return this;
   }

   public BlockModSlab func_149752_b(float resistance) {
      return this;
   }

   public BlockModSlab func_149672_a(SoundType sound) {
      return this;
   }

   public static class MoonBricks extends BlockModSlab {
      public MoonBricks(boolean flag) {
         this(flag, 1.5F, 10.0F);
      }

      public MoonBricks(boolean flag, float hardness, float resistance) {
         super(flag, Material.rock, ModBlocks.lunarRockBricks, () -> ModBlocks.lunarRockBrickSlab, hardness, resistance, null);
      }
   }

   public static class MoonCobble extends BlockModSlab {
      public MoonCobble(boolean flag) {
         this(flag, 2.0F, 10.0F);
      }

      public MoonCobble(boolean flag, float hardness, float resistance) {
         super(flag, Material.rock, ModBlocks.cobbledLunarRock, () -> ModBlocks.cobbledLunarRockSlab, hardness, resistance, null);
      }
   }

   public static class MoonshroomBricks extends BlockModSlab {
      public MoonshroomBricks(boolean flag) {
         this(flag, 0.4F, 2.0F);
      }

      public MoonshroomBricks(boolean flag, float hardness, float resistance) {
         super(flag, Material.wood, ModBlocks.moonshroomBricks, () -> ModBlocks.moonshroomBrickSlab, hardness, resistance, SoundType.WOOD);
      }
   }

   public static class NexusBricks extends BlockModSlab {
      public NexusBricks(boolean flag) {
         this(flag, 3.0F, 100.0F);
      }

      public NexusBricks(boolean flag, float hardness, float resistance) {
         super(flag, Material.rock, ModBlocks.nexusBricks, () -> ModBlocks.nexusBrickSlab, hardness, resistance, null);
      }
   }

   public static class QMBricks extends BlockModSlab {
      public QMBricks(boolean flag) {
         this(flag, 3.0F, 10.0F);
      }

      public QMBricks(boolean flag, float hardness, float resistance) {
         super(flag, Material.rock, ModBlocks.quantumMatterBricks, () -> ModBlocks.quantumMatterBrickSlab, hardness, resistance, SoundType.METAL);
      }
   }
}
