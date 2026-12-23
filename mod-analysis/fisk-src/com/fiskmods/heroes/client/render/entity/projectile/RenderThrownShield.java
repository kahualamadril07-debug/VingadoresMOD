package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.item.weapon.LiveryRenderer;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemCapsShield;
import com.fiskmods.heroes.common.entity.projectile.EntityThrownShield;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderThrownShield extends Render {
   public RenderThrownShield() {
   }

   public void renderShield(EntityThrownShield entity, double x, double y, double z, float f, float partialTicks) {
      TexturePair texture = LiveryRenderer.getLivery(entity.func_85052_h(), entity.getShooterSuit(), "SHIELD")
         .orElse(TexturePair.of(RenderItemCapsShield.TEXTURE));
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(entity.field_70126_B + (entity.field_70177_z - entity.field_70126_B) * partialTicks - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(entity.field_70127_C + (entity.field_70125_A - entity.field_70127_C) * partialTicks, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(SHRenderHelper.interpolate(entity.spinTime, entity.prevSpinTime) * 32.0F, 0.0F, 1.0F, 0.0F);
      RenderItemCapsShield.render(entity.getShieldItem(), texture, false);
      GL11.glPopMatrix();
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return null;
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.renderShield((EntityThrownShield)entity, x, y, z, f, partialTicks);
   }
}
