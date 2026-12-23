package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.fsk.Var;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public abstract class ModelAnimationType<T extends ModelBase> implements AnimationType<T> {
   private static final Pattern PATTERN = Pattern.compile("(.+)_(rot|pos)([X-Z])");
   private static final Function[] GETTERS = new Function[6];
   private static final BiConsumer[] SETTERS = new BiConsumer[6];

   public ModelAnimationType() {
   }

   public abstract Function<T, ModelRenderer> setup(T var1, String var2);

   public void setup(T setup, Var var, List<Consumer<T>> getters, List<Consumer<T>> setters) {
      Matcher m = PATTERN.matcher(var.name);
      if (m.matches()) {
         Function<T, ModelRenderer> func = this.setup(setup, m.group(1));
         if (func != null) {
            int i = m.group(2).equals("rot") ? 0 : 1;
            int j = i * 3 + 2 - 90 + m.group(3).charAt(0);
            setters.add(t -> SETTERS[j].accept(func.apply(t), var.getAsDouble()));
            getters.add(t -> var.accept(((Double)GETTERS[j].apply(func.apply(t))).doubleValue()));
         }
      }
   }

   static {
      GETTERS[0] = r -> (double)r.rotateAngleX;
      GETTERS[1] = r -> (double)r.rotateAngleY;
      GETTERS[2] = r -> (double)r.rotateAngleZ;
      GETTERS[3] = r -> (double)r.rotationPointX;
      GETTERS[4] = r -> (double)r.rotationPointY;
      GETTERS[5] = r -> (double)r.rotationPointZ;
      SETTERS[0] = (r, d) -> r.rotateAngleX = d.floatValue();
      SETTERS[1] = (r, d) -> r.rotateAngleY = d.floatValue();
      SETTERS[2] = (r, d) -> r.rotateAngleZ = d.floatValue();
      SETTERS[3] = (r, d) -> r.rotationPointX = d.floatValue();
      SETTERS[4] = (r, d) -> r.rotationPointY = d.floatValue();
      SETTERS[5] = (r, d) -> r.rotationPointZ = d.floatValue();
   }

   static class BipedAnimationType extends ModelAnimationType<HumanoidModel> {
      BipedAnimationType() {
      }

      public Function<HumanoidModel, ModelRenderer> setup(HumanoidModel setup, String s) {
         BodyPart part = BodyPart.get(s);
         return part != null ? part::getPart : null;
      }
   }

   static class TblAnimationType extends ModelAnimationType<TblModelBase> {
      TblAnimationType() {
      }

      public Function<TblModelBase, ModelRenderer> setup(TblModelBase setup, String s) {
         ModelRenderer r = setup.get(s);
         return r != null ? t -> r : null;
      }
   }
}
