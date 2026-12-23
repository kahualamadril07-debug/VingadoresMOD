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
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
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
import com.fiskmods.heroes.client.compat.PositionedSoundRecord;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.GuiContainer;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.RenderManager;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class GuiSuitFabricator extends GuiContainer {
   private static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/container/suit_fabricator.png");
   private final TileEntitySuitFabricator tile;
   private GuiButton printButton;
   private ItemStack hoveredMissingStack;

   protected GuiSuitFabricator(AbstractContainerMenu container, TileEntitySuitFabricator tileentity) {
      super(container);
      this.tile = tileentity;
      this.ySize = 182;
   }

   public GuiSuitFabricator(InventoryPlayer inventoryPlayer, TileEntitySuitFabricator tileentity) {
      this(new ContainerSuitFabricator(inventoryPlayer, tileentity), tileentity);
   }

   public void initGui() {
      super.initGui();
      this.buttonList.add(this.printButton = new GuiSuitFabricator.PrintButton(0, this.guiLeft + 92, this.guiTop + 73));
   }

   public void updateScreen() {
      super.updateScreen();
      if (this.printButton != null) {
         this.printButton.enabled = !this.tile.isPrinting && this.tile.canPrint();
      }
   }

   protected void actionPerformed(GuiButton button) {
      if (button.id == 0) {
         this.tile.sendToServer(buf -> buf.writeByte(0));
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int button) {
      super.mouseClicked(mouseX, mouseY, button);
      if (button == 0 && !this.tile.isPrinting) {
         HeroIteration iter = this.tile.getResult();
         if (iter != null && new Rectangle(this.guiLeft + 30, this.guiTop + 65, 18, 18).contains(mouseX, mouseY)) {
            this.tile.sendToServer(buf -> buf.writeByte(1));
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         }
      }
   }

   protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      String s = I18n.format(this.tile.getInventoryName(), new Object[0]);
      this.fontRendererObj.drawString(s, this.xSize / 2 - this.fontRendererObj.getStringWidth(s) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 94, 4210752);
      HeroIteration iter = this.tile.getResult();
      if (iter != null) {
         if (this.tile.isPrinting || !new Rectangle(this.guiLeft + 30, this.guiTop + 65, 18, 18).contains(mouseX, mouseY)) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F);
            itemRender.renderWithColor = false;
         }

         itemRender.renderItemIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), iter.createArmor(iter.hero.getCorePieceOfSet()), 31, 66);
         if (iter.hero.getRecipe() != null) {
            Map<FabricatorRecipe.RecipeStack, Integer> map = new HashMap<>(iter.hero.getRecipe().items);

            for (int i = 0; i < 10 && !map.isEmpty(); i++) {
               ItemStack stack = this.tile.getStackInSlot(i);
               if (stack != null) {
                  Iterator<Entry<FabricatorRecipe.RecipeStack, Integer>> iterator = map.entrySet().iterator();

                  while (iterator.hasNext()) {
                     Entry<FabricatorRecipe.RecipeStack, Integer> e = iterator.next();
                     if (e.getKey().matches(stack)) {
                        int num = e.getValue();
                        if ((num = num - stack.stackSize) > 0) {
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
                  .sorted(Comparator.comparing(t -> -t.stackSize))
                  .toArray(ItemStack[]::new);
               int index = 0;
               int i = 0;

               for (int max = Math.min(this.inventorySlots.inventorySlots.size(), 10); array.length > 0 && index < array.length && i < max; i++) {
                  Slot slot = (Slot)this.inventorySlots.inventorySlots.get(i);
                  if (!slot.getHasStack()) {
                     ItemStack stack = array[index].copy();
                     if (stack.stackSize > 64) {
                        stack.stackSize = 64;
                     }

                     if ((array[index].stackSize = array[index].stackSize - stack.stackSize) <= 0) {
                        index++;
                     }

                     this.drawMissingItem(stack, slot.xDisplayPosition, slot.yDisplayPosition, mouseX, mouseY);
                  }
               }
            }

            Slot slot = this.inventorySlots.getSlot(11);
            if (!slot.getHasStack()) {
               this.drawMissingItem(new ItemStack(ModItems.suitCore), slot.xDisplayPosition, slot.yDisplayPosition, mouseX, mouseY);
            }
         }

         itemRender.renderWithColor = true;
      }
   }

   private void drawMissingItem(ItemStack stack, int x, int y, int mouseX, int mouseY) {
      String s1 = String.valueOf(stack.stackSize);
      int c = 1442775040;
      GL11.glDisable(2896);
      GL11.glDisable(2929);
      GL11.glColorMask(true, true, true, false);
      this.drawGradientRect(x, y, x + 16, y + 16, c, c);
      GL11.glColorMask(true, true, true, true);
      GL11.glEnable(2896);
      GL11.glEnable(2929);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.6F);
      itemRender.renderWithColor = stack.getItem().requiresMultipleRenderPasses();
      itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), stack, x, y);
      GL11.glDisable(2896);
      GL11.glDisable(2929);
      GL11.glDisable(3042);
      this.fontRendererObj.drawStringWithShadow(s1, x + 19 - 2 - this.fontRendererObj.getStringWidth(s1), y + 6 + 3, 16777215);
      GL11.glEnable(2896);
      GL11.glEnable(2929);
      if (new Rectangle(x - 1, y - 1, 18, 18).contains(mouseX - this.guiLeft, mouseY - this.guiTop)) {
         this.hoveredMissingStack = stack;
      }
   }

   protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(TEXTURES);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      if (this.tile.isPrinting || this.tile.hasFinishedOutput()) {
         int max = this.tile.isPrinting ? Math.min(110, 110 * this.tile.printTime / 1200) : 110;
         if (max > 0) {
            this.drawTexturedModalRect(this.guiLeft + 53, this.guiTop + 60, 0, 182 + (this.tile.isCosmic() ? 6 : 0), max, 6);
         }
      }

      HeroIteration iter = this.tile.getResult();
      if (iter != null) {
         if (!this.tile.isCosmic() && iter.hero.isCosmic()) {
            this.drawTexturedModalRect(this.guiLeft + 17, this.guiTop + 28, 176, 45, 26, 26);
         } else {
            EntityRenderItemPlayer player = ClientRenderHandler.fakePlayer;
            if (player != null) {
               int x = this.guiLeft + 30;
               int y = this.guiTop + 62;
               float scale = 20.0F;

               for (int i = 0; i < 4; i++) {
                  player.inventory.armorInventory[3 - i] = iter.createArmor(i);
               }

               player.setup(iter, DisplayEntity.Type.FABRICATOR_PREVIEW);
               GL11.glEnable(2903);
               GL11.glPushMatrix();
               GL11.glTranslatef(x, y, scale);
               GL11.glScalef(-scale, scale, scale);
               GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
               RenderHelper.enableStandardItemLighting();
               GL11.glTranslatef(0.0F, player.yOffset + 0.075F, 10.0F);
               GL11.glRotatef(10.0F, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef((this.mc.thePlayer.ticksExisted + partialTicks) * 2.0F, 0.0F, 1.0F, 0.0F);
               RenderManager.instance.playerViewY = 180.0F;
               RenderManager.instance.renderEntityWithPosYaw(player, 0.0, 0.0, 0.0, 0.0F, 1.0F);
               GL11.glPopMatrix();
               RenderHelper.disableStandardItemLighting();
               GL11.glDisable(32826);
               OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
               GL11.glDisable(3553);
               OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
            }
         }
      }
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.hoveredMissingStack = null;
      super.drawScreen(mouseX, mouseY, partialTicks);
      ItemStack stack = this.tile.getStackInSlot(10);
      if (this.hoveredMissingStack != null) {
         this.drawHoveringText(
            Arrays.asList(this.hoveredMissingStack.getDisplayName(), EnumChatFormatting.RED + I18n.format("gui.suit_fabricator.missing", new Object[0])),
            mouseX,
            mouseY,
            this.fontRendererObj
         );
      } else {
         boolean flag = stack == null;
         if (!flag && !this.tile.isCosmic()) {
            HeroIteration iter = this.tile.getResult();
            flag = iter != null && iter.hero.isCosmic();
         }

         if (flag && new Rectangle(this.guiLeft + 12, this.guiTop + 17, 36, 48).contains(mouseX, mouseY)) {
            if (stack == null) {
               this.drawHoveringText(
                  Arrays.asList(EnumChatFormatting.RED + I18n.format("gui.suit_fabricator.no_drive", new Object[0])),
                  mouseX,
                  mouseY,
                  this.fontRendererObj
               );
            } else {
               this.drawHoveringText(
                  this.fontRendererObj.listFormattedStringToWidth(EnumChatFormatting.RED + I18n.format("gui.suit_fabricator.not_cosmic", new Object[0]), 180),
                  mouseX,
                  mouseY,
                  this.fontRendererObj
               );
            }
         } else if ((this.tile.isPrinting || this.tile.hasFinishedOutput())
            && new Rectangle(this.guiLeft + 52, this.guiTop + 59, 112, 8).contains(mouseX, mouseY)) {
            int i = this.tile.isPrinting ? Mth.floor_float(Math.min(100.0F, this.tile.printTime * 100.0F / 1200.0F)) : 100;
            this.drawHoveringText(
               Arrays.asList(
                  I18n.format("gui.suit_fabricator." + (this.tile.isPrinting ? "printing" : "printed"), new Object[0]), String.format("%s%%", i)
               ),
               mouseX,
               mouseY,
               this.fontRendererObj
            );
         } else if (!this.tile.isPrinting) {
            HeroIteration iter = this.tile.getResult();
            if (iter != null) {
               if (this.printButton.isMouseOver()) {
                  List<String> list = new ArrayList<>();
                  iter.hero
                     .getRecipe()
                     .items
                     .forEach(
                        (k, v) -> list.add(
                           String.format(
                              "%sx %s",
                              EnumChatFormatting.YELLOW.toString() + v + EnumChatFormatting.GRAY,
                              EnumChatFormatting.RESET + k.item.getItemStackDisplayName(k.createStack(v))
                           )
                        )
                     );
                  this.drawHoveringText(list, mouseX, mouseY, this.fontRendererObj);
               } else if (new Rectangle(this.guiLeft + 30, this.guiTop + 65, 18, 18).contains(mouseX, mouseY)) {
                  int i = Math.abs(ItemSuitDrive.getIndex(stack)) + 1;
                  this.drawHoveringText(
                     Arrays.asList(
                        SHFormatHelper.formatHero(iter),
                        EnumChatFormatting.GRAY
                           + I18n.format(
                              "gui.suit_fabricator.slot", new Object[]{EnumChatFormatting.RESET.toString() + i, ItemSuitDrive.getHeroes(stack).count()}
                           )
                     ),
                     mouseX,
                     mouseY,
                     this.fontRendererObj
                  );
               }
            }
         }
      }
   }

   public static class PrintButton extends GuiButton {
      public PrintButton(int id, int x, int y) {
         super(id, x, y, 72, 15, I18n.format("gui.suit_fabricator.print", new Object[0]));
      }

      public void drawButton(Minecraft mc, int mouseX, int mouseY) {
         if (this.visible) {
            mc.getTextureManager().bindTexture(GuiSuitFabricator.TEXTURES);
            this.hovered = mouseX >= this.xPosition
               && mouseY >= this.yPosition
               && mouseX < this.xPosition + this.width
               && mouseY < this.yPosition + this.height;
            int i = this.getHoverState(this.hovered);
            GL11.glEnable(3042);
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            GL11.glBlendFunc(770, 771);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexturedModalRect(this.xPosition, this.yPosition, 176, i * this.height, this.width, this.height);
            int color = 6842472;
            if (this.packedFGColour != 0) {
               color = this.packedFGColour;
            } else if (!this.enabled) {
               color = 9539985;
            } else if (this.hovered) {
               color = 16777120;
            }

            mc.fontRendererObj
               .drawString(
                  this.displayString,
                  this.xPosition + (this.width - mc.fontRendererObj.getStringWidth(this.displayString)) / 2,
                  this.yPosition + 4,
                  color
               );
         }
      }
   }
}
