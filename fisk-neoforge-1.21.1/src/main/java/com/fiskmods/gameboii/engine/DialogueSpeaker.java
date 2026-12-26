// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.engine;

import com.fiskmods.gameboii.resource.ImageResource;
import java.util.function.Supplier;

public class DialogueSpeaker {
   public final String name;
   public final Supplier<ImageResource> resource;

   public DialogueSpeaker(String name, Supplier<ImageResource> resource) {
      this.name = name;
      this.resource = resource;
   }

   public DialogueSpeaker(String name, ImageResource resource) {
      this(name, () -> resource);
   }
}
