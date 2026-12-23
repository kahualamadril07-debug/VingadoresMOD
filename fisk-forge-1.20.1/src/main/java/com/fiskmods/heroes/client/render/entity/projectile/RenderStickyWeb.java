package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.AbstractEntityWeb;
import com.fiskmods.heroes.common.entity.projectile.EntityStickyWeb;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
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
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.common.compat.ForgeDirection;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderStickyWeb extends RenderWebProjectile {
   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/web_24.png");

   public RenderStickyWeb() {
      super(12.0F, t -> t.textureLarge, TEXTURE);
   }

   @Override
   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      LivingEntity target = ((EntityStickyWeb)entity).hitEntity;
      if (target != null) {
         Vec3 src = Vectors.getPosition(target, partialTicks);
         if (target instanceof Player) {
            src.yCoord = src.yCoord + (Vectors.getOffset(target) - Vars.SCALE.get(target) * 1.62F);
         }

         x = src.xCoord - RenderManager.renderPosX;
         y = src.yCoord - RenderManager.renderPosY;
         z = src.zCoord - RenderManager.renderPosZ;
      }

      super.doRender(entity, x, y, z, f, partialTicks);
   }

   @Override
   public void rotateEntity(AbstractEntityWeb entity, ForgeDirection dir, float partialTicks) {
      EntityStickyWeb web = (EntityStickyWeb)entity;
      if (web.hitEntity == null) {
         super.rotateEntity(entity, dir, partialTicks);
      } else {
         boolean isFirstPerson = FiskHeroes.proxy.isClientPlayer(web.hitEntity) && this.renderManager.options.thirdPersonView == 0;
         float yawOffset;
         if (isFirstPerson) {
            yawOffset = SHRenderHelper.interpolate(web.hitEntity.rotationYaw, web.hitEntity.prevRotationYaw);
         } else {
            yawOffset = SHRenderHelper.interpolate(web.hitEntity.renderYawOffset, web.hitEntity.prevRenderYawOffset) - 180.0F;
         }

         Vec3 v = ((EntityStickyWeb)entity).hitOffset;
         GL11.glRotatef(-yawOffset, 0.0F, 1.0F, 0.0F);
         if (v != null) {
            Render render = this.renderManager.getEntityRenderObject(web.hitEntity);
            float front = web.hitEntity.width;
            float side = web.hitEntity.width;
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
               SHReflection.rotateCorpse((RendererLivingEntity)render, web.hitEntity, web.hitEntity.ticksExisted + partialTicks, 0.0F, partialTicks);
               GL11.glScalef(-1.0F, 1.0F, -1.0F);
            }

            GL11.glTranslated(v.xCoord * side, v.yCoord, v.zCoord * front);
         }

         GL11.glRotatef(web.yawOffset + entity.rotationYaw + 180.0F, 0.0F, 1.0F, 0.0F);
      }
   }
}
