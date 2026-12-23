package com.fiskmods.heroes.common.proxy;

import com.fiskmods.gameboii.Cartridge;
import com.fiskmods.gameboii.games.batfish.BatfishCartridge;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.gui.SHGuiHandler;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.bullet.BulletCasing;
import com.fiskmods.heroes.common.bullet.BulletPropellant;
import com.fiskmods.heroes.common.bullet.BulletTip;
import com.fiskmods.heroes.common.bullet.modifier.BulletModifier;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.type.WallCrawling;
import com.fiskmods.heroes.common.data.var.DataEventHandler;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.enchantment.SHEnchantments;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.event.CommonEntityHandler;
import com.fiskmods.heroes.common.event.CommonEventHandler;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.event.hero.CommonSuitHandler;
import com.fiskmods.heroes.common.event.hero.SuitMovementHandler;
import com.fiskmods.heroes.common.fabricator.FabricatorCriteria;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionHandler;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.potion.SHPotions;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.quiver.Quiver;
import com.fiskmods.heroes.common.recipe.SHRecipes;
import com.fiskmods.heroes.common.villager.SHVillagers;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.common.world.gen.ModChestGen;
import com.fiskmods.heroes.common.world.gen.SHStructures;
import com.fiskmods.heroes.common.world.gen.SHWorldGen;
import com.fiskmods.heroes.marketplace.MarketplaceHandler;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.util.RewardHelper;
import com.fiskmods.heroes.util.SaveHelper;
import com.google.common.util.concurrent.Runnables;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.network.NetworkRegistry;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.common.MinecraftForge;

public abstract class CommonProxy {
   public static final Map<String, Achievement> ACHIEVEMENTS = new HashMap<>();
   private final SuitMovementHandler[] movementHandler = new SuitMovementHandler[2];

   public CommonProxy() {
   }

   public void preInit() {
      Cartridge.register(BatfishCartridge.INSTANCE);
      Rule.init();
      DataVar.init();
      SHReflection.common();
      SHNetworkManager.registerPackets();
      SHPotions.register();
      ArrowTypeManager.register();
      ModDimensions.register();
      Modifier.register();
      StatEffect.register();
      FabricatorCriteria.register();
      this.registerEventHandler(HeroPackEngine.INSTANCE);
      this.registerEventHandler(TickrateHandler.INSTANCE);
      this.registerEventHandler(DataEventHandler.INSTANCE);
      this.registerEventHandler(CommonEventHandler.INSTANCE);
      this.registerEventHandler(CommonEntityHandler.INSTANCE);
      this.registerEventHandler(CommonSuitHandler.INSTANCE);
      NetworkRegistry.INSTANCE.registerGuiHandler("fiskheroes", new SHGuiHandler());
      new Thread(RewardHelper::fetchStats).start();
   }

   public void init() {
      ModBlocks.register();
      ModItems.register();
      BulletModifier.register();
      BulletPropellant.register();
      BulletCasing.register();
      BulletTip.register();
      SHRecipes.register();
      SHEntities.register();
      SHAchievements.register();
      SHEnchantments.register();
      SHPredicates.register();
      SHStructures.register();
      SHWorldGen.register();
      SHVillagers.registerCommon();
      ModChestGen.register();
      InteractionHandler.register();
      this.registerAdapters();
   }

   public void registerAdapters() {
      SaveHelper.registerAdapter(AnimationState.class, new AnimationState.Adapter());
      SaveHelper.registerAdapter(CooldownContainer.class, new CooldownContainer.Adapter());
      SaveHelper.registerAdapter(WallCrawling.class, new WallCrawling.Adapter());
      SaveHelper.registerAdapter(
         DimensionalCoords.class, SaveHelper.ISaveAdapter.create(SaveHelper.ISaveAdapter.asCompound(DimensionalCoords::new), DimensionalCoords::new)
      );
      SaveHelper.registerAdapter(
         Hero.class,
         SaveHelper.ISaveAdapter.create(SaveHelper.ISaveAdapter.asString(Hero::getHeroFromName), SaveHelper.ISaveAdapter.byteString(Hero::getHeroFromName))
      );
      SaveHelper.registerAdapter(Quiver.class, SaveHelper.ISaveAdapter.create(SaveHelper.ISaveAdapter.asLong(Quiver::new), t -> new Quiver(t.readLong())));
   }

   public void postInit() {
      SHEntities.registerSpawning();

      for (Achievement achievement : AchievementList.field_76007_e) {
         ACHIEVEMENTS.put(achievement.field_75975_e, achievement);
      }
   }

   public void registerEventHandler(Object obj) {
      MinecraftForge.EVENT_BUS.register(obj);
      FMLCommonHandler.instance().bus().register(obj);
   }

   public EntityPlayer getPlayer() {
      return null;
   }

   public boolean isClientPlayer(Entity entity) {
      return false;
   }

   public float getRenderTick() {
      return 1.0F;
   }

   public MovingObjectPosition getMouseOver(float renderTick, float dist) {
      return null;
   }

   public void playSound(EntityLivingBase entity, String sound, float volume, float pitch, int... args) {
   }

   public Runnable openReloadScreen() {
      return Runnables.doNothing();
   }

   public SoundDispatcher createSoundDispatcher(Map<String, Set<String>> map) {
      return new SoundDispatcher().load(map);
   }

   public CommonProxy.IMovementInput getMovementInput() {
      return CommonProxy.IMovementInput.NULL;
   }

   public void tickSuitEntity(EntityLivingBase entity, HeroIteration iter, Phase phase) {
      CommonSuitHandler.tick(entity, iter, phase);
      if (phase == Phase.END) {
         this.getMovementHandler(entity.field_70170_p.field_72995_K).tick(entity);
      }
   }

   public SuitMovementHandler getMovementHandler(boolean isRemote) {
      int i = isRemote ? 1 : 0;
      if (this.movementHandler[i] == null) {
         this.movementHandler[i] = new SuitMovementHandler();
      }

      return this.movementHandler[i];
   }

   public abstract MarketplaceHandler getMarketplaceHandler();

   public interface IMovementInput {
      CommonProxy.IMovementInput NULL = new CommonProxy.IMovementInput() {};

      default float forward() {
         return 0.0F;
      }

      default float strafe() {
         return 0.0F;
      }

      default boolean jump() {
         return false;
      }

      default boolean sneak() {
         return false;
      }
   }
}
