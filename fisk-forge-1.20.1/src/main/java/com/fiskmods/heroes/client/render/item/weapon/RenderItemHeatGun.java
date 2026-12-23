package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelHeatGun;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.FiskMath;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemHeatGun implements IItemRenderer {
   INSTANCE;

   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/heat_gun.png");
   private static final ResourceLocation TEXTURE_LIGHTS = new ResourceLocation("fiskheroes", "textures/models/heat_gun_lights.png");
   private static final ModelHeatGun MODEL = new ModelHeatGun();

   RenderItemHeatGun() {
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
         float scale = 1.3F;
         GL11.glTranslatef(1.1F - f * 0.3F, 0.3F + f * 0.2F, 0.1F - f * 0.25F);
         GL11.glRotatef(-10.0F + f * 5.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(200.0F + f * 10.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(115.0F - f * 20.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
      } else if (type == ItemRenderType.EQUIPPED) {
         float scale = 1.2F;
         GL11.glTranslatef(0.425F, 0.175F, 0.05F);
         GL11.glRotatef(11.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(15.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-170.0F, 1.0F, 0.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
      } else if (type == ItemRenderType.INVENTORY) {
         float scale = 1.4F;
         entity = Minecraft.getMinecraft().thePlayer;
         GL11.glTranslatef(0.0F, -0.1F, 0.0F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
      } else if (type == ItemRenderType.ENTITY) {
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
      }

      render(stack, entity);
   }

   public static void render(ItemStack stack, LivingEntity entity) {
      LiveryRenderer.render(entity, stack, "HEAT_GUN", MODEL::render, TexturePair.of(TEXTURE, TEXTURE_LIGHTS));
   }
}
