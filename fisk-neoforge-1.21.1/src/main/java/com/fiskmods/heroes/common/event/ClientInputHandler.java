package com.fiskmods.heroes.common.event;

import com.fiskmods.fisktag.common.event.ClientEventHandlerFT;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.interaction.InteractionType;
import com.fiskmods.heroes.common.item.IScrollAction;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import com.fiskmods.heroes.util.SHHelper;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Port fiel de ClientInputHandler (1.7.10) — 298 linhas originais: teclas do mod, scroll,
 * clique extra (offhand/longe), mira (AIM) e fim de swing das armas duel.
 * Adaptacoes 1.21.1: polling de teclas no tick (KeyInputEvent nao existe), eventos
 * MouseButton.Pre/MouseScrollingEvent do NeoForge (Mouse LWJGL2 nao existe), ClientTickEvent
 * Pre/Post no lugar de Phase.START/END, PlayerInteractEvent.RightClickBlock/RightClickItem/
 * LeftClickBlock. Hooks: ClientEventHandlerFT (fase 5), MessageSwingOffhand/rede (fase 7),
 * InventoryQuiver.locate (lote origem/quiver).
 */
@OnlyIn(Dist.CLIENT)
public enum ClientInputHandler {
   INSTANCE;

   private Minecraft mc = Minecraft.getInstance();
   public static boolean blockKeyPresses;
   private Hero currentHero;
   private long systemTime;
   private boolean prevRightSwingInProgress;
   private boolean prevLeftSwingInProgress;
   private boolean rightClickPressed;
   private boolean leftClickPressed;
   private boolean[] pressed;
   private int[] timePressed;

   ClientInputHandler() {
   }

   public Hero getCurrentHero() {
      return this.currentHero;
   }

   // fiel: logistica do consumidor de scroll (item com scroll ou heroi equipado)
   private IntConsumer scrollConsumer() {
      if (this.mc.player == null) {
         return null;
      }

      ItemStack stack = this.mc.player.getMainHandItem();
      IntConsumer c = null;
      if (!stack.isEmpty() && stack.getItem() instanceof IScrollAction scrollAction) {
         if (scrollAction.hasScrollAction(this.mc.player, stack)) {
            c = ix -> scrollAction.onScroll(this.mc.player, stack, ix);
         }
      }

      if (this.currentHero != null && c == null) {
         c = this.currentHero.onScrollWheel(this.mc.player);
      }

      if (c == null) {
         c = ClientEventHandlerFT.INSTANCE.onScrollWheel(this.currentHero);
      }

      return c;
   }

