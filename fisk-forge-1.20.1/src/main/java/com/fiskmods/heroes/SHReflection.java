package com.fiskmods.heroes;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.screens.multiplayer.JoinMultiplayerScreen;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.GuiContainer;
import com.fiskmods.heroes.client.compat.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.multiplayer.ServerData;
import com.fiskmods.heroes.client.compat.EntityRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import com.fiskmods.heroes.client.compat.WorldRenderer;
import com.fiskmods.heroes.client.compat.RenderPlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import com.fiskmods.heroes.client.compat.TextureMap;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.inventory.Slot;
import net.minecraft.nbt.ListTag;
import com.fiskmods.heroes.common.compat.PotionHelper;
import com.fiskmods.heroes.util.MovingObjectPosition;

public class SHReflection {
   private static SHReflection.GenericMethod<Object, Void> renderNametagMethod;
   private static SHReflection.GenericMethod<Object, Void> renderNametagLivingMethod;
   private static SHReflection.GenericMethod<Object, Void> clearResourcesMethod;
   private static SHReflection.GenericMethod<Object, Void> drawHoveringTextMethod;
   private static SHReflection.GenericMethod<Object, Void> rotateCorpseMethod;
   private static SHReflection.GenericMethod<Object, Void> setCurrentCreativeTabMethod;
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
   @SideOnly(Side.CLIENT)
   private static SHReflection.GenericField<Object, Object> serverBeingAddedField;
   private static SHReflection.GenericField<Object, Boolean> addingServerField;
   @SideOnly(Side.CLIENT)
   public static SHReflection.GenericField<LevelRenderer, WorldRenderer[]> worldRenderersField;
   @SideOnly(Side.CLIENT)
   private static SHReflection.GenericField<Object, List> worldRenderersToUpdateField;
   @SideOnly(Side.CLIENT)
   private static SHReflection.GenericField<LevelRenderer, Object> worldRenderersToUpdateFieldOF;
   private static SHReflection.GenericMethod<Entity, Void> setSizeMethod;
   private static SHReflection.GenericMethod<LivingEntity, Integer> getArmSwingAnimationEndMethod;
   private static SHReflection.GenericMethod<Entity, Boolean> canTriggerWalkingMethod;
   private static SHReflection.GenericMethod<Creeper, Void> creeperExplodeMethod;
   private static SHReflection.GenericMethod<ThrowableProjectile, Void> throwableImpactMethod;
   private static SHReflection.GenericMethod<Villager, Float> villagerProbabilityMethod;
   public static SHReflection.GenericField<Entity, Integer> nextStepDistanceField;
   public static SHReflection.GenericField<ListTag, List> tagListField;
   public static SHReflection.GenericField<AbstractArrow, Boolean> inGroundField;
   public static SHReflection.GenericField<PotionHelper, HashMap> potionRequirementsField;
   public static SHReflection.GenericField<PotionHelper, HashMap> potionAmplifiersField;

   public SHReflection() {
   }

