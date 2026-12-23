package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectChest;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.RewardHelper;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.ItemRenderer;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.TextureMap;
import com.fiskmods.heroes.client.compat.TextureUtil;
import net.minecraft.world.entity.player.Player;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.client.compat.GL11;

public enum ConquestBadgeRenderer implements EquipmentRenderer {
   INSTANCE;

   ConquestBadgeRenderer() {
   }

   public boolean test(Player player, HeroIteration iter) {
      return !player.isInvisibleToPlayer(MC.thePlayer) && RewardHelper.hasConquestRanking(player);
   }

   @Override
   public float[] getOffset(Player player, HeroIteration iter, HumanoidModel model, float partialTicks) {
      Hero hero = HeroTracker.getHeroFromArmor(player, 2);
      float f = 0.0F;
      if (hero != null) {
         if (!hero.hasEnabledModifier(player, Modifier.SHAPE_SHIFTING) || Vars.DISGUISE.get(player) == null) {
            f = 0.0375F;
         }
      } else if (player.getCurrentArmor(2) != null) {
         f = 0.0625F;
      }

      return new float[]{0.125F, 0.125F, -0.125F - f};
   }

   @Override
   public void render(Player player, HeroIteration iter, HumanoidModel model, RenderEquipmentEvent event, float partialTicks) {
      MC.getTextureManager().bindTexture(TextureMap.locationItemsTexture);
      TextureUtil.func_152777_a(false, false, 1.0F);
      GL11.glEnable(32826);
      model.bipedBody.postRender(0.0625F);
      float scale = 0.125F;
      float maxWidth = 4.0F;
      float y = event.yOffset;
      iter = HeroTracker.getHeroIterFromArmor(event.player, 2);
      HeroRenderer renderer = HeroRenderer.get(iter, event.player);
      Tessellator tessellator = Tessellator.instance;
      float extrude = 0.0F;
      float yOffset = 0.0F;
      float z = event.zOffset;
      if (renderer != null && iter != null) {
         HeroEffectChest effect = renderer.getEffect(HeroEffectChest.class, player);
         if (effect != null) {
            extrude = effect.getExtrude() / 16.0F;
            yOffset = effect.getYOffset() / 16.0F;
            z -= 0.03F * extrude;
         }
      }

      for (RewardHelper.Ranking ranking : RewardHelper.Ranking.values()) {
         IIcon icon = RewardHelper.conquestIcons[ranking.ordinal()];
         if (icon == null) {
            icon = ((TextureMap)MC.getTextureManager().getTexture(TextureMap.locationItemsTexture)).getAtlasSprite("missingno");
         }

         int num = RewardHelper.getConquestRanking(player, ranking) * 1;
         if (num > 0) {
            int o = ranking.ordinal();
            float w = (16.0F - o * o * 1.5F) * 0.125F;
            float h = (9 - o) * 0.125F / 16.0F;
            int maxRow = Math.max(Mth.floor_float(4.0F / w), 1);

            while (num > 0) {
               int qty = Math.min(num, maxRow);
               float width = w * qty;
               float z1 = z;
               if (y >= yOffset && y <= yOffset + 0.40625) {
                  z1 -= Mth.sin((float)((y - yOffset) * Math.PI * 16.0 / 6.5)) * extrude;
               }

               for (int i = 0; i < qty; i++) {
                  float x = event.xOffset + (w * i - (width - w) / 2.0F - 1.0F) / 16.0F;
                  GL11.glPushMatrix();
                  GL11.glTranslatef(x, y, z1);
                  GL11.glScalef(-0.125F, -0.125F, 0.125F);
                  GL11.glTranslatef(-1.0F, -0.5F, 0.0F);
                  GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                  ItemRenderer.renderItemIn2D(
                     tessellator,
                     icon.getMaxU(),
                     icon.getMinV(),
                     icon.getMinU(),
                     icon.getMaxV(),
                     icon.getIconWidth(),
                     icon.getIconHeight(),
                     0.0625F
                  );
                  GL11.glPopMatrix();
               }

               num -= maxRow;
               y += h;
            }
         }
      }

      GL11.glDisable(32826);
      TextureUtil.func_147945_b();
   }
}
