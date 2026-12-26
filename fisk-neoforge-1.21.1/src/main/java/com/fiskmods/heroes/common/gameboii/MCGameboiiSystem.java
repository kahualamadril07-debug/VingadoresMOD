// Port fiel do original 1.7.10 (Fase 5f) - sistema do gameboii no Minecraft.
package com.fiskmods.heroes.common.gameboii;

import com.fiskmods.gameboii.Cartridge;
import com.fiskmods.gameboii.GameboiiSystem;
import com.fiskmods.gameboii.sound.ISoundDispatcher;
import com.fiskmods.heroes.client.sound.MovingSoundGameboii;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.network.MessageGameboii;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port fiel de MCGameboiiSystem (1.7.10): ponte engine/Minecraft (recursos,
 * som, saves via rede e partialTicks do render).
 *
 * <p>NOTA (Fase 7): load/save trafegam pela rede — transporte pendente,
 * wrapper no-op ate la (saves do jogo nao persistem ate a Fase 7).
 */
@OnlyIn(Dist.CLIENT)
public class MCGameboiiSystem extends GameboiiSystem {
   private final Minecraft mc = Minecraft.getInstance();

   public MCGameboiiSystem() {
   }

   @Override
   public void quit() {
      this.mc.setScreen(null);
   }

   @Override
   protected void onLoad(Cartridge cartridge) {
      SHNetworkManager.wrapper.sendToServer(new MessageGameboii.RequestStats(cartridge));
   }

   @Override
   protected void onSave(Cartridge cartridge, byte[] data) throws Exception {
      SHNetworkManager.wrapper.sendToServer(new MessageGameboii.Save(cartridge, data));
   }

   @Override
   public InputStream getInputStream(Cartridge cartridge, String path) throws IOException {
      Optional<Resource> resource = this.mc.getResourceManager().getResource(ResourceLocation.fromNamespaceAndPath(cartridge.id, path));
      return resource.isPresent() ? resource.get().open() : null;
   }

   @Override
   public ISoundDispatcher loadSoundData(Cartridge cartridge, String path) throws IOException {
      ResourceLocation location = ResourceLocation.fromNamespaceAndPath("fiskheroes", cartridge.id + "." + path.replace('/', '.'));
      return (category, volume, pitch) -> {
         MovingSoundGameboii sound = new MovingSoundGameboii(location, this.mc.player, category, volume, pitch);
         this.mc.getSoundManager().play(sound);
         // NOTA (1.21.1): ISoundInstance via wrapper — o stop() do som e
         // final na base; o wrapper sinaliza e o tick encerra o som
         return new com.fiskmods.gameboii.sound.ISoundInstance() {
            @Override
            public void stop() {
               sound.stopRequested = true;
            }

            @Override
            public void setVolume(float volume) {
            }
         };
      };
   }

   @Override
   public void setPartialTicks(float f) {
      ClientRenderHandler.renderTick = f;
   }

   @Override
   public float partialTicks() {
      return ClientRenderHandler.renderTick;
   }
}
