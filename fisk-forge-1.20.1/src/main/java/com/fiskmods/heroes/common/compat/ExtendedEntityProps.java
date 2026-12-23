package com.fiskmods.heroes.common.compat;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.Entity;

/**
 * Equivalente fiel dos metodos que o Forge 1.7.10 adicionava em Entity
 * (registerExtendedProperties/getExtendedProperties/removeExtendedProperties).
 * Como nao e possivel adicionar metodos a Entity no 1.20.1, o armazenamento e
 * interno — comportamento identico ao original.
 */
public class ExtendedEntityProps {
   private static final Map<Entity, Map<String, IExtendedEntityProperties>> DATA = new java.util.WeakHashMap<>();

   public static void register(Entity entity, String identifier, IExtendedEntityProperties properties) {
      DATA.computeIfAbsent(entity, k -> new HashMap<>()).put(identifier, properties);
      properties.init(entity, entity.level());
   }

   public static IExtendedEntityProperties get(Entity entity, String identifier) {
      Map<String, IExtendedEntityProperties> map = DATA.get(entity);
      return map == null ? null : map.get(identifier);
   }

   public static IExtendedEntityProperties remove(Entity entity, String identifier) {
      Map<String, IExtendedEntityProperties> map = DATA.get(entity);
      return map == null ? null : map.remove(identifier);
   }
}
