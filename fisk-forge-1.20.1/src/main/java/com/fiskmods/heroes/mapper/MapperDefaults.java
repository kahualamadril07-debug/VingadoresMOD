package com.fiskmods.heroes.mapper;

import com.fiskmods.heroes.client.pack.js.hero.AnchorHolder;
import com.fiskmods.heroes.client.pack.js.hero.CachedColor;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectJS;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class MapperDefaults {
   private static final Map<String, Consumer<MappingMethod>> METHODS = new HashMap<>();
   private static final Map<String, Consumer<MappingField>> FIELDS = new HashMap<>();
   @MapperDefaults.Include("JS Hero Renderer Effects|JS Hero Renderer Properties|JS Renderer Resources")
   @Accessor.Desc("The opacity of this object.")
   public float opacity;
   @MapperDefaults.Include("JS Hero Renderer Effects|JS Hero Renderer Properties|JS Renderer Resources")
   @Accessor.Desc("Whether or not this effect should render a second mirrored version of itself on the opposite side / anchor body part.")
   public boolean mirror;
   @MapperDefaults.Include("JS Hero Renderer Effects|JS Hero Renderer Properties|JS Renderer Resources")
   @Accessor.Desc("The texture of this object.")
   public MultiTexture texture;
   @MapperDefaults.Include("JS Hero Renderer Effects|JS Hero Renderer Properties|JS Renderer Resources")
   @Accessor.Desc("The color of this object.")
   public CachedColor color;
   @MapperDefaults.Include("JS Hero Renderer Effects|JS Hero Renderer Properties|JS Renderer Resources")
   @Accessor.Desc("The anchor for this object, determining which body part (if any) that this will render attached to.")
   public AnchorHolder anchor;

   public MapperDefaults() {
   }

   public static void init() {
      registerFields(MapperDefaults.class);
      registerMethods(MapperDefaults.Effects.class);
      registerMethods(MapperDefaults.Props.class);
   }

   private static void registerMethods(Class<?> c) {
      for (Method m : c.getMethods()) {
         if (!Modifier.isStatic(m.getModifiers())) {
            METHODS.put(MappingMethod.toString(m), method -> MappingMethod.load(m, method));
         }
      }
   }

   private static void registerFields(Class<?> c) {
      for (Field f : c.getFields()) {
         if (!Modifier.isStatic(f.getModifiers())) {
            FIELDS.put(MappingField.toString(f), field -> MappingField.load(f, field));
         }
      }
   }

   public static boolean load(Method m, MappingMethod method, String group) {
      MapperDefaults.Include include = m.getAnnotation(MapperDefaults.Include.class);
      if (include == null || group.matches(include.value())) {
         Consumer<MappingMethod> c = METHODS.get(MappingMethod.toString(m));
         if (c != null) {
            c.accept(method);
            return true;
         }
      }

      return false;
   }

   public static boolean load(Field f, MappingField field, String group) {
      MapperDefaults.Include include = f.getAnnotation(MapperDefaults.Include.class);
      if (include == null || group.matches(include.value())) {
         Consumer<MappingField> c = FIELDS.get(MappingField.toString(f));
         if (c != null) {
            c.accept(field);
            return true;
         }
      }

      return false;
   }

   private abstract static class Effects {
      private Effects() {
      }

      @MapperDefaults.Include("JS Hero Renderer Effects")
      @Accessor.ParamNames({"x", "y", "z"})
      @Accessor.ParamDescs(
         {"The X-coordinate to offset this effect by", "The Y-coordinate to offset this effect by", "The Z-coordinate to offset this effect by"}
      )
      @Accessor.Desc("Sets the offset of this effect relative to its anchor point to the specified amount in pixels.")
      public abstract HeroEffectJS setOffset(float var1, float var2, float var3);

      @MapperDefaults.Include("JS Hero Renderer Effects")
      @Accessor.ParamNames({"x", "y", "z"})
      @Accessor.ParamDescs(
         {
               "The angle by which to rotate this effect around the X-axis",
               "The angle by which to rotate this effect around the Y-axis",
               "The angle by which to rotate this effect around the Z-axis"
         }
      )
      @Accessor.Desc("Sets the rotation of this effect relative to its anchor point to the specified amount in degrees.")
      public abstract HeroEffectJS setRotation(float var1, float var2, float var3);

      @MapperDefaults.Include("JS Hero Renderer Effects")
      @Accessor.ParamNames({"x", "y", "z"})
      @Accessor.ParamDescs({"The X-factor to scale this effect by", "The Y-factor to scale this effect by", "The Z-factor to scale this effect by"})
      @Accessor.Desc("Sets the scale of this effect to the specified factor.")
      public abstract HeroEffectJS setScale(float var1, float var2, float var3);

      @MapperDefaults.Include("JS Hero Renderer Effects")
      @Accessor.ParamNames("scale")
      @Accessor.ParamDescs("The factor to scale this effect by")
      @Accessor.Desc("Sets the scale of this effect to the specified factor.")
      public abstract HeroEffectJS setScale(float var1);
   }

   @Target({ElementType.FIELD, ElementType.METHOD})
   @Retention(RetentionPolicy.RUNTIME)
   public @interface Include {
      String RENDERING = "JS Hero Renderer Effects|JS Hero Renderer Properties|JS Renderer Resources";

      String value();
   }

   private abstract static class Props {
      private Props() {
      }

      @MapperDefaults.Include("JS Hero Renderer Properties")
      @Accessor.ParamNames({"x", "y", "z"})
      @Accessor.ParamDescs(
         {"The X-coordinate to offset this property by", "The Y-coordinate to offset this property by", "The Z-coordinate to offset this property by"}
      )
      @Accessor.Desc("Sets the offset of this property relative to its anchor point to the specified amount in pixels.")
      public abstract HeroRenderProp setOffset(float var1, float var2, float var3);

      @MapperDefaults.Include("JS Hero Renderer Properties")
      @Accessor.ParamNames({"x", "y", "z"})
      @Accessor.ParamDescs(
         {
               "The angle by which to rotate this property around the X-axis",
               "The angle by which to rotate this property around the Y-axis",
               "The angle by which to rotate this property around the Z-axis"
         }
      )
      @Accessor.Desc("Sets the rotation of this property relative to its anchor point to the specified amount in degrees.")
      public abstract HeroRenderProp setRotation(float var1, float var2, float var3);

      @MapperDefaults.Include("JS Hero Renderer Properties")
      @Accessor.ParamNames({"x", "y", "z"})
      @Accessor.ParamDescs({"The X-factor to scale this property by", "The Y-factor to scale this property by", "The Z-factor to scale this property by"})
      @Accessor.Desc("Sets the scale of this property to the specified factor.")
      public abstract HeroRenderProp setScale(float var1, float var2, float var3);

      @MapperDefaults.Include("JS Hero Renderer Properties")
      @Accessor.ParamNames("scale")
      @Accessor.ParamDescs("The factor to scale this property by")
      @Accessor.Desc("Sets the scale of this property to the specified factor.")
      public abstract HeroRenderProp setScale(float var1);
   }
}
