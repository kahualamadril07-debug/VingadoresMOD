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
import cpw.mods.fml.client.event.ConfigChangedEvent.OnConfigChangedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent;
import cpw.mods.fml.relauncher.Side;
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
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent.InitGuiEvent.Post;
import net.minecraftforge.client.event.TextureStitchEvent.Pre;
import net.minecraftforge.client.event.sound.PlaySoundEvent17;
import net.minecraftforge.client.event.sound.PlaySoundSourceEvent;
import net.minecraftforge.client.event.sound.PlayStreamingSourceEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.world.WorldEvent.Load;

public enum ClientEventHandler {
   INSTANCE;

   private Minecraft mc = Minecraft.func_71410_x();
   private WeakHashMap<World, Set<ShadowDome>> shadows = new WeakHashMap<>();
   private List<IChatComponent> messageQueue = new ArrayList<>();
   private float prevMouseSensitivity = -1.0F;

   ClientEventHandler() {
   }

   public ShadowDome getShadow(World world, double x, double y, double z) {
      Set<ShadowDome> set = this.shadows.get(world);
      return set != null ? set.stream().filter(t -> t.contains(x, y, z)).findFirst().orElse(null) : null;
   }

   public void addShadow(World world, ShadowDome dome) {
      Set<ShadowDome> set = this.shadows.computeIfAbsent(world, k -> new HashSet<>());
      if (set.add(dome)) {
         this.updateRegion(world, dome);
      }
   }

   public void removeShadow(World world, ShadowDome dome) {
      Set<ShadowDome> set = this.shadows.computeIfAbsent(world, k -> new HashSet<>());
      if (set.remove(dome)) {
         this.updateRegion(world, dome);
      }
   }

   public void updateRegion(World world, ShadowDome dome) {
      int x = MathHelper.func_76128_c(dome.xCoord);
      int y = MathHelper.func_76128_c(dome.yCoord);
      int z = MathHelper.func_76128_c(dome.zCoord);
      int r = MathHelper.func_76123_f(dome.radius);
      world.func_147458_c(x - r, y - r, z - r, x + r, y + r, z + r);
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
      if (this.mc.field_71462_r instanceof GuiScreenReloading) {
         GuiScreenReloading gui = (GuiScreenReloading)this.mc.field_71462_r;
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
      } else if (event.gui instanceof GuiContainerCreative) {
         List<GuiButton> buttonList = SHReflection.buttonListField.get(event.gui);
         buttonList.add(new GuiSuitFilterButton((GuiContainerCreative)event.gui));
      } else if (event.gui instanceof GuiOptions) {
         List<GuiButton> buttonList = SHReflection.buttonListField.get(event.gui);
         buttonList.add(new GuiHeroPackButton(event.gui.field_146294_l / 2 - 155, event.gui.field_146295_m / 6 + 48 - 6));
      } else if (event.gui instanceof GuiMultiplayer && SHClientConfig.serverButton) {
         List<GuiButton> buttonList = SHReflection.buttonListField.get(event.gui);
         buttonList.add(new GuiFiskServerButton((GuiMultiplayer)event.gui, event.gui.field_146294_l / 2 + 172, 50));
      }
   }

