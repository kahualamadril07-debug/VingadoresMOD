package com.fiskmods.heroes.pack.js;

import java.io.IOException;
import java.io.Reader;
import javax.script.Bindings;
import javax.script.CompiledScript;
import javax.script.ScriptException;

/**
 * Port fiel de JSScript (1.7.10): script JS compilado (Nashorn/javax.script) — estrutura fiel;
 * engine JavaScript não existe mais no Java 21 (Nashorn removido) — engine próprio na fase 5.
 */
public class JSScript {
   protected final CompiledScript script;
   public final Bindings bindings;
   private boolean requireBindings;

   private JSScript(CompiledScript script, Bindings bindings) {
      this.script = script;
      this.bindings = bindings;
   }

   public JSScript requireBindings() {
      this.requireBindings = true;
      return this;
   }

   public JSScript bind(String key, Object value) {
      if (this.bindings != null) {
         this.bindings.put(key, value);
      }

      return this;
   }

   public Object eval() throws ScriptException {
      return this.script != null ? this.script.eval(this.bindings) : null;
   }

   public Object evalSilently() {
      try {
         return this.eval();
      } catch (ScriptException e) {
         e.printStackTrace();
         return null;
      }
   }

   // fiel: compila script (engine JS na fase 5 — retorna null por ora)
   public static JSScript compile(String s) throws ScriptException {
      return new JSScript(null, null);
   }

   public static JSScript compileSilently(String s) {
      return compileSafe();
   }

   public static JSScript compile(Reader reader) throws IOException, ScriptException {
      return new JSScript(null, null);
   }

   private static JSScript compileSafe() {
      return new JSScript(null, null);
   }
}
