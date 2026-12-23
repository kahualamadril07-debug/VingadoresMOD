package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.AbstractEntityWeb;
import com.fiskmods.heroes.common.entity.projectile.EntityStickyWeb;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderChicken;
import net.minecraft.client.renderer.entity.RenderCow;
import net.minecraft.client.renderer.entity.RenderCreeper;
import net.minecraft.client.renderer.entity.RenderGiantZombie;
import net.minecraft.client.renderer.entity.RenderHorse;
import net.minecraft.client.renderer.entity.RenderIronGolem;
import net.minecraft.client.renderer.entity.RenderMagmaCube;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderOcelot;
import net.minecraft.client.renderer.entity.RenderPig;
import net.minecraft.client.renderer.entity.RenderSheep;
import net.minecraft.client.renderer.entity.RenderSnowMan;
import net.minecraft.client.renderer.entity.RenderWolf;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderStickyWeb extends RenderWebProjectile {
   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/web_24.png");

   public RenderStickyWeb() {
      super(12.0F, t -> t.textureLarge, TEXTURE);
   }

   @Override
   public void func_76986_a(Entity entity, double x, double y, double z, float f, float partialTicks) {
      EntityLivingBase target = ((EntityStickyWeb)entity).hitEntity;
      if (target != null) {
         Vec3 src = Vectors.getPosition(target, partialTicks);
         if (target instanceof EntityPlayer) {
            src.field_72448_b = src.field_72448_b + (Vectors.getOffset(target) - Vars.SCALE.get(target) * 1.62F);
         }

         x = src.field_72450_a - RenderManager.field_78725_b;
         y = src.field_72448_b - RenderManager.field_78726_c;
         z = src.field_72449_c - RenderManager.field_78723_d;
      }

      super.func_76986_a(entity, x, y, z, f, partialTicks);
   }

   @Override
   public void rotateEntity(AbstractEntityWeb entity, ForgeDirection dir, float partialTicks) {
      EntityStickyWeb web = (EntityStickyWeb)entity;
      if (web.hitEntity == null) {
         super.rotateEntity(entity, dir, partialTicks);
      } else {
         boolean isFirstPerson = FiskHeroes.proxy.isClientPlayer(web.hitEntity) && this.field_76990_c.field_78733_k.field_74320_O == 0;
         float yawOffset;
         if (isFirstPerson) {
            yawOffset = SHRenderHelper.interpolate(web.hitEntity.field_70177_z, web.hitEntity.field_70126_B);
         } else {
            yawOffset = SHRenderHelper.interpolate(web.hitEntity.field_70761_aq, web.hitEntity.field_70760_ar) - 180.0F;
         }

         Vec3 v = ((EntityStickyWeb)entity).hitOffset;
         GL11.glRotatef(-yawOffset, 0.0F, 1.0F, 0.0F);
         if (v != null) {
            Render render = this.field_76990_c.func_78713_a(web.hitEntity);
            float front = web.hitEntity.field_70130_N;
            float side = web.hitEntity.field_70130_N;
            if (render instanceof RenderCow) {
               side *= 0.65F;
            } else if (render instanceof RenderPig) {
               side *= 0.55F;
               front *= 0.8F;
            } else if (render instanceof RenderSheep) {
               side *= 0.55F;
               front *= 0.8F;
            } else if (render instanceof RenderChicken) {
               side *= 1.5F;
               front *= 1.5F;
            } else if (render instanceof RenderHorse) {
               side *= 0.375F;
               front *= 0.75F;
            } else if (render instanceof RenderOcelot) {
               side *= 0.5F;
               front *= 1.25F;
            } else if (render instanceof RenderWolf) {
               side *= 0.7F;
               front *= 1.25F;
            } else if (render instanceof RenderSnowMan) {
               side = front *= 1.25F;
            } else if (render instanceof RenderIronGolem) {
               side *= 0.75F;
               front *= 0.375F;
            } else if (render instanceof RenderMagmaCube) {
               side = front /= 1.75F;
            } else if (render instanceof RenderGiantZombie) {
               side *= 0.5F;
               front /= 3.5F;
            } else if (!(render instanceof RenderBiped) && !(render instanceof RenderCreeper)) {
               side = front /= 1.5F;
            } else {
               side /= 1.5F;
               front /= 1.75F;
            }

            if (!isFirstPerson && render instanceof RendererLivingEntity) {
               GL11.glScalef(-1.0F, 1.0F, -1.0F);
               SHReflection.rotateCorpse((RendererLivingEntity)render, web.hitEntity, web.hitEntity.field_70173_aa + partialTicks, 0.0F, partialTicks);
               GL11.glScalef(-1.0F, 1.0F, -1.0F);
            }

            GL11.glTranslated(v.field_72450_a * side, v.field_72448_b, v.field_72449_c * front);
         }

         GL11.glRotatef(web.yawOffset + entity.field_70177_z + 180.0F, 0.0F, 1.0F, 0.0F);
      }
   }
}
