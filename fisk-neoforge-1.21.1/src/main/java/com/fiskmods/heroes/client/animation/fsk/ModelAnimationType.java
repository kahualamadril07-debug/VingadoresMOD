// Port fiel do original 1.7.10 (Fase 6a) - tipo de animacao FSK para modelos bipede/tbl.
package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.fsk.Var;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.model.AbstractTblModelRenderer;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.model.geom.ModelPart;

/**
 * NOTA (1.21.1): no 1.7 T era ModelBase e as pecas eram ModelRenderer
 * (arrays GETTERS/SETTERS unicos); aqui o tipo generico extra P e a peca
 * (ModelPart no BIPED, AbstractTblModelRenderer no TBL) e os arrays viram
 * getField/setField por subtipo, com os mesmos indices 0-5 do original
 * (rotX/Y/Z, posX/Y/Z). O regex de nomes e o calculo de indice sao literais.
 */
public abstract class ModelAnimationType<T, P> implements AnimationType<T> {
   private static final Pattern PATTERN = Pattern.compile("(.+)_(rot|pos)([X-Z])");

   public ModelAnimationType() {
   }

   public abstract Function<T, P> setup(T var1, String var2);

   protected abstract double getField(P var1, int var2);

   protected abstract void setField(P var1, int var2, double var3);

   @Override
   public void setup(T setup, Var var, List<Consumer<T>> getters, List<Consumer<T>> setters) {
      Matcher m = PATTERN.matcher(var.name);
      if (m.matches()) {
         Function<T, P> func = this.setup(setup, m.group(1));
         if (func != null) {
            int i = m.group(2).equals("rot") ? 0 : 1;
            int j = i * 3 + 2 - 90 + m.group(3).charAt(0);
            setters.add(t -> this.setField(func.apply(t), j, var.getAsDouble()));
            getters.add(t -> var.accept(this.getField(func.apply(t), j)));
         }
      }
   }

   static class BipedAnimationType extends ModelAnimationType<ModelBipedMultiLayer, ModelPart> {
      BipedAnimationType() {
      }

      @Override
      protected double getField(ModelPart part, int index) {
         switch (index) {
            case 0:
               return part.xRot;
            case 1:
               return part.yRot;
            case 2:
               return part.zRot;
            case 3:
               return part.x;
            case 4:
               return part.y;
            default:
               return part.z;
         }
      }

      @Override
      protected void setField(ModelPart part, int index, double value) {
         switch (index) {
            case 0:
               part.xRot = (float)value;
               break;
            case 1:
               part.yRot = (float)value;
               break;
            case 2:
               part.zRot = (float)value;
               break;
            case 3:
               part.x = (float)value;
               break;
            case 4:
               part.y = (float)value;
               break;
            default:
               part.z = (float)value;
               break;
         }
      }

      public Function<ModelBipedMultiLayer, ModelPart> setup(ModelBipedMultiLayer setup, String s) {
         BodyPart part = BodyPart.get(s);
         return part != null ? part::getPart : null;
      }
   }

   static class TblAnimationType extends ModelAnimationType<TblModelBase, AbstractTblModelRenderer> {
      TblAnimationType() {
      }

      @Override
      protected double getField(AbstractTblModelRenderer part, int index) {
         switch (index) {
            case 0:
               return part.rotateAngleX;
            case 1:
               return part.rotateAngleY;
            case 2:
               return part.rotateAngleZ;
            case 3:
               return part.rotationPointX;
            case 4:
               return part.rotationPointY;
            default:
               return part.rotationPointZ;
         }
      }

      @Override
      protected void setField(AbstractTblModelRenderer part, int index, double value) {
         switch (index) {
            case 0:
               part.rotateAngleX = (float)value;
               break;
            case 1:
               part.rotateAngleY = (float)value;
               break;
            case 2:
               part.rotateAngleZ = (float)value;
               break;
            case 3:
               part.rotationPointX = (float)value;
               break;
            case 4:
               part.rotationPointY = (float)value;
               break;
            default:
               part.rotationPointZ = (float)value;
               break;
         }
      }

      public Function<TblModelBase, AbstractTblModelRenderer> setup(TblModelBase setup, String s) {
         AbstractTblModelRenderer r = setup.get(s);
         return r != null ? t -> r : null;
      }
   }
}
