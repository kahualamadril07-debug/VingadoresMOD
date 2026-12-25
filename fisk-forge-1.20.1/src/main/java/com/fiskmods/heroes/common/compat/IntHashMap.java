package com.fiskmods.heroes.common.compat;

import java.util.HashMap;
import java.util.Map;

/** Classe fiel de net.minecraft.util.IntHashMap (1.7.10) — removida no 1.20.1. */
public class IntHashMap {
   private final Map map = new HashMap();

   public Object lookup(int id) { return this.map.get(id); }
   public boolean containsItem(int id) { return this.map.containsKey(id); }
   public void addKey(int id, Object value) { this.map.put(id, value); }
   public Object removeObject(int id) { return this.map.remove(id); }
   public void clearMap() { this.map.clear(); }
   public int hashItem(int id) { return id; }
}
