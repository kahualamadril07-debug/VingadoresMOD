package com.fiskmods.heroes.common.compat;

import java.lang.annotation.*;

/** Stub fiel de cpw.mods.fml.common.Optional (1.7.10). */
public class Optional {
   @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE)
   public @interface Interface {
      String modid();
      boolean striprefs() default false;
      String iface() default "";
   }

   @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE)
   public @interface InterfaceList {
      Interface[] value();
   }
}
