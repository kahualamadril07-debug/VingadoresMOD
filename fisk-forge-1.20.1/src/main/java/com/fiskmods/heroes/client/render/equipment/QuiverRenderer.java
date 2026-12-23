package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.item.ModelQuiver;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.arrow.ArrowRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJson;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectArchery;
import com.fiskmods.heroes.client.render.item.weapon.LiveryRenderer;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.EntityDisplayStandBaseClient;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.quiver.Quiver;
import com.fiskmods.heroes.common.quiver.QuiverHelper;
import java.util.Random;
import com.fiskmods.heroes.client.compat.ModelBiped;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public enum QuiverRenderer implements EquipmentRenderer {
   INSTANCE;

   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/heroes/quiver/quiver.png");

   QuiverRenderer() {
   }

   public boolean test(Player player, HeroIteration iter) {
      ItemStack stack = player.getMainHandItem();
      return QuiverHelper.hasQuiver(player) && (stack == null || stack.getItem() != ModItems.quiver || player instanceof EntityDisplayStandBaseClient);
   }

   @Override
   public float[] getOffset(Player player, HeroIteration iter, ModelBiped model, float partialTicks) {
      return new float[3];
   }

   @Override
   public void render(Player player, HeroIteration iter, ModelBiped model, RenderEquipmentEvent event, float partialTicks) {
      Quiver quiver = Vars.EQUIPPED_QUIVER.get(player);
      TexturePair texture = TexturePair.NULL;
      boolean flag = false;
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, player);
         if (!renderer.shouldRenderDefaultModel(player, iter, true)) {
            model.bipedBody.offsetY -= 256.0F;
            flag = true;
         }

         if (renderer instanceof HeroRendererJson) {
            HeroEffectArchery effect = renderer.getEffect(HeroEffectArchery.class, player);
            if (effect != null) {
               texture = TexturePair.from(renderer, player, effect.textureQuiver);
            }
         } else {
            texture = LiveryRenderer.getLivery(player, renderer, "QUIVER");
         }
      }

      GL11.glDisable(32826);
      ModelBipedMultiLayer.sync(model.bipedBody, ModelQuiver.INSTANCE.body);
      ModelBipedMultiLayer.sync(model.bipedRightArm, ModelQuiver.INSTANCE.rightArm);
      ModelBipedMultiLayer.sync(model.bipedLeftArm, ModelQuiver.INSTANCE.leftArm);
      ModelQuiver.INSTANCE.body.showModel = true;
      ModelQuiver.INSTANCE.body.isHidden = false;
      texture.orElse(TexturePair.of(TEXTURE)).render(ModelQuiver.INSTANCE::render, quiver.isEnchanted());
      ModelQuiver.INSTANCE.body.postRender(0.0625F);
      ModelQuiver.INSTANCE.quiver.postRender(0.0625F);
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      if (flag) {
         model.bipedBody.offsetY += 256.0F;
      }

      Random random = new Random();

      for (int slot = 0; slot < 5; slot++) {
         Pair<ArrowType, Integer> p = quiver.get(slot);
         int amount = p.getValue();
         if (amount > 0) {
            ArrowType type = p.getKey();
            ArrowRenderer r = ArrowRenderer.get(type);
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0075F, 0.0F, -0.022F);

            for (int i = 0; i < amount; i++) {
               GL11.glPushMatrix();

               try {
                  random.setSeed((i + 1) * 1000000000);
                  GL11.glTranslatef((random.nextFloat() - 0.5F) / 20.0F, random.nextFloat() / 10.0F - 0.075F, (random.nextFloat() - 0.5F) / 20.0F);
                  random.setSeed(slot * 100000000);
                  GL11.glTranslatef((random.nextFloat() - 0.5F) / 10.0F, 0.0F, (random.nextFloat() - 0.5F) / 10.0F);
                  float scale = 0.7F;
                  GL11.glScalef(scale, scale, scale);
                  r.render(type.getDummyEntity(player), 0.0, 0.0, 0.0, partialTicks, true);
               } catch (Exception e) {
                  e.printStackTrace();
               }

               GL11.glPopMatrix();
            }

            GL11.glPopMatrix();
         }
      }
   }
}
