package com.fiskmods.heroes.pack.js;

import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.util.FileHelper;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import javax.script.Bindings;
import javax.script.Compilable;
import javax.script.CompiledScript;
import javax.script.ScriptEngine;
import javax.script.ScriptException;
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;

/** Port fiel de JSExecutor (1.7.10): engine JS (Nashorn) dos heropacks.
 *  NOTA (1.21.1): Nashorn saiu do JDK — usa a lib standalone org.openjdk.nashorn:nashorn-core
 *  (build.gradle) com import direto, em vez da reflexao Class.forName do original;
 *  mesmos argumentos (--optimistic-types da config, --no-java). */
public enum JSExecutor {
   INSTANCE;

   private final ScriptEngine engine;

   JSExecutor() {
      String[] args = new String[] {"--optimistic-types=" + SHConfig.jsOptimisticTypes, "--no-java"};

      try {
         this.engine = new NashornScriptEngineFactory().getScriptEngine(args);
      } catch (Exception e) {
         throw new IllegalStateException("Nashorn JavaScript engine == null", e);
      }
   }

   public static Bindings createBindings() {
      return INSTANCE.engine.createBindings();
   }

   public static Bindings copyBindings(Bindings b) {
      Bindings copy = INSTANCE.engine.createBindings();
      copy.putAll(b);
      return copy;
   }

   public static CompiledScript compile(String script) throws ScriptException {
      return ((Compilable) INSTANCE.engine).compile(JSArrowFuncConverter.convert(script));
   }

   public static CompiledScript compile(Reader reader) throws ScriptException, IOException {
      String script = FileHelper.readLines(new BufferedReader(reader));
      return compile(script);
   }
}
