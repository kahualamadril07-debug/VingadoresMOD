package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelChronosRifle;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.EntityDisplayStandBaseClient;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemChronosRifle implements IItemRenderer {
   INSTANCE;

   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/chronos_rifle.png");
   private static final ResourceLocation TEXTURE_LIGHTS = new ResourceLocation("fiskheroes", "textures/models/chronos_rifle_lights.png");
   private static final ModelChronosRifle MODEL = new ModelChronosRifle();

   RenderItemChronosRifle() {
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
         float f3 = Math.max(f2 * 1.25F - 0.25F, 0.0F) * f;
         float f4 = Math.min(f3 * 1.25F, 1.0F) * f;
         float recoil = 1.0F - Math.min((1.0F - f1) * 4.0F, 1.0F);
         GL11.glTranslatef(
            0.6F - f * 0.05F - recoil * 0.3F - f3 * 1.525F,
            0.2F + f * 0.1F - recoil * 0.1F - f3 * 0.2F,
            -0.5F + f * 0.1F - f4 * 0.6925F - recoil * f2 * 0.0325F
         );
         GL11.glRotatef(-10.0F + f * 5.0F + f4 * 6.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(200.0F + f * (5.0F + recoil * (f2 - 1.0F) * 5.0F) - f4 * 10.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(50.0F + f * 50.0F - f4 * 5.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(0.0F, 0.0F, f2 * 0.3F);
      } else if (type == ItemRenderType.EQUIPPED) {
         float f = FiskMath.curve(Vars.AIMING_TIMER.interpolate(entity));
         float f1 = f * SHRenderHelper.interpolate(entity.rotationPitch, entity.prevRotationPitch) / 90.0F;
         boolean flag = entity instanceof EntityDisplayStandBaseClient;
         float scale = 1.2F;
         if (flag) {
            f1 = 0.0F;
            f = 0.0F;
         }

         GL11.glTranslatef(0.35F, 0.2F, flag ? -0.25F : -0.2F);
         GL11.glRotatef(flag ? 12.0F : 40.0F * (1.0F - f), 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(15.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(flag ? -190.0F : -195.0F - f * 15.0F + Math.max(f1 - 0.4F, 0.0F) * 60.0F, 1.0F, 0.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
      } else if (type == ItemRenderType.INVENTORY) {
         float scale = 0.9F;
         entity = Minecraft.getMinecraft().thePlayer;
         GL11.glTranslatef(-0.1F, -0.5F, -0.5F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
      } else if (type == ItemRenderType.ENTITY) {
         GL11.glTranslatef(0.0F, -0.05F, -0.5F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
      }

      render(stack, entity);
   }

   public static void render(ItemStack stack, LivingEntity entity) {
      LiveryRenderer.render(entity, stack, "CHRONOS_RIFLE", MODEL::render, TexturePair.of(TEXTURE, TEXTURE_LIGHTS));
   }
}
