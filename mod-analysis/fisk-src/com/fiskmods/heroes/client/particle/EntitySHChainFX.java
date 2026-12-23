package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class EntitySHChainFX extends EntitySHCloudSmokeFX {
   private final EntityLivingBase caster;
   private final Entity grabbed;
   private final Vec3 srcVec;
   private final float progress;

   public EntitySHChainFX(World world, EntityLivingBase caster, Entity grabbed, Vec3 src, float progress, ParticleColor[] color) {
      super(world, color, caster.field_70165_t, caster.field_70121_D.field_72338_b + caster.field_70131_O / 2.0F, caster.field_70161_v, 0.0, 0.0, 0.0);
      this.caster = caster;
      this.grabbed = grabbed;
      this.srcVec = src;
      this.progress = progress;
      this.field_70544_f = (float)(this.field_70544_f * 0.35);
      this.field_70159_w *= 0.25;
      this.field_70181_x *= 0.25;
      this.field_70179_y *= 0.25;
      this.field_70547_e /= 2;
   }

   public void func_70539_a(Tessellator tessellator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      if (this.field_70546_d >= 2) {
         this.field_82339_as = 1.2F - (this.field_70546_d + ClientRenderHandler.renderTick) / this.field_70547_e * 0.6F;
         super.func_70539_a(tessellator, partialTicks, f, f1, f2, f3, f4);
      }
   }

   @Override
   public void func_70071_h_() {
      Vec3 v = null;
      if (Vars.TELEKINESIS.get(this.caster)) {
         Vec3 dest = Vectors.centerOf(this.grabbed);
         Vec3 mid = Vectors.getOffsetCoords(this.caster, 0.0, 0.0, this.srcVec.func_72438_d(dest));
         v = Vectors.bez(this.srcVec, mid, dest, this.progress);
      }

      super.func_70071_h_();
      this.func_70536_a(10 - this.field_70546_d);
      if (v != null) {
         this.field_70165_t = this.field_70142_S = v.field_72450_a;
         this.field_70163_u = this.field_70137_T = v.field_72448_b;
         this.field_70161_v = this.field_70136_U = v.field_72449_c;
      } else {
         this.field_70165_t = this.field_70142_S;
         this.field_70163_u = this.field_70137_T;
         this.field_70161_v = this.field_70136_U;
      }
   }
}
