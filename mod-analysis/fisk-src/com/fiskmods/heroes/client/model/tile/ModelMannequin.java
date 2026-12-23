package com.fiskmods.heroes.client.model.tile;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;

public class ModelMannequin extends ModelBiped {
   public ModelMannequin(float f, boolean mirror) {
      this(0.0F, f, mirror);
   }

   public ModelMannequin(float scale, float f, boolean mirror) {
      this(scale, 0.0F, f, 64, mirror ? 32 : 64, mirror);
   }

   public ModelMannequin(float scale, float f, float f1, int width, int height, boolean mirror) {
      super(scale, f, width, height);
      this.field_78090_t = width;
      this.field_78089_u = height;
      this.field_78122_k = new ModelRenderer(this, 0, 0);
      this.field_78122_k.func_78790_a(-5.0F, 0.0F, -1.0F, 10, 16, 1, scale);
      this.field_78121_j = new ModelRenderer(this, 24, 0);
      this.field_78121_j.func_78790_a(-3.0F, -6.0F, -1.0F, 6, 6, 1, scale);
      this.field_78116_c = new ModelRenderer(this, 0, 0);
      this.field_78116_c.func_78790_a(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale);
      this.field_78116_c.func_78793_a(0.0F, 0.0F + f, 0.0F);
      this.field_78114_d = new ModelRenderer(this, 32, 0);
      this.field_78114_d.func_78790_a(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale + f1);
      this.field_78114_d.func_78793_a(0.0F, 0.0F + f, 0.0F);
      this.field_78115_e = new ModelRenderer(this, 16, 16);
      this.field_78115_e.func_78790_a(-4.0F, 0.0F, -2.0F, 8, 12, 4, scale);
      this.field_78115_e.func_78793_a(0.0F, 0.0F + f, 0.0F);
      this.field_78112_f = new ModelRenderer(this, 40, 16);
      this.field_78112_f.func_78790_a(-3.0F, -2.0F, -2.0F, 4, 12, 4, scale);
      this.field_78112_f.func_78793_a(-5.0F, 2.0F + f, 0.0F);
      this.field_78123_h = new ModelRenderer(this, 0, 16);
      this.field_78123_h.func_78790_a(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale);
      this.field_78123_h.func_78793_a(-1.9F, 12.0F + f, 0.0F);
      this.field_78113_g = mirror ? new ModelRenderer(this, 40, 16) : new ModelRenderer(this, 32, 48);
      this.field_78113_g.field_78809_i = mirror;
      this.field_78113_g.func_78790_a(-1.0F, -2.0F, -2.0F, 4, 12, 4, scale);
      this.field_78113_g.func_78793_a(5.0F, 2.0F + f, 0.0F);
      this.field_78124_i = mirror ? new ModelRenderer(this, 0, 16) : new ModelRenderer(this, 16, 48);
      this.field_78124_i.field_78809_i = mirror;
      this.field_78124_i.func_78790_a(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale);
      this.field_78124_i.func_78793_a(1.9F, 12.0F + f, 0.0F);
   }
}
