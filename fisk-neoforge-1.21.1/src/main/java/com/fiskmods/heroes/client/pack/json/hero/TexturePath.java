// Port fiel do original 1.7.10 (Fase 6d) - caminho de textura com placeholders <getter>.
// NOTA (1.21.1): StringUtils.isBlank -> StringUtil.isBlank; ResourceLocation
// via parse (o construtor String do 1.7 nao existe mais).
package com.fiskmods.heroes.client.pack.json.hero;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringUtil;

public class TexturePath {
   private static final Pattern PATTERN = Pattern.compile("<(\\w+)>?");
   protected final String key;
   protected final String raw;
   protected final String path;
   public final String textureDir;

   protected TexturePath(ResourceVarTx tx, String s) {
      Matcher m = PATTERN.matcher(s);
      this.key = s;

      while (m.find()) {
         int i = tx.indexOf(m.group(1));
         if (i >= 0) {
            s = s.replace(m.group(), "%" + i + "$s");
         }
      }

      this.path = format(this.raw = s, this.textureDir = tx.textureDir);
   }

   public void load(TextureManager manager, ResourceVarTx tx, Map<String, String> perm) {
      tx.load(manager, ResourceLocation.parse(this.formatPath(perm.values().toArray())));
   }

   public String formatRaw(Object... args) {
      return args != null && args.length > 0 ? String.format(this.raw, args) : this.raw;
   }

   public String formatPath(Object... args) {
      return args != null && args.length > 0 ? String.format(this.path, args) : this.path;
   }

   public static TexturePath of(ResourceVarTx tx, String s) {
      return tx != null && !StringUtil.isBlank(s) ? new TexturePath(tx, s) : null;
   }

   public static String format(String s, String textureDir) {
      int i = s.indexOf(58);
      return i >= 0 ? s.substring(0, i + 1) + textureDir + s.substring(i + 1, s.length()) + ".png" : textureDir + s + ".png";
   }

   @Override
   public String toString() {
      return "{\"\"" + this.key + "\" = \"" + this.path + "\"}";
   }
}
