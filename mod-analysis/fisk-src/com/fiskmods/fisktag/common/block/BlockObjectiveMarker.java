package com.fiskmods.fisktag.common.block;

import com.fiskmods.fisktag.client.render.block.RenderBlockObjectiveMarker;
import com.fiskmods.fisktag.common.game.ObjectiveLocation;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class BlockObjectiveMarker extends Block implements IMarkerBlock {
   public BlockObjectiveMarker() {
      super(Material.field_151576_e);
      this.func_149713_g(0);
      this.func_149722_s();
      this.func_149752_b(6000000.0F);
      this.func_149649_H();
   }

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (!world.field_72995_K) {
         int metadata = world.func_72805_g(x, y, z);
         ObjectiveLocation.ObjectiveType type = ObjectiveLocation.ObjectiveType.fromOrdinal(metadata).cycle();
         world.func_72921_c(x, y, z, type.ordinal(), 2);
      }

      return true;
   }

   public AxisAlignedBB func_149668_a(World world, int x, int y, int z) {
      return null;
   }

   public int func_149645_b() {
      return RenderBlockObjectiveMarker.RENDER_ID;
   }

   public int func_149656_h() {
      return 2;
   }
}
