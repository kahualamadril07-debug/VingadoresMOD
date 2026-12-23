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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiSuitAugmentor extends GuiContainer {
   static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/container/suit_augmentor.png");
   private ContainerSuitAugmentor container;
   private int prevUpgrades;
   private int prevSuit;
   private final GuiSuitAugmentor.AugmentButton[] buttons = new GuiSuitAugmentor.AugmentButton[6];

   public GuiSuitAugmentor(InventoryPlayer inventory, World world, int x, int y, int z) {
      super(new ContainerSuitAugmentor(inventory, world, x, y, z));
      this.container = (ContainerSuitAugmentor)this.field_147002_h;
      this.field_147000_g = 215;

      for (int i = 0; i < this.buttons.length; i++) {
         this.buttons[i] = new GuiSuitAugmentor.AugmentButton(i, 20 + i * 21, 80, this);
      }

      this.updateAugmentEntries();
      this.updateAugmentLevels();
   }

   public void func_73876_c() {
      super.func_73876_c();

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
      ItemStack suit = this.container.input.func_70301_a(0);
      Hero hero;
      if (suit != null && (hero = HeroTracker.getHeroFromArmor(suit)) != null) {
         hero.getAugmentSet().forEach(t -> this.buttons[t.index].entry = t);
      }
   }

   protected void func_73864_a(int mouseX, int mouseY, int id) {
      super.func_73864_a(mouseX, mouseY, id);
      ItemStack upgrade;
      ItemStack suit;
      Hero hero;
      if (id == 0
         && (upgrade = this.container.input.func_70301_a(1)) != null
         && (suit = this.container.input.func_70301_a(0)) != null
         && (hero = HeroTracker.getHeroFromArmor(suit)) != null) {
         for (int i = 0; i < hero.getAugmentSet().size(); i++) {
            GuiSuitAugmentor.AugmentButton b = this.buttons[i];
            if (b.selected && !b.upgrading && upgrade != null && upgrade.func_77960_j() == b.level && b.level < b.entry.max) {
               b.allocating = true;
            }
         }
      }
   }

   protected void func_146979_b(int mouseX, int mouseY) {
      String s = I18n.func_135052_a("gui.suit_augmentor", new Object[0]);
      this.field_146289_q.func_78276_b(s, (this.field_146999_f - this.field_146289_q.func_78256_a(s)) / 2, 6, 4210752);
      this.field_146289_q.func_78276_b(I18n.func_135052_a("container.inventory", new Object[0]), 8, this.field_147000_g - 94, 4210752);
      ItemStack suit = this.container.input.func_70301_a(0);
      Map<ArmorAttribute, IAttributeEntry> map = new HashMap<>();
      Hero hero;
      if (suit != null && (hero = HeroTracker.getHeroFromArmor(suit)) != null) {
         boolean flag = func_146272_n();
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
                     s = I18n.func_135052_a("attribute.modifier.take." + op, new Object[]{ItemStack.field_111284_a.format(-d), ""});
                  } else {
                     s = I18n.func_135052_a("attribute.modifier.plus." + op, new Object[]{ItemStack.field_111284_a.format(d), ""});
                  }

                  this.field_146289_q.func_78276_b(s, 27 + i / 3 * 79, 23 + i % 3 * 14, -1);
                  this.field_146297_k.func_110434_K().func_110577_a(TEXTURES);
                  this.func_73729_b(11 + i / 3 * 79, 20 + i % 3 * 14, 176 + e.attribute.iconIndex % 6 * 12, 36 + e.attribute.iconIndex / 6 * 12, 12, 12);
               }
            }
         }
      }

      for (GuiSuitAugmentor.AugmentButton b : this.buttons) {
         if (b.selected && b.entry != null) {
            List<String> list = new ArrayList<>();
            String var17 = I18n.func_135052_a("attribute.name." + b.entry.attribute.func_111108_a(), new Object[0]);
            if (b.level > 0) {
               if (b.defaulted) {
                  var17 = var17 + EnumChatFormatting.GRAY;
               }

               var17 = var17 + " " + I18n.func_135052_a("enchantment.level." + b.level, new Object[0]);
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
                     var17 = I18n.func_135052_a("attribute.modifier.plus." + op, new Object[]{ItemStack.field_111284_a.format(d), ""});
                  } else {
                     var17 = I18n.func_135052_a("attribute.modifier.take." + op, new Object[]{ItemStack.field_111284_a.format(-d), ""});
                  }

                  list.add((String)var17);
               }
            }

            this.drawHoveringText(list, mouseX - this.field_147003_i, mouseY - this.field_147009_r, this.field_146289_q);
            SHRenderHelper.setupRenderItemIntoGUI();
         }
      }
   }

   protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.field_146297_k.func_110434_K().func_110577_a(TEXTURES);
      this.func_73729_b(this.field_147003_i, this.field_147009_r, 0, 0, this.field_146999_f, this.field_147000_g);
      ItemStack suit = this.container.input.func_70301_a(0);
      Hero hero;
      if (suit != null && (hero = HeroTracker.getHeroFromArmor(suit)) != null && !hero.getAugmentSet().isEmpty()) {
         ItemStack upgrade = this.container.input.func_70301_a(1);
         int length = hero.getAugmentSet().size();
         if (upgrade != null) {
            int max = -1;
            int selected = -1;

            for (int i = 0; i < length; i++) {
               GuiSuitAugmentor.AugmentButton b = this.buttons[i];
               if (b.selected && upgrade.func_77960_j() == b.level && b.entry != null && b.level < b.entry.max) {
                  selected = i;
                  GL11.glColor4f(0.8F, 0.9F, 1.0F, 1.0F);
                  break;
               }
            }

            for (int i = 0; i < length; i++) {
               GuiSuitAugmentor.AugmentButton b = this.buttons[i];
               if (selected < 0 && upgrade.func_77960_j() == b.level && b.entry != null && b.level < b.entry.max || i == selected) {
                  this.func_73729_b(this.field_147003_i + 16 + i * 21, this.field_147009_r + 89, 0, 215, 8, 16);
                  this.func_73729_b(this.field_147003_i + 10 + i * 21, this.field_147009_r + 70, 176, 16, 20, 20);
                  max = Math.max(this.buttons.length - i - 1, max);
               }
            }

            if (max >= 0) {
               int w = 23 + max * 21;
               this.func_73729_b(this.field_147003_i + 19 + 128 - w, this.field_147009_r + 104, 8, 215, w, 4);
            }
         }

         float prevZ = this.field_73735_i;
         boolean flag = this.field_146289_q.func_82883_a();
         this.field_146289_q.func_78264_a(true);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(3042);

         for (int i = 0; i < length; i++) {
            GuiSuitAugmentor.AugmentButton b = this.buttons[i];
            if (b.entry != null) {
               GL11.glPushMatrix();
               b.draw(mouseX, mouseY, prevZ, upgrade != null && upgrade.func_77960_j() == b.level && b.level < b.entry.max);
               GL11.glPopMatrix();
            }
         }

         GL11.glDisable(3042);
         this.field_146289_q.func_78264_a(flag);
         this.field_73735_i = prevZ;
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
            SHNetworkManager.wrapper.sendToServer(new MessageSuitUpgrade(GuiSuitAugmentor.this.field_146297_k.field_71439_g, this.index));
            GuiSuitAugmentor.this.field_146297_k
               .func_147118_V()
               .func_147682_a(PositionedSoundRecord.func_147674_a(new ResourceLocation(SHSounds.BLOCK_SUITAUGMENTOR_WHOOSH.toString()), 1.0F));
         } else {
            this.allocAnim += 0.06666667F;
            GuiSuitAugmentor.this.field_146297_k
               .func_147118_V()
               .func_147682_a(
                  PositionedSoundRecord.func_147674_a(
                     new ResourceLocation(SHSounds.BLOCK_SUITAUGMENTOR_INVEST.toString()), 0.5F + this.allocAnim / 3.0F + (this.level - 1) / 20.0F
                  )
               );
         }

         if (this.upgrading) {
            if (this.upgradeAnim >= 1.0F) {
               this.upgradeAnim = this.prevUpgradeAnim = 0.0F;
               this.upgrading = false;
               GuiSuitAugmentor.this.field_146297_k
                  .func_147118_V()
                  .func_147682_a(
                     PositionedSoundRecord.func_147674_a(
                        new ResourceLocation(SHSounds.BLOCK_SUITAUGMENTOR_UNLOCK.toString()), 1.0F + new Random().nextFloat() * 0.2F - 0.1F
                     )
                  );
            } else {
               this.upgradeAnim += 0.06666667F;
            }
         }
      }

      public void draw(int mouseX, int mouseY, float z, boolean highlight) {
         this.selected = new Rectangle(this.t.field_147003_i + this.x - 10, this.t.field_147009_r + this.y - 9, 21, 18).contains(mouseX, mouseY);
         GL11.glTranslatef(this.t.field_147003_i + this.x, this.t.field_147009_r + this.y, z);
         if (this.allocating) {
            float f = SHRenderHelper.interpolate(this.allocAnim, this.prevAllocAnim);
            float f1 = MathHelper.func_76126_a((float)(f * 20.0F * Math.PI));
            float f2 = 1.0F + f / 5.0F + f1 / 40.0F;
            GL11.glScalef(f2, f2, f2);
            this.draw(this.level, highlight);
         } else if (this.upgrading) {
            float f = SHRenderHelper.interpolate(this.upgradeAnim, this.prevUpgradeAnim);
            float f1 = MathHelper.func_76126_a((float)(f * Math.PI));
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
         this.t.field_73735_i = 0.0F;
         this.t.field_146297_k.func_110434_K().func_110577_a(GuiSuitAugmentor.TEXTURES);
         this.t.func_73729_b(-8, -8, this.selected && !highlight ? 212 : 196, 16, 16, 16);
         GuiSuitAugmentor s = this.t;
         s.field_73735_i = (float)(s.field_73735_i + 0.01);
         if (!highlight) {
            float f = this.selected ? 0.75F : 0.5F;
            GL11.glColor4f(f, f, f, 1.0F);
         }

         this.t.func_73729_b(-6, -6, 176 + this.entry.attribute.iconIndex % 6 * 12, 36 + this.entry.attribute.iconIndex / 6 * 12, 12, 12);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         s = this.t;
         s.field_73735_i = (float)(s.field_73735_i + 0.01);
         if (level > 0) {
            if (this.defaulted) {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.6F);
            }

            this.t.func_73729_b(-8, -8, 160 + level * 16, 0, 16, 16);
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, 1.0F);
            String sx = EnumChatFormatting.BOLD + I18n.func_135052_a("enchantment.level." + level, new Object[0]);
            this.t.func_73731_b(this.t.field_146289_q, sx, 7 - this.t.field_146289_q.func_78256_a(sx) / 2, 3, this.defaulted ? 13027014 : -1);
            if (level >= this.entry.max) {
               String var7 = EnumChatFormatting.BOLD + I18n.func_135052_a("gui.suit_augmentor.max", new Object[0]);
               this.t.func_73731_b(this.t.field_146289_q, var7, -this.t.field_146289_q.func_78256_a(var7) / 2, -14, -1);
            } else {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            }

            GL11.glPopMatrix();
         }
      }
   }
}
