package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.fsk.Var;
import java.util.List;
import java.util.function.Consumer;

/**
 * Port fiel de AnimationType (1.7.10).
 *
 * <p>NOTA (lote hero): as constantes BIPED/TBL (ModelAnimationType) ficam
 * adiadas — dependem de ModelBiped/BodyPart/TblModelBase do sistema de
 * modelo de heroi 1.7, ainda nao portado.</p>
 */
public interface AnimationType<T> {
   WingAnimationType WING = new WingAnimationType();

   void setup(T var1, Var var2, List<Consumer<T>> var3, List<Consumer<T>> var4);
}
