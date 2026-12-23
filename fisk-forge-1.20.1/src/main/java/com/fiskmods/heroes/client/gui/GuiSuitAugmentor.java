package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.container.ContainerSuitAugmentor;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.entity.attribute.IAttributeEntry;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.augment.AugmentContainer;
import com.fiskmods.heroes.common.hero.augment.AugmentEntry;
import com.fiskmods.heroes.common.network.MessageSuitUpgrade;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import com.fiskmods.heroes.client.compat.PositionedSoundRecord;
import com.fiskmods.heroes.client.compat.GuiContainer;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.client.compat.input.Mouse;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class GuiSuitAugmentor extends GuiContainer {
   static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/container/suit_augmentor.png");
   private ContainerSuitAugmentor container;
   private int prevUpgrades;
   private int prevSuit;
   private final GuiSuitAugmentor.AugmentButton[] buttons = new GuiSuitAugmentor.AugmentButton[6];

   public GuiSuitAugmentor(InventoryPlayer inventory, Level world, int x, int y, int z) {
      super(new ContainerSuitAugmentor(inventory, world, x, y, z));
      this.container = (ContainerSuitAugmentor)this.inventorySlots;
      this.ySize = 215;

      for (int i = 0; i < this.buttons.length; i++) {
         this.buttons[i] = new GuiSuitAugmentor.AugmentButton(i, 20 + i * 21, 80, this);
      }

      this.updateAugmentEntries();
      this.updateAugmentLevels();
   }

   public void updateScreen() {
      super.updateScreen();

      for (GuiSuitAugmentor.AugmentButton button : this.buttons) {
         button.tick();
      }

      if (this.prevSuit != this.container.suitHash) {
         this.updateAugmentEntries();
         this.updateAugmentLevels();
         this.prevSuit = this.container.suitHash;
      }

      if (this.prevUpgrades != this.container.upgradesHash) {
         this.updateAugmentLevels();
         this.prevUpgrades = this.container.upgradesHash;
      }
   }

   private void updateAugmentLevels() {
      AugmentContainer c = new AugmentContainer(this.container.upgradesHash);

      for (GuiSuitAugmentor.AugmentButton b : this.buttons) {
         b.level = c.get(b.index);
         if (b.entry != null) {
            b.defaulted = b.level == 0;
            GuiSuitAugmentor.AugmentButton var6 = b;
            var6.level = var6.level + b.entry.min;
         }
      }
   }

   private void updateAugmentEntries() {
      ItemStack suit = this.container.input.getStackInSlot(0);
      Hero hero;
      if (suit != null && (hero = HeroTracker.getHeroFromArmor(suit)) != null) {
         hero.getAugmentSet().forEach(t -> this.buttons[t.index].entry = t);
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int id) {
      super.mouseClicked(mouseX, mouseY, id);
      ItemStack upgrade;
      ItemStack suit;
      Hero hero;
      if (id == 0
         && (upgrade = this.container.input.getStackInSlot(1)) != null
         && (suit = this.container.input.getStackInSlot(0)) != null
         && (hero = HeroTracker.getHeroFromArmor(suit)) != null) {
         for (int i = 0; i < hero.getAugmentSet().size(); i++) {
            GuiSuitAugmentor.AugmentButton b = this.buttons[i];
            if (b.selected && !b.upgrading && upgrade != null && upgrade.getMetadata() == b.level && b.level < b.entry.max) {
               b.allocating = true;
            }
         }
      }
   }

   protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      String s = I18n.format("gui.suit_augmentor", new Object[0]);
      this.fontRendererObj.drawString(s, (this.xSize - this.fontRendererObj.getStringWidth(s)) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 94, 4210752);
      ItemStack suit = this.container.input.getStackInSlot(0);
      Map<ArmorAttribute, IAttributeEntry> map = new HashMap<>();
      Hero hero;
      if (suit != null && (hero = HeroTracker.getHeroFromArmor(suit)) != null) {
         boolean flag = isShiftKeyDown();
         hero.getAttributeProfile(suit).forEach(t -> {
            IAttributeEntry var10000 = map.put(t.getAttribute(), t);
         });

         for (int i = 0; i < this.buttons.length; i++) {
            AugmentEntry e = this.buttons[i].entry;
            IAttributeEntry a;
            if (e != null && (a = map.get(e.attribute)) != null) {
               double d = a.value();
               if (flag) {
                  d = a.diff();
               }

               if (d != 0.0 || flag) {
                  int op = a.operator();
                  if (op == 1 || op == 2) {
                     d *= 100.0;
                  }

                  if (d < 0.0) {
                     s = I18n.format("attribute.modifier.take." + op, new Object[]{ItemStack.field_111284_a.format(-d), ""});
                  } else {
                     s = I18n.format("attribute.modifier.plus." + op, new Object[]{ItemStack.field_111284_a.format(d), ""});
                  }

                  this.fontRendererObj.drawString(s, 27 + i / 3 * 79, 23 + i % 3 * 14, -1);
                  this.mc.getTextureManager().bindTexture(TEXTURES);
                  this.drawTexturedModalRect(11 + i / 3 * 79, 20 + i % 3 * 14, 176 + e.attribute.iconIndex % 6 * 12, 36 + e.attribute.iconIndex / 6 * 12, 12, 12);
               }
            }
         }
      }

      for (GuiSuitAugmentor.AugmentButton b : this.buttons) {
         if (b.selected && b.entry != null) {
            List<String> list = new ArrayList<>();
            String var17 = I18n.format("attribute.name." + b.entry.attribute.getAttributeUnlocalizedName(), new Object[0]);
            if (b.level > 0) {
               if (b.defaulted) {
                  var17 = var17 + EnumChatFormatting.GRAY;
               }

               var17 = var17 + " " + I18n.format("enchantment.level." + b.level, new Object[0]);
            }

            list.add(EnumChatFormatting.GOLD + var17);
            if (!map.isEmpty()) {
               IAttributeEntry a = map.get(b.entry.attribute);
               if (a != null) {
                  double d = a.diff();
                  int op = a.operator();
                  if (op == 1 || op == 2) {
                     d *= 100.0;
                  }

                  if (d >= 0.0) {
                     var17 = I18n.format("attribute.modifier.plus." + op, new Object[]{ItemStack.field_111284_a.format(d), ""});
                  } else {
                     var17 = I18n.format("attribute.modifier.take." + op, new Object[]{ItemStack.field_111284_a.format(-d), ""});
                  }

                  list.add((String)var17);
               }
            }

            this.drawHoveringText(list, mouseX - this.guiLeft, mouseY - this.guiTop, this.fontRendererObj);
            SHRenderHelper.setupRenderItemIntoGUI();
         }
      }
   }

   protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(TEXTURES);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      ItemStack suit = this.container.input.getStackInSlot(0);
      Hero hero;
      if (suit != null && (hero = HeroTracker.getHeroFromArmor(suit)) != null && !hero.getAugmentSet().isEmpty()) {
         ItemStack upgrade = this.container.input.getStackInSlot(1);
         int length = hero.getAugmentSet().size();
         if (upgrade != null) {
            int max = -1;
            int selected = -1;

            for (int i = 0; i < length; i++) {
               GuiSuitAugmentor.AugmentButton b = this.buttons[i];
               if (b.selected && upgrade.getMetadata() == b.level && b.entry != null && b.level < b.entry.max) {
                  selected = i;
                  GL11.glColor4f(0.8F, 0.9F, 1.0F, 1.0F);
                  break;
               }
            }

            for (int i = 0; i < length; i++) {
               GuiSuitAugmentor.AugmentButton b = this.buttons[i];
               if (selected < 0 && upgrade.getMetadata() == b.level && b.entry != null && b.level < b.entry.max || i == selected) {
                  this.drawTexturedModalRect(this.guiLeft + 16 + i * 21, this.guiTop + 89, 0, 215, 8, 16);
                  this.drawTexturedModalRect(this.guiLeft + 10 + i * 21, this.guiTop + 70, 176, 16, 20, 20);
                  max = Math.max(this.buttons.length - i - 1, max);
               }
            }

            if (max >= 0) {
               int w = 23 + max * 21;
               this.drawTexturedModalRect(this.guiLeft + 19 + 128 - w, this.guiTop + 104, 8, 215, w, 4);
            }
         }

         float prevZ = this.zLevel;
         boolean flag = this.fontRendererObj.getUnicodeFlag();
         this.fontRendererObj.setUnicodeFlag(true);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(3042);

         for (int i = 0; i < length; i++) {
            GuiSuitAugmentor.AugmentButton b = this.buttons[i];
            if (b.entry != null) {
               GL11.glPushMatrix();
               b.draw(mouseX, mouseY, prevZ, upgrade != null && upgrade.getMetadata() == b.level && b.level < b.entry.max);
               GL11.glPopMatrix();
            }
         }

         GL11.glDisable(3042);
         this.fontRendererObj.setUnicodeFlag(flag);
         this.zLevel = prevZ;
      }
   }

   public class AugmentButton {
      private final GuiSuitAugmentor t;
      private AugmentEntry entry;
      private final int index;
      private final int x;
      private final int y;
      private int level;
      private int animLevel;
      private float allocAnim;
      private float prevAllocAnim;
      private float upgradeAnim;
      private float prevUpgradeAnim;
      private boolean selected;
      private boolean allocating;
      private boolean upgrading;
      private boolean defaulted;

      public AugmentButton(int index, int x, int y, GuiSuitAugmentor t) {
         this.index = index;
         this.x = x;
         this.y = y;
         this.t = t;
      }

      public void tick() {
         this.prevUpgradeAnim = this.upgradeAnim;
         this.prevAllocAnim = this.allocAnim;
         if (!this.allocating || !(this.allocating = this.selected && Mouse.isButtonDown(0))) {
            this.allocAnim = this.prevAllocAnim = 0.0F;
            this.allocating = false;
         } else if (this.allocAnim >= 1.0F) {
            this.allocAnim = this.prevAllocAnim = 0.0F;
            this.allocating = false;
            this.upgrading = true;
            this.animLevel = this.level;
            SHNetworkManager.wrapper.sendToServer(new MessageSuitUpgrade(GuiSuitAugmentor.this.mc.thePlayer, this.index));
            GuiSuitAugmentor.this.mc
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation(SHSounds.BLOCK_SUITAUGMENTOR_WHOOSH.toString()), 1.0F));
         } else {
            this.allocAnim += 0.06666667F;
            GuiSuitAugmentor.this.mc
               .getSoundHandler()
               .playSound(
                  PositionedSoundRecord.createPositionedSoundRecord(
                     new ResourceLocation(SHSounds.BLOCK_SUITAUGMENTOR_INVEST.toString()), 0.5F + this.allocAnim / 3.0F + (this.level - 1) / 20.0F
                  )
               );
         }

         if (this.upgrading) {
            if (this.upgradeAnim >= 1.0F) {
               this.upgradeAnim = this.prevUpgradeAnim = 0.0F;
               this.upgrading = false;
               GuiSuitAugmentor.this.mc
                  .getSoundHandler()
                  .playSound(
                     PositionedSoundRecord.createPositionedSoundRecord(
                        new ResourceLocation(SHSounds.BLOCK_SUITAUGMENTOR_UNLOCK.toString()), 1.0F + new Random().nextFloat() * 0.2F - 0.1F
                     )
                  );
            } else {
               this.upgradeAnim += 0.06666667F;
            }
         }
      }

      public void draw(int mouseX, int mouseY, float z, boolean highlight) {
         this.selected = new Rectangle(this.t.guiLeft + this.x - 10, this.t.guiTop + this.y - 9, 21, 18).contains(mouseX, mouseY);
         GL11.glTranslatef(this.t.guiLeft + this.x, this.t.guiTop + this.y, z);
         if (this.allocating) {
            float f = SHRenderHelper.interpolate(this.allocAnim, this.prevAllocAnim);
            float f1 = Mth.sin((float)(f * 20.0F * Math.PI));
            float f2 = 1.0F + f / 5.0F + f1 / 40.0F;
            GL11.glScalef(f2, f2, f2);
            this.draw(this.level, highlight);
         } else if (this.upgrading) {
            float f = SHRenderHelper.interpolate(this.upgradeAnim, this.prevUpgradeAnim);
            float f1 = Mth.sin((float)(f * Math.PI));
            float f2 = 1.0F + f1;
            GL11.glScalef(f2, f2 * (1.0F - f1 * 0.25F), f2);
            GL11.glTranslatef(0.0F, -5.0F * f1, 20.0F * f1);
            GL11.glRotatef(180.0F * f, 0.0F, 1.0F, 0.0F);
            this.draw(this.animLevel, highlight);
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            this.draw(this.level, highlight);
         } else {
            this.draw(this.level, highlight);
         }
      }

      public void draw(int level, boolean highlight) {
         this.t.zLevel = 0.0F;
         this.t.mc.getTextureManager().bindTexture(GuiSuitAugmentor.TEXTURES);
         this.t.drawTexturedModalRect(-8, -8, this.selected && !highlight ? 212 : 196, 16, 16, 16);
         GuiSuitAugmentor s = this.t;
         s.zLevel = (float)(s.zLevel + 0.01);
         if (!highlight) {
            float f = this.selected ? 0.75F : 0.5F;
            GL11.glColor4f(f, f, f, 1.0F);
         }

         this.t.drawTexturedModalRect(-6, -6, 176 + this.entry.attribute.iconIndex % 6 * 12, 36 + this.entry.attribute.iconIndex / 6 * 12, 12, 12);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         s = this.t;
         s.zLevel = (float)(s.zLevel + 0.01);
         if (level > 0) {
            if (this.defaulted) {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.6F);
            }

            this.t.drawTexturedModalRect(-8, -8, 160 + level * 16, 0, 16, 16);
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, 1.0F);
            String sx = EnumChatFormatting.BOLD + I18n.format("enchantment.level." + level, new Object[0]);
            this.t.drawString(this.t.fontRendererObj, sx, 7 - this.t.fontRendererObj.getStringWidth(sx) / 2, 3, this.defaulted ? 13027014 : -1);
            if (level >= this.entry.max) {
               String var7 = EnumChatFormatting.BOLD + I18n.format("gui.suit_augmentor.max", new Object[0]);
               this.t.drawString(this.t.fontRendererObj, var7, -this.t.fontRendererObj.getStringWidth(var7) / 2, -14, -1);
            } else {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            }

            GL11.glPopMatrix();
         }
      }
   }
}
