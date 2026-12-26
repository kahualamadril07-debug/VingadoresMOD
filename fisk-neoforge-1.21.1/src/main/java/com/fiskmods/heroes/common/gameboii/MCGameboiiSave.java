// Port fiel do original 1.7.10 (Fase 5f) - gameboii (save por jogador no mundo).
package com.fiskmods.heroes.common.gameboii;

import com.fiskmods.gameboii.Cartridge;
import java.io.File;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.LevelResource;

public class MCGameboiiSave extends GameboiiSave {
   public MCGameboiiSave(Player player) {
      super(
         game -> {
            // NOTA (1.21.1): DimensionManager.getCurrentSaveRootDirectory sem
            // equivalente direto — raiz do mundo via servidor do jogador
            MinecraftServer server = player.getServer();
            File root = server != null ? server.getWorldPath(LevelResource.ROOT).toFile() : new File(".");
            return new File(root + "/fiskutils/gameboii/" + game + "/" + player.getUUID().toString() + ".boii");
         }
      );
   }

   public void saveData(byte[] data, Cartridge cartridge) throws Exception {
      this.saveData(data, cartridge.id);
   }

   public byte[] loadData(Cartridge cartridge) throws Exception {
      return this.loadData(cartridge.id);
   }
}
