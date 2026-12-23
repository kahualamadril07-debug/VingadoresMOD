package com.fiskmods.heroes.common.gameboii;

import com.fiskmods.gameboii.Cartridge;
import java.io.File;
import net.minecraft.world.level.entity.player.Player;
import net.minecraftforge.common.DimensionManager;

public class MCGameboiiSave extends GameboiiSave {
   public MCGameboiiSave(Player player) {
      super(
         game -> new File(DimensionManager.getCurrentSaveRootDirectory() + "/fiskutils/gameboii/" + game + "/" + player.getUniqueID().toString() + ".boii")
      );
   }

   public void saveData(byte[] data, Cartridge cartridge) throws Exception {
      this.saveData(data, cartridge.id);
   }

   public byte[] loadData(Cartridge cartridge) throws Exception {
      return this.loadData(cartridge.id);
   }
}
