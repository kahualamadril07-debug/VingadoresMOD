package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.asm.ASMHooksClient;
import com.fiskmods.heroes.client.FlightMouseManager;
import com.fiskmods.heroes.client.GunEffectManager;
import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.data.type.PlayerPerspective;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.entity.attribute.SHAttributes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import com.fiskmods.heroes.common.entity.player.EntityRenderItemPlayer;
import com.fiskmods.heroes.common.entity.player.EntityBookPlayer;
import com.fiskmods.heroes.client.gui.GuiSuperheroesBook;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.IScopeWeapon;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHHelper;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import com.fiskmods.heroes.client.gui.GuiGameboii;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.gameboii.GameboiiButtons;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/**
 * Port fiel de ClientRenderHandler (1.7.10): FOV, ticks de render, overlays e
 * cancelamento de render de jogadores invisíveis/stealth.
 * Adiados por lote (comportamento fiel preservado quando entrarem):
 * - fakePlayer do livro (GuiSuperheroesBook.fakePlayer) — GUI ausente no port;
 *   o fakePlayer proprio (EntityRenderItemPlayer) tem upkeep fiel no tick;
 * - PlayerPerspective.renderTick (troca de renderer ASM) — lote render/ASM;
 * - troca do headwear (fixHatLayer), pose dual do Pre, supressão de capa e
 *   capa de disfarce (Specials.Pre) — sem equivalente direto 1.21.1, ver NOTAs
 *   nos handlers; flechas cravadas do Specials.Pre em HeroArrowsLayer (Fase 6w);
 * - fog de visão noturna (onFogColors): o state nightVision esta ligado no
 *   ASMHooksClient (F6cx), mas o ViewportEvent.RenderFog do NeoForge 21.1.1
 *   nao expoe a cor do fog — handler entra quando o evento ganhar acessores;
 * - (bloco speedster do FOV + getCurrMotion ligados no lote F6cz;)
 */
public enum ClientRenderHandler {
   INSTANCE;

   public static float renderTick;
   public static float renderTickPartial;
   public static EntityRenderItemPlayer fakePlayer; // fiel: campo original :75
   private float prevGamma = -1.0F;

