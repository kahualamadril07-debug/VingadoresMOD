package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelCompoundBow;
import com.fiskmods.heroes.client.render.arrow.ArrowRenderer;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.item.weapon.ItemCompoundBow;
import com.fiskmods.heroes.common.quiver.QuiverHelper;
import com.fiskmods.heroes.util.SHEnumHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemCompoundBow implements IItemRenderer {
   INSTANCE;

   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/compound_bow.png");
   private static final ModelCompoundBow MODEL = new ModelCompoundBow();

   RenderItemCompoundBow() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return false;
   }

   public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
      EntityPlayer player = null;
      float drawback = 0.0F;
      float horizontal = 0.0F;
      if (data.length > 1 && data[1] instanceof Entity) {
         if (data[1] instanceof EntityPlayer) {
            player = (EntityPlayer)data[1];
            if (player.func_71039_bw()) {
               drawback = Math.min((player.func_71057_bx() + ClientRenderHandler.renderTick) / ArmorAttribute.BOW_DRAWBACK.get(player, 30.0F), 1.0F);
            }
         }

         horizontal = Vars.HORIZONTAL_BOW_TIMER.interpolate((Entity)data[1]);
      }

      drawback = MathHelper.func_76126_a(drawback * 1.5F) / 1.5F;
      float arches = drawback * 1.0F;
      float[] wheel1 = new float[]{0.0F, 0.15F, 0.17F};
      float[] end1 = new float[]{0.0F, 0.91F - 0.55F * arches, 0.625F + MathHelper.func_76126_a(1.075F + arches) - 0.9F};
      float[] wheel2 = new float[]{0.0F, -1.63125F, 0.05F};
      float[] end2 = new float[]{0.0F, -2.3F + 0.55F * arches, 0.625F + MathHelper.func_76126_a(1.075F + arches) - 0.9F};
      float prevLineWidth = GL11.glGetFloat(2849);
      GL11.glLineWidth(2.0F);
      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         GL11.glTranslatef(0.75F, 0.5F, 0.0F);
         GL11.glRotatef(-5.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(230.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(100.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-5.0F, 1.0F, 0.0F, 0.0F);
         float scale = 0.375F;
         GL11.glScalef(scale, scale, scale);
         if (horizontal > 0.0F) {
            GL11.glTranslatef(-0.2F * horizontal, -0.4F * horizontal, -0.1F * horizontal);
            GL11.glRotatef(70.0F * horizontal, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-10.0F * horizontal, 0.0F, 1.0F, 0.0F);
            if (player.func_71039_bw()) {
               GL11.glTranslatef(0.2F * horizontal, 0.3F * horizontal, -0.2F * horizontal);
               GL11.glRotatef(20.0F * horizontal, 0.0F, 0.0F, 1.0F);
               GL11.glRotatef(0.0F * horizontal, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(-10.0F * horizontal, 1.0F, 0.0F, 0.0F);
            }
         }

         drawCables(stack, drawback, wheel1, end1, wheel2, end2);
         renderBow(stack, player, arches);
         renderArrow(player, drawback, end1, end2);
      } else if (type == ItemRenderType.EQUIPPED) {
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(140.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(-0.035F, 0.4F, -0.68F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         float scale = 0.4F;
         GL11.glScalef(-scale, -scale, -scale);
         if (horizontal > 0.0F) {
            GL11.glTranslatef(-0.3F * horizontal, -0.1F * horizontal, -0.0F * horizontal);
            GL11.glRotatef(50.0F * horizontal, 0.0F, 0.0F, 1.0F);
         }

         drawCables(stack, drawback, wheel1, end1, wheel2, end2);
         renderBow(stack, player, arches);
         renderArrow(player, drawback, end1, end2);
      } else if (type == SHEnumHelper.EQUIPPED_SUIT) {
         drawCables(stack, drawback, wheel1, end1, wheel2, end2);
         renderBow(stack, player, arches);
      }

      GL11.glLineWidth(prevLineWidth);
   }

   public static void renderBow(ItemStack stack, Entity entity, float arches) {
      MODEL.archBottom1.field_78795_f = 0.1308997F - arches;
      MODEL.archTop1.field_78795_f = 0.18151425F - arches;
      LiveryRenderer.render(entity, stack, "COMPOUND_BOW", MODEL::render, TEXTURE);
   }

   public static void renderArrow(EntityPlayer player, float drawback, float[] end1, float[] end2) {
      if (player != null && player.func_71039_bw()) {
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef((end1[1] + end2[1]) / 2.0F - 0.15F, (end1[2] + end2[2]) / 2.0F + drawback * 1.3F, 0.0F);
         float scale = 2.3F;
         GL11.glScalef(scale, scale, scale);
         GL11.glTranslatef(0.0F, -0.5625F, 0.0F);
         ArrowType type = QuiverHelper.getArrowTypeToFire(player);
         if (type != null) {
            EntityTrickArrow entity = type.getDummyEntity(player);
            ItemStack stack = Vars.CURRENT_ARROW.get(player);
            if (stack != null) {
               entity.setArrowItem(stack);
            }

            ArrowRenderer.get(type).render(entity, 0.0, 0.0, 0.0, ClientRenderHandler.renderTick, false);
         }
      }
   }

   public static void drawCables(ItemStack item, float drawback, float[] wheel1, float[] end1, float[] wheel2, float[] end2) {
      if (!ItemCompoundBow.isBroken(item)) {
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.0F);
         Tessellator tessellator = Tessellator.field_78398_a;
         tessellator.func_78371_b(3);
         tessellator.func_78377_a(wheel1[0], wheel1[1], wheel1[2]);
         tessellator.func_78377_a(end1[0], end1[1], end1[2]);
         tessellator.func_78381_a();
         tessellator.func_78371_b(3);
         tessellator.func_78377_a(wheel2[0], wheel2[1], wheel2[2]);
         tessellator.func_78377_a(end2[0], end2[1], end2[2]);
         tessellator.func_78381_a();
         tessellator.func_78371_b(3);
         tessellator.func_78377_a(end1[0], end1[1], end1[2]);
         tessellator.func_78377_a((end1[0] + end2[0]) / 2.0F, (end1[1] + end2[1]) / 2.0F - 0.15F, (end1[2] + end2[2]) / 2.0F + drawback * 1.3F);
         tessellator.func_78377_a(end2[0], end2[1], end2[2]);
         tessellator.func_78381_a();
         GL11.glEnable(2896);
         GL11.glEnable(3553);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }
}
