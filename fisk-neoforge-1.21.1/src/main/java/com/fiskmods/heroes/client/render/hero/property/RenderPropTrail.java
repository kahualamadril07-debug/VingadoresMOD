// Port fiel do original 1.7.10 (Fase 6g, substitui o stub da F4) - rastro do velocista (Esteira + TrailHandler).
// NOTA (1.21.1): Phase local (pack/js/hero) converte p/ o TickPhase do nucleo
// no TrailHandler.tick; EntityPlayer vira Player.
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.Phase;
import com.fiskmods.heroes.client.pack.js.hero.TrailHolder;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.mapper.Accessor;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class RenderPropTrail extends HeroRenderProp {
   private TrailHolder trailHolder;

   public RenderPropTrail() {
   }

   @Accessor.ParamNames("trail")
   @Accessor.ParamDescs("The trail resource object")
   @Accessor.Desc("Sets the trail to render when moving.")
   public HeroRenderProp setTrail(TrailHolder obj) {
      this.trailHolder = obj;
      return this;
   }

   JsonTrail getTrail() {
      return this.trailHolder != null ? HolderAccess.get(this.trailHolder) : SHResourceHandler.getV9Trail();
   }

   @Override
   void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      if (this.trailHolder != null && (slot < 0 || slot == iter.hero.getCorePieceOfSet())) {
         if (phase == Phase.END && entity instanceof Player && SpeedsterHelper.isOnTreadmill((Player)entity)) {
            float f = Math.min(Vars.TREADMILL_LIMB_FACTOR.get(entity), 1.0F);
            Vec3 color = this.getTrail().getTrailLightning().getVecColor(entity);

            for (float f1 = 0.2F; f1 < f; f1 += 0.2F) {
               if (Math.random() < 0.4) {
                  SHRenderHooks.doLightningAura(entity, color, 8, 1.0F, 0.1F);
               }
            }
         }

         TrailHandler.tick(entity, this.getTrail(), phase == Phase.END ? TickPhase.END : TickPhase.START, this.isActive(entity));
      }
   }

   public static class Effect extends AbstractHeroEffectProp<RenderPropTrail> {

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropTrail();
      }

      @Override
      public void read(JsonReader in, String name, JsonToken next) throws IOException {
         if (name.equals("type") && next == JsonToken.STRING) {
            this.prop.trailHolder = new TrailHolder(in.nextString());
         } else {
            in.skipValue();
         }
      }

      @Override
      public void load(JsonHeroRenderer json, ResourceManager manager, TextureManager textureManager) throws IOException {
         super.load(json, manager, textureManager);
         if (this.prop.trailHolder != null) {
            HolderAccess.load(this.prop.trailHolder, manager);
         }
      }
   }
}
