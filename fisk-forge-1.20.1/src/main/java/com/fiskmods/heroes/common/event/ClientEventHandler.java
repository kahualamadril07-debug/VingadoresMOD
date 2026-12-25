package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.gui.GuiFiskServerButton;
import com.fiskmods.heroes.client.gui.GuiScreenReloading;
import com.fiskmods.heroes.client.gui.GuiSuitFilterButton;
import com.fiskmods.heroes.client.gui.heropacks.GuiHeroPackButton;
import com.fiskmods.heroes.client.keybinds.KeyBindTranslator;
import com.fiskmods.heroes.client.pack.json.sound.MovingSoundEvent;
import com.fiskmods.heroes.client.sound.PositionedSoundSarcastic;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.client.sound.SoundSH;
import com.fiskmods.heroes.client.texture.IconTextureMap;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.data.world.SHMapData;
import com.fiskmods.heroes.common.data.world.ShadowDome;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.item.weapon.IScopeWeapon;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.RewardHelper;
import com.fiskmods.heroes.client.compat.event.ConfigChangedEvent.OnConfigChangedEvent;
import com.fiskmods.heroes.common.compat.SubscribeEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.ClientTickEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import com.fiskmods.heroes.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent;
import com.fiskmods.heroes.common.network.Side;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import com.fiskmods.heroes.client.compat.PositionedSoundRecord;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.screens.multiplayer.JoinMultiplayerScreen;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.screens.inventory.CreativeModeInventoryScreen;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.ChatFormatting;
import com.fiskmods.heroes.common.compat.IChatComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.client.compat.event.GuiOpenEvent;
import com.fiskmods.heroes.client.compat.event.GuiScreenEvent.InitGuiEvent.Post;
import com.fiskmods.heroes.client.compat.event.TextureStitchEvent.Pre;
import com.fiskmods.heroes.client.compat.event.sound.PlaySoundEvent17;
import com.fiskmods.heroes.client.compat.event.sound.PlaySoundSourceEvent;
import com.fiskmods.heroes.client.compat.event.sound.PlayStreamingSourceEvent;
import com.fiskmods.heroes.common.compat.player.ItemTooltipEvent;
import com.fiskmods.heroes.common.compat.event.WorldEvent.Load;

public enum ClientEventHandler {
   INSTANCE;

   private Minecraft mc = Minecraft.getInstance();
   private WeakHashMap<Level, Set<ShadowDome>> shadows = new WeakHashMap<>();
   private List<IChatComponent> messageQueue = new ArrayList<>();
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

   public void updateRegion(Level world, ShadowDome dome) {
      int x = Mth.floor(dome.x);
      int y = Mth.floor(dome.y);
      int z = Mth.floor(dome.z);
      int r = Mth.ceil(dome.radius);
      world.setBlocksDirty(x - r, y - r, z - r, x + r, y + r, z + r);
   }

   public void clearMessages() {
      this.messageQueue.clear();
   }

   public void addMessage(IChatComponent component) {
      this.messageQueue.add(component);
   }

   @SubscribeEvent
   public void onConfigChanged(OnConfigChangedEvent event) {
      if (event.modID.equals("fiskheroes")) {
         SHConfig.load(SHConfig.configFile, Side.CLIENT);
         SHConfig.configFile.save();
      }
   }

   @SubscribeEvent
   public void onDisconnectFromServer(ClientDisconnectionFromServerEvent event) {
      SHConfig.load(SHConfig.configFile, Side.CLIENT);
   }

   @SubscribeEvent
   public void onWorldLoad(Load event) {
      Set<ShadowDome> set = this.shadows.get(event.world);
      if (set != null) {
         set.clear();
      }
   }

   @SubscribeEvent
   public void onGuiOpen(GuiOpenEvent event) {
      if (this.mc.currentScreen instanceof GuiScreenReloading) {
         GuiScreenReloading gui = (GuiScreenReloading)this.mc.currentScreen;
         if (gui.isLocked()) {
            event.setCanceled(true);
            if (!(event.gui instanceof GuiScreenReloading)) {
               gui.nextGui = event.gui;
            }
         }
      }
   }

