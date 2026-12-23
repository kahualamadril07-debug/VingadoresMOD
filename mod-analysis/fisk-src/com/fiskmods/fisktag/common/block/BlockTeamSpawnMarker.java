package com.fiskmods.fisktag.common.block;

import com.fiskmods.fisktag.client.render.block.RenderBlockTeamSpawnMarker;
import com.fiskmods.fisktag.common.game.SpawnTeam;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import javax.annotation.Nonnull;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockTeamSpawnMarker extends BlockDirectional implements IMarkerBlock {
   private static final int[] ROTATION_MATRIX = new int[]{2, 5, 3, 4};
   @SideOnly(Side.CLIENT)
   private IIcon iconSide;
   @SideOnly(Side.CLIENT)
   private IIcon iconFront;

   public BlockTeamSpawnMarker() {
      super(Material.field_151576_e);
      this.func_149713_g(0);
      this.func_149722_s();
      this.func_149752_b(6000000.0F);
      this.func_149649_H();
   }

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (!world.field_72995_K) {
         int metadata = world.func_72805_g(x, y, z);
         SpawnTeam team = getTeam(metadata).swap();
         world.func_72921_c(x, y, z, func_149895_l(metadata) | team.ordinal() << 3 & 8 | 4, 2);
      }

      return true;
   }

   public void func_149689_a(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
      int rotation = MathHelper.func_76128_c(entity.field_70177_z * 4.0F / 360.0F + 0.5) & 3;
      world.func_147465_d(x, y, z, this, rotation, 2);
   }

   public AxisAlignedBB func_149668_a(World world, int x, int y, int z) {
      return null;
   }

   public int func_149645_b() {
      return RenderBlockTeamSpawnMarker.RENDER_ID;
   }

   public int func_149656_h() {
      return 2;
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      int i = func_149895_l(metadata);
      return side == ROTATION_MATRIX[i] ? this.iconFront : (side == ROTATION_MATRIX[(i + 2) % 4] ? this.field_149761_L : this.iconSide);
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      super.func_149651_a(iconRegister);
      this.iconSide = iconRegister.func_94245_a(this.func_149641_N() + "_side");
      this.iconFront = iconRegister.func_94245_a(this.func_149641_N() + "_front");
   }

   @Nonnull
   public static SpawnTeam getTeam(int metadata) {
      return (metadata & 4) == 4 ? SpawnTeam.fromOrdinal(metadata >> 3 & 1) : SpawnTeam.NEUTRAL;
   }
}
