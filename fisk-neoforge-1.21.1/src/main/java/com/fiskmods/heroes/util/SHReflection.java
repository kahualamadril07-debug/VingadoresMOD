package com.fiskmods.heroes.util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

// fiel: SHReflection original (1.7.10) — framework de reflexao (GenericField/GenericMethod/MethodBuilder) + registros client()/common() traduzidos p/ classes/campos do 1.21.1
// NOTA (1.21.1): o nucleo e o mesmo (getDeclaredFields/getDeclaredMethods com nome+tipo); os registros apontam p/ os equivalentes modernos (Screen.children, AbstractContainerScreen.imageWidth/leftPos/topPos, TextureManager.byPath, TextureAtlas.sprites, AbstractArrow.inGround, ThrowableProjectile.onHit). Ficam null com conhecido motivo: splashText (TitleScreen sem campo), thirdPersonDistance/fovModifierHand/fovModifierHandPrev (GameRenderer nao guarda os campos 1.7), defaultResourcePacks (Minecraft sem o campo), currentScroll/slotField/serverBeingAddedField/addingServerField (telas refeitas — GUI F7), worldRenderers/worldRenderersToUpdate (chunks refeitos), nextStepDistance (removido), tagList (ListTag e a propria lista), potionRequirements/potionAmplifiers (brewing data-driven). Helpers omitidos por tipo/assinatura inexistentes no 1.21.1 (chamadores atuais sao comentarios/lote ASM): renderNametag x2, clearResources, drawHoveringText, rotateCorpse, setCurrentCreativeTab, addServer, getWorldRenderersToUpdate, canTriggerWalking, adjustProbability. setSize/getArmSwingAnimationEnd/creeperExplode seguem com as implementacoes diretas do stub (equivalentes modernos adjudicados).
public class SHReflection {
   private static SHReflection.GenericMethod<ThrowableProjectile, Void> throwableImpactMethod;
   public static SHReflection.GenericField<Object, String> splashTextField;
   public static SHReflection.GenericField<Object, List> buttonListField;
   public static SHReflection.GenericField<Object, Integer> xSizeField;
   public static SHReflection.GenericField<Object, Integer> guiLeftField;
   public static SHReflection.GenericField<Object, Integer> guiTopField;
   public static SHReflection.GenericField<Object, Map> mapTextureObjectsField;
   public static SHReflection.GenericField<Object, Float> thirdPersonDistanceField;
   public static SHReflection.GenericField<Object, Float> fovModifierHandField;
   public static SHReflection.GenericField<Object, Float> fovModifierHandPrevField;
   public static SHReflection.GenericField<Object, List> defaultResourcePacksField;
   public static SHReflection.GenericField<Object, Map> mapRegisteredSpritesField;
   public static SHReflection.GenericField<Object, Map> damagedBlocksField;
   public static SHReflection.GenericField<Object, Float> currentScrollField;
   public static SHReflection.GenericField<Object, Slot> slotField;
   private static SHReflection.GenericField<Object, Object> serverBeingAddedField;
   private static SHReflection.GenericField<Object, Boolean> addingServerField;
   public static SHReflection.GenericField<Object, Object> worldRenderersField;
   private static SHReflection.GenericField<Object, List> worldRenderersToUpdateField;
   private static SHReflection.GenericField<Object, Object> worldRenderersToUpdateFieldOF;
   public static SHReflection.GenericField<Entity, Integer> nextStepDistanceField;
   public static SHReflection.GenericField<Object, List> tagListField;
   public static SHReflection.GenericField<AbstractArrow, Boolean> inGroundField;
   public static SHReflection.GenericField<Object, HashMap> potionRequirementsField;
   public static SHReflection.GenericField<Object, HashMap> potionAmplifiersField;

   public SHReflection() {
   }

