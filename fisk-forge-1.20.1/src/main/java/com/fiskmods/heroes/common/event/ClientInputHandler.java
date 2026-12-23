package com.fiskmods.heroes.common.event;

import com.fiskmods.fisktag.common.event.ClientEventHandlerFT;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import com.fiskmods.heroes.common.container.InventoryQuiver;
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
import com.fiskmods.heroes.common.network.MessageSwingOffhand;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.compat.FMLCommonHandler;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.InputEvent.KeyInputEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import java.util.Optional;
import java.util.function.IntConsumer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.Action;
import com.fiskmods.heroes.client.compat.input.Keyboard;
import com.fiskmods.heroes.client.compat.input.Mouse;

public enum ClientInputHandler {
   INSTANCE;

   private Minecraft mc = Minecraft.getMinecraft();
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

   @SubscribeEvent
   public void onKeyPress(KeyInputEvent event) {
      if (this.mc.currentScreen == null && !Keyboard.isKeyDown(61)) {
         if (this.pressed == null) {
            this.pressed = new boolean[SHKeyBinds.KEY_MAPPINGS.length];
         }

         for (int i = 0; i < SHKeyBinds.KEY_MAPPINGS.length; i++) {
            if (SHKeyBinds.KEY_MAPPINGS[i].getIsKeyPressed() && !this.pressed[i]) {
               this.pressed[i] = true;
               InteractionType.KEY_PRESS.interact(this.mc.thePlayer, false);
               break;
            }
         }
      }
   }

