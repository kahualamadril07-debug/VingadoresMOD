package com.fiskmods.heroes.common.compat;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Fiel a cpw.mods.fml.relauncher.SideOnly (1.7.10) — anotacao de lado. */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.CONSTRUCTOR})
public @interface SideOnly {
   com.fiskmods.heroes.common.network.Side value() default com.fiskmods.heroes.common.network.Side.CLIENT;
}
