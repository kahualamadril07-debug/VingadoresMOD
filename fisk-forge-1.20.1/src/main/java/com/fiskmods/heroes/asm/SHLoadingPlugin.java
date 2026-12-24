package com.fiskmods.heroes.asm;

import com.fiskmods.heroes.asm.transformers.CTBlock;
import com.fiskmods.heroes.asm.transformers.CTBlockBed;
import com.fiskmods.heroes.asm.transformers.CTBlockButton;
import com.fiskmods.heroes.asm.transformers.CTBlockFence;
import com.fiskmods.heroes.asm.transformers.CTBlockLeavesBase;
import com.fiskmods.heroes.asm.transformers.CTBlockLiquid;
import com.fiskmods.heroes.asm.transformers.CTBlockPane;
import com.fiskmods.heroes.asm.transformers.CTBlockPressurePlate;
import com.fiskmods.heroes.asm.transformers.CTBowRenderer;
import com.fiskmods.heroes.asm.transformers.CTChunkCache;
import com.fiskmods.heroes.asm.transformers.CTEffectRenderer;
import com.fiskmods.heroes.asm.transformers.CTEntity;
import com.fiskmods.heroes.asm.transformers.CTEntityArrow;
import com.fiskmods.heroes.asm.transformers.CTEntityFlying;
import com.fiskmods.heroes.asm.transformers.CTEntityGravity;
import com.fiskmods.heroes.asm.transformers.CTEntityLivingBase;
import com.fiskmods.heroes.asm.transformers.CTEntityOtherPlayerMP;
import com.fiskmods.heroes.asm.transformers.CTEntityPlayer;
import com.fiskmods.heroes.asm.transformers.CTEntityPlayerSP;
import com.fiskmods.heroes.asm.transformers.CTEntityRenderer;
import com.fiskmods.heroes.asm.transformers.CTEntityThrowable;
import com.fiskmods.heroes.asm.transformers.CTEntityTracker;
import com.fiskmods.heroes.asm.transformers.CTFoodStats;
import com.fiskmods.heroes.asm.transformers.CTGuiContainerCreative;
import com.fiskmods.heroes.asm.transformers.CTGuiInventory;
import com.fiskmods.heroes.asm.transformers.CTInventoryPlayer;
import com.fiskmods.heroes.asm.transformers.CTItemBow;
import com.fiskmods.heroes.asm.transformers.CTItemRenderer;
import com.fiskmods.heroes.asm.transformers.CTItemStack;
import com.fiskmods.heroes.asm.transformers.CTMinecraft;
import com.fiskmods.heroes.asm.transformers.CTMinecraftServer;
import com.fiskmods.heroes.asm.transformers.CTModelBiped;
import com.fiskmods.heroes.asm.transformers.CTNearestAttackableAI;
import com.fiskmods.heroes.asm.transformers.CTNetHandlerPlayServer;
import com.fiskmods.heroes.asm.transformers.CTPlayerControllerMP;
import com.fiskmods.heroes.asm.transformers.CTPotion;
import com.fiskmods.heroes.asm.transformers.CTRenderBiped;
import com.fiskmods.heroes.asm.transformers.CTRenderGlobal;
import com.fiskmods.heroes.asm.transformers.CTRenderItem;
import com.fiskmods.heroes.asm.transformers.CTRenderPlayer;
import com.fiskmods.heroes.asm.transformers.CTRendererLivingEntity;
import com.fiskmods.heroes.asm.transformers.CTSoundHandler;
import com.fiskmods.heroes.asm.transformers.CTSoundManager;
import com.fiskmods.heroes.asm.transformers.CTWorld;
import com.fiskmods.heroes.asm.transformers.SHClassTransformer;
import com.fiskmods.heroes.common.compat.FMLLaunchHandler;
import com.fiskmods.heroes.common.compat.IFMLLoadingPlugin;
import com.fiskmods.heroes.common.compat.IFMLLoadingPlugin.MCVersion;
import com.fiskmods.heroes.common.compat.IFMLLoadingPlugin.SortingIndex;
import com.fiskmods.heroes.common.compat.IFMLLoadingPlugin.TransformerExclusions;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.fiskmods.heroes.common.compat.Launch;

@MCVersion("1.7.10")
@TransformerExclusions("com.fiskmods.heroes.asm")
@SortingIndex(-85)
public class SHLoadingPlugin implements IFMLLoadingPlugin {
   private static final String[] TRANSFORMERS;
   public static File source;

   public SHLoadingPlugin() {
   }

   public String[] getASMTransformerClass() {
      return TRANSFORMERS;
   }

   public String getAccessTransformerClass() {
      return null;
   }

   public String getModContainerClass() {
      return "com.fiskmods.heroes.FiskHeroesCore";
   }

   public String getSetupClass() {
      return null;
   }

   public void injectData(Map<String, Object> data) {
      SHClassTransformer.obfuscatedEnv = Boolean.class.cast(data.get("runtimeDeobfuscationEnabled"));
      source = (File)data.get("coremodLocation");
      if (source == null) {
         source = new File(this.getClass().getProtectionDomain().getCodeSource().getLocation().getPath());
      }
   }

   static {
      List<Class<?>> list = new ArrayList<>();
      list.add(CTBlockBed.class);
      list.add(CTBlockButton.class);
      list.add(CTBlockFence.class);
      list.add(CTBlockLeavesBase.class);
      list.add(CTBlockLiquid.class);
      list.add(CTBlockPane.class);
      list.add(CTBlockPressurePlate.class);
      list.add(CTChunkCache.class);
      list.add(CTEntity.class);
      list.add(CTEntityLivingBase.class);
      list.add(CTEntityPlayer.class);
      list.add(CTEntityTracker.class);
      list.add(CTFoodStats.class);
      list.add(CTItemBow.class);
      list.add(CTItemStack.class);
      list.add(CTInventoryPlayer.class);
      list.add(CTMinecraftServer.class);
      list.add(CTNearestAttackableAI.class);
      list.add(CTNetHandlerPlayServer.class);
      list.add(CTPotion.class);
      list.add(CTWorld.class);
      CTEntityGravity.register(list);
      list.add(CTEntityFlying.class);
      list.add(CTEntityArrow.class);
      list.add(CTEntityThrowable.class);
      if (FMLLaunchHandler.side().isClient()) {
         list.add(CTBlock.class);
         list.add(CTBowRenderer.class);
         list.add(CTEffectRenderer.class);
         list.add(CTEntityOtherPlayerMP.class);
         list.add(CTEntityPlayerSP.class);
         list.add(CTEntityRenderer.class);
         list.add(CTGuiContainerCreative.class);
         list.add(CTGuiInventory.class);
         list.add(CTItemRenderer.class);
         list.add(CTMinecraft.class);
         list.add(CTModelBiped.class);
         list.add(CTPlayerControllerMP.class);
         list.add(CTRenderBiped.class);
         list.add(CTRendererLivingEntity.class);
         list.add(CTRenderGlobal.class);
         list.add(CTRenderItem.class);
         list.add(CTRenderPlayer.class);
         list.add(CTSoundManager.class);
         list.add(CTSoundHandler.class);
      }

      TRANSFORMERS = list.stream().map(Class::getName).toArray(String[]::new);
      Launch.classLoader.addClassLoaderExclusion("jdk.nashorn.");
   }
}