   ClientRenderHandler() {
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onFOVUpdate(ComputeFovModifierEvent event) {
      Player player = event.getPlayer(); // 1.21.1: modificador de FOV (base vanilla já inclui sprint/voo)
      ItemStack heldItem = player.getMainHandItem();
      float newfov = event.getNewFovModifier();
      // fiel: bloco do speedster original — remove o modifier UUID_SPEEDSTER_MOD, le a
      // velocidade base (sem ele), re-adiciona e escala o FOV; vel = getCurrMotion interpolado.
      // NOTA (1.21.1): no original o ramo do arco (bow) ficava dentro deste if; no port os ramos
      // de bow/scope abaixo seguem incondicionais sobre a base do evento ( adjudicado antes).
      AttributeInstance attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
      ResourceLocation speedsterId = ResourceLocation.fromNamespaceAndPath("fiskheroes", SHAttributes.UUID_SPEEDSTER_MOD.toString());
      AttributeModifier modifier = attr == null ? null : attr.getModifier(speedsterId);
      if (modifier != null) {
         attr.removeModifier(speedsterId);
         double speed = attr.getValue();
         attr.addTransientModifier(modifier);
         newfov = player.getAbilities().flying ? 1.1F : 1.0F;
         newfov = (float)(newfov * ((speed / player.getAbilities().getWalkingSpeed() + 1.0) / 2.0));
         double vel = SHClientUtils.getCurrMotion(player).length();
         double topSpeed = Vars.SPEED.get(player) < 1 ? 1.0 : SpeedsterHelper.getPlayerTopSpeed(player) * 50.0F / 60.0F / 60.0F;
         newfov = (float)(newfov + 0.5 * Math.min(vel / topSpeed, 1.0));
         if (player.getAbilities().getWalkingSpeed() == 0.0F || Float.isNaN(newfov) || Float.isInfinite(newfov)) {
            newfov = 1.0F;
         }
      }

      if (player.isUsingItem() && player.getUseItem().getItem() == Items.BOW) {
         int i = player.getUseItem().getUseDuration(player) - player.getUseItemRemainingTicks();
         float f1 = i / 20.0F;
         if (f1 > 1.0F) {
            f1 = 1.0F;
         } else {
            f1 *= f1;
         }

         newfov *= 1.0F - f1 * 0.15F;
      }

      if (player.isUsingItem() && player.getUseItem().getItem() == ModItems.compoundBow) {
         int i = player.getUseItem().getUseDuration(player) - player.getUseItemRemainingTicks();
         float f1 = i / ArmorAttribute.BOW_DRAWBACK.get(player, 30.0F);
         if (f1 > 1.0F) {
            f1 = 1.0F;
         } else {
            f1 *= f1;
         }

         newfov *= 1.0F - f1 * 0.15F;
      }

      IScopeWeapon scope;
      Minecraft mc = Minecraft.getInstance();
      if (mc.options.getCameraType().isFirstPerson() && heldItem != null && (scope = IScopeWeapon.get(heldItem)).canUseScope(heldItem)) {
         float f = Vars.SCOPE_TIMER.interpolate(player);
         float zoom = scope.getScopeZoom(heldItem) * 0.8F;
         zoom -= 0.1F * Vars.RECOIL.interpolate(player);
         newfov = FiskMath.lerp(
            newfov,
            Mth.clamp(1.0F - 0.9F * zoom, 0.1F, 1.0F),
            f * Math.abs(Mth.sin(player.getXRot() * (float) Math.PI))
         );
      }

      if (SpeedsterHelper.isOnTreadmill(player)) {
         newfov += 0.5F;
      }

      newfov = newfov + Vars.WEB_SWINGING_TIMER.interpolate(player) * 0.5F * (1.0F - Vars.WEB_RAPPEL_TIMER.interpolate(player));
      event.setNewFovModifier(newfov);
   }

   // fiel: onClientTick END — partículas do Quantum Realm e clamp de gamma
   @SubscribeEvent
   public void onClientTickPost(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null && !mc.isPaused()) {
         ASMHooksClient.onClientTick();
         PlayerPerspective.tick(); // fiel: tick original no Phase.END
         if (isQuantumRealm(player)) { // fiel: sem trava de câmera efetiva no original (terceira pessoa < 2)
            Random rand = new Random();
            double spread = 30.0;
            double f = 0.1;
            int i = 20;

            for (int j = 0; j < i; j++) {
               SHParticleType.QUANTUM_PARTICLE.spawn(
                  player.getX() + (rand.nextDouble() * 2.0 - 1.0) * spread,
                  player.getY() + (rand.nextDouble() * 2.0 - 1.0) * spread,
                  player.getZ() + (rand.nextDouble() * 2.0 - 1.0) * spread,
                  (rand.nextDouble() * 2.0 - 1.0) * f,
                  (rand.nextDouble() * 2.0 - 1.0) * f,
                  (rand.nextDouble() * 2.0 - 1.0) * f
               );
            }
         }
      }

      if (mc.level == null || mc.isPaused()) {
         // fiel: field_151451_c (renderDistanceChunks) > 16 sem OptiFine/Angelica → 16;
         // NOTA (1.21.1): sem OptiFine/Angelica no NeoForge 1.21.1 — guarda sempre verdadeira.
         // (o port anterior lia gamma por decode errado — gammaSetting e field_74333_Y.)
         if (mc.options.renderDistance().get() > 16) {
            mc.options.renderDistance().set(16);
         }

         // fiel: field_74350_i (limitFramerate) == 0 → 120
         if (mc.options.framerateLimit().get() == 0) {
            mc.options.framerateLimit().set(120);
         }
      }

      // fiel: GameboiiButtons.update() com gameboiiAnimations e GuiGameboii aberta (lote gameboii F5f)
      if (SHClientConfig.gameboiiAnimations && mc.screen instanceof GuiGameboii) {
         GameboiiButtons.update();
      }

      // fiel: upkeep dos fakePlayers originais (livro primeiro, depois o de item)
      if (GuiSuperheroesBook.fakePlayer != null && GuiSuperheroesBook.fakePlayer.level() == mc.level) {
         GuiSuperheroesBook.fakePlayer.tick();
      } else if (mc.level != null) {
         GuiSuperheroesBook.fakePlayer = new EntityBookPlayer();
      }

      if (fakePlayer != null && fakePlayer.level() == mc.level) {
         fakePlayer.tick();
      } else if (mc.level != null) {
         fakePlayer = new EntityRenderItemPlayer();
      }
   }

