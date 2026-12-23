package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.RewardHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.ItemRenderer;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.TextureMap;
import com.fiskmods.heroes.client.compat.TextureUtil;
import net.minecraft.world.entity.player.Player;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.client.compat.GL11;

public enum RewardGemRenderer implements EquipmentRenderer {
   INSTANCE;

   RewardGemRenderer() {
   }

   public boolean test(Player player, HeroIteration iter) {
      return !player.getHideCape() && !player.isInvisibleToPlayer(MC.thePlayer) && (RewardHelper.hasRewardClient(player) || RewardHelper.isConquestTop(player));
   }

   @Override
   public float[] getOffset(Player player, HeroIteration iter, HumanoidModel model, float partialTicks) {
      return new float[]{-0.5F, -0.25F, 0.0421875F};
   }

   @Override
   public void render(Player player, HeroIteration iter, HumanoidModel model, RenderEquipmentEvent event, float partialTicks) {
      float f = Mth.sin((player.ticksExisted + partialTicks) / 10.0F) * 0.1F + 0.1F;
      float f1 = (player.ticksExisted + partialTicks) / 20.0F * (180.0F / (float)Math.PI);
      float yaw = partialTicks == 1.0F ? player.renderYawOffset : SHRenderHelper.interpolate(player.renderYawOffset, player.prevRenderYawOffset);
      Tessellator tessellator = Tessellator.instance;
      float r = 0.0F;
      float g = 0.0F;
      float b = 0.0F;
      IIcon icon;
      if (RewardHelper.isConquestTop(player)) {
         icon = RewardHelper.cactutIcon;
         r = 0.25F;
         g = 0.8F;
         b = 0.5F;
      } else if (RewardHelper.isCollaboratorClient(player)) {
         icon = RewardHelper.collaboratorIcon;
         r = 0.25F;
         g = 0.5F;
         b = 0.8F;
      } else if (RewardHelper.isPatronClient(player)) {
         icon = RewardHelper.patreonIcon;
         r = 0.8F;
         g = 0.5F;
         b = 0.25F;
      } else {
         icon = ModItems.tutridiumGem.getIconFromDamage(0);
      }

      if (icon == null) {
         icon = ((TextureMap)MC.getTextureManager().getTexture(TextureMap.locationItemsTexture)).getAtlasSprite("missingno");
      }

      MC.getTextureManager().bindTexture(TextureMap.locationItemsTexture);
      TextureUtil.func_152777_a(false, false, 1.0F);
      GL11.glTranslatef(
         0.0F,
         f
            - 0.9F
            - (
               player == MC.thePlayer
                     && (iter == null || !iter.hero.hasEnabledModifier(player, Modifier.SHAPE_SHIFTING) || Vars.DISGUISE.get(player) == null)
                  ? 0.0F
                  : 0.35F
            ),
         0.0F
      );
      GL11.glEnable(32826);
      GL11.glScalef(-0.5F, -0.5F, 0.5F);
      GL11.glRotatef((player.ticksExisted + partialTicks) / 20.0F * (180.0F / (float)Math.PI) + yaw, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(event.xOffset, event.yOffset, event.zOffset);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      ItemRenderer.renderItemIn2D(
         tessellator, icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(), icon.getIconWidth(), icon.getIconHeight(), 0.0625F
      );
      if (RewardHelper.inPatreonClubClient(player)) {
         GL11.glDepthFunc(514);
         GL11.glDisable(2896);
         MC.getTextureManager().bindTexture(TextureHelper.RES_ITEM_GLINT);
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(768, 1, 1, 0);
         float f7 = 0.76F;
         GL11.glColor4f(r * f7, g * f7, b * f7, 1.0F);
         GL11.glMatrixMode(5890);
         GL11.glPushMatrix();
         float f8 = 0.125F;
         GL11.glScalef(f8, f8, f8);
         float f9 = (float)(Minecraft.getSystemTime() % 3000L) / 3000.0F * 8.0F;
         GL11.glTranslatef(f9, 0.0F, 0.0F);
         GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
         ItemRenderer.renderItemIn2D(tessellator, 0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glScalef(f8, f8, f8);
         f9 = (float)(Minecraft.getSystemTime() % 4873L) / 4873.0F * 8.0F;
         GL11.glTranslatef(-f9, 0.0F, 0.0F);
         GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
         ItemRenderer.renderItemIn2D(tessellator, 0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
         GL11.glDisable(3042);
         GL11.glEnable(2896);
         GL11.glDepthFunc(515);
      }

      GL11.glDisable(32826);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      TextureUtil.func_147945_b();
   }
}
