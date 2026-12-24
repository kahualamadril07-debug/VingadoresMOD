package com.fiskmods.heroes.common.event.hero;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.render.Cape;
import com.fiskmods.heroes.client.render.equipment.RenderEquipmentEvent;
import com.fiskmods.heroes.client.render.equipment.TachyonDeviceRenderer;
import com.fiskmods.heroes.client.render.equipment.TachyonPrototypeRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectChest;
import com.fiskmods.heroes.client.render.hero.effect.js.EffectAccess;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectPipeline;
import com.fiskmods.heroes.client.render.hero.property.RenderPropTrail;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.compat.EventPriority;
import com.fiskmods.heroes.common.compat.SubscribeEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Render;
import com.fiskmods.heroes.client.compat.RenderManager;
import com.fiskmods.heroes.client.compat.RenderPlayer;
import com.fiskmods.heroes.client.compat.RenderLiving;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.client.compat.event.RenderLivingEvent.Post;
import com.fiskmods.heroes.client.compat.event.RenderLivingEvent.Pre;
import com.fiskmods.heroes.client.compat.GL11;

public enum ClientSuitHandler {
   INSTANCE;

   private final Minecraft mc = Minecraft.getInstance();

   ClientSuitHandler() {
   }

   public static void tick(LivingEntity entity, HeroIteration iter, Phase phase) {
      boolean flag = true;
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, entity);
         renderer.onClientTick(entity, iter, -1, phase);
         if (phase == Phase.START) {
            flag = renderer.getProp(RenderPropTrail.class, entity) == null;
         }
      } else {
         for (int i = 0; i < 4; i++) {
            ItemStack stack = entity.getItemBySlot(4 - i);
            if ((iter = HeroTracker.getHeroIterFromArmor(stack)) != null) {
               HeroRenderer.get(iter, entity).onClientTick(entity, iter, i, phase);
            }
         }
      }

      if (flag && StatusEffect.has(entity, StatEffect.VELOCITY_9)) {
         TrailHandler.tick(entity, SHResourceHandler.getV9Trail(), phase, Vars.SPEEDING.get(entity));
      }

      if (phase == Phase.START) {
         Cape cape = Cape.CAPES.get(entity.getUUID());
         if (cape != null) {
            if (!cape.wasUpdated) {
               Cape.CAPES.remove(entity.getUUID());
            }

            cape.wasUpdated = false;
         }

         TrailHandler.tickLightning(entity);
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onRenderLivingPre(Pre event) {
      HeroEffectPipeline.State state = HeroEffectPipeline.push();

      for (int i = 0; i < 4; i++) {
         ItemStack stack = event.entity.getItemBySlot(4 - i);
         HeroIteration iter;
         if ((iter = HeroTracker.getHeroIterFromArmor(stack)) != null) {
            state.initialize(event.entity, HeroRenderer.get(iter, event.entity), i, false);
         }
      }
   }

   @SubscribeEvent(receiveCanceled = true)
   public void onRenderLivingPost(Post event) {
      HeroEffectPipeline.pop();
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onRenderLivingSpecialsPre(com.fiskmods.heroes.client.compat.event.RenderLivingEvent.Specials.Pre event) {
      if (DisplayEntity.isInanimate(event.entity)) {
         event.setCanceled(true);
      } else {
         float scale = Vars.SCALE.interpolate(event.entity);
         GL11.glPushMatrix();
         if (scale != 1.0F) {
            float f = event.entity.height;
            GL11.glTranslatef((float)event.x, (float)event.y + f, (float)event.z);
            GL11.glScalef(scale, scale, scale);
            GL11.glTranslatef(-((float)event.x), -((float)event.y) - f, -((float)event.z));
         }

         if (event.entity instanceof Player) {
            Player player = (Player)event.entity;
            String disguise = Vars.DISGUISE.get(player);
            if (disguise != null) {
               Render rend = RenderManager.instance.getEntityRenderObject(player);
               GL11.glAlphaFunc(516, 0.1F);
               if (rend instanceof RenderPlayer
                  && Minecraft.isGuiEnabled()
                  && player.riddenByEntity == null
                  && !player.isInvisibleToPlayer(this.mc.player)
                  && SHClientUtils.getInvisibility(player, this.mc.player, HeroTracker.iter(player)) > 0.2F) {
                  double dist = player.distanceToSqr(this.mc.player);
                  float range = player.isShiftKeyDown() ? RendererLivingEntity.NAME_TAG_RANGE_SNEAK : RendererLivingEntity.NAME_TAG_RANGE;
                  if (dist < range * range) {
                     boolean flag = SHHelper.canPlayerSeeMartianInvis(this.mc.player);
                     double yOffset = player == this.mc.player ? -1.62F * (player.height / 1.8F - 1.0F) : 0.0;
                     float f = 0.02666667F;
                     if (player == this.mc.player) {
                        dist += 100.0;
                     }

                     if (flag) {
                        disguise = EnumChatFormatting.GRAY + disguise;
                     }

                     SHReflection.renderNametag((RenderPlayer)rend, player, event.x, event.y + yOffset, event.z, disguise, f, dist);
                     if (flag) {
                        float f1 = rend.getFontRendererFromRenderManager().FONT_HEIGHT * 1.15F * f;
                        if (dist < 100.0 && player.getWorldScoreboard().getObjectiveInDisplaySlot(2) != null) {
                           f1 *= 2.0F;
                        }

                        dist += 100.0;
                        yOffset += f1;
                        SHReflection.renderNametag(
                           (RenderPlayer)rend, player, event.x, event.y + yOffset, event.z, player.getFormattedCommandSenderName().getFormattedText(), f, dist
                        );
                     }
                  }
               }

               event.setCanceled(true);
               GL11.glPopMatrix();
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
   public void onRenderLivingSpecialsPost(com.fiskmods.heroes.client.compat.event.RenderLivingEvent.Specials.Post event) {
      GL11.glPopMatrix();
   }

   @SubscribeEvent
   public void onRenderEquipment(RenderEquipmentEvent event) {
      if (event.renderer == TachyonDeviceRenderer.INSTANCE || event.renderer == TachyonPrototypeRenderer.INSTANCE) {
         HeroIteration iter = HeroTracker.getHeroIterFromArmor(event.player, 2);
         HeroRenderer renderer = HeroRenderer.get(iter, event.player);
         if (renderer != null && iter != null) {
            HeroEffectChest effect = renderer.getEffect(HeroEffectChest.class, event.player);
            if (effect != null) {
               event.zOffset = event.zOffset - effect.getExtrude() / 16.0F * 0.25F;
               event.yOffset = event.yOffset + (effect.getYOffset() - 1.0F) / 16.0F;
            }

            if (renderer instanceof HeroRendererJS) {
               com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectChest chest = ((HeroRendererJS)renderer)
                  .getEffect(com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectChest.class);
               if (chest != null) {
                  event.zOffset = event.zOffset - EffectAccess.getExtrude(chest) / 16.0F * 0.25F;
                  event.yOffset = event.yOffset + (EffectAccess.getYOffset(chest) - 1.0F) / 16.0F;
               }
            }
         }
      }
   }
}
