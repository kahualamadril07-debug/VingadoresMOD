package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.pack.js.JSScript;
import com.fiskmods.heroes.util.FileHelper;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.regex.Pattern;
import javax.script.Bindings;
import javax.script.ScriptException;
import net.minecraft.resources.ResourceLocation;

/** Port fiel de HeroPackHeroLoader (1.7.10): carregador de heróis JS de heropack — lógica original integral; engine JS na fase 5. */
public class HeroPackHeroLoader implements IHeroPackObjectLoader {
   private final Pattern pattern = this.createPattern();

   public HeroPackHeroLoader() {
   }

   @Override
   public Pattern getPattern() {
      return this.pattern;
   }

   @Override
   public String fileExtension() {
      return "js";
   }

   @Override
   public String directory() {
      return "data/heroes/";
   }

   @Override
   public String name() {
      return "Hero";
   }

   @Override
   public byte index() {
      return 2;
   }

   @Override
   public void load(IHeroPack pack, ReloadContainer reload, ResourceLocation id, String raw) throws Exception {
      this.load(pack, reload, id, JSScript.compile(raw));
   }

   @Override
   public void load(IHeroPack pack, ReloadContainer reload, ResourceLocation id, Callable<InputStream> input, AbstractHeroPackSerializer serializer) throws Exception {
      try {
         HeroPackEngine.getNavigator().push(id.toString());
         if (serializer != null) {
            serializer.putData(this.index(), id, FileHelper.readLines(new BufferedReader(new InputStreamReader(input.call()))));
         }

         this.load(pack, reload, id, JSScript.compile(new InputStreamReader(input.call())));
      } finally {
         HeroPackEngine.getNavigator().back();
      }
   }

   // fiel: script JS do herói (JSHero + implement + init) — engine JS na fase 5 (script null → herói vazio)
   private void load(IHeroPack pack, ReloadContainer reload, ResourceLocation id, JSScript script) throws ScriptException, NoSuchMethodException {
      JSHero hero = new JSHero();
      AtomicBoolean hasEval = new AtomicBoolean();
      if (script != null) {
         script.requireBindings();
         script.bind("PackLoader", com.fiskmods.heroes.pack.accessor.JSPackLoader.INSTANCE);
         script.bind("implement", (Function<String, Bindings>)s -> this.implement(s, reload, hasEval));
         script.eval();
         hasEval.set(true);
         // fiel: script.invoke("init", hero) — engine JS na fase 5
      }

      pack.getHeroes().put(id, hero.new HeroJS());
   }

   private Bindings implement(String s, ReloadContainer reload, AtomicBoolean hasEval) {
      if (hasEval.get()) {
         throw new IllegalStateException("implement() cannot be invoked dynamically!");
      }

      try {
         ResourceLocation location = ResourceLocation.parse(s);
         if (location.getPath().startsWith("external/")) {
            location = ResourceLocation.fromNamespaceAndPath(location.getNamespace(), location.getPath().substring(9));
            if (reload.externals.heroes().containsKey(location)) {
               return reload.externals.heroes().get(location).instantiate();
            }
         }

         throw new FileNotFoundException("File not found: " + ResourceLocation.parse(s));
      } catch (Exception e) {
         throw new RuntimeException(String.format("Loading Hero External %s failed!", s), e);
      }
   }

   public static DamageProfile getDamageProfile(JSHero hero, String name) {
      return hero.damageProfiles.get(name);
   }
}
