package com.fiskmods.fisktag.common.event;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.block.FTBlocks;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.client.render.equipment.RenderEquipmentEvent;
import com.fiskmods.heroes.client.render.equipment.RewardGemRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import com.fiskmods.heroes.common.item.weapon.IScopeWeapon;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.EventPriority;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.event.RenderTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * Port fiel de ClientEventHandlerFT (fisktag 1.7.10): eventos de cliente do fisktag.
 * NOTA (1.21.1): SpectatorHandler (espectador), a sessao de partida (FiskTagSession/
 * ControlPoint/GuiSelectWeapon), as trilhas de granada em partida e a placa de nome
 * customizada (fundo/texto/badge de XP via GL imediato) ficam adiados com o engine de
 * partida/render de cliente FT; o fechamento do tutorial no scroll (HudElementTutorial)
 * idem. O scoping de armas, o scroll de habilidade, o highlight da barreira e os
 * cancelamentos de render/GUI sao fieis.
 */
@OnlyIn(Dist.CLIENT)
public enum ClientEventHandlerFT {
   INSTANCE;

   public static final String SCROLL_ABILITY_FUNC = "fisktagScroll";
   private final Minecraft mc = Minecraft.getInstance();
   private final List<Entity> loadedEntities = new ArrayList<>();

   ClientEventHandlerFT() {
   }

   public IntConsumer onScrollWheel(Hero hero) {
      if (!FTHelper.isGameInProgress(this.mc.level)) {
         return null;
      } else {
         return hero != null && hero.getFuncBoolean(this.mc.player, "fisktagScroll", false) ? i -> {
            int curr = this.mc.player.getInventory().selected;
            curr = (curr + i) % 2;
            if (curr < 0) {
               curr = 1;
            }

            this.mc.player.getInventory().selected = curr;
            // NOTA (1.21.1): HudElementTutorial/TutorialElementAbility adiados com o cliente FT
         } : i -> {};
      }
   }

   // NOTA (1.21.1): SpectatorHandler (isSpectating/applyTransformation) adiado com o espectador FT
   @SubscribeEvent
   public void onRenderTick(RenderTickEvent.Post event) {
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent.Post event) {
      if (!this.mc.isPaused() && this.mc.level != null) {
         // NOTA (1.21.1): SpectatorHandler.update adiado com o espectador FT

         ItemStack stack = this.mc.player.getMainHandItem();
         FiskTagWeapon weapon;
         if (stack != null
            && (weapon = ItemFTWeapon.get(stack)) != null
            && this.mc.screen == null
            && FTHelper.hasNewWeaponControls(this.mc.player, stack)) {
            boolean flag = IScopeWeapon.hasScope(stack) && this.mc.options.keyUse.isDown();
            if (flag && weapon.usesAmmo() && (IReloadableWeapon.getAmmo(stack) <= 0 || Vars.RELOAD_TIMER.get(this.mc.player) > 0.0F)) {
               flag = false;
            }

            Vars.SCOPING.set(this.mc.player, flag).sync();
         }

         // NOTA (1.21.1): bloco da sessao (FiskTagSession/GuiSelectWeapon/ControlPoint/trilhas de
         // granada/clamp de slot do fisktagScroll) adiado com o engine de partida
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onRenderLivingPre(RenderLivingEvent.Pre event) {
      if (this.mc.player != null && event.getEntity() instanceof Player player) {
         if (FTHelper.isGameInProgress(player.level()) && FTHelper.isFiskTagActive(player.level())) {
            FTPlayerData.PlayerState state = FTPlayerData.PlayerState.get(player);
            if (state == FTPlayerData.PlayerState.SPECTATING || !state.isPlaying() && FTPlayerData.PlayerState.get(this.mc.player).isPlaying()) {
               event.setCanceled(true);
            }
         }
      }
   }

   // NOTA (1.21.1): os cancelamentos por partida/espectador (FiskTagSession/SpectatorHandler) e a
   // placa customizada (quad de fundo + texto + badge de experiencia via GL imediato) adiados com
   // a sessao/render de cliente FT; o evento moderno e o RenderNameTagEvent.
   @SubscribeEvent
   public void onRenderLivingSpecialsPre(RenderNameTagEvent event) {
      if (this.mc.player != null && event.getEntity() instanceof Player player && FTHelper.isFiskTagActive(player.level())) {
      }
   }

   @SubscribeEvent
   public void onGuiOpen(ScreenEvent.Opening event) {
      if (event.getNewScreen() instanceof DeathScreen && FTHelper.isFiskTagActive(this.mc.level)) {
         this.mc.player.respawn();
         event.setCanceled(true);
      } else if (event.getNewScreen() instanceof InventoryScreen
         && FTHelper.isFiskTagActive(this.mc.level)
         && !this.mc.player.getAbilities().instabuild) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onDrawBlockHighlight(RenderHighlightEvent.Block event) {
      BlockPos pos = event.getTarget().getBlockPos();
      ItemStack currentItem = this.mc.player.getMainHandItem();
      if (this.mc.level.getBlockState(pos).getBlock() == FTBlocks.barrier
         && (currentItem.isEmpty() || currentItem.getItem() != Item.byBlock(FTBlocks.barrier))) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onRenderEquipment(RenderEquipmentEvent event) {
      if (event.renderer instanceof RewardGemRenderer && FTHelper.isGameInProgress(this.mc.level)) {
         event.setCanceled(true);
      }
   }

   // NOTA (1.21.1): SpectatorHandler.isSpectating adiado com o espectador FT
   @SubscribeEvent
   public void onRenderHand(RenderHandEvent event) {
   }
}
