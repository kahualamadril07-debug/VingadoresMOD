package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.util.SHEnumHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;

public interface IDualItemRenderer extends IItemRenderer {
   default boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   default void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
      EntityLivingBase entity = null;
      if (data.length > 1 && data[1] instanceof EntityLivingBase) {
         entity = (EntityLivingBase)data[1];
      } else if (type == ItemRenderType.INVENTORY) {
         entity = Minecraft.func_71410_x().field_71439_g;
      }

      boolean mirrored = type == SHEnumHelper.EQUIPPED_FIRST_PERSON_OFFHAND || type == SHEnumHelper.EQUIPPED_OFFHAND;
      if (mirrored) {
         GL11.glTranslatef(0.9375F, 0.0625F, 0.0F);
         GL11.glRotatef(-335.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-100.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-335.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(0.9375F, -0.0625F, 0.0F);
         if (type == SHEnumHelper.EQUIPPED_FIRST_PERSON_OFFHAND) {
            type = ItemRenderType.EQUIPPED_FIRST_PERSON;
         } else {
            type = ItemRenderType.EQUIPPED;
         }
      }

      this.renderItem(type, stack, entity, mirrored, mirrored ? -1.0F : 1.0F, data);
   }

   void renderItem(ItemRenderType var1, ItemStack var2, EntityLivingBase var3, boolean var4, float var5, Object... var6);
}