   // fiel: onClientTick START — voo por mouse e efeitos de arma por tick
   @SubscribeEvent
   public void onClientTickPre(ClientTickEvent.Pre event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && !mc.isPaused()) {
         FlightMouseManager.update();
         GunEffectManager.update();
         for (Player other : mc.level.players()) {
            SHClientUtils.updatePrevMotion(other);
         }
      }
   }

   // fiel: onRenderPlayerPre original (invisibilidade ponderada + esconder partes do modelo padrao)
   @SubscribeEvent
   public void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
      AbstractClientPlayer player = (AbstractClientPlayer) event.getEntity();
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer me = mc.player;
      if (me == null) {
         return;
      }

      HeroIteration iter = HeroTracker.iter(player);
      if ((!Vars.INVISIBLE.get(player) || !(SHClientUtils.getInvisibility(player, me, iter) <= 0.0F))
         && (!(Vars.SHADOWFORM_TIMER.interpolate(player) >= 1.0F) || SHHelper.canPlayerSeeMartianInvis(me))
         && !StatusEffect.has(player, StatEffect.STEALTH)) {
         if (iter != null) {
            HeroRenderer renderer = HeroRenderer.get(iter, player);
            if (renderer != null && !renderer.shouldRenderDefaultModel(player, iter, true)) {
               // NOTA (1.21.1): os 3 modelos 1.7.10 (field_77108_b/77111_i/77109_a) viram o modelo unico;
               // esconder as partes = pivot y 256 (rotationPointY no original), resetado no Post
               PlayerModel<AbstractClientPlayer> model = event.getRenderer().getModel();
               model.head.y = 256.0F;
               model.hat.y = 256.0F;
               model.body.y = 256.0F;
               model.rightArm.y = 256.0F;
               model.leftArm.y = 256.0F;
               model.rightLeg.y = 256.0F;
               model.leftLeg.y = 256.0F;
            }
         }

         // NOTA (1.21.1): troca do headwear por ModelRendererHatLayer (fixHatLayer) sem equivalente
         // direto — o capacete do heroi e desenhado pelo EquipmentRenderer sobre a hatLayer do traje;
         // NOTA (1.21.1): pose dual-item (aimRight/aimBow do ModelBiped) sem equivalente — o setupAnim
         // sobrescreve as rotacoes; a pose dual vive na camada (SHRenderHooks.renderItemIn3rdPerson)
      } else {
         event.setCanceled(true);
      }
   }

   // fiel: onRenderPlayerPost original (LOWEST) — reseta os pivots escondidos no Pre
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onRenderPlayerPost(RenderPlayerEvent.Post event) {
      // NOTA (1.21.1): modelo unico (ver NOTA no Pre); aimRight/troca de headwear nao tem o que resetar
      PlayerModel<AbstractClientPlayer> model = event.getRenderer().getModel();
      model.head.y = 0.0F;
      model.hat.y = 0.0F;
      model.body.y = 0.0F;
      model.rightArm.y = 0.0F;
      model.leftArm.y = 0.0F;
      model.rightLeg.y = 0.0F;
      model.leftLeg.y = 0.0F;
   }

   // fiel: onRenderBlockOverlay — suprime overlay de bloco/fogo para poderes equivalentes
   @SubscribeEvent
   public void onRenderBlockOverlay(RenderBlockScreenEffectEvent event) { // fiel: RenderBlockOverlayEvent 1.7.10
      Player player = event.getPlayer();
      Hero hero = HeroTracker.get(player);
      if (hero != null) {
         if (event.getOverlayType() == RenderBlockScreenEffectEvent.OverlayType.BLOCK && Vars.INTANGIBLE.get(player) && hero.hasActiveModifier(player, Modifier.INTANGIBILITY)) {
            event.setCanceled(true);
         } else if (event.getOverlayType() == RenderBlockScreenEffectEvent.OverlayType.FIRE && hero.hasActiveModifier(player, Modifier.FIRE_IMMUNITY)) {
            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public void onRenderTick(RenderFrameEvent.Post event) { // fiel: RenderTickEvent 1.7.10
      Minecraft mc = Minecraft.getInstance();
      float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false); // 1.21.1: DeltaTracker
      renderTickPartial = partial;
      if (mc.level != null) {
         renderTick = (float) mc.level.getGameTime() + partial;
      }

      if (mc.level != null) {
         ASMHooksClient.onRenderTick();
         // NOTA (lote perspective): PlayerPerspective.renderTick(mc, scale, renderTick).
         if (this.prevGamma == -1.0F && mc.player != null && isQuantumRealm(mc.player)) {
            this.prevGamma = mc.options.gamma().get().floatValue();
            mc.options.gamma().set(3.0 + this.prevGamma * 2.0);
         } else if (this.prevGamma != -1.0F && (mc.player == null || !isQuantumRealm(mc.player))) {
            mc.options.gamma().set((double) this.prevGamma);
            this.prevGamma = -1.0F;
         }
      }
   }

   // fiel: dimensão do Quantum Realm pelo nome do ResourceKey (registro da dimensão na fase 7)
   private static boolean isQuantumRealm(Player player) {
      return player.level().dimension().location().getPath().contains("quantum");
   }
}
