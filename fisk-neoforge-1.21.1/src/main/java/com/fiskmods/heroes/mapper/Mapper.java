package com.fiskmods.heroes.mapper;

import com.fiskmods.heroes.pack.accessor.entity.JSEntityGeneric;
import com.fiskmods.heroes.pack.accessor.entity.JSEntityLiving;

/** Port parcial de Mapper (1.7.10): ferramenta OFFLINE de geracao de mappings.json
 *  (main dev, sem uso em runtime). NOTA (1.21.1): apenas o utilitario className — usado por
 *  MappingMethod/MappingField — foi portado; o gerador completo (main + APIs 1.7 como
 *  BiomeGenBase/AchievementList) fica adiado/sem runtime, como no original. */
public class Mapper {
   public static String className(Class<?> c) {
      return c != JSEntityGeneric.class && c != JSEntityLiving.class ? c.getSimpleName() : "JSEntity";
   }
}
