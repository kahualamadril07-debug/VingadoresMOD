package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.item.ModelColdGun;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropColor;
import com.fiskmods.heroes.client.render.hero.property.RenderPropColdGun;
import com.fiskmods.heroes.common.RandFunc;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.mode.ColdGunMode;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemColdGun implements IItemRenderer {
   INSTANCE;

   private static final Vec3 DEFAULT_COLOR = SHRenderHelper.getColorFromHex(5027327);
   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/cold_gun.png");
   private static final ResourceLocation TEXTURE_LIGHTS = new ResourceLocation("fiskheroes", "textures/models/cold_gun_lights.png");
   private static final ModelColdGun MODEL = new ModelColdGun();

   RenderItemColdGun() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY;
   }

   public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
      LivingEntity entity = null;
      if (data.length > 1 && data[1] instanceof LivingEntity) {
         entity = (LivingEntity)data[1];
      }

      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         float f = FiskMath.curve(Vars.AIMING_TIMER.interpolate(entity));
         float scale = 1.4F;
         if (ColdGunMode.STATE.get(stack) == ColdGunMode.GRENADE) {
            float f1 = 1.0F - Math.min((1.0F - Vars.RECOIL.interpolate(entity)) * 5.0F, 1.0F);
            GL11.glTranslatef(1.4F - f * 0.4F - f1 * 0.2F, f * 0.2F - f1 * 0.1F, 0.3F - f * 0.8F);
            GL11.glRotatef(-5.0F + f * 3.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(200.0F + f * 10.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(105.0F - f * 13.0F, 0.0F, 1.0F, 0.0F);
         } else {
            GL11.glTranslatef(1.4F - f * 0.2F, f * 0.3F, 0.3F - f * 0.25F);
            GL11.glRotatef(-5.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(200.0F + f * 10.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(105.0F - f * 10.0F, 0.0F, 1.0F, 0.0F);
         }

         GL11.glScalef(scale, scale, scale);
      } else if (type == ItemRenderType.EQUIPPED) {
         float f = FiskMath.curve(Vars.AIMING_TIMER.interpolate(entity));
         float scale = 1.175F;
         GL11.glRotatef(-335.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-20.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-60.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(73.0F + f * 17.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.425F, 0.25F, -0.35F);
         GL11.glScalef(scale, scale, scale);
      } else if (type == ItemRenderType.INVENTORY) {
         float scale = 1.3F;
         entity = Minecraft.getMinecraft().thePlayer;
         GL11.glTranslatef(0.25F, -0.1F, 0.0F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
      } else if (type == ItemRenderType.ENTITY) {
         GL11.glTranslatef(0.0F, -0.1F, -0.2F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
      }

      render(stack, entity);
   }

   public static void render(ItemStack stack, LivingEntity entity) {
      LiveryRenderer.render(entity, stack, "COLD_GUN", MODEL::render, TexturePair.of(TEXTURE, TEXTURE_LIGHTS));
      if (entity != null) {
         float alpha = Vars.AIMING_TIMER.interpolate(entity);
         if (alpha > 0.0F) {
            HeroIteration iter = HeroTracker.iter(entity);
            Vec3 color = AbstractRenderPropColor.get(iter, entity, RenderPropColdGun.class, DEFAULT_COLOR);
            float intensity = 0.325F;
            float w1 = 0.5F;
            float w2 = 1.5F;
            float f = 0.0625F;
            int segments = 3;
            Vec3 v1 = Vec3.createVectorHelper(0.0, 1.75 * f, 13.5 * f);
            Vec3 v2 = Vec3.createVectorHelper(1.1 * f, 3.5 * f, 13.5 * f);
            Vec3 v3 = Vec3.createVectorHelper(-1.1 * f, 3.5 * f, 13.5 * f);
            RandFunc.INSTANCE.set(entity.ticksExisted);
            SHRenderHelper.setupRenderLightning();
            SHRenderHooks.renderEnergyStatic(RandFunc.INSTANCE, v1, v2, w2, w1, intensity, segments, color, alpha, 1.0F);
            SHRenderHooks.renderEnergyStatic(RandFunc.INSTANCE, v2, v3, w2, w1, intensity, segments, color, alpha, 1.0F);
            SHRenderHooks.renderEnergyStatic(RandFunc.INSTANCE, v3, v1, w2, w1, intensity, segments, color, alpha, 1.0F);
            SHRenderHelper.finishRenderLightning();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }
}