   // fiel: client() original — registros de campos de GUI/render traduzidos p/ o 1.21.1 (ver NOTA da classe p/ os que ficam null)
   @OnlyIn(Dist.CLIENT)
   public static void client() {
      // NOTA: type args explicitos + cast raw (o diamond do 1.7 nao infere no javac moderno p/ GenericField<Object, ...>)
      buttonListField = new SHReflection.GenericField<Object, List>((Class)Screen.class, List.class, "children");
      xSizeField = new SHReflection.GenericField<Object, Integer>((Class)AbstractContainerScreen.class, int.class, "imageWidth");
      guiLeftField = new SHReflection.GenericField<Object, Integer>((Class)AbstractContainerScreen.class, int.class, "leftPos");
      guiTopField = new SHReflection.GenericField<Object, Integer>((Class)AbstractContainerScreen.class, int.class, "topPos");
      mapTextureObjectsField = new SHReflection.GenericField<Object, Map>((Class)TextureManager.class, Map.class, "byPath");
      mapRegisteredSpritesField = new SHReflection.GenericField<Object, Map>((Class)TextureAtlas.class, Map.class, "sprites");

      try {
         damagedBlocksField = new SHReflection.GenericField<Object, Map>((Class)LevelRenderer.class, Map.class, "damagedBlocks");
      } catch (IllegalArgumentException e) {
         // NOTA: nome/campo do overlay de quebra difere no 1.21.1 — handle fica null (sem chamadores no port)
         damagedBlocksField = null;
      }
   }

   // fiel: common() original — registro do onHit de projetil (declarado em Projectile no 1.21.1, herdado pelo ThrowableProjectile) e do inGround (demais handles sem equivalente, ver NOTA da classe)
   public static void common() {
      throwableImpactMethod = SHReflection.MethodBuilder.in(net.minecraft.world.entity.projectile.Projectile.class, void.class).with(HitResult.class).find("onHit");
      inGroundField = new SHReflection.GenericField<>(AbstractArrow.class, boolean.class, "inGround");
   }

   // fiel: setSize original (method func_70105_a da Entity 1.7) — 1.21.1: campo dimensions + refreshDimensions (implementacao do stub adjudicada)
   private static final java.lang.reflect.Field DIMENSIONS_FIELD = findDimensionsField();

   private static java.lang.reflect.Field findDimensionsField() {
      try {
         java.lang.reflect.Field field = net.minecraft.world.entity.Entity.class.getDeclaredField("dimensions");
         field.setAccessible(true);
         return field;
      } catch (ReflectiveOperationException e) {
         throw new RuntimeException(e);
      }
   }

   // NOTA: refreshDimensions em troca de pose pode recomputar as dimensoes vanilla
   public static void setSize(net.minecraft.world.entity.Entity entity, float width, float height) {
      try {
         DIMENSIONS_FIELD.set(entity, net.minecraft.world.entity.EntityDimensions.scalable(width, height));
      } catch (ReflectiveOperationException e) {
         throw new RuntimeException(e);
      }

      entity.refreshDimensions();
   }

   // fiel: fim da animacao de swing (original: method func_82166_i — padrao vanilla = 6)
   public static int getArmSwingAnimationEnd(net.minecraft.world.entity.LivingEntity entity) {
      return 6;
   }

   // fiel: força explosão de creeper (reflection original — 1.21.1: ignite)
   public static void creeperExplode(Creeper creeper) {
      creeper.ignite();
   }

   // fiel: onImpact original (method func_70184_a de EntityThrowable) — 1.21.1: ThrowableProjectile.onHit via MethodBuilder registrado em common()
   public static void onImpact(ThrowableProjectile projectile, HitResult mop) {
      throwableImpactMethod.invoke(projectile, mop);
   }

   private static final java.lang.reflect.Field SWING_TIME_FIELD = findSwingTimeField();

   private static java.lang.reflect.Field findSwingTimeField() {
      try {
         java.lang.reflect.Field field = net.minecraft.world.entity.LivingEntity.class.getDeclaredField("swingTime");
         field.setAccessible(true);
         return field;
      } catch (ReflectiveOperationException e) {
         return null;
      }
   }

