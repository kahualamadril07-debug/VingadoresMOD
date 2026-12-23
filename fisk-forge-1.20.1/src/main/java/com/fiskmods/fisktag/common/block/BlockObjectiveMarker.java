package com.fiskmods.fisktag.common.block;

import com.fiskmods.fisktag.client.render.block.RenderBlockObjectiveMarker;
import com.fiskmods.fisktag.common.game.ObjectiveLocation;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.Level;

public class BlockObjectiveMarker extends Block implements IMarkerBlock {
   public BlockObjectiveMarker() {
      super(com.fiskmods.heroes.common.compat.Material.props(com.fiskmods.heroes.common.compat.Material.rock));
      this.setLightOpacity(0);
      this.setBlockUnbreakable();
      this.setResistance(6000000.0F);
      this.disableStats();
   }

   public boolean use(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      if (!world.isClientSide) {
         int metadata = world.getBlockMetadata(x, y, z);
         ObjectiveLocation.ObjectiveType type = ObjectiveLocation.ObjectiveType.fromOrdinal(metadata).cycle();
         world.setBlockMetadataWithNotify(x, y, z, type.ordinal(), 2);
      }

      return true;
   }

   public AABB getCollisionShape(Level world, int x, int y, int z) {
      return null;
   }

   public int getRenderShape() {
      return RenderBlockObjectiveMarker.RENDER_ID;
   }

   public int getMobilityFlag() {
      return 2;
   }
}