   @SideOnly(Side.CLIENT)
   public static void client() {
      renderNametagMethod = SHReflection.MethodBuilder.in(RenderPlayer.class, void.class)
         .with(LivingEntity.class, double.class, double.class, double.class, String.class, float.class, double.class)
         .find("func_96449_a");
      renderNametagLivingMethod = SHReflection.MethodBuilder.in(LivingEntityRenderer.class, void.class)
         .with(LivingEntity.class, double.class, double.class, double.class, String.class, float.class, double.class)
         .find("func_96449_a");
      clearResourcesMethod = SHReflection.MethodBuilder.in(ReloadableResourceManager.class, void.class).with().find("func_110543_a", "clearResources");
      drawHoveringTextMethod = SHReflection.MethodBuilder.in(GuiScreen.class, void.class).with(List.class, int.class, int.class).find("func_146283_a");
      rotateCorpseMethod = SHReflection.MethodBuilder.in(LivingEntityRenderer.class, void.class)
         .with(LivingEntity.class, float.class, float.class, float.class)
         .find("func_77043_a", "rotateCorpse");
      setCurrentCreativeTabMethod = SHReflection.MethodBuilder.in(CreativeModeInventoryScreen.class, void.class)
         .with(CreativeModeTab.class)
         .find("func_147050_b", "setCurrentCreativeTab");
      splashTextField = new SHReflection.GenericField<>(GuiMainMenu.class, String.class, "field_73975_c", "splashText");
      buttonListField = new SHReflection.GenericField<>(GuiScreen.class, List.class, "field_146292_n", "buttonList");
      xSizeField = new SHReflection.GenericField<>(GuiContainer.class, int.class, "field_146999_f", "xSize");
      guiLeftField = new SHReflection.GenericField<>(GuiContainer.class, int.class, "field_147003_i", "guiLeft");
      guiTopField = new SHReflection.GenericField<>(GuiContainer.class, int.class, "field_147009_r", "guiTop");
      mapTextureObjectsField = new SHReflection.GenericField<>(TextureManager.class, Map.class, "field_110585_a", "mapTextureObjects");
      thirdPersonDistanceField = new SHReflection.GenericField<>(EntityRenderer.class, float.class, "field_78490_B", "thirdPersonDistance");
      fovModifierHandField = new SHReflection.GenericField<>(EntityRenderer.class, float.class, "field_78507_R", "fovModifierHand");
      fovModifierHandPrevField = new SHReflection.GenericField<>(EntityRenderer.class, float.class, "field_78506_S", "fovModifierHandPrev");
      defaultResourcePacksField = new SHReflection.GenericField<>(Minecraft.class, List.class, "field_110449_ao", "defaultResourcePacks");
      mapRegisteredSpritesField = new SHReflection.GenericField<>(TextureMap.class, Map.class, "field_110574_e", "mapRegisteredSprites");
      damagedBlocksField = new SHReflection.GenericField<>(LevelRenderer.class, Map.class, "field_72738_E", "damagedBlocks");
      currentScrollField = new SHReflection.GenericField<>(CreativeModeInventoryScreen.class, float.class, "field_147067_x", "currentScroll");
      serverBeingAddedField = new SHReflection.GenericField<>(JoinMultiplayerScreen.class, ServerData.class, "field_146811_z");
      addingServerField = new SHReflection.GenericField<>(JoinMultiplayerScreen.class, boolean.class, "field_146806_v");
      slotField = new SHReflection.GenericField<>(GuiContainer.class, Slot.class, "field_147006_u", "theSlot");
      worldRenderersField = new SHReflection.GenericField<>(LevelRenderer.class, WorldRenderer[].class, "field_72765_l", "worldRenderers");

      try {
         worldRenderersToUpdateField = new SHReflection.GenericField<>(LevelRenderer.class, List.class, "field_72767_j", "worldRenderersToUpdate");
      } catch (IllegalArgumentException e) {
         try {
            Class c = Class.forName("CompactArrayList");
            worldRenderersToUpdateFieldOF = new SHReflection.GenericField<>(LevelRenderer.class, c, "t");
            worldRenderersToUpdateField = new SHReflection.GenericField<>(c, ArrayList.class, "list");
         } catch (ClassNotFoundException e1) {
            throw new RuntimeException(e);
         }
      }
   }

