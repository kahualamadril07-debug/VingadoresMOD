package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEquippedItem;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.SHEnumHelper;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.Map.Entry;
import com.fiskmods.heroes.client.compat.util.vector.Point3f;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.RenderManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public enum EquippedItemRenderer implements EquipmentRenderer {
   INSTANCE;

   EquippedItemRenderer() {
   }

   public boolean test(Player player, HeroIteration iter) {
      return iter != null && SHHelper.getEquippedWeapons(player, iter.hero) != null;
   }

   @Override
   public float[] getOffset(Player player, HeroIteration iter, ModelBiped model, float partialTicks) {
      return new float[3];
   }

   @Override
   public void render(Player player, HeroIteration iter, ModelBiped model, RenderEquipmentEvent event, float partialTicks) {
      ItemStack[] weapons = SHHelper.getEquippedWeapons(player, iter.hero);
      if (weapons != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, player);
         float scale = 0.0625F;

         for (int i = 0; i < weapons.length; i++) {
            if (weapons[i] != null) {
               int index = i;

               for (RenderPropEquippedItem prop : renderer.getProps(RenderPropEquippedItem.class, t -> PropAccess.isActive(t, player) && t.slotIndex == index)) {
                  for (RenderPropEquippedItem.EquippedItem e : PropAccess.getItems(prop)) {
                     float s = e.getScale();
                     float x = e.offset.x;
                     float y = e.offset.y;
                     float z = e.offset.z;

                     for (Entry<EquipmentRenderer, Point3f> e1 : PropAccess.getOffsets(prop).entrySet()) {
                        if (e1.getKey() == this || e1.getKey().test(player, iter)) {
                           x += e1.getValue().x;
                           y += e1.getValue().y;
                           z += e1.getValue().z;
                        }
                     }

                     GL11.glPushMatrix();
                     e.getAnchor().getPart(model).postRender(scale);
                     GL11.glTranslatef(x * scale, y * scale, z * scale);
                     GL11.glRotatef(e.rotation.z, 0.0F, 0.0F, 1.0F);
                     GL11.glRotatef(e.rotation.y, 0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(e.rotation.x, 1.0F, 0.0F, 0.0F);
                     if (s != 1.0F) {
                        GL11.glScalef(s, s, s);
                     }

                     renderItem(player, weapons[i]);
                     GL11.glPopMatrix();
                  }
               }
            }
         }
      }
   }

   public static void renderItem(LivingEntity entity, ItemStack stack) {
      float scale = 0.6666667F;
      GL11.glTranslatef(0.9375F, 0.0625F, 0.0F);
      GL11.glRotatef(-335.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
      GL11.glScalef(scale, scale, scale);
      GL11.glTranslatef(0.0F, 0.3F, 0.0F);
      if (stack.getItem().requiresMultipleRenderPasses()) {
         int passes = stack.getItem().getRenderPasses(stack.getDamageValue());

         for (int pass = 0; pass < passes; pass++) {
            SHRenderHelper.applyColorFromItemStack(stack, pass);
            RenderManager.instance.itemRenderer.renderItem(entity, stack, pass, SHEnumHelper.EQUIPPED_SUIT);
         }
      } else {
         SHRenderHelper.applyColorFromItemStack(stack, 0);
         RenderManager.instance.itemRenderer.renderItem(entity, stack, 0, SHEnumHelper.EQUIPPED_SUIT);
      }
   }
}
