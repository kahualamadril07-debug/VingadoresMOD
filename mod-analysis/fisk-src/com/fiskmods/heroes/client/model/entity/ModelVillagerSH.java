package com.fiskmods.heroes.client.model.entity;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.common.villager.SHVillagers;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelVillager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityVillager;

@SideOnly(Side.CLIENT)
public class ModelVillagerSH extends ModelVillager {
   public ModelRenderer villagerHat;

   public ModelVillagerSH(float f) {
      this(f, 0.0F, 64, 64);
   }

   public ModelVillagerSH(float f, float f1, int width, int height) {
      super(f, f1, width, height);
      this.villagerHat = new ModelRenderer(this).func_78787_b(width, height);
      this.villagerHat.func_78793_a(0.0F, 0.0F + f1, 0.0F);
      this.villagerHat.func_78784_a(32, 0).func_78790_a(-4.0F, -10.0F, -4.0F, 8, 10, 8, f + 0.5F);
   }

   public void func_78088_a(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
      super.func_78088_a(entity, f, f1, f2, f3, f4, f5);
      if (entity instanceof EntityVillager && ((EntityVillager)entity).func_70946_n() == SHVillagers.PIZZA_CHEF_ID) {
         ModelBipedMultiLayer.sync(this.field_78191_a, this.villagerHat);
         this.villagerHat.func_78785_a(f5);
      }
   }
}
