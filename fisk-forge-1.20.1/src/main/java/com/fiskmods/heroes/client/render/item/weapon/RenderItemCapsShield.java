package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelCapsShield;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.item.weapon.ItemCapsShield;
import com.fiskmods.heroes.util.SHEnumHelper;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemCapsShield implements IItemRenderer {
   INSTANCE;

   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/captain_americas_shield.png");
   private static final ModelCapsShield MODEL = new ModelCapsShield();

   RenderItemCapsShield() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return type == ItemRenderType.ENTITY;
   }

   public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
      Player player = Minecraft.getMinecraft().thePlayer;
      if (data.length > 1 && data[1] instanceof Player) {
         player = (Player)data[1];
      }

      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         GL11.glPushMatrix();
         GL11.glTranslatef(0.6F, 0.45F, 0.2F);
         GL11.glRotatef(130.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-50.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(-0.1F, 0.5F, -0.1F);
         float f = player.getSwingProgress(ClientRenderHandler.renderTick);
         f = Mth.sin((float)(f * Math.PI));
         GL11.glRotatef(10.0F * f, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(0.2F * f, 0.2F * f, 0.6F * f);
         GL11.glRotatef(-30.0F * f, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(50.0F * f, 0.0F, 0.0F, 1.0F);
         if (player.isUsingItem()) {
            GL11.glRotatef(-40.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(50.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(15.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, 0.3F, -0.1F);
         }

         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         render(stack, player, false);
         GL11.glPopMatrix();
      } else if (type == ItemRenderType.EQUIPPED) {
         GL11.glPushMatrix();
         boolean flag = player.isUsingItem();
         if (flag) {
            GL11.glRotatef(-95.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-15.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-57.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(0.1F, 0.22F, -0.05F);
         } else {
            GL11.glRotatef(12.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-75.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-77.5F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(8.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(-0.175F, 0.24F, -0.1625F);
         }

         float scale = 1.825F;
         GL11.glScalef(scale, scale, scale);
         render(stack, player, !flag);
         GL11.glPopMatrix();
      } else if (type == ItemRenderType.INVENTORY) {
         GL11.glPushMatrix();
         GL11.glTranslatef(-2.0F, 3.0F, 0.0F);
         GL11.glScalef(10.0F, 10.0F, 10.0F);
         GL11.glTranslatef(1.0F, 0.5F, 1.0F);
         GL11.glScalef(1.0F, 1.0F, -1.0F);
         GL11.glRotatef(210.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(60.0F, 1.0F, 0.0F, 0.0F);
         float scale = 1.7F;
         GL11.glScalef(scale, -scale, -scale);
         render(stack, player, false);
         GL11.glPopMatrix();
         double height = 16.0F * CooldownContainer.Cooldown.SHIELD_THROW.getProgress(player);
         if (height > 0.0) {
            Tessellator tessellator = Tessellator.instance;
            float zLevel = RenderItem.getInstance().zLevel + 300.0F;
            tessellator.startDrawingQuads();
            tessellator.addVertex(0.0, 16.0, zLevel);
            tessellator.addVertex(16.0, 16.0, zLevel);
            tessellator.addVertex(16.0, 16.0 - height, zLevel);
            tessellator.addVertex(0.0, 16.0 - height, zLevel);
            GL11.glEnable(3042);
            GL11.glDisable(3553);
            GL11.glDisable(2896);
            GL11.glBlendFunc(770, 771);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.6F);
            tessellator.draw();
            GL11.glEnable(3553);
            GL11.glEnable(2896);
            GL11.glDisable(3042);
         }
      } else if (type == ItemRenderType.ENTITY) {
         GL11.glPushMatrix();
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(0.0F, 0.0F, -0.03F);
         GL11.glScalef(1.0F, -1.0F, -1.0F);
         render(stack, player, false);
         GL11.glPopMatrix();
      } else if (type == SHEnumHelper.EQUIPPED_SUIT) {
         render(stack, player, false);
      }
   }

   public static void render(ItemStack stack, Entity entity, boolean straps) {
      LiveryRenderer.render(entity, stack, "SHIELD", () -> MODEL.render(ItemCapsShield.isElectromagnetic(stack) ? 0 : (straps ? 1 : 2)), TEXTURE);
   }

   public static void render(ItemStack stack, TexturePair texture, boolean straps) {
      int i = ItemCapsShield.isElectromagnetic(stack) ? 0 : (straps ? 1 : 2);
      texture.render(() -> MODEL.render(i), stack != null && stack.hasEffect(0));
   }
}