   @SubscribeEvent
   public void onMouse(MouseEvent event) {
      if (this.mc.currentScreen == null) {
         ItemStack stack = this.mc.thePlayer.getMainHandItem();
         IntConsumer c = null;
         if (stack != null && stack.getItem() instanceof IScrollAction) {
            IScrollAction scrollAction = (IScrollAction)stack.getItem();
            if (scrollAction.hasScrollAction(this.mc.thePlayer, stack)) {
               c = ix -> scrollAction.onScroll(this.mc.thePlayer, stack, ix);
            }
         }

         if (this.currentHero != null && c == null) {
            c = this.currentHero.onScrollWheel(this.mc.thePlayer);
         }

         if (c == null) {
            c = ClientEventHandlerFT.INSTANCE.onScrollWheel(this.currentHero);
         }

         if (c == null) {
            return;
         }

         int i = Mouse.getEventButton();
         KeyMapping.setKeyBindState(i - 100, Mouse.getEventButtonState());
         if (Mouse.getEventButtonState()) {
            KeyMapping.onTick(i - 100);
         }

         long l = Minecraft.getSystemTime() - this.systemTime;
         if ((float)l <= 200.0F * (20.0F / TickrateHandler.clientTickrate)) {
            i = Mouse.getEventDWheel();
            if (i != 0) {
               c.accept(Mth.clamp(i, -1, 1));
            }
         }

         FMLCommonHandler.instance().fireMouseInput();
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onPlayerInteract(PlayerInteractEvent event) {
      Player player = event.entityPlayer;
      if (!Vars.SHIELD.get(player) && !Vars.SHADOWFORM.get(player)) {
         if (event.action == Action.RIGHT_CLICK_BLOCK && (!player.isShiftKeyDown() || player.getMainHandItem() == null) && Vars.SCALE.get(player) <= 0.125F) {
            Block block = player.level.getBlockState(event.x, event.y, event.z);
            if (block instanceof ButtonBlock || block instanceof LeverBlock) {
               event.setCanceled(true);
               return;
            }
         }

         ItemStack stack = player.getMainHandItem();
         if (event.action == Action.RIGHT_CLICK_AIR) {
            if (stack != null
               && stack.getItem() instanceof IDualItem
               && ((IDualItem)stack.getItem()).isDual(stack)
               && ((IDualItem)stack.getItem()).canSwingOffHand(player, stack)) {
               event.setCanceled(true);
               return;
            }
         } else if (event.action == Action.LEFT_CLICK_BLOCK && SHHelper.hasLeftClickKey(player, HeroTracker.get(player))) {
            event.setCanceled(true);
            return;
         }

         if (InteractionType.get(event.action).interact(player, event.x, event.y, event.z, event.face, true)) {
            event.setCanceled(true);
         }
      } else {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent event) {
      Player player = event.player;
      if (event.phase != Phase.START && player.level.isClientSide && player == this.mc.thePlayer) {
         HeroIteration iter = HeroTracker.iter(player);
         ItemStack stack = player.getMainHandItem();
         if (iter == null || !iter.hero.getFuncBoolean(player, "canAim", false)) {
            Vars.AIMING.set(player, false).sync();
         } else if (FTHelper.hasNewWeaponControls(player, stack)) {
            Optional<FiskTagWeapon> weapon = FiskTagWeapon.get(stack);
            boolean flag = !player.isSprinting() || Vars.AIM_SPRINT_COOLDOWN.get(player) != 0;
            if (weapon.map(FiskTagWeapon::usesAmmo).orElse(false) && (IReloadableWeapon.getAmmo(stack) <= 0 || Vars.RELOAD_TIMER.get(player) > 0.0F)) {
               flag = false;
            }

            Vars.AIMING.set(player, flag).sync();
         } else {
            Vars.AIMING.set(player, iter.hero.isKeyPressed(player, "AIM")).sync();
         }

         if (this.prevRightSwingInProgress != player.isSwingInProgress || this.prevLeftSwingInProgress != Vars.IS_SWING_IN_PROGRESS.get(player)) {
            if (IDualItem.test(stack)) {
               IDualItem dualItem = (IDualItem)stack.getItem();
               if (this.prevRightSwingInProgress) {
                  dualItem.onSwingEnd(player, stack, true);
               }

               if (this.prevLeftSwingInProgress) {
                  dualItem.onSwingEnd(player, stack, false);
               }
            }

            this.prevRightSwingInProgress = player.isSwingInProgress;
            this.prevLeftSwingInProgress = Vars.IS_SWING_IN_PROGRESS.get(player);
         }
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END) {
         if (this.mc.currentScreen == null) {
            if (this.timePressed == null) {
               this.timePressed = new int[SHKeyBinds.KEY_MAPPINGS.length];
            }

            if (this.pressed == null) {
               this.pressed = new boolean[SHKeyBinds.KEY_MAPPINGS.length];
            }

            for (int i = 0; i < SHKeyBinds.KEY_MAPPINGS.length; i++) {
               if (!SHKeyBinds.KEY_MAPPINGS[i].getIsKeyPressed()) {
                  if (this.timePressed[i] > 0) {
                     InteractionType.KEY_RELEASE.interact(this.mc.thePlayer, this.timePressed[i], i, false);
                  }

                  this.timePressed[i] = 0;
                  this.pressed[i] = false;
               } else if (++this.timePressed[i] == 10) {
                  InteractionType.KEY_HOLD.interact(this.mc.thePlayer, false);
               }
            }
         }

         if (this.mc.thePlayer == null) {
            blockKeyPresses = false;
            this.currentHero = null;
         } else {
            this.currentHero = HeroTracker.get(this.mc.thePlayer);
            blockKeyPresses = this.currentHero != null && StatusEffect.has(this.mc.thePlayer, StatEffect.TUTRIDIUM_POISON);
            if (this.mc.theWorld != null && !this.mc.isGamePaused()) {
               Vars.EQUIPPED_TACHYON_DEVICE_SLOT.set(this.mc.thePlayer, SpeedsterHelper.locateEquippedTachyonDevice(this.mc.thePlayer)).sync();
               Vars.EQUIPPED_QUIVER_SLOT.set(this.mc.thePlayer, InventoryQuiver.FACTORY.locate(this.mc.thePlayer)).sync();
               if (Modifier.PROPELLED_FLIGHT.test(this.mc.thePlayer)) {
                  Vars.FLIGHT_ANIMATION
                     .set(
                        this.mc.thePlayer,
                        (byte)(
                           !this.mc.thePlayer.onGround && !this.mc.thePlayer.getAbilities.flying
                              ? (this.mc.thePlayer.zza < 0.0F ? -1 : 1)
                              : 0
                        )
                     )
                     .sync();
               }
            }
         }

         this.systemTime = Minecraft.getSystemTime();
      } else if (this.mc.thePlayer != null && this.mc.theWorld != null && !this.mc.isGamePaused()) {
         ItemStack stack = this.mc.thePlayer.getMainHandItem();
         if (stack != null
            && stack.getItem() instanceof IDualItem
            && ((IDualItem)stack.getItem()).isDual(stack)
            && ((IDualItem)stack.getItem()).canSwingOffHand(this.mc.thePlayer, stack)) {
            if (!this.mc.gameSettings.keyBindUseItem.getIsKeyPressed()) {
               this.rightClickPressed = false;
            } else if (!this.rightClickPressed) {
               if (this.mc.objectMouseOver == null || !(this.mc.objectMouseOver.entityHit instanceof HangingEntity)) {
                  SHHelper.swingOffhandItem(this.mc.thePlayer);
                  SHNetworkManager.wrapper.sendToServer(new MessageSwingOffhand(this.mc.thePlayer));
                  if (this.mc.objectMouseOver != null && this.mc.objectMouseOver.typeOfHit == MovingObjectType.ENTITY) {
                     this.mc.playerController.attackEntity(this.mc.thePlayer, this.mc.objectMouseOver.entityHit);
                  }
               }

               this.rightClickPressed = true;
            }
         }

         if (!this.mc.gameSettings.keyBindAttack.getIsKeyPressed()) {
            this.leftClickPressed = false;
         } else if (!this.leftClickPressed) {
            float f = this.mc.playerController.getBlockReachDistance();
            float reach = SHHelper.getReachDistance(this.mc.thePlayer, f);
            if (reach - f > 0.0F) {
               MovingObjectPosition mop = FiskHeroes.proxy.getMouseOver(ClientRenderHandler.renderTick, reach);
               if (mop != null && mop.typeOfHit == MovingObjectType.ENTITY) {
                  Entity target = mop.entityHit;
                  if (target instanceof LivingEntity
                     && target != this.mc.thePlayer
                     && this.mc.thePlayer.getDistanceToEntity(target) > f
                     && target.hurtResistantTime != ((LivingEntity)target).maxHurtResistantTime) {
                     this.mc.playerController.attackEntity(this.mc.thePlayer, target);
                  }
               }
            }

            this.leftClickPressed = true;
         }
      }
   }
}
