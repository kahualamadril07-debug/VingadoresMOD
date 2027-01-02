package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.js.JSExecutor;
import java.util.List;
import java.util.stream.Collectors;
import javax.script.Bindings;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.loading.FMLEnvironment;

/** Port fiel de PackLoader (1.7.10): bindings globais JS dos heropacks.
 *  NOTA (1.21.1): getNumericalItemId retorna o id bruto do registro moderno (ids numericos 1.7
 *  nao existem); substitui o stub JSPackLoader do port (nome fiel PackLoader). */
@Accessor
public enum PackLoader {
   INSTANCE;

   @Accessor.Desc("Global bindings map which persists beyond heropack reloads. ONLY use this if you know what you are doing!")
   public final Bindings globals = JSExecutor.createBindings();

   PackLoader() {
   }

   @Accessor.ParamNames("domain")
   @Accessor.ParamDescs("Domain of the HeroPack to check for")
   @Accessor.Desc("Checks if a HeroPack using the specified domain is currently loaded.")
   public boolean isPackLoaded(String domain) {
      return HeroPackLoader.INSTANCE.getPack(domain) != null;
   }

   @Accessor.Desc("Gets a list of HeroPack domains currently loaded.")
   public List<String> getLoadedPacks() {
      return HeroPackLoader.INSTANCE.getPacks().stream().map(t -> t.domain).collect(Collectors.toList());
   }

   @Accessor.ParamNames("obj")
   @Accessor.ParamDescs("Prints any string of text to the console for debugging purposes.")
   public void print(Object obj) {
      System.out.println(obj);
   }

   @Accessor.ParamNames("obj")
   @Accessor.ParamDescs("Prints any string of text to the client chat. Note that this does NOT broadcast the message - it is client-only.")
   public void printChat(Object obj) {
      Player p = FiskHeroes.proxy.getPlayer();
      if (p != null) {
         p.sendSystemMessage(Component.literal(String.valueOf(obj)));
      }
   }

   @Accessor.Desc(
      "Gets the logical side (not multiplayer/singleplayer!) on which this code is executed. Possible values are \"CLIENT\" and \"SERVER\". ONLY use this if you know what you are doing!"
   )
   public String getSide() {
      return FMLEnvironment.dist.isClient() ? "CLIENT" : "SERVER";
   }

   @Accessor.ParamNames({"x", "y", "z"})
   public JSVector3 asVec3(double x, double y, double z) {
      return JSVector3.wrap(x, y, z);
   }

   @Accessor.ParamNames({"x", "y"})
   public JSVector2 asVec2(double x, double y) {
      return JSVector2.wrap(x, y);
   }

   @Accessor.ParamNames("name")
   @Accessor.ParamDescs("The registry name of the item")
   @Accessor.Desc("Gets the numerical id of a specified item. Returns 0 if the registry name is unknown.")
   public int getNumericalItemId(String name) {
      var item = BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(name));
      return item != null ? BuiltInRegistries.ITEM.getId(item) : 0;
   }
}
