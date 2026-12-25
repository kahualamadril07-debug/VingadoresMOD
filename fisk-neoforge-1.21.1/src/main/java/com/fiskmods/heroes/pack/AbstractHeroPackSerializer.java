package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.hero.augment.AugmentSet;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.common.fabricator.FabricatorRecipe;
import com.fiskmods.heroes.common.fisktag.FiskTagConfig;
import com.fiskmods.heroes.common.fisktag.FiskTagWeapon;
import com.fiskmods.heroes.pack.js.ExternalFileMap;
import io.netty.buffer.ByteBuf;
import java.io.File;
import java.io.IOException;
import java.util.function.Function;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Port fiel de AbstractHeroPackSerializer (1.7.10): serializador de heropack — lógica original integral. */
public abstract class AbstractHeroPackSerializer {
   static final byte MAX = 9;
   static final byte PACK = 0;
   static final byte HERO_EXT = 1;
   static final byte HERO = 2;
   static final byte AUGMENT = 3;
   static final byte POWER = 4;
   static final byte FAB_NODE = 5;
   static final byte FAB_RECIPE = 6;
   static final byte FTWEAPON = 7;
   static final byte FTCONFIG = 8;
   static final IHeroPackObjectLoader[] LOADERS = new IHeroPackObjectLoader[9];

   public AbstractHeroPackSerializer() {
   }

   abstract void putData(byte fileType, Object key, Object value);

   abstract void accept(String domain, ZipFile zip, ZipEntry entry) throws IOException;

   abstract void accept(String domain, File file) throws IOException;

   public abstract void toBytes(ByteBuf buf) throws IOException;

   public abstract void fromBytes(ByteBuf buf) throws IOException;

   public abstract int reload(ReloadContainer reload) throws HeroPackException;

   static {
      LOADERS[1] = new HeroPackExtLoader("Hero External", "heroes", (byte)1, ExternalFileMap::heroes);
      LOADERS[2] = new HeroPackHeroLoader();
      LOADERS[3] = new HeroPackObjectLoader<>(AugmentSet.class, new AugmentSet.Adapter(), "Augment Set", "augments", (byte)3, IHeroPack::getAugments);
      LOADERS[4] = new HeroPackObjectLoader<>(Power.class, new Power.Adapter(), "Power", "powers", (byte)4, IHeroPack::getPowers);
      LOADERS[5] = new HeroPackObjectLoader<>(
         FabricatorNode.class, new FabricatorNode.Adapter(), "Fabricator Node", "fabricator/nodes", (byte)5, IHeroPack::getFabricatorNodes
      );
      LOADERS[6] = new HeroPackObjectLoader<>(
         FabricatorRecipe.class, new FabricatorRecipe.Adapter(), "Fabricator Recipe", "fabricator/recipes", (byte)6, IHeroPack::getFabricatorRecipes
      );
      LOADERS[7] = new HeroPackObjectLoader(
         FiskTagWeapon.class, new FiskTagWeapon.Adapter(), "FiskTag Weapon", "fisktag/weapons", (byte)7, (java.util.function.Function<IHeroPack, Map<ResourceLocation, FiskTagWeapon>>)(Function<IHeroPack, ?>)IHeroPack::getFTWeapons
      );
      LOADERS[8] = new HeroPackObjectLoader(
         FiskTagConfig.class, new FiskTagConfig.Adapter(), "FiskTag Configuration", "fisktag/configurations", (byte)8, (java.util.function.Function<IHeroPack, Map<ResourceLocation, FiskTagConfig>>)(Function<IHeroPack, ?>)IHeroPack::getFTConfigs
      );
   }
}
