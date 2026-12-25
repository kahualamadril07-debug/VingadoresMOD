package com.fiskmods.heroes.pack;

import java.util.Map;

/** Port fiel de SoundRepository (1.7.10): repositório de sons de heropack — lógica original integral. */
public class SoundRepository {
   public final String repository;
   public final String url;
   public final int version;

   public SoundRepository(String repository, int version) {
      this.repository = repository;
      this.version = version;
      this.url = String.format("https://raw.githubusercontent.com/%s/master/sounds/%s.zip", repository, version);
   }

   public SoundRepository(Map map) {
      this(String.valueOf(map.get("repository")), (int)Double.parseDouble(String.valueOf(map.get("version"))));
   }
}
