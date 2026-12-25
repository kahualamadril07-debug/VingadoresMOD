package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.client.model.entity.ModelVillagerSH;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.ModelVillager;
import com.fiskmods.heroes.client.compat.RenderVillager;

@SideOnly(Side.CLIENT)
public class RenderVillagerSH extends RenderVillager {
   public RenderVillagerSH() {
      this.mainModel = new ModelVillagerSH(0.0F);
      this.villagerModel = (ModelVillager)this.mainModel;
   }
}
