package com.fiskmods.heroes;

import com.fiskmods.heroes.asm.SHLoadingPlugin;
import com.fiskmods.heroes.client.SHFileResourcePack;
import com.fiskmods.heroes.client.SHFolderResourcePack;
import com.fiskmods.heroes.common.book.BookHandler;
import com.fiskmods.heroes.common.config.RuleHandler;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.hero.LegacyHeroManager;
import com.google.common.eventbus.EventBus;
import com.fiskmods.heroes.common.compat.DummyModContainer;
import com.fiskmods.heroes.common.compat.LoadController;
import com.fiskmods.heroes.common.compat.ModMetadata;
import com.fiskmods.heroes.common.compat.WorldAccessContainer;
import com.fiskmods.heroes.common.compat.ArtifactVersion;
import com.fiskmods.heroes.common.compat.VersionParser;
import com.fiskmods.heroes.common.compat.VersionRange;
import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess;
import net.minecraft.world.level.storage.LevelData;

public class FiskHeroesCore extends DummyModContainer implements WorldAccessContainer {
   public static final String MODID = "fiskheroescore";
   public static final String NAME = "Fisk's Superheroes Core";
   private static File saveDir;

   public FiskHeroesCore() {
      super(new ModMetadata());
      ModMetadata meta = this.getDamageValue();
      meta.modId = "fiskheroescore";
      meta.name = "Fisk's Superheroes Core";
      meta.parent = "fiskheroes";
      meta.version = "2.4.0";
      meta.authorList = Arrays.asList("FiskFille");
   }

   public Set<ArtifactVersion> getRequirements() {
      Set<ArtifactVersion> set = new HashSet<>();
      set.add(VersionParser.parseVersionReference("Forge@[10.13.4.1614,)"));
      return set;
   }

   public List<ArtifactVersion> getDependencies() {
      return new LinkedList<>(this.getRequirements());
   }

   public VersionRange acceptableMinecraftVersionRange() {
      return VersionParser.parseRange("[1.7.10]");
   }

   public boolean registerBus(EventBus bus, LoadController controller) {
      bus.register(this);
      return true;
   }

   public File getSource() {
      return SHLoadingPlugin.source;
   }

   public Class<?> getCustomResourcePackClass() {
      return this.getSource().isDirectory() ? SHFolderResourcePack.class : SHFileResourcePack.class;
   }

   public String getGuiClassName() {
      return "com.fiskmods.heroes.client.gui.SHGuiFactory";
   }

   public Object getMod() {
      return this;
   }

   public CompoundTag getDataForWriting(LevelStorageSource.LevelStorageAccess handler, LevelData info) {
      CompoundTag tag = new CompoundTag();
      LegacyHeroManager.INSTANCE.save(tag);
      TickrateHandler.INSTANCE.save(tag);
      RuleHandler.INSTANCE.save(tag);
      return tag;
   }

   public void readData(LevelStorageSource.LevelStorageAccess handler, LevelData info, Map<String, Tag> propertyMap, CompoundTag tag) {
      LegacyHeroManager.INSTANCE.readFromNBT(tag);
      TickrateHandler.INSTANCE.readFromNBT(tag);
      RuleHandler.INSTANCE.readFromNBT(tag);
      FiskHeroes.LOGGER.info("Loading server data");
      saveDir = new File(handler.getWorldDirectory(), "fiskutils");
      RuleHandler.INSTANCE.load(saveDir);
      BookHandler.INSTANCE.load(saveDir);
   }

   public static File getSaveDir() {
      return saveDir;
   }
}
