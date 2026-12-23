package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelRipHuntersGun;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropColor;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEnergyBolt;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.FiskMath;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemRipHuntersGun implements IItemRenderer {
   INSTANCE;

   private static final Vec3 DEFAULT_COLOR = Vec3.createVectorHelper(0.0, 0.37, 1.0);
   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/rip_hunters_gun.png");
   private static final ResourceLocation TEXTURE_LIGHTS = new ResourceLocation("fiskheroes", "textures/models/rip_hunters_gun_lights.png");
   private static final ModelRipHuntersGun MODEL = new ModelRipHuntersGun();

   RenderItemRipHuntersGun() {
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
         float f1 = Vars.RECOIL.interpolate(entity);
         float f2 = Vars.SCOPE_TIMER.interpolate(entity);
         float scale = 0.7F;
         GL11.glTranslatef(1.2F - f * 0.2F - f1 * 0.05F, f * 0.3F + f2 * 0.1F, 0.25F - f * 0.5F - f2 * 0.665F);
         GL11.glRotatef(-10.0F + f * 5.0F + f2 * 5.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(200.0F + f * 10.0F + f1 * 5.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(115.0F - f * 20.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
      } else if (type == ItemRenderType.EQUIPPED) {
         float scale = 0.6F;
         GL11.glTranslatef(0.425F, 0.075F, -0.2F);
         GL11.glRotatef(12.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(15.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-170.0F, 1.0F, 0.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
      } else if (type == ItemRenderType.INVENTORY) {
         float scale = 0.7F;
         entity = Minecraft.getMinecraft().thePlayer;
         GL11.glTranslatef(0.0F, -0.5F, -0.5F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
      } else if (type == ItemRenderType.ENTITY) {
         float scale = 0.4F;
         GL11.glTranslatef(0.0F, -0.05F, -0.3F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
      }

      render(stack, entity);
   }

   public static void render(ItemStack stack, LivingEntity entity) {
      if (entity != null) {
         MODEL.shape50.rotateAngleZ = (float) (Math.PI / 6) * (1.0F + Vars.RECOIL.interpolate(entity) * 2.0F);
      } else {
         MODEL.shape50.rotateAngleZ = (float) (Math.PI / 6);
      }

      HeroIteration iter = HeroTracker.iter(entity);
      Vec3 color = AbstractRenderPropColor.get(iter, entity, RenderPropEnergyBolt.class, DEFAULT_COLOR);
      LiveryRenderer.render(entity, stack, "RIPS_GUN", MODEL::render, TexturePair.of(TEXTURE, TEXTURE_LIGHTS).coloredLights(color));
   }
}
