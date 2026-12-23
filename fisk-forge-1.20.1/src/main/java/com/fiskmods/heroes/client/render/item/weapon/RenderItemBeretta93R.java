package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.GunEffectManager;
import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.item.ModelBeretta93R;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.fiskmods.heroes.common.item.weapon.ItemGun;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHEnumHelper;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemBeretta93R implements IDualItemRenderer {
   INSTANCE;

   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/beretta_93r.png");
   private static final ModelBeretta93R MODEL = new ModelBeretta93R();

   RenderItemBeretta93R() {
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
      return type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY;
   }

   @Override
   public void renderItem(ItemRenderType type, ItemStack stack, LivingEntity entity, boolean mirrored, float m, Object... data) {
      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         SplitShort side = mirrored ? SplitShort.LEFT : SplitShort.RIGHT;
         GunEffectManager.GunEffectTimers t = GunEffectManager.getTimers(entity);
         float flash = t.getFlash(entity, side);
         float recoil = t.getRecoil(entity, side);
         float f = FiskMath.curve(Vars.AIMING_TIMER.interpolate(entity));
         float scope = FiskMath.curve(Vars.SCOPE_TIMER.interpolate(entity));
         float scale = 1.17F;
         GL11.glTranslatef(m * (0.8F - f * 0.1F - scope * 0.05F), 0.4F + f * 0.2F + scope * 0.15F, 0.1F - f * 0.5F - scope * 0.537F);
         GL11.glRotatef(m * 190.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(m * (110.0F - f * 15.0F + scope * 0.5F), 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-10.0F - f * 5.0F, 1.0F, 0.0F, 0.0F);
         if (scope > 0.0F) {
            GL11.glRotatef(m * -scope * 1.5F, 0.0F, 0.0F, 1.0F);
         }

         ((ItemGun)stack.getItem()).applyItemAnimations(entity, stack, Vars.RELOAD_TIMER.interpolate(entity), recoil, m, mirrored, true);
         GL11.glPushMatrix();
         this.applyRecoil(recoil, 0.0F, m);
         GL11.glScalef(scale, scale, scale);
         render(stack, entity, flash);
         GL11.glPopMatrix();
         GL11.glScalef(scale, scale, scale);
         renderMuzzleFlash(stack, flash);
      } else if (type == ItemRenderType.EQUIPPED) {
         SplitShort side = mirrored ? SplitShort.LEFT : SplitShort.RIGHT;
         GunEffectManager.GunEffectTimers t = GunEffectManager.getTimers(entity);
         float flash = t.getFlash(entity, side);
         float recoil = t.getRecoil(entity, side);
         float f = FiskMath.curve(Vars.AIMING_TIMER.interpolate(entity));
         float scale = 1.26F;
         GL11.glRotatef(m * 195.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(m * 168.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(15.0F - (mirrored ? 10.0F * f : 0.0F), 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(m * 0.43F, -0.0675F, 0.025F);
         ((ItemGun)stack.getItem()).applyItemAnimations(entity, stack, Vars.RELOAD_TIMER.interpolate(entity), recoil, m, mirrored, false);
         GL11.glScalef(scale, scale, scale);
         render(stack, entity, flash);
         renderMuzzleFlash(stack, flash);
      } else if (type == SHEnumHelper.EQUIPPED_SUIT) {
         render(stack, entity, 0.0F);
      } else {
         boolean dual = IDualItem.test(stack);
         if (type == ItemRenderType.INVENTORY) {
            if (dual) {
               float scale = 1.5F;
               GL11.glTranslatef(-0.1F, -0.15F, 0.0F);
               GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
               GL11.glScalef(scale, -scale, -scale);
               render(stack, entity, 0.0F);
               GL11.glTranslatef(-0.7F / scale, 0.0F, 0.0F);
               render(stack, entity, 0.0F);
            } else {
               float scale = 1.8F;
               GL11.glTranslatef(0.25F, 0.1F, 0.0F);
               GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
               GL11.glScalef(scale, -scale, -scale);
               render(stack, entity, 0.0F);
            }
         } else if (type == ItemRenderType.ENTITY) {
            float scale = 1.15F;
            if (dual) {
               GL11.glTranslatef(0.2F, 0.1F, -0.2F);
               GL11.glScalef(scale, -scale, -scale);
               render(stack, entity, 0.0F);
               GL11.glTranslatef(-0.4F / scale, 0.0F, 0.0F);
               render(stack, entity, 0.0F);
            } else {
               GL11.glTranslatef(0.0F, 0.1F, -0.2F);
               GL11.glScalef(scale, -scale, -scale);
               render(stack, entity, 0.0F);
            }
         }
      }
   }

   public void applyRecoil(float recoil, float scope, float m) {
      if (recoil > 0.0F) {
         float f = 1.0F - scope * 0.4F;
         GL11.glRotatef(-recoil * (20.0F - scope * 7.0F), 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(
            m * 0.02F * recoil * (1.0F - scope), -0.02F * recoil * f, (Mth.sin((float)(Math.PI * recoil)) * 0.1F - recoil * 0.15F) * f
         );
      }
   }

   public static void render(ItemStack stack, LivingEntity entity, float flash) {
      GL11.glDisable(2884);
      LiveryRenderer.render(entity, stack, "BERETTA_93R", () -> MODEL.render(flash, 0.0F, 0.0625F), TEXTURE);
      GL11.glEnable(2884);
   }

   public static void renderMuzzleFlash(ItemStack stack, float flash) {
      SHRenderHooks.renderMuzzleFlash(stack, 1.0F - flash, 0.0625F, f -> {
         GL11.glTranslatef(0.0F, -1.3F * f, -10.2F * f);
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
      });
   }
}
