package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.client.model.entity.ModelVillagerSH;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.model.ModelVillager;
import net.minecraft.client.renderer.entity.RenderVillager;

@SideOnly(Side.CLIENT)
public class RenderVillagerSH extends RenderVillager {
   public RenderVillagerSH() {
      this.mainModel = new ModelVillagerSH(0.0F);
      this.villagerModel = (ModelVillager)this.mainModel;
   }
}