   @SubscribeEvent
   public void onInitGuiPost(Post event) {
      if (event.gui instanceof GuiMainMenu) {
         Calendar calendar = Calendar.getInstance();
         calendar.setTime(new Date());
         String text = null;
         int month = calendar.get(2);
         int day = calendar.get(5);
         if (month == 10 && day == 5) {
            text = "Happy birthday, Fisk!";
         } else if (month == 1 && day == 13) {
            text = "Happy birthday, Matilda!";
         } else if (month == 4 && day == 30) {
            text = "Happy birthday, Gaby!";
         } else if (new Random().nextInt(300) == 0) {
            text = "Also try Lucraft!";
         }

         if (text != null) {
            SHReflection.splashTextField.set(event.gui, text);
         }
      } else if (event.gui instanceof CreativeModeInventoryScreen) {
         List<GuiButton> buttonList = SHReflection.buttonListField.get(event.gui);
         buttonList.add(new GuiSuitFilterButton((CreativeModeInventoryScreen)event.gui));
      } else if (event.gui instanceof GuiOptions) {
         List<GuiButton> buttonList = SHReflection.buttonListField.get(event.gui);
         buttonList.add(new GuiHeroPackButton(event.gui.width / 2 - 155, event.gui.height / 6 + 48 - 6));
      } else if (event.gui instanceof JoinMultiplayerScreen && SHClientConfig.serverButton) {
         List<GuiButton> buttonList = SHReflection.buttonListField.get(event.gui);
         buttonList.add(new GuiFiskServerButton((JoinMultiplayerScreen)event.gui, event.gui.width / 2 + 172, 50));
      }
   }

   @SubscribeEvent
   public void onDrawScreenPost(net.minecraftforge.client.event.GuiScreenEvent.DrawScreenEvent.Post event) {
      if (event.gui instanceof CreativeModeInventoryScreen) {
         for (GuiButton b : SHReflection.buttonListField.get(event.gui)) {
            if (b.isMouseOver() && b instanceof GuiSuitFilterButton) {
               SHReflection.drawHoveringText(
                  event.gui, Arrays.asList(I18n.format("tooltip.creativeTab.filter", new Object[0])), event.mouseX, event.mouseY
               );
               break;
            }
         }
      } else if (event.gui instanceof GuiOptions) {
         for (GuiButton b : SHReflection.buttonListField.get(event.gui)) {
            if (!b.enabled && b.isMouseOver() && b instanceof GuiHeroPackButton) {
               SHReflection.drawHoveringText(
                  event.gui, Arrays.asList(ChatFormatting.RED + I18n.format("gui.heropacks.disabled", new Object[0])), event.mouseX, event.mouseY
               );
            }
         }
      } else if (event.gui instanceof JoinMultiplayerScreen) {
         for (GuiButton b : SHReflection.buttonListField.get(event.gui)) {
            if (b.isMouseOver() && b instanceof GuiFiskServerButton) {
               SHReflection.drawHoveringText(
                  event.gui,
                  Arrays.asList(
                     I18n.format("gui.fisk_server.button.line1", new Object[0]),
                     ChatFormatting.YELLOW + I18n.format("gui.fisk_server.button.line2", new Object[0])
                  ),
                  event.mouseX,
                  event.mouseY
               );
            }
         }
      }
   }

   @SubscribeEvent
   public void onPlaySound(PlaySoundEvent17 event) {
      if (this.mc.theWorld != null && this.mc.player != null) {
         if (this.mc.theWorld.provider.dimensionId == ModDimensions.MOON_ID) {
            event.result = null;
            return;
         }

         SoundInstance sound = event.sound;
         if (sound.getClass() == PositionedSoundRecord.class) {
            float pitchMultiplier = TickrateHandler.clientTickrate / 20.0F;
            if (sound.getSoundLocation().toString().equals(SHSounds.RANDOM_BATFISH.toString())) {
               int x = Mth.floor(sound.getXPosF());
               int y = Mth.floor(sound.getYPosF());
               int z = Mth.floor(sound.getZPosF());
               BlockEntity tile = this.mc.theWorld.getBlockEntity(x, y, z);
               if (tile instanceof TileEntitySign) {
                  TileEntitySign sign = (TileEntitySign)tile;

                  for (String s : sign.signText) {
                     if (s.matches("bAtFiSh|BaTfIsH")) {
                        event.result = new PositionedSoundSarcastic(
                           sound.getSoundLocation(),
                           sound.getVolume(),
                           sound.getPitch() * pitchMultiplier,
                           sound.canRepeat(),
                           sound.getRepeatDelay(),
                           sound.getAttenuationType(),
                           sound.getXPosF(),
                           sound.getYPosF(),
                           sound.getZPosF()
                        );
                        return;
                     }
                  }
               }
            }

            if (TickrateHandler.clientTickrate != 20.0F) {
               event.result = new SoundSH(
                  sound.getSoundLocation(),
                  sound.getVolume(),
                  sound.getPitch() * pitchMultiplier,
                  sound.canRepeat(),
                  sound.getRepeatDelay(),
                  sound.getAttenuationType(),
                  sound.getXPosF(),
                  sound.getYPosF(),
                  sound.getZPosF()
               );
            }
         }
      }
   }

