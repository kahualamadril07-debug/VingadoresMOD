package com.fiskmods.heroes.pack.js;

import com.fiskmods.heroes.pack.js.JSScript;
import javax.script.Bindings;
import javax.script.ScriptException;

/** Port fiel de ExternalFile (1.7.10): arquivo JS externo — lógica original integral; engine JS na fase 5. */
public class ExternalFile {
   private final String raw;
   private Bindings bindings;

   public ExternalFile(String raw) {
      this.raw = raw;
   }

   public Bindings instantiate() throws ScriptException {
      if (this.bindings != null) {
         return this.bindings;
      }

      JSScript script = JSScript.compile(this.raw).requireBindings();
      script.bind("PackLoader", com.fiskmods.heroes.pack.accessor.JSPackLoader.INSTANCE);
      script.eval();
      return this.bindings = script.bindings;
   }
}