   @SubscribeEvent
   public void onDrawScreenPost(net.minecraftforge.client.event.GuiScreenEvent.DrawScreenEvent.Post event) {
      if (event.gui instanceof GuiContainerCreative) {
         for (GuiButton b : SHReflection.buttonListField.get(event.gui)) {
            if (b.func_146115_a() && b instanceof GuiSuitFilterButton) {
               SHReflection.drawHoveringText(
                  event.gui, Arrays.asList(I18n.func_135052_a("tooltip.creativeTab.filter", new Object[0])), event.mouseX, event.mouseY
               );
               break;
            }
         }
      } else if (event.gui instanceof GuiOptions) {
         for (GuiButton b : SHReflection.buttonListField.get(event.gui)) {
            if (!b.field_146124_l && b.func_146115_a() && b instanceof GuiHeroPackButton) {
               SHReflection.drawHoveringText(
                  event.gui, Arrays.asList(EnumChatFormatting.RED + I18n.func_135052_a("gui.heropacks.disabled", new Object[0])), event.mouseX, event.mouseY
               );
            }
         }
      } else if (event.gui instanceof GuiMultiplayer) {
         for (GuiButton b : SHReflection.buttonListField.get(event.gui)) {
            if (b.func_146115_a() && b instanceof GuiFiskServerButton) {
               SHReflection.drawHoveringText(
                  event.gui,
                  Arrays.asList(
                     I18n.func_135052_a("gui.fisk_server.button.line1", new Object[0]),
                     EnumChatFormatting.YELLOW + I18n.func_135052_a("gui.fisk_server.button.line2", new Object[0])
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
      if (this.mc.field_71441_e != null && this.mc.field_71439_g != null) {
         if (this.mc.field_71441_e.field_73011_w.field_76574_g == ModDimensions.MOON_ID) {
            event.result = null;
            return;
         }

         ISound sound = event.sound;
         if (sound.getClass() == PositionedSoundRecord.class) {
            float pitchMultiplier = TickrateHandler.clientTickrate / 20.0F;
            if (sound.func_147650_b().toString().equals(SHSounds.RANDOM_BATFISH.toString())) {
               int x = MathHelper.func_76141_d(sound.func_147649_g());
               int y = MathHelper.func_76141_d(sound.func_147654_h());
               int z = MathHelper.func_76141_d(sound.func_147651_i());
               TileEntity tile = this.mc.field_71441_e.func_147438_o(x, y, z);
               if (tile instanceof TileEntitySign) {
                  TileEntitySign sign = (TileEntitySign)tile;

                  for (String s : sign.field_145915_a) {
                     if (s.matches("bAtFiSh|BaTfIsH")) {
                        event.result = new PositionedSoundSarcastic(
                           sound.func_147650_b(),
                           sound.func_147653_e(),
                           sound.func_147655_f() * pitchMultiplier,
                           sound.func_147657_c(),
                           sound.func_147652_d(),
                           sound.func_147656_j(),
                           sound.func_147649_g(),
                           sound.func_147654_h(),
                           sound.func_147651_i()
                        );
                        return;
                     }
                  }
               }
            }

            if (TickrateHandler.clientTickrate != 20.0F) {
               event.result = new SoundSH(
                  sound.func_147650_b(),
                  sound.func_147653_e(),
                  sound.func_147655_f() * pitchMultiplier,
                  sound.func_147657_c(),
                  sound.func_147652_d(),
                  sound.func_147656_j(),
                  sound.func_147649_g(),
                  sound.func_147654_h(),
                  sound.func_147651_i()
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
      if (event.map.func_130086_a() == 1) {
         RewardHelper.registerIcons(event.map);
      } else if (event.map.func_130086_a() == IconTextureMap.ID) {
         IconTextureMap.registerIcons(event.map);
      }
   }

   @SubscribeEvent
   public void onItemTooltip(ItemTooltipEvent event) {
      if (event.itemStack.func_77973_b() instanceof ItemHeroArmor) {
         if (this.mc.field_71462_r instanceof GuiContainerCreative) {
            if (((GuiContainerCreative)this.mc.field_71462_r).func_147056_g() != FiskHeroes.TAB_SUITS.func_78021_a()) {
               return;
            }

            Slot slot = SHReflection.slotField.get(this.mc.field_71462_r);
            if (slot != null && !(slot.field_75224_c instanceof InventoryPlayer)) {
               ItemStack stack = slot.func_75211_c();
               HeroIteration iter;
               int n;
               if (stack != null && (iter = ItemHeroArmor.get(stack)) != null && (n = iter.hero.getIterations().size()) > 1) {
                  event.toolTip
                     .add(
                        EnumChatFormatting.DARK_AQUA
                           + EnumChatFormatting.ITALIC.toString()
                           + I18n.func_135052_a("tooltip.suit.cycleAlt", new Object[0])
                           + EnumChatFormatting.AQUA
                           + String.format(" (%s/%s)", iter.getId() + 2, n)
                     );
               }

               return;
            }
         }

         if (!ItemHeroArmor.isSurvival(event.itemStack)) {
            event.toolTip.add(EnumChatFormatting.RED + I18n.func_135052_a("tooltip.suit.creative", new Object[0]));
         }
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END) {
         boolean flag = true;
         if (this.mc.field_71439_g != null) {
            if (!this.mc.func_147113_T()) {
               float f = Vars.SCOPE_TIMER.get(this.mc.field_71439_g);
               float f1 = Vars.SCOPE_TIMER.getPrev(this.mc.field_71439_g);
               if (f > 0.0F) {
                  if (f1 == 0.0F || this.prevMouseSensitivity == -1.0F) {
                     this.prevMouseSensitivity = this.mc.field_71474_y.field_74341_c;
                  }

                  ItemStack stack = this.mc.field_71439_g.func_70694_bm();
                  IScopeWeapon scope;
                  if (this.mc.field_71474_y.field_74320_O == 0 && stack != null && (scope = IScopeWeapon.get(stack)).canUseScope(stack)) {
                     this.mc.field_71474_y.field_74341_c = this.prevMouseSensitivity * (1.0F - scope.getScopeZoom(stack) * 0.7F * f);
                     flag = false;
                  }
               }
            }

            if (!this.messageQueue.isEmpty()) {
               this.messageQueue.forEach(this.mc.field_71439_g::func_146105_b);
               this.messageQueue.clear();
            }

            KeyBindTranslator.translate(this.mc.field_71439_g);
         }

         if (flag && this.prevMouseSensitivity != -1.0F) {
            this.mc.field_71474_y.field_74341_c = this.prevMouseSensitivity;
            this.prevMouseSensitivity = -1.0F;
         }
      } else if (this.mc.field_71439_g != null && this.mc.field_71441_e != null && !this.mc.func_147113_T()) {
         SHMapData.get(this.mc.field_71441_e).onUpdate(this.mc.field_71441_e);
      }
   }
}
