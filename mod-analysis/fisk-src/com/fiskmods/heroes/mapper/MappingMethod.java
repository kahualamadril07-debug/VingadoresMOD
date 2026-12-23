package com.fiskmods.heroes.mapper;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MappingMethod {
   public List<MappingParameter> params;
   public String name;
   public String returns;
   public String desc;
   public Boolean deprecated;

   public MappingMethod(String name, String returns, boolean deprecated) {
      this.name = name;
      this.returns = returns;
      this.deprecated = deprecated ? true : null;
   }

   public static String toString(Method m) {
      return m.getName() + " " + m.getReturnType() + Arrays.toString(m.getParameterTypes());
   }

   public static void getInheritedMethods(Class<?> c, Set<String> set) {
      if (c != null) {
         getInheritedMethods(c.getSuperclass(), set);

         for (Method m : c.getDeclaredMethods()) {
            set.add(m.getModifiers() + " " + toString(m));
         }
      }
   }

   public static boolean isNative(Method m) {
      Class<?> c = m.getDeclaringClass();
      if (c.getSuperclass() == null) {
         return true;
      }

      Set<String> set = new HashSet<>();
      getInheritedMethods(c.getSuperclass(), set);
      return !set.contains(m.getModifiers() + " " + m.getName() + " " + m.getReturnType() + Arrays.toString(m.getParameterTypes()));
   }

   public static MappingMethod construct(Method m, String group) {
      if (!Modifier.isStatic(m.getModifiers())
         && (m.isAnnotationPresent(Accessor.ForceInclude.class) || Modifier.isPublic(m.getModifiers()) && !m.isAnnotationPresent(Accessor.Hide.class))
         && isNative(m)) {
         MappingMethod method = new MappingMethod(m.getName(), Mapper.className(m.getReturnType()), m.isAnnotationPresent(Deprecated.class));
         if (!MapperDefaults.load(m, method, group)) {
            load(m, method);
         }

         return method;
      } else {
         return null;
      }
   }

   public static void load(Method m, MappingMethod method) {
      Accessor.ParamNames paramNames = m.getAnnotation(Accessor.ParamNames.class);
      Accessor.ParamDescs paramDescs = m.getAnnotation(Accessor.ParamDescs.class);
      Accessor.Desc methodDesc = m.getAnnotation(Accessor.Desc.class);
      String[] types = new String[m.getParameters().length];

      for (Accessor.ParamType type : m.getAnnotationsByType(Accessor.ParamType.class)) {
         types[type.index()] = type.value();
      }

      for (int i = 0; i < m.getParameters().length; i++) {
         String type = types[i] != null ? types[i] : Mapper.className(m.getParameters()[i].getType());
         String name = null;
         String desc = null;
         if (paramNames != null) {
            name = paramNames.value()[i];
         }

         if (paramDescs != null) {
            desc = paramDescs.value()[i];
         }

         if (method.params == null) {
            method.params = new ArrayList<>();
         }

         method.params.add(new MappingParameter(type, name, desc));
      }

      if (methodDesc != null) {
         method.desc = methodDesc.value();
      }
   }
}