   @SubscribeEvent
   public void onPlaySoundSource(PlaySoundSourceEvent event) {
      if (event.sound instanceof MovingSoundEvent) {
         ((MovingSoundEvent)event.sound).setUUID(event.uuid);
      }
   }

   @SubscribeEvent
   public void onPlayStreamingSource(PlayStreamingSourceEvent event) {
      if (event.sound instanceof MovingSoundEvent) {
         ((MovingSoundEvent)event.sound).setUUID(event.uuid);
      }
   }

   @SubscribeEvent
   public void onTextureStitch(Pre event) {
      if (event.map.getTextureType() == 1) {
         RewardHelper.registerIcons(event.map);
      } else if (event.map.getTextureType() == IconTextureMap.ID) {
         IconTextureMap.registerIcons(event.map);
      }
   }

   @SubscribeEvent
   public void onItemTooltip(ItemTooltipEvent event) {
      if (event.itemStack.getItem() instanceof ItemHeroArmor) {
         if (this.mc.currentScreen instanceof CreativeModeInventoryScreen) {
            if (((CreativeModeInventoryScreen)this.mc.currentScreen).func_147056_g() != FiskHeroes.TAB_SUITS.getTabIndex()) {
               return;
            }

            Slot slot = SHReflection.slotField.get(this.mc.currentScreen);
            if (slot != null && !(slot.getInventory() instanceof Inventory)) {
               ItemStack stack = slot.getStack();
               HeroIteration iter;
               int n;
               if (stack != null && (iter = ItemHeroArmor.get(stack)) != null && (n = iter.hero.getIterations().size()) > 1) {
                  event.toolTip
                     .add(
                        ChatFormatting.DARK_AQUA
                           + ChatFormatting.ITALIC.toString()
                           + I18n.format("tooltip.suit.cycleAlt", new Object[0])
                           + ChatFormatting.AQUA
                           + String.format(" (%s/%s)", iter.getId() + 2, n)
                     );
               }

               return;
            }
         }

         if (!ItemHeroArmor.isSurvival(event.itemStack)) {
            event.toolTip.add(ChatFormatting.RED + I18n.format("tooltip.suit.creative", new Object[0]));
         }
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END) {
         boolean flag = true;
         if (this.mc.player != null) {
            if (!this.mc.isGamePaused()) {
               float f = Vars.SCOPE_TIMER.get(this.mc.player);
               float f1 = Vars.SCOPE_TIMER.getPrev(this.mc.player);
               if (f > 0.0F) {
                  if (f1 == 0.0F || this.prevMouseSensitivity == -1.0F) {
                     this.prevMouseSensitivity = this.mc.gameSettings.mouseSensitivity;
                  }

                  ItemStack stack = this.mc.player.getMainHandItem();
                  IScopeWeapon scope;
                  if (this.mc.gameSettings.thirdPersonView == 0 && stack != null && (scope = IScopeWeapon.get(stack)).canUseScope(stack)) {
                     this.mc.gameSettings.mouseSensitivity = this.prevMouseSensitivity * (1.0F - scope.getScopeZoom(stack) * 0.7F * f);
                     flag = false;
                  }
               }
            }

            if (!this.messageQueue.isEmpty()) {
               this.messageQueue.forEach(this.mc.player::addChatComponentMessage);
               this.messageQueue.clear();
            }

            KeyBindTranslator.translate(this.mc.player);
         }

         if (flag && this.prevMouseSensitivity != -1.0F) {
            this.mc.gameSettings.mouseSensitivity = this.prevMouseSensitivity;
            this.prevMouseSensitivity = -1.0F;
         }
      } else if (this.mc.player != null && this.mc.theWorld != null && !this.mc.isGamePaused()) {
         SHMapData.get(this.mc.theWorld).onUpdate(this.mc.theWorld);
      }
   }
}
