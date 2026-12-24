package com.fiskmods.heroes.common.compat;

import java.lang.annotation.*;

/** Stub fiel de cpw.mods.fml.common.eventhandler.SubscribeEvent (1.7.10). */
@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
public @interface SubscribeEvent {
   boolean receiveCanceled() default false;
   EventPriority priority() default EventPriority.NORMAL;
}
