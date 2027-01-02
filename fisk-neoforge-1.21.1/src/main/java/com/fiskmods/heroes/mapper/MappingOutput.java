package com.fiskmods.heroes.mapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MappingOutput {
   public int format = 0;
   public Map<String, MappingClass> accessors = new HashMap<>();
   public Map<String, Object> mappings = new HashMap<>();
   public Map<String, String[]> headers = new HashMap<>();

   public MappingOutput() {
   }

   public List list(String key) {
      return (List)this.mappings.computeIfAbsent(key, k -> new ArrayList());
   }

   public Map map(String key) {
      return (Map)this.mappings.computeIfAbsent(key, k -> new HashMap());
   }

   public Map map(String key, String... names) {
      this.headers.put(key, names);
      return this.map(key);
   }
}
