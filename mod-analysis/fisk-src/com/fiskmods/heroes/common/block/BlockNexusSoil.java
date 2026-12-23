package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockRandomized;
import com.fiskmods.heroes.client.sound.SHSounds;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class BlockNexusSoil extends BlockSH {
   public BlockNexusSoil() {
      super(Material.field_151577_b);
      this.func_149672_a(Block.field_149767_g);
      this.setHarvestLevel("shovel", 2);
   }

   public int func_149645_b() {
      return RenderBlockRandomized.RENDER_ID;
   }

   public AxisAlignedBB func_149668_a(World world, int x, int y, int z) {
      float f = 0.75F;
      return AxisAlignedBB.func_72330_a(x, y, z, x + 1, y + 1 - f, z + 1);
   }

   public void func_149670_a(World world, int x, int y, int z, Entity entity) {
      double d = 0.75;
      entity.field_70159_w = entity.field_70159_w + (world.field_73012_v.nextFloat() * 2.0F - 1.0F) * d;
      entity.field_70179_y = entity.field_70179_y + (world.field_73012_v.nextFloat() * 2.0F - 1.0F) * d;
      entity.field_70181_x -= 100.0;
      entity.func_70110_aj();
      if (!world.field_72995_K && world.func_147437_c(x, y + 1, z)) {
         world.func_147449_b(x, y + 1, z, Blocks.field_150480_ab);
         world.func_72908_a(x + 0.5, y + 0.5, z + 0.5, SHSounds.BLOCK_NEXUSSOIL_IGNITE.toString(), 1.0F, 1.0F);
      }
   }

   public int func_149745_a(Random rand) {
      return 0;
   }
}
