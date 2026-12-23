package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.common.entity.EntityCactus;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderLivingEvent.Post;
import net.minecraftforge.client.event.RenderLivingEvent.Pre;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderCactus extends RenderLiving {
   private static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/heroes/senor_cactus_sombrero.png");

   public RenderCactus() {
      super(null, 0.0F);
   }

   public void doRender(EntityCactus entity, double x, double y, double z, float f, float partialTicks) {
      if (!MinecraftForge.EVENT_BUS.post(new Pre(entity, this, x, y, z))) {
         this.func_110777_b(entity);
         GL11.glPushMatrix();

         try {
            float f2 = this.interpolateRotation(entity.field_70760_ar, entity.field_70761_aq, partialTicks);
            float f3 = this.interpolateRotation(entity.field_70758_at, entity.field_70759_as, partialTicks);
            if (entity.func_70115_ae() && entity.field_70154_o instanceof EntityLivingBase) {
               EntityLivingBase entitylivingbase1 = (EntityLivingBase)entity.field_70154_o;
               f2 = this.interpolateRotation(entitylivingbase1.field_70760_ar, entitylivingbase1.field_70761_aq, partialTicks);
               float f4 = MathHelper.func_76142_g(f3 - f2);
               if (f4 < -85.0F) {
                  f4 = -85.0F;
               }

               if (f4 >= 85.0F) {
                  f4 = 85.0F;
               }

               f2 = f3 - f4;
               if (f4 * f4 > 2500.0F) {
                  f2 += f4 * 0.2F;
               }
            }

            float f13 = entity.field_70127_C + (entity.field_70125_A - entity.field_70127_C) * partialTicks;
            this.func_77039_a(entity, x, y + 0.5, z);
            float f4 = this.func_77044_a(entity, partialTicks);
            this.rotateCorpse(entity, f4, f2, partialTicks);
            if (!entity.func_82150_aj()) {
               this.renderModel(entity);
            } else if (!entity.func_98034_c(Minecraft.func_71410_x().field_71439_g)) {
               boolean inventoryTint = this.field_147909_c.field_147844_c;
               this.field_147909_c.field_147844_c = false;
               GL11.glPushMatrix();
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.15F);
               GL11.glDepthMask(false);
               GL11.glEnable(3042);
               GL11.glBlendFunc(770, 771);
               GL11.glAlphaFunc(516, 0.003921569F);
               this.renderModel(entity);
               GL11.glDisable(3042);
               GL11.glAlphaFunc(516, 0.1F);
               GL11.glPopMatrix();
               GL11.glDepthMask(true);
               this.field_147909_c.field_147844_c = inventoryTint;
            } else {
               GL11.glTranslatef(0.0F, entity.getCactusSize(), 0.0F);
            }

            if (entity.isDonatorSummoned() && SHResourceHandler.getSombreroModel() != null) {
               this.func_110776_a(TEXTURES);
               float scale = 1.75F;
               GL11.glScalef(scale, -scale, -scale);
               GL11.glTranslatef(0.0F, 0.6875F, 0.0F);
               SHResourceHandler.getSombreroModel().render(0.0625F);
            }
         } catch (Exception e) {
            e.printStackTrace();
         }

         GL11.glPopMatrix();
         MinecraftForge.EVENT_BUS.post(new Post(entity, this, x, y, z));
      }
   }

   public void renderModel(EntityCactus entity) {
      for (int i = 0; i < entity.getCactusSize(); i++) {
         this.field_147909_c.func_147800_a(Blocks.field_150434_aF, 0, 1.0F);
         GL11.glTranslatef(0.0F, 1.0F, 0.0F);
      }
   }

   private float interpolateRotation(float p_77034_1_, float p_77034_2_, float p_77034_3_) {
      float f3 = p_77034_2_ - p_77034_1_;

      while (f3 < -180.0F) {
         f3 += 360.0F;
      }

      while (f3 >= 180.0F) {
         f3 -= 360.0F;
      }

      return p_77034_1_ + p_77034_3_ * f3;
   }

   protected void rotateCorpse(EntityCactus entity, float x, float y, float z) {
      super.func_77043_a(entity, x, y, z);
      if (entity.field_70721_aZ >= 0.01) {
         float f3 = 13.0F;
         float f4 = entity.field_70754_ba - entity.field_70721_aZ * (1.0F - z) + 6.0F;
         float f5 = (Math.abs(f4 % f3 - f3 * 0.5F) - f3 * 0.25F) / (f3 * 0.25F);
         GL11.glRotatef(6.5F * f5, 0.0F, 0.0F, 1.0F);
      }
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return TextureMap.field_110575_b;
   }

   protected void func_77043_a(EntityLivingBase entity, float x, float y, float z) {
      this.rotateCorpse((EntityCactus)entity, x, y, z);
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.doRender((EntityCactus)entity, x, y, z, f, partialTicks);
   }
}
