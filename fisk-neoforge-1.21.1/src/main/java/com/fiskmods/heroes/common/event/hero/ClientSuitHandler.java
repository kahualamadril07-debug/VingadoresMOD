// Port fiel de ClientSuitHandler (1.7.10) — tick cliente do traje + eventos de render.
// NOTA (1.21.1): HeroEffectPipeline (engine JS de efeitos) adiado — push/pop de
// onRenderLivingPre/Post omitidos (NOTA nos metodos); RenderLivingEvent.Specials.Pre/Post
// nao existem no 1.21.1 (o port usa layers — escala dos specials + disguise adiados p/
// layer dedicada, ver NOTAs da F6w no ClientRenderHandler); ramo HeroRendererJS/
// EffectAccess de onRenderEquipment adiado (engine JS).
package com.fiskmods.heroes.common.event.hero;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.pack.js.hero.Phase;
import com.fiskmods.heroes.client.render.Cape;
import com.fiskmods.heroes.client.render.equipment.RenderEquipmentEvent;
import com.fiskmods.heroes.client.render.equipment.TachyonDeviceRenderer;
import com.fiskmods.heroes.client.render.equipment.TachyonPrototypeRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectChest;
import com.fiskmods.heroes.client.render.hero.property.RenderPropTrail;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

public enum ClientSuitHandler {
   INSTANCE;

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
            // fiel: func_71124_b(4 - i) 1.7 (helmet→boots) ≈ slot 3 - i do port (HEAD→FEET)
            HeroIteration armorIter = HeroTracker.getHeroIterFromArmor(entity, 3 - i);
            if (armorIter != null) {
               HeroRenderer.get(armorIter, entity).onClientTick(entity, armorIter, i, phase);
            }
         }
      }

      if (flag && StatusEffect.has(entity, StatEffect.VELOCITY_9)) {
         TrailHandler.tick(
            entity,
            SHResourceHandler.getV9Trail(),
            phase == Phase.START ? TickPhase.START : TickPhase.END,
            Vars.SPEEDING.get(entity)
         );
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

   // NOTA (1.21.1): original fazia HeroEffectPipeline.push() + initialize por slot de
   // armadura — engine JS de efeitos adiado (lote effects/JS); corpo vazio preserva o registro
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onRenderLivingPre(RenderLivingEvent.Pre event) {
   }

   // NOTA (1.21.1): original fazia HeroEffectPipeline.pop() — adiado com o pipeline JS (acima)
   @SubscribeEvent(receiveCanceled = true)
   public void onRenderLivingPost(RenderLivingEvent.Post event) {
   }

   // NOTA (1.21.1): onRenderLivingSpecialsPre/Post originais (escala GL dos specials via
   // push/scale/pop + nametag/cancel do disguise) nao tem evento equivalente no 1.21.1 —
   // o port trata specials via RenderLayer (HeroPlayerLayer F6q) e a supressao do disguise
   // vive nelas (Fase 7a); a escala GL global dos specials e a nametag custom do disguise
   // (SHReflection.renderNametag) exigem mixin em renderNameTag — lote ASM com RenderPlayerHand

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

            // NOTA (1.21.1): ramo HeroRendererJS + EffectAccess (engine JS de efeitos) adiado
         }
      }
   }
}
