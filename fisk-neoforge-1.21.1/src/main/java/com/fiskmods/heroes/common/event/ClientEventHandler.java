package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.client.keybinds.KeyBindTranslator;
import com.fiskmods.heroes.client.sound.PositionedSoundSarcastic;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.data.world.SHMapData;
import com.fiskmods.heroes.common.data.world.ShadowDome;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.item.weapon.IScopeWeapon;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/**
 * Port fiel de ClientEventHandler (1.7.10) — núcleo: shadow domes, fila de mensagens do chat,
 * sensibilidade do mouse no scope, tick do SHMapData e tooltip do traje criativo.
 * Hooks adiados (ver notas no corpo): onGuiOpen (GuiScreenReloading nao portada),
 * onInitGuiPost/onDrawScreenPost (botoes de tela — GUI F7; splash sem campo na TitleScreen moderna),
 * onPlaySoundSource/onPlayStreamingSource (sem evento NeoForge equivalente — lote de sons F7),
 * onTextureStitch (sprites — assets F6), ramo criativo do onItemTooltip (telas refeitas F7),
 * onConfigChanged/onDisconnectFromServer (config NeoForge recarrega sozinha).
 * Adaptacao 1.21.1: eventos ClientTickEvent (Pre/Post) e LevelEvent.Load do NeoForge.
 */
@OnlyIn(Dist.CLIENT)
public enum ClientEventHandler {
   INSTANCE;

   private Minecraft mc = Minecraft.getInstance();
   private WeakHashMap<Level, Set<ShadowDome>> shadows = new WeakHashMap<>();
   private List<Component> messageQueue = new ArrayList<>();
   private float prevMouseSensitivity = -1.0F;

   ClientEventHandler() {
   }

   public ShadowDome getShadow(Level world, double x, double y, double z) {
      Set<ShadowDome> set = this.shadows.get(world);
      return set != null ? set.stream().filter(t -> t.contains(x, y, z)).findFirst().orElse(null) : null;
   }

   public void addShadow(Level world, ShadowDome dome) {
      Set<ShadowDome> set = this.shadows.computeIfAbsent(world, k -> new HashSet<>());
      if (set.add(dome)) {
         this.updateRegion(world, dome);
      }
   }

   public void removeShadow(Level world, ShadowDome dome) {
      Set<ShadowDome> set = this.shadows.computeIfAbsent(world, k -> new HashSet<>());
      if (set.remove(dome)) {
         this.updateRegion(world, dome);
      }
   }

   // fiel: marca a regiao para recomputacao de luz/render (original: markBlockRangeForRenderUpdate)
   // 1.21.1: recomputacao completa de luz do dome na fase de render (ShadowDome render hook)
   public void updateRegion(Level world, ShadowDome dome) {
      int x = Mth.floor(dome.xCoord);
      int y = Mth.floor(dome.yCoord);
      int z = Mth.floor(dome.zCoord);
      int r = Mth.ceil(dome.radius);
      world.getLightEngine().checkBlock(new net.minecraft.core.BlockPos(x, y, z));
      // fiel: original marcava a caixa inteira (x±r, y±r, z±r) — varredura completa no lote de render
      if (r > 0) {
         world.getLightEngine().checkBlock(new net.minecraft.core.BlockPos(x - r, y - r, z - r));
         world.getLightEngine().checkBlock(new net.minecraft.core.BlockPos(x + r, y + r, z + r));
      }
   }

   public void clearMessages() {
      this.messageQueue.clear();
   }

   public void addMessage(Component component) {
      this.messageQueue.add(component);
   }

   // fiel: limpa os domes ao carregar o mundo (original: onWorldLoad)
   @SubscribeEvent
   public void onWorldLoad(LevelEvent.Load event) {
      if (event.getLevel() instanceof Level level) {
         Set<ShadowDome> set = this.shadows.get(level);
         if (set != null) {
            set.clear();
         }
      }
   }

