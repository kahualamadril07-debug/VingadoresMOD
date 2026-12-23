package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.container.ContainerSuitIterator;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.entity.player.EntityRenderItemPlayer;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.network.MessageSuitIteration;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import com.fiskmods.heroes.client.compat.GuiContainer;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.RenderManager;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class GuiSuitIterator extends GuiContainer implements GuiStringList.IGuiStringList, CraftingContainerListener {
   private static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/container/suit_iterator.png");
   private final ContainerSuitIterator container;
   private final List<HeroIteration> iterations = new ArrayList<>();
   private GuiStringList<HeroIteration> iterationList;

   public GuiSuitIterator(InventoryPlayer inventory, Level world, int x, int y, int z) {
      super(new ContainerSuitIterator(inventory, world, x, y, z));
      this.container = (ContainerSuitIterator)this.inventorySlots;
      this.ySize = 188;
   }

   public void initGui() {
      super.initGui();
      if (this.iterationList == null) {
         this.iterations.clear();
      }

      this.iterationList = new GuiStringList<>(this, this.iterations, this.guiLeft + 109, this.guiTop + 18, 52, 70)
         .setFormat(HeroIteration::getLocalizedIterName, t -> t.isVanity() ? (t.hasVanity(this.mc.thePlayer) ? 16777045 : 6710886) : -1);
      this.inventorySlots.removeCraftingFromCrafters(this);
      this.inventorySlots.onCraftGuiOpened(this);
   }

   public void onGuiClosed() {
      super.onGuiClosed();
      this.inventorySlots.removeCraftingFromCrafters(this);
   }

   @Override
   public void elementClicked(int index, boolean doubleClick) {
      HeroIteration iter = this.iterations.get(index);
      if (iter != null && (!iter.isVanity() || iter.hasVanity(this.mc.thePlayer))) {
         this.updateIteration(iter.getId());
      }
   }

   @Override
   public boolean isSelected(int index) {
      HeroIteration iter = this.iterations.get(index);
      return iter != null && iter.getId() == this.container.iterationId;
   }

   private boolean isUnlocked(HeroIteration iter) {
      return iter.isVanity() && !iter.hasVanity(this.mc.thePlayer);
   }

   private void updateIterations() {
      Hero hero = HeroTracker.getPartialHero(this.container.input);
      if (hero == null) {
         this.iterations.clear();
      } else if (this.iterations.isEmpty()) {
         hero.getIterations().stream().sorted(Comparator.comparing(this::isUnlocked).thenComparing(HeroIteration::compareTo)).forEach(this.iterations::add);
      }
   }

   private void updateIteration(int id) {
      this.container.updateIteration(id);
      SHNetworkManager.wrapper.sendToServer(new MessageSuitIteration(this.mc.thePlayer, id));
   }

   public void updateCraftingInventory(AbstractContainerMenu container, List list) {
      this.updateIterations();
   }

   public void sendSlotContents(AbstractContainerMenu container, int slot, ItemStack stack) {
      this.updateIterations();
   }

   public void sendProgressBarUpdate(AbstractContainerMenu container, int id, int value) {
      if (id == 0) {
         this.updateIterations();
      }
   }

   protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      String s = I18n.format("gui.suit_iterator", new Object[0]);
      this.fontRendererObj.drawString(s, this.xSize / 2 - this.fontRendererObj.getStringWidth(s) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 94, 4210752);
   }

   protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(TEXTURES);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      EntityRenderItemPlayer player = ClientRenderHandler.fakePlayer;
      if (player != null) {
         int x = this.guiLeft + 80;
         int y = this.guiTop + 85;
         float scale = 30.0F;

         for (int i = 0; i < 4; i++) {
            player.inventory.armorInventory[i] = this.container.input.getStackInSlot(3 - i);
         }

         player.setup(DisplayEntity.Type.ITERATOR_PREVIEW);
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

      this.iterationList.drawScreen(mouseX, mouseY, partialTicks);
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      super.drawScreen(mouseX, mouseY, partialTicks);
      if (this.iterationList.hoveredIndex >= 0 && this.iterationList.hoveredIndex < this.iterations.size()) {
         HeroIteration iter = this.iterations.get(this.iterationList.hoveredIndex);
         if (iter != null && this.isUnlocked(iter)) {
            this.drawHoveringText(
               Arrays.asList(
                  EnumChatFormatting.RED + I18n.format("gui.suit_iterator.locked.line1", new Object[0]),
                  EnumChatFormatting.RED
                     + I18n.format("gui.suit_iterator.locked.line2", new Object[]{iter.getVanityUnlock().getStatName().getUnformattedText()})
               ),
               mouseX,
               mouseY,
               this.fontRendererObj
            );
         }
      }
   }
}
