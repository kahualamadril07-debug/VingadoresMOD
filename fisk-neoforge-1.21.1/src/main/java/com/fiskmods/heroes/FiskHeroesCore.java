package com.fiskmods.heroes;

import com.fiskmods.heroes.common.config.RuleHandler;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.hero.LegacyHeroManager;
import java.io.File;
import net.minecraft.nbt.CompoundTag;

// fiel: FiskHeroesCore original (1.7.10) integral na parte portavel — o coremod container
// (DummyModContainer/WorldAccessContainer do FML 1.7: metadata fiskheroescore, version ranges,
// registerBus, getSource via SHLoadingPlugin ASM, resource packs SHFolder/SHFile e SHGuiFactory)
// nao tem equivalente no NeoForge 1.21.1 e e omitido (o bootstrap vive em FiskHeroes); restam o
// diretorio de salvamento (saveDir) e a persistencia por mundo dos tres singletons
// (LegacyHeroManager + TickrateHandler + RuleHandler).
// NOTA (1.21.1): saveDir nasce em initSaveDir(CONFIGDIR) chamado por FiskHeroes (o original usava
// o diretorio do mundo via SaveHandler no readData); BookHandler.INSTANCE.load adiado (classe nao
// portada); getDataForWriting/readData preservados como API (o dono SavedData por mundo e lote
// proprio/F7 — hoje nenhum chamador persiste os tres no level.dat moderno).
public class FiskHeroesCore {
   public static final String MODID = "fiskheroescore";
   public static final String NAME = "Fisk's Superheroes Core";
   private static File saveDir;

   public FiskHeroesCore() {
   }

   // fiel: preInit original — saveDir = <config>/fiskutils + RuleHandler.INSTANCE.load(saveDir)
   // (BookHandler.INSTANCE.load(saveDir) adiado — classe nao portada; ver NOTA no cabecalho)
   public static void initSaveDir(File configDir) {
      saveDir = new File(configDir, "fiskutils");
      RuleHandler.INSTANCE.load(saveDir);
   }

   // fiel: getDataForWriting original (WorldAccessContainer) — tag dos tres singletons de mundo
   public CompoundTag getDataForWriting() {
      CompoundTag tag = new CompoundTag();
      LegacyHeroManager.INSTANCE.writeToNBT(tag);
      TickrateHandler.INSTANCE.writeToNBT(tag);
      RuleHandler.INSTANCE.writeToNBT(tag);
      return tag;
   }

   // fiel: readData original (WorldAccessContainer) — le os tres, loga e recarrega as regras do disco
   public void readData(CompoundTag tag) {
      LegacyHeroManager.INSTANCE.readFromNBT(tag);
      TickrateHandler.INSTANCE.readFromNBT(tag);
      RuleHandler.INSTANCE.readFromNBT(tag);
      FiskHeroes.LOGGER.info("Loading server data");
      if (saveDir != null) {
         RuleHandler.INSTANCE.load(saveDir);
      }
   }

   public static File getSaveDir() {
      return saveDir;
   }
}