   public static void common() {
      setSizeMethod = SHReflection.MethodBuilder.in(Entity.class, void.class).with(float.class, float.class).find("func_70105_a", "setSize");
      getArmSwingAnimationEndMethod = SHReflection.MethodBuilder.in(LivingEntity.class, int.class).with().find("func_82166_i", "getArmSwingAnimationEnd");
      canTriggerWalkingMethod = SHReflection.MethodBuilder.in(Entity.class, boolean.class).with().find("func_70041_e_", "canTriggerWalking");
      creeperExplodeMethod = SHReflection.MethodBuilder.in(Creeper.class, void.class).with().find("func_146077_cc");
      throwableImpactMethod = SHReflection.MethodBuilder.in(ThrowableProjectile.class, void.class)
         .with(MovingObjectPosition.class)
         .find("func_70184_a", "onImpact");
      villagerProbabilityMethod = SHReflection.MethodBuilder.in(Villager.class, float.class).with(float.class).find("func_82188_j", "adjustProbability");
      nextStepDistanceField = new SHReflection.GenericField<>(Entity.class, int.class, "field_70150_b", "nextStepDistance");
      tagListField = new SHReflection.GenericField<>(ListTag.class, List.class, "field_74747_a", "tagList");
      inGroundField = new SHReflection.GenericField<>(AbstractArrow.class, boolean.class, "field_70254_i", "inGround");
      potionRequirementsField = new SHReflection.GenericField<>(PotionHelper.class, HashMap.class, "field_77927_l", "potionRequirements");
      potionAmplifiersField = new SHReflection.GenericField<>(PotionHelper.class, HashMap.class, "field_77928_m", "potionAmplifiers");
   }

   @SideOnly(Side.CLIENT)
   public static void renderNametag(
      RenderPlayer instance, LivingEntity entity, double x, double y, double z, String username, float p_96449_9_, double p_96449_10_
   ) {
      renderNametagMethod.invoke(instance, entity, x, y, z, username, p_96449_9_, p_96449_10_);
   }

   @SideOnly(Side.CLIENT)
   public static void renderNametag(
      LivingEntityRenderer instance, LivingEntity entity, double x, double y, double z, String username, float p_96449_9_, double p_96449_10_
   ) {
      renderNametagLivingMethod.invoke(instance, entity, x, y, z, username, p_96449_9_, p_96449_10_);
   }

   @SideOnly(Side.CLIENT)
   public static void clearResources(ReloadableResourceManager instance) {
      clearResourcesMethod.invoke(instance);
   }

   @SideOnly(Side.CLIENT)
   public static void drawHoveringText(GuiScreen instance, List list, int mouseX, int mouseY) {
      drawHoveringTextMethod.invoke(instance, list, mouseX, mouseY);
   }

   @SideOnly(Side.CLIENT)
   public static void rotateCorpse(LivingEntityRenderer instance, LivingEntity entity, float f, float f1, float f2) {
      rotateCorpseMethod.invoke(instance, entity, f, f1, f2);
   }

   public static void refreshDimensions(Entity instance, float f, float f1) {
      setSizeMethod.invoke(instance, f, f1);
   }

   public static int getArmSwingAnimationEnd(LivingEntity instance) {
      return getArmSwingAnimationEndMethod.invoke(instance);
   }

   public static boolean canTriggerWalking(Entity instance) {
      return canTriggerWalkingMethod.invoke(instance);
   }

   public static void creeperExplode(Creeper instance) {
      creeperExplodeMethod.invoke(instance);
   }

   public static void onImpact(ThrowableProjectile instance, MovingObjectPosition mop) {
      throwableImpactMethod.invoke(instance, mop);
   }

   public static float adjustProbability(Villager instance, float f) {
      return villagerProbabilityMethod.invoke(instance, f);
   }

   @SideOnly(Side.CLIENT)
   public static List getWorldRenderersToUpdate(LevelRenderer renderGlobal) {
      return worldRenderersToUpdateFieldOF != null
         ? worldRenderersToUpdateField.get(worldRenderersToUpdateFieldOF.get(renderGlobal))
         : worldRenderersToUpdateField.get(renderGlobal);
   }

   @SideOnly(Side.CLIENT)
   public static void addServer(JoinMultiplayerScreen multiplayer, ServerData data) {
      addingServerField.set(multiplayer, true);
      serverBeingAddedField.set(multiplayer, data);
      multiplayer.mc.displayGuiScreen(new GuiScreenAddServer(multiplayer, data));
   }

   @SideOnly(Side.CLIENT)
   public static void setCurrentCreativeTab(CreativeModeInventoryScreen gui, CreativeModeTab tab) {
      setCurrentCreativeTabMethod.invoke(gui, tab);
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
