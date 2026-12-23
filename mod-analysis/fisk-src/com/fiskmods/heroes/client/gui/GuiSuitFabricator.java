package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.container.ContainerSuitFabricator;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.entity.player.EntityRenderItemPlayer;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.fabricator.FabricatorRecipe;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.item.ItemSuitDrive;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import com.fiskmods.heroes.util.SHFormatHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiSuitFabricator extends GuiContainer {
   private static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/container/suit_fabricator.png");
   private final TileEntitySuitFabricator tile;
   private GuiButton printButton;
   private ItemStack hoveredMissingStack;

   protected GuiSuitFabricator(Container container, TileEntitySuitFabricator tileentity) {
      super(container);
      this.tile = tileentity;
      this.field_147000_g = 182;
   }

   public GuiSuitFabricator(InventoryPlayer inventoryPlayer, TileEntitySuitFabricator tileentity) {
      this(new ContainerSuitFabricator(inventoryPlayer, tileentity), tileentity);
   }

   public void func_73866_w_() {
      super.func_73866_w_();
      this.field_146292_n.add(this.printButton = new GuiSuitFabricator.PrintButton(0, this.field_147003_i + 92, this.field_147009_r + 73));
   }

   public void func_73876_c() {
      super.func_73876_c();
      if (this.printButton != null) {
         this.printButton.field_146124_l = !this.tile.isPrinting && this.tile.canPrint();
      }
   }

   protected void func_146284_a(GuiButton button) {
      if (button.field_146127_k == 0) {
         this.tile.sendToServer(buf -> buf.writeByte(0));
      }
   }

   protected void func_73864_a(int mouseX, int mouseY, int button) {
      super.func_73864_a(mouseX, mouseY, button);
      if (button == 0 && !this.tile.isPrinting) {
         HeroIteration iter = this.tile.getResult();
         if (iter != null && new Rectangle(this.field_147003_i + 30, this.field_147009_r + 65, 18, 18).contains(mouseX, mouseY)) {
            this.tile.sendToServer(buf -> buf.writeByte(1));
            this.field_146297_k.func_147118_V().func_147682_a(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         }
      }
   }

   protected void func_146979_b(int mouseX, int mouseY) {
      String s = I18n.func_135052_a(this.tile.func_145825_b(), new Object[0]);
      this.field_146289_q.func_78276_b(s, this.field_146999_f / 2 - this.field_146289_q.func_78256_a(s) / 2, 6, 4210752);
      this.field_146289_q.func_78276_b(I18n.func_135052_a("container.inventory", new Object[0]), 8, this.field_147000_g - 94, 4210752);
      HeroIteration iter = this.tile.getResult();
      if (iter != null) {
         if (this.tile.isPrinting || !new Rectangle(this.field_147003_i + 30, this.field_147009_r + 65, 18, 18).contains(mouseX, mouseY)) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F);
            field_146296_j.field_77024_a = false;
         }

         field_146296_j.func_77015_a(this.field_146289_q, this.field_146297_k.func_110434_K(), iter.createArmor(iter.hero.getCorePieceOfSet()), 31, 66);
         if (iter.hero.getRecipe() != null) {
            Map<FabricatorRecipe.RecipeStack, Integer> map = new HashMap<>(iter.hero.getRecipe().items);

            for (int i = 0; i < 10 && !map.isEmpty(); i++) {
               ItemStack stack = this.tile.func_70301_a(i);
               if (stack != null) {
                  Iterator<Entry<FabricatorRecipe.RecipeStack, Integer>> iterator = map.entrySet().iterator();

                  while (iterator.hasNext()) {
                     Entry<FabricatorRecipe.RecipeStack, Integer> e = iterator.next();
                     if (e.getKey().matches(stack)) {
                        int num = e.getValue();
                        if ((num = num - stack.field_77994_a) > 0) {
                           e.setValue(num);
                        } else {
                           iterator.remove();
                        }
                     }
                  }
               }
            }

            if (!map.isEmpty()) {
               ItemStack[] array = map.entrySet()
                  .stream()
                  .map(t -> t.getKey().createStack(t.getValue()))
                  .sorted(Comparator.comparing(t -> -t.field_77994_a))
                  .toArray(ItemStack[]::new);
               int index = 0;
               int i = 0;

               for (int max = Math.min(this.field_147002_h.field_75151_b.size(), 10); array.length > 0 && index < array.length && i < max; i++) {
                  Slot slot = (Slot)this.field_147002_h.field_75151_b.get(i);
                  if (!slot.func_75216_d()) {
                     ItemStack stack = array[index].func_77946_l();
                     if (stack.field_77994_a > 64) {
                        stack.field_77994_a = 64;
                     }

                     if ((array[index].field_77994_a = array[index].field_77994_a - stack.field_77994_a) <= 0) {
                        index++;
                     }

                     this.drawMissingItem(stack, slot.field_75223_e, slot.field_75221_f, mouseX, mouseY);
                  }
               }
            }

            Slot slot = this.field_147002_h.func_75139_a(11);
            if (!slot.func_75216_d()) {
               this.drawMissingItem(new ItemStack(ModItems.suitCore), slot.field_75223_e, slot.field_75221_f, mouseX, mouseY);
            }
         }

         field_146296_j.field_77024_a = true;
      }
   }

   private void drawMissingItem(ItemStack stack, int x, int y, int mouseX, int mouseY) {
      String s1 = String.valueOf(stack.field_77994_a);
      int c = 1442775040;
      GL11.glDisable(2896);
      GL11.glDisable(2929);
      GL11.glColorMask(true, true, true, false);
      this.func_73733_a(x, y, x + 16, y + 16, c, c);
      GL11.glColorMask(true, true, true, true);
      GL11.glEnable(2896);
      GL11.glEnable(2929);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.6F);
      field_146296_j.field_77024_a = stack.func_77973_b().func_77623_v();
      field_146296_j.func_82406_b(this.field_146289_q, this.field_146297_k.func_110434_K(), stack, x, y);
      GL11.glDisable(2896);
      GL11.glDisable(2929);
      GL11.glDisable(3042);
      this.field_146289_q.func_78261_a(s1, x + 19 - 2 - this.field_146289_q.func_78256_a(s1), y + 6 + 3, 16777215);
      GL11.glEnable(2896);
      GL11.glEnable(2929);
      if (new Rectangle(x - 1, y - 1, 18, 18).contains(mouseX - this.field_147003_i, mouseY - this.field_147009_r)) {
         this.hoveredMissingStack = stack;
      }
   }

   protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.field_146297_k.func_110434_K().func_110577_a(TEXTURES);
      this.func_73729_b(this.field_147003_i, this.field_147009_r, 0, 0, this.field_146999_f, this.field_147000_g);
      if (this.tile.isPrinting || this.tile.hasFinishedOutput()) {
         int max = this.tile.isPrinting ? Math.min(110, 110 * this.tile.printTime / 1200) : 110;
         if (max > 0) {
            this.func_73729_b(this.field_147003_i + 53, this.field_147009_r + 60, 0, 182 + (this.tile.isCosmic() ? 6 : 0), max, 6);
         }
      }

      HeroIteration iter = this.tile.getResult();
      if (iter != null) {
         if (!this.tile.isCosmic() && iter.hero.isCosmic()) {
            this.func_73729_b(this.field_147003_i + 17, this.field_147009_r + 28, 176, 45, 26, 26);
         } else {
            EntityRenderItemPlayer player = ClientRenderHandler.fakePlayer;
            if (player != null) {
               int x = this.field_147003_i + 30;
               int y = this.field_147009_r + 62;
               float scale = 20.0F;

               for (int i = 0; i < 4; i++) {
                  player.field_71071_by.field_70460_b[3 - i] = iter.createArmor(i);
               }

               player.setup(iter, DisplayEntity.Type.FABRICATOR_PREVIEW);
               GL11.glEnable(2903);
               GL11.glPushMatrix();
               GL11.glTranslatef(x, y, scale);
               GL11.glScalef(-scale, scale, scale);
               GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
               RenderHelper.func_74519_b();
               GL11.glTranslatef(0.0F, player.field_70129_M + 0.075F, 10.0F);
               GL11.glRotatef(10.0F, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef((this.field_146297_k.field_71439_g.field_70173_aa + partialTicks) * 2.0F, 0.0F, 1.0F, 0.0F);
               RenderManager.field_78727_a.field_78735_i = 180.0F;
               RenderManager.field_78727_a.func_147940_a(player, 0.0, 0.0, 0.0, 0.0F, 1.0F);
               GL11.glPopMatrix();
               RenderHelper.func_74518_a();
               GL11.glDisable(32826);
               OpenGlHelper.func_77473_a(OpenGlHelper.field_77476_b);
               GL11.glDisable(3553);
               OpenGlHelper.func_77473_a(OpenGlHelper.field_77478_a);
            }
         }
      }
   }

   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      this.hoveredMissingStack = null;
      super.func_73863_a(mouseX, mouseY, partialTicks);
      ItemStack stack = this.tile.func_70301_a(10);
      if (this.hoveredMissingStack != null) {
         this.drawHoveringText(
            Arrays.asList(this.hoveredMissingStack.func_82833_r(), EnumChatFormatting.RED + I18n.func_135052_a("gui.suit_fabricator.missing", new Object[0])),
            mouseX,
            mouseY,
            this.field_146289_q
         );
      } else {
         boolean flag = stack == null;
         if (!flag && !this.tile.isCosmic()) {
            HeroIteration iter = this.tile.getResult();
            flag = iter != null && iter.hero.isCosmic();
         }

         if (flag && new Rectangle(this.field_147003_i + 12, this.field_147009_r + 17, 36, 48).contains(mouseX, mouseY)) {
            if (stack == null) {
               this.drawHoveringText(
                  Arrays.asList(EnumChatFormatting.RED + I18n.func_135052_a("gui.suit_fabricator.no_drive", new Object[0])),
                  mouseX,
                  mouseY,
                  this.field_146289_q
               );
            } else {
               this.drawHoveringText(
                  this.field_146289_q.func_78271_c(EnumChatFormatting.RED + I18n.func_135052_a("gui.suit_fabricator.not_cosmic", new Object[0]), 180),
                  mouseX,
                  mouseY,
                  this.field_146289_q
               );
            }
         } else if ((this.tile.isPrinting || this.tile.hasFinishedOutput())
            && new Rectangle(this.field_147003_i + 52, this.field_147009_r + 59, 112, 8).contains(mouseX, mouseY)) {
            int i = this.tile.isPrinting ? MathHelper.func_76141_d(Math.min(100.0F, this.tile.printTime * 100.0F / 1200.0F)) : 100;
            this.drawHoveringText(
               Arrays.asList(
                  I18n.func_135052_a("gui.suit_fabricator." + (this.tile.isPrinting ? "printing" : "printed"), new Object[0]), String.format("%s%%", i)
               ),
               mouseX,
               mouseY,
               this.field_146289_q
            );
         } else if (!this.tile.isPrinting) {
            HeroIteration iter = this.tile.getResult();
            if (iter != null) {
               if (this.printButton.func_146115_a()) {
                  List<String> list = new ArrayList<>();
                  iter.hero
                     .getRecipe()
                     .items
                     .forEach(
                        (k, v) -> list.add(
                           String.format(
                              "%sx %s",
                              EnumChatFormatting.YELLOW.toString() + v + EnumChatFormatting.GRAY,
                              EnumChatFormatting.RESET + k.item.func_77653_i(k.createStack(v))
                           )
                        )
                     );
                  this.drawHoveringText(list, mouseX, mouseY, this.field_146289_q);
               } else if (new Rectangle(this.field_147003_i + 30, this.field_147009_r + 65, 18, 18).contains(mouseX, mouseY)) {
                  int i = Math.abs(ItemSuitDrive.getIndex(stack)) + 1;
                  this.drawHoveringText(
                     Arrays.asList(
                        SHFormatHelper.formatHero(iter),
                        EnumChatFormatting.GRAY
                           + I18n.func_135052_a(
                              "gui.suit_fabricator.slot", new Object[]{EnumChatFormatting.RESET.toString() + i, ItemSuitDrive.getHeroes(stack).count()}
                           )
                     ),
                     mouseX,
                     mouseY,
                     this.field_146289_q
                  );
               }
            }
         }
      }
   }

   public static class PrintButton extends GuiButton {
      public PrintButton(int id, int x, int y) {
         super(id, x, y, 72, 15, I18n.func_135052_a("gui.suit_fabricator.print", new Object[0]));
      }

      public void func_146112_a(Minecraft mc, int mouseX, int mouseY) {
         if (this.field_146125_m) {
            mc.func_110434_K().func_110577_a(GuiSuitFabricator.TEXTURES);
            this.field_146123_n = mouseX >= this.field_146128_h
               && mouseY >= this.field_146129_i
               && mouseX < this.field_146128_h + this.field_146120_f
               && mouseY < this.field_146129_i + this.field_146121_g;
            int i = this.func_146114_a(this.field_146123_n);
            GL11.glEnable(3042);
            OpenGlHelper.func_148821_a(770, 771, 1, 0);
            GL11.glBlendFunc(770, 771);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.func_73729_b(this.field_146128_h, this.field_146129_i, 176, i * this.field_146121_g, this.field_146120_f, this.field_146121_g);
            int color = 6842472;
            if (this.packedFGColour != 0) {
               color = this.packedFGColour;
            } else if (!this.field_146124_l) {
               color = 9539985;
            } else if (this.field_146123_n) {
               color = 16777120;
            }

            mc.field_71466_p
               .func_78276_b(
                  this.field_146126_j,
                  this.field_146128_h + (this.field_146120_f - mc.field_71466_p.func_78256_a(this.field_146126_j)) / 2,
                  this.field_146129_i + 4,
                  color
               );
         }
      }
   }
}