   // fiel: botoes do mouse viram keybinds (original: KeyBinding.setKeyBindState/onTick) quando ha scroll action
   @SubscribeEvent
   public void onMouseButton(InputEvent.MouseButton.Pre event) {
      if (this.mc.screen == null && this.scrollConsumer() != null) {
         int button = event.getButton();
         // adaptacao 1.21.1: KeyMapping.setKeyBindState nao existe — o estado e mantido pelo handler GLFW; aqui so o clique
         if (event.getAction() == 1) {
            net.minecraft.client.KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.Type.MOUSE.getOrCreate(button));
         }

         event.setCanceled(true);
      }
   }

   // fiel: dWheel com throttle de 200ms*(20/tickrate), clamp -1..1 (original: onMouse)
   @SubscribeEvent
   public void onMouseScrolling(InputEvent.MouseScrollingEvent event) {
      if (this.mc.screen == null) {
         IntConsumer c = this.scrollConsumer();
         if (c == null) {
            return;
         }

         long l = net.minecraft.Util.getMillis() - this.systemTime;
         if ((float)l <= 200.0F * (20.0F / TickrateHandler.clientTickrate)) {
            double i = event.getScrollDeltaY();
            if (i != 0) {
               // fiel: clamp(dWheel, -1, 1) — LWJGL2 dava ±120; 1.21.1 da ±1/float
               c.accept(i > 0 ? 1 : -1);
            }
         }

         event.setCanceled(true);
      }
   }

   // fiel: onPlayerInteract — botoes/alavancas, offhand duel, tecla de clique esquerdo, interacoes
   @SubscribeEvent
   public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
      Player player = event.getEntity();
      if (this.handleInteractGuard(player)) {
         event.setCanceled(true);
         return;
      }

      if (!player.isShiftKeyDown() && (player.getMainHandItem().isEmpty()) && Vars.SCALE.get(player) <= 0.125F) {
         var state = player.level().getBlockState(event.getPos());
         if (state.getBlock() instanceof ButtonBlock || state.getBlock() instanceof LeverBlock) {
            event.setCanceled(true);
            return;
         }
      }

      if (InteractionType.get(InteractionType.Action.RIGHT_CLICK_BLOCK).interact(player, event.getPos().getX(), event.getPos().getY(), event.getPos().getZ(), event.getFace().get3DDataValue(), true)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
      Player player = event.getEntity();
      if (this.handleInteractGuard(player)) {
         event.setCanceled(true);
         return;
      }

      ItemStack stack = player.getMainHandItem();
      if (event.getHand() == InteractionHand.MAIN_HAND
         && !stack.isEmpty()
         && stack.getItem() instanceof IDualItem dual
         && dual.isDual(stack)
         && dual.canSwingOffHand(player, stack)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
      Player player = event.getEntity();
      if (this.handleInteractGuard(player)) {
         event.setCanceled(true);
         return;
      }

      if (SHHelper.hasLeftClickKey(player, HeroTracker.get(player))) {
         event.setCanceled(true);
         return;
      }

      if (InteractionType.get(InteractionType.Action.LEFT_CLICK_BLOCK).interact(player, event.getPos().getX(), event.getPos().getY(), event.getPos().getZ(), event.getFace().get3DDataValue(), true)) {
         event.setCanceled(true);
      }
   }

   // fiel: escudo/shadowform cancela toda interacao (ramo else do original)
   private boolean handleInteractGuard(Player player) {
      return Vars.SHIELD.get(player) || Vars.SHADOWFORM.get(player);
   }

   // fiel: onPlayerTick — mira (AIM) + fim de swing das armas duel
   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof Player player && player == this.mc.player && player.level().isClientSide()) {
         HeroIteration iter = HeroTracker.iter(player);
         ItemStack stack = player.getMainHandItem();
         if (iter == null || !iter.hero.getFuncBoolean(player, "canAim", false)) {
            Vars.AIMING.set(player, false).sync();
         } else if (FTHelper.hasNewWeaponControls(player, stack)) {
            FiskTagWeapon weapon = com.fiskmods.fisktag.common.item.ItemFTWeapon.get(stack);
            boolean flag = !player.isSprinting() || Vars.AIM_SPRINT_COOLDOWN.get(player) != 0;
            if (weapon != null && weapon.usesAmmo() && (IReloadableWeapon.getAmmo(stack) <= 0 || Vars.RELOAD_TIMER.get(player) > 0.0F)) {
               flag = false;
            }

            Vars.AIMING.set(player, flag).sync();
         } else {
            Vars.AIMING.set(player, iter.hero.isKeyPressed(player, "AIM")).sync();
         }

         // adaptacao 1.21.1: sem getSwingingArm() — swing principal aproximado pelo swing do jogador
         boolean rightSwing = player.swinging;
         boolean leftSwing = Vars.IS_SWING_IN_PROGRESS.get(player);
         if (this.prevRightSwingInProgress != rightSwing || this.prevLeftSwingInProgress != leftSwing) {
            if (IDualItem.test(stack)) {
               IDualItem dualItem = (IDualItem)stack.getItem();
               if (this.prevRightSwingInProgress) {
                  dualItem.onSwingEnd(player, stack, true);
               }

               if (this.prevLeftSwingInProgress) {
                  dualItem.onSwingEnd(player, stack, false);
               }
            }

            this.prevRightSwingInProgress = rightSwing;
            this.prevLeftSwingInProgress = leftSwing;
         }
      }
   }

   // fiel: ramo START do tick original — clique direito offhand (duel) e alcance do clique esquerdo
   @SubscribeEvent
   public void onClientTickPre(ClientTickEvent.Pre event) {
      if (this.mc.player != null && this.mc.level != null && !this.mc.isPaused()) {
         ItemStack stack = this.mc.player.getMainHandItem();
         if (!stack.isEmpty()
            && stack.getItem() instanceof IDualItem dual
            && dual.isDual(stack)
            && dual.canSwingOffHand(this.mc.player, stack)) {
            if (!this.mc.options.keyUse.isDown()) {
               this.rightClickPressed = false;
            } else if (!this.rightClickPressed) {
               if (this.mc.crosshairPickEntity == null) {
                  SHHelper.swingOffhandItem(this.mc.player);
                  com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToServer(new com.fiskmods.heroes.common.network.MessageSwingOffhand(this.mc.player));
                  if (this.mc.hitResult instanceof EntityHitResult ehr && this.mc.gameMode != null) {
                     this.mc.gameMode.attack(this.mc.player, ehr.getEntity());
                  }
               }

               this.rightClickPressed = true;
            }
         }

         if (!this.mc.options.keyAttack.isDown()) {
            this.leftClickPressed = false;
         } else if (!this.leftClickPressed) {
            // fiel: alcance do controller (original: getBlockReachDistance — criativo 5, sobrevivencia 4.5)
            float f = this.mc.player.getAbilities().instabuild ? 5.0F : 4.5F;
            float reach = SHHelper.getReachDistance(this.mc.player, f);
            if (reach - f > 0.0F) {
               HitResult mop = FiskHeroes.proxy.getMouseOver(ClientRenderHandler.renderTick, reach);
               if (mop instanceof EntityHitResult ehr) {
                  var target = ehr.getEntity();
                  if (target instanceof LivingEntity living
                     && target != this.mc.player
                     && this.mc.player.distanceTo(target) > f
                     && target.yo != target.getY()) {
                     if (this.mc.gameMode != null) {
                        this.mc.gameMode.attack(this.mc.player, target);
                     }
                  }
               }
            }

            this.leftClickPressed = true;
         }
      }
   }

   // fiel: ramo END do tick original — press/release/hold das teclas, shadowform, slots equipados
   @SubscribeEvent
   public void onClientTick(ClientTickEvent.Post event) {
      if (this.mc.screen == null && !f3Down()) {
         if (this.timePressed == null) {
            this.timePressed = new int[SHKeyBinds.KEY_MAPPINGS.length];
         }

         if (this.pressed == null) {
            this.pressed = new boolean[SHKeyBinds.KEY_MAPPINGS.length];
         }

         for (int i = 0; i < SHKeyBinds.KEY_MAPPINGS.length; i++) {
            var key = SHKeyBinds.KEY_MAPPINGS[i];
            if (key == null) {
               continue;
            }

            if (!key.isDown()) {
               if (this.timePressed[i] > 0) {
                  InteractionType.KEY_RELEASE.interact(this.mc.player, this.timePressed[i], i, false);
               }

               this.timePressed[i] = 0;
               this.pressed[i] = false;
            } else {
               if (!this.pressed[i]) {
                  this.pressed[i] = true;
                  InteractionType.KEY_PRESS.interact(this.mc.player, false);
               }

               if (++this.timePressed[i] == 10) {
                  InteractionType.KEY_HOLD.interact(this.mc.player, false);
               }
            }
         }
      }

      if (this.mc.player == null) {
         blockKeyPresses = false;
         this.currentHero = null;
      } else {
         this.currentHero = HeroTracker.get(this.mc.player);
         blockKeyPresses = this.currentHero != null && StatusEffect.has(this.mc.player, StatEffect.TUTRIDIUM_POISON);
         if (this.mc.level != null && !this.mc.isPaused()) {
            Vars.EQUIPPED_TACHYON_DEVICE_SLOT.set(this.mc.player, SpeedsterHelper.locateEquippedTachyonDevice(this.mc.player)).sync();
            // fiel: Vars.EQUIPPED_QUIVER_SLOT = InventoryQuiver.FACTORY.locate(player) — lote quiver/origem
            if (Modifier.PROPELLED_FLIGHT.test(this.mc.player)) {
               Vars.FLIGHT_ANIMATION
                  .set(
                     this.mc.player,
                     (byte)(
                        !this.mc.player.onGround() && !this.mc.player.getAbilities().flying
                           ? (this.mc.player.getDeltaMovement().y < 0.0 ? -1 : 1)
                           : 0
                     )
                  )
                  .sync();
            }
         }
      }

      this.systemTime = net.minecraft.Util.getMillis();
   }

   // fiel: original suprimia presses com F3 (Keyboard.isKeyDown(61) LWJGL2 = F3)
   private boolean f3Down() {
      return com.mojang.blaze3d.platform.InputConstants.isKeyDown(this.mc.getWindow().getWindow(), 292);
   }
}
