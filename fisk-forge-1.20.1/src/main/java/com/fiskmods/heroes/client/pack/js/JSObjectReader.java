package com.fiskmods.heroes.client.pack.js;

import com.fiskmods.heroes.client.pack.HPObjectReader;
import com.fiskmods.heroes.util.FileHelper;
import com.fiskmods.heroes.util.function.HandledFunction;
import java.io.BufferedReader;
import java.io.Reader;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.resources.ResourceLocation;

public class JSObjectReader<T extends JSObject<T, ?>> extends HPObjectReader<T> {
   private HandledFunction<String, T, Exception> constructor;

   public JSObjectReader(HandledFunction<String, T, Exception> constr, String name, String dir) {
      super(name, dir);
      this.constructor = constr;
   }

   @Override
   protected String getFileType() {
      return "js";
   }

   protected T constructObj(IResourceManager manager, Reader reader, ResourceLocation location) throws Exception {
      return this.constructor.apply(FileHelper.readLines(new BufferedReader(reader)));
   }
}
