package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.container.ContainerDisplayStand;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiDisplayStand extends GuiContainer {
   private static final ResourceLocation TEXTURES = new ResourceLocation("fiskheroes", "textures/gui/container/display_stand.png");
   private final TileEntityDisplayStand tileentity;

   public GuiDisplayStand(InventoryPlayer inventoryPlayer, TileEntityDisplayStand tile) {
      super(new ContainerDisplayStand(inventoryPlayer, tile));
      this.tileentity = tile;
      this.field_147000_g = 176;
   }

   protected void func_146979_b(int mouseX, int mouseY) {
      String s = I18n.func_135052_a(this.tileentity.func_145825_b(), new Object[0]);
      this.field_146289_q.func_78276_b(s, this.field_146999_f / 2 - this.field_146289_q.func_78256_a(s) / 2, 6, 4210752);
      this.field_146289_q.func_78276_b(I18n.func_135052_a("container.inventory", new Object[0]), 8, this.field_147000_g - 94, 4210752);
   }

   protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.field_146297_k.func_110434_K().func_110577_a(TEXTURES);
      this.func_73729_b(this.field_147003_i, this.field_147009_r, 0, 0, this.field_146999_f, this.field_147000_g);
      GuiInventory.func_147046_a(
         this.field_147003_i + 124,
         this.field_147009_r + 85,
         30,
         this.field_147003_i + 124 - mouseX,
         this.field_147009_r + 85 - 50 - mouseY,
         this.field_146297_k.field_71439_g
      );
   }
}
