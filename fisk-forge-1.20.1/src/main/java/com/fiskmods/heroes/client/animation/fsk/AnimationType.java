package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.fsk.Var;
import java.util.List;
import java.util.function.Consumer;

public interface AnimationType<T> {
   ModelAnimationType.BipedAnimationType BIPED = new ModelAnimationType.BipedAnimationType();
   ModelAnimationType.TblAnimationType TBL = new ModelAnimationType.TblAnimationType();
   WingAnimationType WING = new WingAnimationType();

   void setup(T var1, Var var2, List<Consumer<T>> var3, List<Consumer<T>> var4);
}
