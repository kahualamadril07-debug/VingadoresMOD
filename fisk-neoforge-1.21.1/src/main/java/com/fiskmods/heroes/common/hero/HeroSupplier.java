package com.fiskmods.heroes.common.hero;

/** Port fiel (1:1) de HeroSupplier (1.7.10) — anotacao dos fornecedores nativos de herois. */

import com.fiskmods.heroes.pack.HeroPack;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface HeroSupplier {
   String value();

   Class<? extends HeroPack> packClass() default HeroPack.class;
}
