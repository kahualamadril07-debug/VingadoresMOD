// Port fiel do original 1.7.10 (Fase 5f) - gameboii (save em arquivo).
package com.fiskmods.heroes.common.gameboii;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.function.Function;
import org.apache.commons.io.IOUtils;

public class GameboiiSave {
   public final Function<String, File> fileLocation;

   public GameboiiSave(Function<String, File> file) {
      this.fileLocation = file;
   }

   public void saveData(byte[] data, String game) throws Exception {
      File file = this.fileLocation.apply(game);
      if (!file.exists()) {
         file.getParentFile().mkdirs();
         file.createNewFile();
      }

      IOUtils.write(data, new FileOutputStream(file));
   }

   public byte[] loadData(String game) throws Exception {
      File file = this.fileLocation.apply(game);
      return file.exists() ? IOUtils.toByteArray(new FileInputStream(file)) : null;
   }
}
