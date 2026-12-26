// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.engine;

import com.fiskmods.gameboii.graphics.AbstractFormattedText;
import com.fiskmods.gameboii.graphics.DynamicFormattedText;
import com.fiskmods.gameboii.graphics.FormattedText;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DialogueBuilder {
   private static final Pattern PATTERN = Pattern.compile("<h>(.+?)<\\/h>");
   private final Color highlight;

   public DialogueBuilder(Color color) {
      this.highlight = color;
   }

   private AbstractFormattedText format(String s, Color c, Supplier<Object[]> args) {
      return args != null ? new DynamicFormattedText(() -> String.format(s, args.get()), c) : new FormattedText(s, c);
   }

   public Dialogue build(DialogueSpeaker speaker, Dialogue prev, String in, Supplier<Object[]> args) {
      List<AbstractFormattedText> list = new ArrayList<>();
      String[] astring = in.split("\\\n");

      for (String line : astring) {
         Matcher m = PATTERN.matcher(line);
         AbstractFormattedText text = null;

         int lastEnd;
         for (lastEnd = 0; m.find(); lastEnd = m.end()) {
            String s = line.substring(lastEnd, m.start());
            if (text == null) {
               text = this.format(s, null, args);
            } else {
               text.add(this.format(s, null, args));
            }

            text.add(this.format(m.group(1), this.highlight, args));
         }

         String s = line.substring(lastEnd);
         if (!s.isEmpty()) {
            if (text == null) {
               text = this.format(s, null, args);
            } else {
               text.add(this.format(s, null, args));
            }
         }

         if (text != null) {
            list.add(text);
         }
      }

      return new Dialogue(speaker, prev, list.toArray(new AbstractFormattedText[0]));
   }

   public Dialogue build(DialogueSpeaker speaker, Dialogue prev, String in) {
      return this.build(speaker, prev, in, null);
   }
}
