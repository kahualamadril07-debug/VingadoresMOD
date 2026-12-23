package com.fiskmods.heroes;

import com.fiskmods.heroes.asm.SHLoadingPlugin;
import com.fiskmods.heroes.client.SHFileResourcePack;
import com.fiskmods.heroes.client.SHFolderResourcePack;
import com.fiskmods.heroes.common.book.BookHandler;
import com.fiskmods.heroes.common.config.RuleHandler;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.hero.LegacyHeroManager;
import com.google.common.eventbus.EventBus;
import cpw.mods.fml.common.DummyModContainer;
import cpw.mods.fml.common.LoadController;
import cpw.mods.fml.common.ModMetadata;
import cpw.mods.fml.common.WorldAccessContainer;
import cpw.mods.fml.common.versioning.ArtifactVersion;
import cpw.mods.fml.common.versioning.VersionParser;
import cpw.mods.fml.common.versioning.VersionRange;
import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.storage.SaveHandler;
import net.minecraft.world.storage.WorldInfo;

public class FiskHeroesCore extends DummyModContainer implements WorldAccessContainer {
   public static final String MODID = "fiskheroescore";
   public static final String NAME = "Fisk's Superheroes Core";
   private static File saveDir;

   public FiskHeroesCore() {
      super(new ModMetadata());
      ModMetadata meta = this.getMetadata();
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

   public NBTTagCompound getDataForWriting(SaveHandler handler, WorldInfo info) {
      NBTTagCompound tag = new NBTTagCompound();
      LegacyHeroManager.INSTANCE.writeToNBT(tag);
      TickrateHandler.INSTANCE.writeToNBT(tag);
      RuleHandler.INSTANCE.writeToNBT(tag);
      return tag;
   }

   public void readData(SaveHandler handler, WorldInfo info, Map<String, NBTBase> propertyMap, NBTTagCompound tag) {
      LegacyHeroManager.INSTANCE.readFromNBT(tag);
      TickrateHandler.INSTANCE.readFromNBT(tag);
      RuleHandler.INSTANCE.readFromNBT(tag);
      FiskHeroes.LOGGER.info("Loading server data");
      saveDir = new File(handler.func_75765_b(), "fiskutils");
      RuleHandler.INSTANCE.load(saveDir);
      BookHandler.INSTANCE.load(saveDir);
   }

   public static File getSaveDir() {
      return saveDir;
   }
}
