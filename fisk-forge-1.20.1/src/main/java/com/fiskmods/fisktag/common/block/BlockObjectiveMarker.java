package com.fiskmods.fisktag.common.block;

import com.fiskmods.fisktag.client.render.block.RenderBlockObjectiveMarker;
import com.fiskmods.fisktag.common.game.ObjectiveLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.level.Level;

public class BlockObjectiveMarker extends Block implements IMarkerBlock {
   public BlockObjectiveMarker() {
      super(Material.rock);
      this.setLightOpacity(0);
      this.setBlockUnbreakable();
      this.setResistance(6000000.0F);
      this.disableStats();
   }

   public boolean onBlockActivated(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      if (!world.isRemote) {
         int metadata = world.getBlockMetadata(x, y, z);
         ObjectiveLocation.ObjectiveType type = ObjectiveLocation.ObjectiveType.fromOrdinal(metadata).cycle();
         world.setBlockMetadataWithNotify(x, y, z, type.ordinal(), 2);
      }

      return true;
   }

   public AABB getCollisionBoundingBoxFromPool(Level world, int x, int y, int z) {
      return null;
   }

   public int getRenderType() {
      return RenderBlockObjectiveMarker.RENDER_ID;
   }

   public int getMobilityFlag() {
      return 2;
   }
}
