package com.fiskmods.fisktag.common.block;

import com.fiskmods.fisktag.client.render.block.RenderBlockTeamSpawnMarker;
import com.fiskmods.fisktag.common.game.SpawnTeam;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import javax.annotation.Nonnull;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class BlockTeamSpawnMarker extends HorizontalDirectionalBlock implements IMarkerBlock {
   private static final int[] ROTATION_MATRIX = new int[]{2, 5, 3, 4};
   @SideOnly(Side.CLIENT)
   private IIcon iconSide;
   @SideOnly(Side.CLIENT)
   private IIcon iconFront;

   public BlockTeamSpawnMarker() {
      super(Material.rock);
      this.setLightOpacity(0);
      this.setBlockUnbreakable();
      this.setResistance(6000000.0F);
      this.disableStats();
   }

   public boolean onBlockActivated(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      if (!world.isRemote) {
         int metadata = world.getBlockMetadata(x, y, z);
         SpawnTeam team = getTeam(metadata).swap();
         world.setBlockMetadataWithNotify(x, y, z, getDirection(metadata) | team.ordinal() << 3 & 8 | 4, 2);
      }

      return true;
   }

   public void onBlockPlacedBy(Level world, int x, int y, int z, LivingEntity entity, ItemStack stack) {
      int rotation = Mth.floor_double(entity.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
      world.setBlock(x, y, z, this, rotation, 2);
   }

   public AABB getCollisionBoundingBoxFromPool(Level world, int x, int y, int z) {
      return null;
   }

   public int getRenderType() {
      return RenderBlockTeamSpawnMarker.RENDER_ID;
   }

   public int getMobilityFlag() {
      return 2;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      int i = getDirection(metadata);
      return side == ROTATION_MATRIX[i] ? this.iconFront : (side == ROTATION_MATRIX[(i + 2) % 4] ? this.blockIcon : this.iconSide);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      super.registerIcons(iconRegister);
      this.iconSide = iconRegister.registerIcon(this.getTextureName() + "_side");
      this.iconFront = iconRegister.registerIcon(this.getTextureName() + "_front");
   }

   @Nonnull
   public static SpawnTeam getTeam(int metadata) {
      return (metadata & 4) == 4 ? SpawnTeam.fromOrdinal(metadata >> 3 & 1) : SpawnTeam.NEUTRAL;
   }
}
