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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiSuitIterator extends GuiContainer implements GuiStringList.IGuiStringList, ICrafting {
   private static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/container/suit_iterator.png");
   private final ContainerSuitIterator container;
   private final List<HeroIteration> iterations = new ArrayList<>();
   private GuiStringList<HeroIteration> iterationList;

   public GuiSuitIterator(InventoryPlayer inventory, World world, int x, int y, int z) {
      super(new ContainerSuitIterator(inventory, world, x, y, z));
      this.container = (ContainerSuitIterator)this.field_147002_h;
      this.field_147000_g = 188;
   }

   public void func_73866_w_() {
      super.func_73866_w_();
      if (this.iterationList == null) {
         this.iterations.clear();
      }

      this.iterationList = new GuiStringList<>(this, this.iterations, this.field_147003_i + 109, this.field_147009_r + 18, 52, 70)
         .setFormat(HeroIteration::getLocalizedIterName, t -> t.isVanity() ? (t.hasVanity(this.field_146297_k.field_71439_g) ? 16777045 : 6710886) : -1);
      this.field_147002_h.func_82847_b(this);
      this.field_147002_h.func_75132_a(this);
   }

   public void func_146281_b() {
      super.func_146281_b();
      this.field_147002_h.func_82847_b(this);
   }

   @Override
   public void elementClicked(int index, boolean doubleClick) {
      HeroIteration iter = this.iterations.get(index);
      if (iter != null && (!iter.isVanity() || iter.hasVanity(this.field_146297_k.field_71439_g))) {
         this.updateIteration(iter.getId());
      }
   }

   @Override
   public boolean isSelected(int index) {
      HeroIteration iter = this.iterations.get(index);
      return iter != null && iter.getId() == this.container.iterationId;
   }

   private boolean isUnlocked(HeroIteration iter) {
      return iter.isVanity() && !iter.hasVanity(this.field_146297_k.field_71439_g);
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
      SHNetworkManager.wrapper.sendToServer(new MessageSuitIteration(this.field_146297_k.field_71439_g, id));
   }

   public void func_71110_a(Container container, List list) {
      this.updateIterations();
   }

   public void func_71111_a(Container container, int slot, ItemStack stack) {
      this.updateIterations();
   }

   public void func_71112_a(Container container, int id, int value) {
      if (id == 0) {
         this.updateIterations();
      }
   }

   protected void func_146979_b(int mouseX, int mouseY) {
      String s = I18n.func_135052_a("gui.suit_iterator", new Object[0]);
      this.field_146289_q.func_78276_b(s, this.field_146999_f / 2 - this.field_146289_q.func_78256_a(s) / 2, 6, 4210752);
      this.field_146289_q.func_78276_b(I18n.func_135052_a("container.inventory", new Object[0]), 8, this.field_147000_g - 94, 4210752);
   }

   protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.field_146297_k.func_110434_K().func_110577_a(TEXTURES);
      this.func_73729_b(this.field_147003_i, this.field_147009_r, 0, 0, this.field_146999_f, this.field_147000_g);
      EntityRenderItemPlayer player = ClientRenderHandler.fakePlayer;
      if (player != null) {
         int x = this.field_147003_i + 80;
         int y = this.field_147009_r + 85;
         float scale = 30.0F;

         for (int i = 0; i < 4; i++) {
            player.field_71071_by.field_70460_b[i] = this.container.input.func_70301_a(3 - i);
         }

         player.setup(DisplayEntity.Type.ITERATOR_PREVIEW);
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

      this.iterationList.drawScreen(mouseX, mouseY, partialTicks);
   }

   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      super.func_73863_a(mouseX, mouseY, partialTicks);
      if (this.iterationList.hoveredIndex >= 0 && this.iterationList.hoveredIndex < this.iterations.size()) {
         HeroIteration iter = this.iterations.get(this.iterationList.hoveredIndex);
         if (iter != null && this.isUnlocked(iter)) {
            this.drawHoveringText(
               Arrays.asList(
                  EnumChatFormatting.RED + I18n.func_135052_a("gui.suit_iterator.locked.line1", new Object[0]),
                  EnumChatFormatting.RED
                     + I18n.func_135052_a("gui.suit_iterator.locked.line2", new Object[]{iter.getVanityUnlock().func_150951_e().func_150260_c()})
               ),
               mouseX,
               mouseY,
               this.field_146289_q
            );
         }
      }
   }
}
