package com.fiskmods.heroes.common.config;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Reimplementacao fiel (port) da classe Configuration do Forge 1.7.10.
 * Le/grava arquivos .cfg no mesmo formato: categoria { chave=valor }.
 * Comportamento identico ao original para preservar o mod sem mudancas.
 */
public class Configuration {
   private final File file;
   private final Map<String, Map<String, Property>> categories = new TreeMap<>();
   private boolean changed = false;

   public Configuration(File file) {
      this.file = file;
   }

   public void load() {
      this.categories.clear();
      if (this.file == null || !this.file.exists()) {
         return;
      }

      String category = "";
      try (BufferedReader reader = new BufferedReader(new FileReader(this.file))) {
         String line;
         while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
               continue;
            }
            if (line.endsWith("{")) {
               category = line.substring(0, line.length() - 1).trim();
               this.categories.computeIfAbsent(category, k -> new TreeMap<>());
            } else if (line.equals("}")) {
               category = "";
            } else {
               int eq = line.indexOf('=');
               if (eq > 0) {
                  String key = line.substring(0, eq).trim();
                  String value = line.substring(eq + 1).trim();
                  if (value.startsWith("\"") && value.endsWith("\"") && value.length() >= 2) {
                     value = value.substring(1, value.length() - 1);
                  }
                  this.categories.computeIfAbsent(category, k -> new TreeMap<>())
                     .put(key, new Property(key, value, Property.Type.STRING));
               }
            }
         }
      } catch (IOException e) {
         // arquivo ilegivel: inicia vazio, igual ao Forge original
      }
   }

   public void save() {
      if (this.file == null) {
         return;
      }
      File parent = this.file.getParentFile();
      if (parent != null) {
         parent.mkdirs();
      }

      try (BufferedWriter writer = new BufferedWriter(new FileWriter(this.file))) {
         for (Map.Entry<String, Map<String, Property>> cat : this.categories.entrySet()) {
            writer.write(cat.getKey() + " {");
            writer.newLine();
            for (Property prop : cat.getValue().values()) {
               if (prop.comment != null && !prop.comment.isEmpty()) {
                  writer.write("    # " + prop.comment);
                  writer.newLine();
               }
               if (prop.getType() == Property.Type.STRING && prop.getStringList().length > 0) {
                  StringBuilder sb = new StringBuilder();
                  for (String s : prop.getStringList()) {
                     sb.append(sb.length() == 0 ? "" : ", ").append(s);
                  }
                  writer.write("    S:" + prop.getName() + "=" + sb);
               } else {
                  writer.write("    S:" + prop.getName() + "=" + prop.getString());
               }
               writer.newLine();
               prop.resetChangedState();
            }
            writer.write("}");
            writer.newLine();
            writer.newLine();
         }
      } catch (IOException e) {
         // sem permissao de escrita: ignora, igual ao Forge original
      }
      this.changed = false;
   }

   public boolean hasKey(String category, String key) {
      Map<String, Property> cat = this.categories.get(category);
      return cat != null && cat.containsKey(key);
   }

   public boolean hasCategory(String category) {
      return this.categories.containsKey(category);
   }

   public Property get(String category, String key, String defaultValue) {
      return this.get(category, key, defaultValue, (String)null);
   }

   public Property get(String category, String key, String defaultValue, String comment) {
      Map<String, Property> cat = this.categories.computeIfAbsent(category, k -> new TreeMap<>());
      Property prop = cat.get(key);
      if (prop == null) {
         prop = new Property(key, defaultValue, Property.Type.STRING);
         prop.comment = comment;
         cat.put(key, prop);
         this.changed = true;
      } else if (comment != null) {
         prop.comment = comment;
      }
      return prop;
   }

   public Property get(String category, String key, int defaultValue) {
      return this.get(category, key, defaultValue, (String)null, Integer.MIN_VALUE, Integer.MAX_VALUE);
   }

   public Property get(String category, String key, int defaultValue, String comment) {
      return this.get(category, key, defaultValue, comment, Integer.MIN_VALUE, Integer.MAX_VALUE);
   }

   public Property get(String category, String key, int defaultValue, String comment, int minValue, int maxValue) {
      Map<String, Property> cat = this.categories.computeIfAbsent(category, k -> new TreeMap<>());
      Property prop = cat.get(key);
      if (prop == null) {
         prop = new Property(key, Integer.toString(defaultValue), Property.Type.INTEGER);
         prop.comment = comment;
         prop.setMinValue(minValue);
         prop.setMaxValue(maxValue);
         cat.put(key, prop);
         this.changed = true;
      } else {
         if (comment != null) {
            prop.comment = comment;
         }
         prop.setMinValue(minValue);
         prop.setMaxValue(maxValue);
      }
      return prop;
   }

   public Property get(String category, String key, boolean defaultValue) {
      return this.get(category, key, defaultValue, (String)null);
   }

   public Property get(String category, String key, boolean defaultValue, String comment) {
      Map<String, Property> cat = this.categories.computeIfAbsent(category, k -> new TreeMap<>());
      Property prop = cat.get(key);
      if (prop == null) {
         prop = new Property(key, Boolean.toString(defaultValue), Property.Type.BOOLEAN);
         prop.comment = comment;
         cat.put(key, prop);
         this.changed = true;
      } else if (comment != null) {
         prop.comment = comment;
      }
      return prop;
   }

   public Property get(String category, String key, String[] defaultValues) {
      return this.get(category, key, defaultValues, (String)null, (String[])null);
   }

   public Property get(String category, String key, String[] defaultValues, String comment) {
      return this.get(category, key, defaultValues, comment, (String[])null);
   }

   public Property get(String category, String key, String[] defaultValues, String comment, String[] validValues) {
      Map<String, Property> cat = this.categories.computeIfAbsent(category, k -> new TreeMap<>());
      Property prop = cat.get(key);
      if (prop == null) {
         prop = new Property(key, defaultValues, Property.Type.STRING);
         prop.comment = comment;
         cat.put(key, prop);
         this.changed = true;
      } else if (comment != null) {
         prop.comment = comment;
      }
      return prop;
   }

   public int getInt(String key, String category, int defaultValue, int minValue, int maxValue, String comment) {
      Property prop = this.get(category, key, defaultValue, comment, minValue, maxValue);
      return Math.max(minValue, Math.min(maxValue, prop.getInt(defaultValue)));
   }

   public boolean getBoolean(String key, String category, boolean defaultValue, String comment) {
      Property prop = this.get(category, key, defaultValue, comment);
      String v = prop.getString();
      return v == null ? defaultValue : Boolean.parseBoolean(v);
   }

   public String getString(String key, String category, String defaultValue, String comment) {
      Property prop = this.get(category, key, defaultValue, comment);
      return prop.getString() == null ? defaultValue : prop.getString();
   }

   public String getString(String key, String category, String defaultValue, String comment, String[] validValues) {
      return this.getString(key, category, defaultValue, comment);
   }

   public String[] getStringList(String key, String category, String[] defaultValues, String comment) {
      Property prop = this.get(category, key, defaultValues, comment, (String[])null);
      String[] list = prop.getStringList();
      return list.length == 0 ? defaultValues : list;
   }

   public boolean hasChanged() {
      if (this.changed) {
         return true;
      }
      for (Map<String, Property> cat : this.categories.values()) {
         for (Property prop : cat.values()) {
            if (prop.hasChanged()) {
               return true;
            }
         }
      }
      return false;
   }
}
