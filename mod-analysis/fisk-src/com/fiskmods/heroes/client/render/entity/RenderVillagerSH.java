package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.client.model.entity.ModelVillagerSH;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelVillager;
import net.minecraft.client.renderer.entity.RenderVillager;

@SideOnly(Side.CLIENT)
public class RenderVillagerSH extends RenderVillager {
   public RenderVillagerSH() {
      this.field_77045_g = new ModelVillagerSH(0.0F);
      this.field_77056_a = (ModelVillager)this.field_77045_g;
   }
}
