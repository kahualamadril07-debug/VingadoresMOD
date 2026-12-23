package com.fiskmods.heroes.client.model.entity;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.common.villager.SHVillagers;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelVillager;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.animal.EntityVillager;

@SideOnly(Side.CLIENT)
public class ModelVillagerSH extends ModelVillager {
   public ModelRenderer villagerHat;

   public ModelVillagerSH(float f) {
      this(f, 0.0F, 64, 64);
   }

   public ModelVillagerSH(float f, float f1, int width, int height) {
      super(f, f1, width, height);
      this.villagerHat = new ModelRenderer(this).setTextureSize(width, height);
      this.villagerHat.setRotationPoint(0.0F, 0.0F + f1, 0.0F);
      this.villagerHat.setTextureOffset(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8, 10, 8, f + 0.5F);
   }

   public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
      super.render(entity, f, f1, f2, f3, f4, f5);
      if (entity instanceof EntityVillager && ((EntityVillager)entity).getProfession() == SHVillagers.PIZZA_CHEF_ID) {
         ModelBipedMultiLayer.sync(this.villagerHead, this.villagerHat);
         this.villagerHat.render(f5);
      }
   }
}
