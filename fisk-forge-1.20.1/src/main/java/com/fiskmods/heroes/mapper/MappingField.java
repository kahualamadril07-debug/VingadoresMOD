package com.fiskmods.heroes.mapper;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class MappingField {
   public String name;
   public String type;
   public String desc;
   public boolean assignable;
   public Boolean deprecated;
   public String defVal;

   public MappingField(String name, String type, boolean assignable, boolean deprecated) {
      this.name = name;
      this.type = type;
      this.assignable = assignable;
      this.deprecated = deprecated ? true : null;
   }

   public static String toString(Field f) {
      return f.getName() + " " + f.getType();
   }

   public static MappingField construct(Field f, String group, Object obj) throws IllegalArgumentException, IllegalAccessException {
      if (!Modifier.isStatic(f.getModifiers())
         && (f.isAnnotationPresent(Accessor.ForceInclude.class) || Modifier.isPublic(f.getModifiers()) && !f.isAnnotationPresent(Accessor.Hide.class))) {
         MappingField field = new MappingField(
            f.getName(), Mapper.className(f.getType()), !Modifier.isFinal(f.getModifiers()), f.isAnnotationPresent(Deprecated.class)
         );
         if (!MapperDefaults.load(f, field, group)) {
            load(f, field);
         }

         if (obj != null && (f.getType().isPrimitive() || f.getType() == String.class || f.getType().isAnnotationPresent(Accessor.HasDefaultValue.class))) {
            field.defVal = String.valueOf(f.get(obj));
         }

         return field;
      } else {
         return null;
      }
   }

   public static void load(Field f, MappingField field) {
      Accessor.Desc fieldDesc = f.getAnnotation(Accessor.Desc.class);
      if (fieldDesc != null) {
         field.desc = fieldDesc.value();
      }
   }
}
