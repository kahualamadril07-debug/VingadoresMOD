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
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public enum QuiverRenderer implements EquipmentRenderer {
   INSTANCE;

   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/heroes/quiver/quiver.png");

   QuiverRenderer() {
   }

   public boolean test(EntityPlayer player, HeroIteration iter) {
      ItemStack stack = player.func_70694_bm();
      return QuiverHelper.hasQuiver(player) && (stack == null || stack.func_77973_b() != ModItems.quiver || player instanceof EntityDisplayStandBaseClient);
   }

   @Override
   public float[] getOffset(EntityPlayer player, HeroIteration iter, ModelBiped model, float partialTicks) {
      return new float[3];
   }

   @Override
   public void render(EntityPlayer player, HeroIteration iter, ModelBiped model, RenderEquipmentEvent event, float partialTicks) {
      Quiver quiver = Vars.EQUIPPED_QUIVER.get(player);
      TexturePair texture = TexturePair.NULL;
      boolean flag = false;
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, player);
         if (!renderer.shouldRenderDefaultModel(player, iter, true)) {
            model.field_78115_e.field_82908_p -= 256.0F;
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
      ModelBipedMultiLayer.sync(model.field_78115_e, ModelQuiver.INSTANCE.body);
      ModelBipedMultiLayer.sync(model.field_78112_f, ModelQuiver.INSTANCE.rightArm);
      ModelBipedMultiLayer.sync(model.field_78113_g, ModelQuiver.INSTANCE.leftArm);
      ModelQuiver.INSTANCE.body.field_78806_j = true;
      ModelQuiver.INSTANCE.body.field_78807_k = false;
      texture.orElse(TexturePair.of(TEXTURE)).render(ModelQuiver.INSTANCE::render, quiver.isEnchanted());
      ModelQuiver.INSTANCE.body.func_78794_c(0.0625F);
      ModelQuiver.INSTANCE.quiver.func_78794_c(0.0625F);
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      if (flag) {
         model.field_78115_e.field_82908_p += 256.0F;
      }

      Random rand = new Random();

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
                  rand.setSeed((i + 1) * 1000000000);
                  GL11.glTranslatef((rand.nextFloat() - 0.5F) / 20.0F, rand.nextFloat() / 10.0F - 0.075F, (rand.nextFloat() - 0.5F) / 20.0F);
                  rand.setSeed(slot * 100000000);
                  GL11.glTranslatef((rand.nextFloat() - 0.5F) / 10.0F, 0.0F, (rand.nextFloat() - 0.5F) / 10.0F);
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