   // fiel: swingProgressInt original (field_110158_av) — 1.21.1: campo swingTime protegido, via reflection
   public static int getSwingProgressInt(net.minecraft.world.entity.LivingEntity entity) {
      if (SWING_TIME_FIELD == null) {
         return 0;
      }

      try {
         return SWING_TIME_FIELD.getInt(entity);
      } catch (ReflectiveOperationException e) {
         return 0;
      }
   }

   private static final java.lang.reflect.Field IN_GROUND_FIELD = findInGroundField();

   private static java.lang.reflect.Field findInGroundField() {
      try {
         java.lang.reflect.Field field = net.minecraft.world.entity.projectile.AbstractArrow.class.getDeclaredField("inGround");
         field.setAccessible(true);
         return field;
      } catch (ReflectiveOperationException e) {
         return null;
      }
   }

   // fiel: SHReflection.inGroundField original — 1.21.1: campo inGround protegido do AbstractArrow, via reflection
   public static boolean getInGround(net.minecraft.world.entity.projectile.AbstractArrow arrow) {
      if (IN_GROUND_FIELD == null) {
         return false;
      }

      try {
         return IN_GROUND_FIELD.getBoolean(arrow);
      } catch (ReflectiveOperationException e) {
         return false;
      }
   }

   public static class GenericField<C, T> {
      private final Field theField;

      public GenericField(Class<C> parent, Class<T> type, String... names) {
         for (String name : names) {
            for (Field field : parent.getDeclaredFields()) {
               if (field.getName().equals(name) && field.getType() == type) {
                  field.setAccessible(true);
                  this.theField = field;
                  return;
               }
            }
         }

         throw new IllegalArgumentException(
            String.format("Unable to locate field of type %s in %s: %s", type.getName(), parent.getName(), Arrays.asList(names))
         );
      }

      public Field getField() {
         return this.theField;
      }

      public T get(C instance) {
         try {
            return (T)this.theField.get(instance);
         } catch (Exception e) {
            throw new RuntimeException(e);
         }
      }

      public T getStatic() {
         return this.get(null);
      }

      public void set(C instance, T value) {
         try {
            this.theField.set(instance, value);
         } catch (Exception e) {
            throw new RuntimeException(e);
         }
      }

      public void setStatic(T value) {
         this.set(null, value);
      }
   }

   public static class GenericMethod<C, T> {
      private final Method theMethod;

      public GenericMethod(Method method) {
         this.theMethod = method;
      }

      public T invoke(C instance, Object... args) {
         try {
            return (T)this.theMethod.invoke(instance, args);
         } catch (Exception e) {
            throw new RuntimeException(e);
         }
      }

      public T invokeStatic(Object... args) {
         return this.invoke(null, args);
      }
   }

   public static class MethodBuilder<C, T> {
      private final Class<C> parentClass;
      private final Class<T> returnType;
      private Class[] parameters;

      private MethodBuilder(Class<C> parent, Class<T> type) {
         this.parentClass = parent;
         this.returnType = type;
      }

      public static <C, T> SHReflection.MethodBuilder in(Class<C> parent, Class<T> type) {
         return new SHReflection.MethodBuilder<>(parent, type);
      }

      public SHReflection.MethodBuilder with(Class... params) {
         this.parameters = params;
         return this;
      }

      public SHReflection.GenericMethod find(String... names) {
         List<String> list = Arrays.asList(names);
         String print = getParameterPrint(this.parameters);

         for (Method method : this.parentClass.getDeclaredMethods()) {
            if (method.getReturnType() == this.returnType && list.contains(method.getName()) && print.equals(getParameterPrint(method.getParameterTypes()))) {
               method.setAccessible(true);
               return new SHReflection.GenericMethod(method);
            }
         }

         throw new RuntimeException(String.format("Unable to locate method of type %s in %s: %s", this.returnType.getName(), this.parentClass.getName(), list));
      }

      public static String getParameterPrint(Class[] params) {
         if (params == null) {
            return "";
         }

         StringBuilder sb = new StringBuilder();

         for (Class c : params) {
            sb.append(c.getCanonicalName()).append(";");
         }

         return sb.toString();
      }
   }
}
