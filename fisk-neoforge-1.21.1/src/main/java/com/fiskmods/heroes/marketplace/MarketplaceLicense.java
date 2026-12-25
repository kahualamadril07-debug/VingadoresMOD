package com.fiskmods.heroes.marketplace;

import com.fiskmods.heroes.marketplace.curse.schemas.CFModule;
import com.fiskmods.heroes.util.FileHelper;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

/** Port fiel de MarketplaceLicense (1.7.10): licença de pacote do marketplace — lógica original integral. */
public class MarketplaceLicense {
   public static final String FILE = "LICENSE.txt";
   public long fingerprint;
   public boolean agreed;

   public MarketplaceLicense(CFModule module) {
      this.fingerprint = module.fingerprint;
   }

   public String read(File file) throws ZipException, IOException {
      try (ZipFile zip = new ZipFile(file)) {
         ZipEntry e = zip.getEntry("LICENSE.txt");
         if (e == null) {
            throw new FileNotFoundException("Could not find LICENSE.txt");
         }

         try (BufferedReader reader = new BufferedReader(new InputStreamReader(zip.getInputStream(e)))) {
            return FileHelper.readLines(reader);
         }
      }
   }

   public MarketplaceLicense.LicenseCallback makeCallback(File file, Consumer<Boolean> result) throws ZipException, IOException {
      String text = this.read(file);
      return new MarketplaceLicense.LicenseCallback(file.getName(), text, result);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.fingerprint);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      }

      if (!(obj instanceof MarketplaceLicense)) {
         return false;
      }

      MarketplaceLicense other = (MarketplaceLicense)obj;
      return this.fingerprint == other.fingerprint;
   }

   @Override
   public String toString() {
      return "MarketplaceLicense [fingerprint=" + this.fingerprint + ", agreed=" + this.agreed + "]";
   }

   public static MarketplaceLicense create(CFModule module) {
      return module != null ? new MarketplaceLicense(module) : null;
   }

   public static class LicenseCallback {
      public final String fileName;
      public final String text;
      private final Consumer<Boolean> result;

      public LicenseCallback(String fileName, String text, Consumer<Boolean> result) {
         this.fileName = fileName;
         this.text = text;
         this.result = result;
      }

      public void respond(boolean response) {
         this.result.accept(response);
      }
   }
}
