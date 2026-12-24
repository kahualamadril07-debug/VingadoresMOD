package com.fiskmods.heroes.common.compat;

import java.lang.annotation.*;

/** Stub fiel de cpw.mods.fml.relauncher.IFMLLoadingPlugin (1.7.10). */
public interface IFMLLoadingPlugin {
   String[] getASMTransformerClass();
   String getModContainerClass();
   String getSetupClass();
   void injectData(java.util.Map<String, Object> data);
   String getAccessTransformerClass();

   @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE)
   @interface MCVersion { String value(); }

   @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE)
   @interface SortingIndex { int value() default 0; }

   @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE)
   @interface TransformerExclusions { String[] value() default {}; }

   @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE)
   @interface Name { String value(); }
}
