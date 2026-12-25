package com.fiskmods.heroes;

import com.fiskmods.heroes.pack.exception.HeroPackVersionException;

import com.fiskmods.heroes.pack.HeroPackVersionException;

/** Port fiel de VersionFormat (1.7.10): formato de heropack — lógica original integral. */
public class VersionFormat {
   public static final VersionFormat CURRENT = new VersionFormat(1);
   private final int currentVersion;

   public VersionFormat(int version) {
      this.currentVersion = version;
   }

   public int id() {
      return this.currentVersion;
   }

   public void validate(String name, int version) throws HeroPackVersionException {
      if (version < 1) {
         this.validationError(name, "1.4.11", version);
      }

      if (version > this.currentVersion) {
         throw new HeroPackVersionException("Unknown pack format: " + version, name, "???", version);
      }
   }

   private void validationError(String name, String version, int format) throws HeroPackVersionException {
      throw new HeroPackVersionException("Outdated pack format: " + version, name, version, format);
   }
}