   // fiel: onClientTick — scope (sensibilidade), fila de mensagens, tradutor de teclas, SHMapData
   @SubscribeEvent
   public void onClientTick(ClientTickEvent.Post event) {
      boolean flag = true;
      if (this.mc.player != null) {
         if (!this.mc.isPaused()) {
            float f = Vars.SCOPE_TIMER.get(this.mc.player);
            float f1 = Vars.SCOPE_TIMER.getPrev(this.mc.player);
            if (f > 0.0F) {
               if (f1 == 0.0F || this.prevMouseSensitivity == -1.0F) {
                  this.prevMouseSensitivity = (float)this.mc.options.sensitivity().get().doubleValue();
               }

               ItemStack stack = this.mc.player.getMainHandItem();
               IScopeWeapon scope;
               if (!this.mc.options.keyShift.isDown() && stack != null && (scope = IScopeWeapon.get(stack)) != null && scope.canUseScope(stack)) {
                  this.mc.options.sensitivity().set((double)(this.prevMouseSensitivity * (1.0F - scope.getScopeZoom(stack) * 0.7F * f)));
                  flag = false;
               }
            }
         }

         if (!this.messageQueue.isEmpty()) {
            this.messageQueue.forEach(this.mc.player::sendSystemMessage);
            this.messageQueue.clear();
         }

         KeyBindTranslator.translate(this.mc.player);
      }

      if (flag && this.prevMouseSensitivity != -1.0F) {
         this.mc.options.sensitivity().set((double)this.prevMouseSensitivity);
         this.prevMouseSensitivity = -1.0F;
      }
   }

   // fiel: ramo START do tick original — atualiza o SHMapData do mundo do cliente
   @SubscribeEvent
   public void onClientTickPre(ClientTickEvent.Pre event) {
      if (this.mc.player != null && this.mc.level != null && !this.mc.isPaused()) {
         SHMapData.get(this.mc.level).onUpdate(this.mc.level);
      }
   }

   // fiel: onPlaySound original — batfish em placa assinada vira Sarcastic
   // NOTA (1.21.1): o teste de classe exata PositionedSoundRecord do 1.7.10 vira
   // instanceof AbstractSoundInstance + mesma localização (o portão é a placa).
   @SubscribeEvent
   public void onPlaySound(PlaySoundEvent event) {
      SoundInstance sound = event.getSound();
      if (sound instanceof AbstractSoundInstance positioned
         && positioned.getLocation().toString().equals(SHSounds.RANDOM_BATFISH.toString())
         && this.mc.level != null) {
         float pitchMultiplier = TickrateHandler.clientTickrate / 20.0F;
         int x = Mth.floor(positioned.getX());
         int y = Mth.floor(positioned.getY());
         int z = Mth.floor(positioned.getZ());
         BlockEntity tile = this.mc.level.getBlockEntity(new BlockPos(x, y, z));
         if (tile instanceof SignBlockEntity sign) {
            for (int i = 0; i < 4; i++) {
               if (sign.getFrontText().getMessage(i, false).getString().matches("bAtFiSh|BaTfIsH")) {
                  event.setSound(new PositionedSoundSarcastic(
                     positioned.getLocation(),
                     positioned.getVolume(),
                     positioned.getPitch() * pitchMultiplier,
                     positioned.isLooping(),
                     positioned.getDelay(),
                     positioned.getAttenuation(),
                     (float)positioned.getX(),
                     (float)positioned.getY(),
                     (float)positioned.getZ()
                  ));
                  return;
               }
            }
         }
      }
   }
   // fiel: onItemTooltip original (ItemTooltipEvent 1.7) — traje criativo ganha a linha vermelha;
   // NOTA (1.21.1): o ramo da aba criativa (TAB_SUITS + slotField da GuiContainerCreative, linha
   // "tooltip.suit.cycleAlt" com x/y da iteracao) omitido — telas refeitas (GUI F7) e slotField
   // null no SHReflection; o evento vira RenderTooltipEvent.Gather do NeoForge.
   @SubscribeEvent
   public void onItemTooltip(RenderTooltipEvent.Gather event) {
      if (event.getItemStack().getItem() instanceof ItemHeroArmor) {
         if (!ItemHeroArmor.isSurvival(event.getItemStack())) {
            event.getToolTip().add(Component.translatable("tooltip.suit.creative").withStyle(ChatFormatting.RED));
         }
      }
   }

   // fiel: onConfigChanged/onDisconnectFromServer originais omitidos — a config 1.21.1 (ModConfigSpec
   // NeoForge) recarrega sozinha; o SHConfig.load/save manual 1.7 nao tem equivalente nem efeito.
   // fiel: onGuiOpen original omitido — GuiScreenReloading nao portada (tela interna F7).
   // fiel: onInitGuiPost/onDrawScreenPost originais omitidos — botoes custom em telas (GUI F7) e o
   // splash de aniversario via SHReflection.splashTextField (TitleScreen moderna sem o campo).
   // fiel: onPlaySoundSource/onPlayStreamingSource originais omitidos — sem o evento no NeoForge
   // (MovingSoundEvent.setUUID existe p/ o lote de sons F7).
   // fiel: onTextureStitch original omitido — registro de sprites (RewardHelper/IconTextureMap)
   // e dos assets F6 (RegisterTextureAtlasSpriteEvent).

}
