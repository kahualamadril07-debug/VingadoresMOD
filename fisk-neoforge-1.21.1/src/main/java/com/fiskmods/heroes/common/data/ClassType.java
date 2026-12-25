package com.fiskmods.heroes.common.data;

import java.lang.reflect.Type;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Port fiel de ClassType (1.7.10): tipo generico com parametro (para DataVar<List<Integer>> etc.). */
public class ClassType<T> {
   private static final Pattern PATTERN = Pattern.compile("(.+?)<(.+)>");
   public static final ClassType<Object> OBJECT = new ClassType<>(Object.class);
   private final Class<T> type;
   private ClassType<?> param;

   public ClassType(Class<T> c) {
      this.type = c;
   }

   private ClassType<T> setParam(ClassType<?> type) {
      this.param = type;
      return this;
   }

   public ClassType<?> getParam() {
      return this.param;
   }

   public ClassType<?> getParamSafe() {
      return this.param == null ? OBJECT : this.param;
   }

   public Class<T> getType() {
      return this.type;
   }

   @Override
   public String toString() {
      String s = this.getType().getCanonicalName();
      return this.getParam() != null ? s + "<" + this.getParam() + ">" : s;
   }

   public static ClassType<?> construct(Type type) throws ClassNotFoundException {
      return construct(type.getTypeName());
   }

   public static ClassType<?> construct(String typeName) throws ClassNotFoundException {
      Matcher m = PATTERN.matcher(typeName);
      return m.matches() ? new ClassType<>(Class.forName(m.group(1))).setParam(construct(m.group(2))) : new ClassType<>(Class.forName(typeName));
   }
}
