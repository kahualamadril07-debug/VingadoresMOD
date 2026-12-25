package com.fiskmods.heroes.common.compat;

import java.lang.annotation.*;

/** Stub fiel de cpw.mods.fml.common.Mod (1.7.10) — anotacoes removidas no Forge 1.20.1. */
public @interface Mod {
   String modid() default "";
   String name() default "";
   String version() default "";
   String dependencies() default "";
   String acceptedMinecraftVersions() default "";
   @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.FIELD) @interface Instance { String value() default ""; }
   @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) @interface EventHandler { }
   @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE) @interface AcceptRemote { }
   @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE) @interface Mod$EventBusSubscriber { String modid() default ""; }
}
