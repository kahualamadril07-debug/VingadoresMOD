package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.item.ModelRuptureScythe;
import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropColor;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEnergyManip;
import com.fiskmods.heroes.common.RandFunc;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemRuptureScythe implements IItemRenderer {
   INSTANCE;

   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/ruptures_scythe.png");
   private static final ModelRuptureScythe MODEL = new ModelRuptureScythe();
   private static final Vec3 BLADE_B = Vec3.createVectorHelper(0.0, 1.4F, -0.3F);
   private static final Vec3 BLADE_F = Vec3.createVectorHelper(0.0, 1.2F, 1.025F);
   private static final Vec3 HANDLE_M = Vec3.createVectorHelper(0.0, 1.2F, 0.0);
   private static final Vec3 BLADE_M = Vec3.createVectorHelper(0.0, -0.1F, 0.0);
   private static final Vec3[][] V = new Vec3[][]{{BLADE_B, BLADE_F}, {HANDLE_M, BLADE_M}};

   RenderItemRuptureScythe() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return type == ItemRenderType.EQUIPPED || type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY;
   }

   public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
      LivingEntity entity = null;
      if (data.length > 1 && data[1] instanceof LivingEntity) {
         entity = (LivingEntity)data[1];
      }

      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         float scale = 1.2F;
         GL11.glTranslatef(0.9F, 0.4F, 0.25F);
         GL11.glRotatef(80.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-20.0F, 1.0F, 0.0F, 0.0F);
         GL11.glScalef(scale, -scale, -scale);
      } else if (type == ItemRenderType.EQUIPPED) {
         float scale = 1.6F;
         GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(100.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(0.0F, 0.8F, 0.75F);
         GL11.glScalef(scale, scale, scale);
      } else if (type == ItemRenderType.INVENTORY) {
         float scale = 0.5F;
         entity = Minecraft.getMinecraft().thePlayer;
         GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-40.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-25.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(scale, -scale, -scale);
      } else if (type == ItemRenderType.ENTITY) {
         GL11.glTranslatef(0.0F, 0.0F, -0.2F);
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      }

      render(stack, entity);
      float f;
      if (entity != null && (f = Vars.ENERGY_CHARGE.get(entity)) > 0.0F) {
         Vec3 color = AbstractRenderPropColor.get(HeroTracker.iter(entity), entity, RenderPropEnergyManip.class, SHRenderHelper.RED);
         RandFunc.INSTANCE.set(entity.ticksExisted);
         float width = 1.0F + f * 2.0F;
         float intensity = 0.1F + 0.4F * f;
         float bounds = 0.5F + 0.5F * f;
         SHRenderHelper.setupRenderLightning();

         for (int i = 0; i < V.length; i++) {
            for (int j = 0; j < 3; j++) {
               SHRenderHooks.renderEnergyStatic(RandFunc.INSTANCE, V[i][0], V[i][1], width, 0.5F, intensity, 4, color, f, bounds);
            }
         }

         SHRenderHelper.finishRenderLightning();
      }
   }

   public static void render(ItemStack stack, Entity entity) {
      LiveryRenderer.render(entity, stack, "RUPTURES_SCYTHE", MODEL::render, TEXTURE);
   }
}
