package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.fsk.Var;
import java.util.List;
import java.util.function.Consumer;

/**
 * Port fiel de AnimationType (1.7.10).
 *
 * <p>NOTA (1.21.1): BIPED/TBL (ModelAnimationType) portados na fase 6a sobre
 * ModelBipedMultiLayer/ModelPart e TblModelBase/AbstractTblModelRenderer.</p>
 */
public interface AnimationType<T> {
   WingAnimationType WING = new WingAnimationType();
   ModelAnimationType.BipedAnimationType BIPED = new ModelAnimationType.BipedAnimationType();
   ModelAnimationType.TblAnimationType TBL = new ModelAnimationType.TblAnimationType();

   void setup(T var1, Var var2, List<Consumer<T>> var3, List<Consumer<T>> var4);
}
