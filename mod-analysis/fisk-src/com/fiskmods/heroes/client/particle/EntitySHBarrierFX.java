package com.fiskmods.heroes.client.particle;

import com.fiskmods.fisktag.common.block.FTBlocks;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntitySHBarrierFX extends EntitySHTexturedFX {
   public EntitySHBarrierFX(World world, double x, double y, double z) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.field_70159_w = 0.0;
      this.field_70181_x = 0.0;
      this.field_70179_y = 0.0;
      this.field_70544_f = 5.0F;
      this.field_70547_e = 60;
      this.field_70169_q = x;
      this.field_70167_r = y;
      this.field_70166_s = z;
      IIcon icon = FTBlocks.barrier.func_149691_a(0, 0);
      this.minU = icon.func_94209_e();
      this.maxU = icon.func_94212_f();
      this.minV = icon.func_94206_g();
      this.maxV = icon.func_94210_h();
   }

   @Override
   public ResourceLocation getTexture() {
      return TextureMap.field_110575_b;
   }

   public void func_70071_h_() {
      if (++this.field_70546_d >= this.field_70547_e) {
         this.func_70106_y();
      } else {
         int x = MathHelper.func_76128_c(this.field_70165_t);
         int y = MathHelper.func_76128_c(this.field_70163_u);
         int z = MathHelper.func_76128_c(this.field_70161_v);
         if (this.field_70170_p.func_147439_a(x, y, z) != FTBlocks.barrier) {
            this.func_70106_y();
         }
      }
   }
}
