package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.client.model.entity.ModelVillagerSH;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.fiskmods.heroes.client.compat.ModelBase;
import net.minecraft.client.renderer.entity.RenderVillager;

@SideOnly(Side.CLIENT)
public class RenderVillagerSH extends RenderVillager {
   public RenderVillagerSH() {
      this.mainModel = new ModelVillagerSH(0.0F);
      this.villagerModel = (ModelVillager)this.mainModel;
   }
}
