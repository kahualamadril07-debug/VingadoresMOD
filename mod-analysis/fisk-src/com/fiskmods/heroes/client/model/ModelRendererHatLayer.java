package com.fiskmods.heroes.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;

public class ModelRendererHatLayer extends ModelRenderer {
   private static final ModelBiped MODEL_DUMMY = new ModelBiped();
   private final ModelBiped modelBiped;
   private final ModelRenderer parent;
   private final ModelRenderer hatLayer;

   public ModelRendererHatLayer(ModelBiped model, ModelRenderer headwear) {
      super(MODEL_DUMMY, model.field_78114_d.field_78802_n);
      MODEL_DUMMY.field_78092_r.clear();
      this.parent = model.field_78114_d;
      this.hatLayer = headwear;
      this.modelBiped = model;
      sync(this.parent, this);
      this.func_78787_b(model.field_78090_t, model.field_78089_u);
   }

   public void func_78792_a(ModelRenderer p_78792_1_) {
      this.parent.func_78792_a(p_78792_1_);
      this.field_78805_m = this.parent.field_78805_m;
   }

   public ModelRenderer func_78784_a(int p_78784_1_, int p_78784_2_) {
      if (this.parent != null) {
         this.parent.func_78784_a(p_78784_1_, p_78784_2_);
         super.func_78784_a(p_78784_1_, p_78784_2_);
      }

      return this;
   }

   public ModelRenderer func_78786_a(String p_78786_1_, float p_78786_2_, float p_78786_3_, float p_78786_4_, int p_78786_5_, int p_78786_6_, int p_78786_7_) {
      this.parent.func_78786_a(p_78786_1_, p_78786_2_, p_78786_3_, p_78786_4_, p_78786_5_, p_78786_6_, p_78786_7_);
      this.field_78804_l = this.parent.field_78804_l;
      return this;
   }

   public ModelRenderer func_78789_a(float p_78789_1_, float p_78789_2_, float p_78789_3_, int p_78789_4_, int p_78789_5_, int p_78789_6_) {
      this.parent.func_78789_a(p_78789_1_, p_78789_2_, p_78789_3_, p_78789_4_, p_78789_5_, p_78789_6_);
      this.field_78804_l = this.parent.field_78804_l;
      return this;
   }

   public void func_78790_a(float p_78790_1_, float p_78790_2_, float p_78790_3_, int p_78790_4_, int p_78790_5_, int p_78790_6_, float p_78790_7_) {
      this.parent.func_78790_a(p_78790_1_, p_78790_2_, p_78790_3_, p_78790_4_, p_78790_5_, p_78790_6_, p_78790_7_);
      this.field_78804_l = this.parent.field_78804_l;
   }

   public void func_78793_a(float p_78793_1_, float p_78793_2_, float p_78793_3_) {
      this.parent.func_78793_a(p_78793_1_, p_78793_2_, p_78793_3_);
      super.func_78793_a(p_78793_1_, p_78793_2_, p_78793_3_);
   }

   @SideOnly(Side.CLIENT)
   public void func_78785_a(float p_78785_1_) {
      sync(this, this.parent);
      ModelBipedMultiLayer.sync(this, this.hatLayer);
      this.hatLayer.func_78785_a(p_78785_1_);
   }

   @SideOnly(Side.CLIENT)
   public void func_78791_b(float p_78791_1_) {
      sync(this, this.parent);
      ModelBipedMultiLayer.sync(this, this.hatLayer);
      this.hatLayer.func_78791_b(p_78791_1_);
   }

   @SideOnly(Side.CLIENT)
   public void func_78794_c(float p_78794_1_) {
      sync(this, this.parent);
      this.parent.func_78794_c(p_78794_1_);
   }

   public ModelRenderer func_78787_b(int p_78787_1_, int p_78787_2_) {
      if (this.parent != null) {
         this.parent.func_78787_b(p_78787_1_, p_78787_2_);
         super.func_78787_b(p_78787_1_, p_78787_2_);
      }

      return this;
   }

   public ModelRenderer reset() {
      sync(this, this.parent);
      return this.parent;
   }

   private static void sync(ModelRenderer from, ModelRenderer to) {
      to.field_78801_a = from.field_78801_a;
      to.field_78799_b = from.field_78799_b;
      to.field_78800_c = from.field_78800_c;
      to.field_78797_d = from.field_78797_d;
      to.field_78798_e = from.field_78798_e;
      to.field_78795_f = from.field_78795_f;
      to.field_78796_g = from.field_78796_g;
      to.field_78808_h = from.field_78808_h;
      to.field_82906_o = from.field_82906_o;
      to.field_82908_p = from.field_82908_p;
      to.field_82907_q = from.field_82907_q;
      to.field_78809_i = from.field_78809_i;
      to.field_78806_j = from.field_78806_j;
      to.field_78804_l = from.field_78804_l;
      to.field_78805_m = from.field_78805_m;
   }
}
