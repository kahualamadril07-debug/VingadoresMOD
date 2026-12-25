package com.fiskmods.heroes.pack;

import java.io.InputStream;
import java.util.concurrent.Callable;
import java.util.regex.Pattern;
import net.minecraft.resources.ResourceLocation;

/** Port fiel de IHeroPackObjectLoader (1.7.10): carregador de objetos de heropack — interface original. */
public interface IHeroPackObjectLoader {
   Pattern getPattern();

   default Pattern createPattern() {
      return Pattern.compile(String.format("^assets\\/([a-z_0-9]+)\\/%s([a-z_0-9]+)\\.%s$", this.directory().replaceAll("\\/", "\\/"), this.fileExtension()));
   }

   String fileExtension();

   String directory();

   String name();

   byte index();

   void load(IHeroPack pack, ReloadContainer reload, ResourceLocation id, String raw) throws Exception;

   void load(IHeroPack pack, ReloadContainer reload, ResourceLocation id, Callable<InputStream> input, AbstractHeroPackSerializer serializer) throws Exception;
}
