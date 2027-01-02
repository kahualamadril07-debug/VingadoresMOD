package com.fiskmods.fisktag.common.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.neoforged.fml.loading.FMLPaths;

/**
 * Port de FTConfig (fisktag 1.7.10): config interna do cliente (progresso do tutorial).
 * NOTA (1.21.1): o Configuration do Forge 1.7 vira um properties simples no diretorio
 * de configs (mesma chave "completed_tutorial_steps"); o registro/load do proxy
 * original acontece sob demanda no HudElementTutorial.
 */
public class FTConfig {
   public static final String CATEGORY_INTERNAL = "Internal";
   private static final String KEY_COMPLETED = "completed_tutorial_steps";
   public static String[] tutorialCompletion = new String[0];
   private static boolean loaded;

   public FTConfig() {
   }

   private static Path file() {
      return FMLPaths.CONFIGDIR.get().resolve("fisktag_internal.properties");
   }

   public static synchronized void loadClient() {
      if (loaded) {
         return;
      }

      loaded = true;
      Path file = file();
      if (Files.exists(file)) {
         Properties props = new Properties();
         try (InputStream in = Files.newInputStream(file)) {
            props.load(in);
            String value = props.getProperty(KEY_COMPLETED, "");
            tutorialCompletion = value.isEmpty() ? new String[0] : value.split(",");
         } catch (IOException e) {
            // fiel: falha de leitura mantem a lista vazia do original
         }
      }
   }

   public static synchronized void save() {
      Properties props = new Properties();
      props.setProperty(KEY_COMPLETED, String.join(",", tutorialCompletion));
      try (OutputStream out = Files.newOutputStream(file())) {
         props.store(out, "FiskTag internal config");
      } catch (IOException e) {
         // fiel: falha de escrita nao interrompe o jogo
      }
   }
}
