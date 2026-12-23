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
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent.KeyInputEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;
import java.util.Optional;
import java.util.function.IntConsumer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockLever;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.Action;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public enum ClientInputHandler {
   INSTANCE;

   private Minecraft mc = Minecraft.func_71410_x();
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
      if (this.mc.field_71462_r == null && !Keyboard.isKeyDown(61)) {
         if (this.pressed == null) {
            this.pressed = new boolean[SHKeyBinds.KEY_MAPPINGS.length];
         }

         for (int i = 0; i < SHKeyBinds.KEY_MAPPINGS.length; i++) {
            if (SHKeyBinds.KEY_MAPPINGS[i].func_151470_d() && !this.pressed[i]) {
               this.pressed[i] = true;
               InteractionType.KEY_PRESS.interact(this.mc.field_71439_g, false);
               break;
            }
         }
      }
   }

   @SubscribeEvent
   public void onMouse(MouseEvent event) {
      if (this.mc.field_71462_r == null) {
         ItemStack stack = this.mc.field_71439_g.func_70694_bm();
         IntConsumer c = null;
         if (stack != null && stack.func_77973_b() instanceof IScrollAction) {
            IScrollAction scrollAction = (IScrollAction)stack.func_77973_b();
            if (scrollAction.hasScrollAction(this.mc.field_71439_g, stack)) {
               c = ix -> scrollAction.onScroll(this.mc.field_71439_g, stack, ix);
            }
         }

         if (this.currentHero != null && c == null) {
            c = this.currentHero.onScrollWheel(this.mc.field_71439_g);
         }

         if (c == null) {
            c = ClientEventHandlerFT.INSTANCE.onScrollWheel(this.currentHero);
         }

         if (c == null) {
            return;
         }

         int i = Mouse.getEventButton();
         KeyBinding.func_74510_a(i - 100, Mouse.getEventButtonState());
         if (Mouse.getEventButtonState()) {
            KeyBinding.func_74507_a(i - 100);
         }

         long l = Minecraft.func_71386_F() - this.systemTime;
         if ((float)l <= 200.0F * (20.0F / TickrateHandler.clientTickrate)) {
            i = Mouse.getEventDWheel();
            if (i != 0) {
               c.accept(MathHelper.func_76125_a(i, -1, 1));
            }
         }

         FMLCommonHandler.instance().fireMouseInput();
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onPlayerInteract(PlayerInteractEvent event) {
      EntityPlayer player = event.entityPlayer;
      if (!Vars.SHIELD.get(player) && !Vars.SHADOWFORM.get(player)) {
         if (event.action == Action.RIGHT_CLICK_BLOCK && (!player.func_70093_af() || player.func_70694_bm() == null) && Vars.SCALE.get(player) <= 0.125F) {
            Block block = player.field_70170_p.func_147439_a(event.x, event.y, event.z);
            if (block instanceof BlockButton || block instanceof BlockLever) {
               event.setCanceled(true);
               return;
            }
         }

         ItemStack stack = player.func_70694_bm();
         if (event.action == Action.RIGHT_CLICK_AIR) {
            if (stack != null
               && stack.func_77973_b() instanceof IDualItem
               && ((IDualItem)stack.func_77973_b()).isDual(stack)
               && ((IDualItem)stack.func_77973_b()).canSwingOffHand(player, stack)) {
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
      EntityPlayer player = event.player;
      if (event.phase != Phase.START && player.field_70170_p.field_72995_K && player == this.mc.field_71439_g) {
         HeroIteration iter = HeroTracker.iter(player);
         ItemStack stack = player.func_70694_bm();
         if (iter == null || !iter.hero.getFuncBoolean(player, "canAim", false)) {
            Vars.AIMING.set(player, false).sync();
         } else if (FTHelper.hasNewWeaponControls(player, stack)) {
            Optional<FiskTagWeapon> weapon = FiskTagWeapon.get(stack);
            boolean flag = !player.func_70051_ag() || Vars.AIM_SPRINT_COOLDOWN.get(player) != 0;
            if (weapon.map(FiskTagWeapon::usesAmmo).orElse(false) && (IReloadableWeapon.getAmmo(stack) <= 0 || Vars.RELOAD_TIMER.get(player) > 0.0F)) {
               flag = false;
            }

            Vars.AIMING.set(player, flag).sync();
         } else {
            Vars.AIMING.set(player, iter.hero.isKeyPressed(player, "AIM")).sync();
         }

         if (this.prevRightSwingInProgress != player.field_82175_bq || this.prevLeftSwingInProgress != Vars.IS_SWING_IN_PROGRESS.get(player)) {
            if (IDualItem.test(stack)) {
               IDualItem dualItem = (IDualItem)stack.func_77973_b();
               if (this.prevRightSwingInProgress) {
                  dualItem.onSwingEnd(player, stack, true);
               }

               if (this.prevLeftSwingInProgress) {
                  dualItem.onSwingEnd(player, stack, false);
               }
            }

            this.prevRightSwingInProgress = player.field_82175_bq;
            this.prevLeftSwingInProgress = Vars.IS_SWING_IN_PROGRESS.get(player);
         }
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END) {
         if (this.mc.field_71462_r == null) {
            if (this.timePressed == null) {
               this.timePressed = new int[SHKeyBinds.KEY_MAPPINGS.length];
            }

            if (this.pressed == null) {
               this.pressed = new boolean[SHKeyBinds.KEY_MAPPINGS.length];
            }

            for (int i = 0; i < SHKeyBinds.KEY_MAPPINGS.length; i++) {
               if (!SHKeyBinds.KEY_MAPPINGS[i].func_151470_d()) {
                  if (this.timePressed[i] > 0) {
                     InteractionType.KEY_RELEASE.interact(this.mc.field_71439_g, this.timePressed[i], i, false);
                  }

                  this.timePressed[i] = 0;
                  this.pressed[i] = false;
               } else if (++this.timePressed[i] == 10) {
                  InteractionType.KEY_HOLD.interact(this.mc.field_71439_g, false);
               }
            }
         }

         if (this.mc.field_71439_g == null) {
            blockKeyPresses = false;
            this.currentHero = null;
         } else {
            this.currentHero = HeroTracker.get(this.mc.field_71439_g);
            blockKeyPresses = this.currentHero != null && StatusEffect.has(this.mc.field_71439_g, StatEffect.TUTRIDIUM_POISON);
            if (this.mc.field_71441_e != null && !this.mc.func_147113_T()) {
               Vars.EQUIPPED_TACHYON_DEVICE_SLOT.set(this.mc.field_71439_g, SpeedsterHelper.locateEquippedTachyonDevice(this.mc.field_71439_g)).sync();
               Vars.EQUIPPED_QUIVER_SLOT.set(this.mc.field_71439_g, InventoryQuiver.FACTORY.locate(this.mc.field_71439_g)).sync();
               if (Modifier.PROPELLED_FLIGHT.test(this.mc.field_71439_g)) {
                  Vars.FLIGHT_ANIMATION
                     .set(
                        this.mc.field_71439_g,
                        (byte)(
                           !this.mc.field_71439_g.field_70122_E && !this.mc.field_71439_g.field_71075_bZ.field_75100_b
                              ? (this.mc.field_71439_g.field_70701_bs < 0.0F ? -1 : 1)
                              : 0
                        )
                     )
                     .sync();
               }
            }
         }

         this.systemTime = Minecraft.func_71386_F();
      } else if (this.mc.field_71439_g != null && this.mc.field_71441_e != null && !this.mc.func_147113_T()) {
         ItemStack stack = this.mc.field_71439_g.func_70694_bm();
         if (stack != null
            && stack.func_77973_b() instanceof IDualItem
            && ((IDualItem)stack.func_77973_b()).isDual(stack)
            && ((IDualItem)stack.func_77973_b()).canSwingOffHand(this.mc.field_71439_g, stack)) {
            if (!this.mc.field_71474_y.field_74313_G.func_151470_d()) {
               this.rightClickPressed = false;
            } else if (!this.rightClickPressed) {
               if (this.mc.field_71476_x == null || !(this.mc.field_71476_x.field_72308_g instanceof EntityHanging)) {
                  SHHelper.swingOffhandItem(this.mc.field_71439_g);
                  SHNetworkManager.wrapper.sendToServer(new MessageSwingOffhand(this.mc.field_71439_g));
                  if (this.mc.field_71476_x != null && this.mc.field_71476_x.field_72313_a == MovingObjectType.ENTITY) {
                     this.mc.field_71442_b.func_78764_a(this.mc.field_71439_g, this.mc.field_71476_x.field_72308_g);
                  }
               }

               this.rightClickPressed = true;
            }
         }

         if (!this.mc.field_71474_y.field_74312_F.func_151470_d()) {
            this.leftClickPressed = false;
         } else if (!this.leftClickPressed) {
            float f = this.mc.field_71442_b.func_78757_d();
            float reach = SHHelper.getReachDistance(this.mc.field_71439_g, f);
            if (reach - f > 0.0F) {
               MovingObjectPosition mop = FiskHeroes.proxy.getMouseOver(ClientRenderHandler.renderTick, reach);
               if (mop != null && mop.field_72313_a == MovingObjectType.ENTITY) {
                  Entity target = mop.field_72308_g;
                  if (target instanceof EntityLivingBase
                     && target != this.mc.field_71439_g
                     && this.mc.field_71439_g.func_70032_d(target) > f
                     && target.field_70172_ad != ((EntityLivingBase)target).field_70771_an) {
                     this.mc.field_71442_b.func_78764_a(this.mc.field_71439_g, target);
                  }
               }
            }

            this.leftClickPressed = true;
         }
      }
   }
}
