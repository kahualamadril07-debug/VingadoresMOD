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
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.util.ResourceLocation;

public class MCGameboiiSystem extends GameboiiSystem {
   private final Minecraft mc = Minecraft.func_71410_x();

   public MCGameboiiSystem() {
   }

   @Override
   public void quit() {
      this.mc.field_71439_g.func_71053_j();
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
      IResource resource = this.mc.func_110442_L().func_110536_a(new ResourceLocation(cartridge.id, path));
      return resource != null ? resource.func_110527_b() : null;
   }

   @Override
   public ISoundDispatcher loadSoundData(Cartridge cartridge, String path) throws IOException {
      ResourceLocation location = new ResourceLocation("fiskheroes", cartridge.id + "." + path.replace('/', '.'));
      return (category, volume, pitch) -> {
         MovingSoundGameboii sound = new MovingSoundGameboii(location, this.mc.field_71439_g, category, volume, pitch);
         this.mc.func_147118_V().func_147682_a(sound);
         return sound;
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
