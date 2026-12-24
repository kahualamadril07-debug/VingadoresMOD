package com.fiskmods.fisktag.common.proxy;

import com.fiskmods.fisktag.client.gui.GuiOverlayFT;
import com.fiskmods.fisktag.client.render.block.RenderBlockObjectiveMarker;
import com.fiskmods.fisktag.client.render.block.RenderBlockTeamSpawnMarker;
import com.fiskmods.fisktag.client.render.item.RenderItemFTWeapon;
import com.fiskmods.fisktag.client.render.world.BountyTagRenderer;
import com.fiskmods.fisktag.client.render.world.ControlPointRenderer;
import com.fiskmods.fisktag.client.render.world.EliminationTagRenderer;
import com.fiskmods.fisktag.client.render.world.FTExplosionRenderer;
import com.fiskmods.fisktag.client.render.world.FTShieldRenderer;
import com.fiskmods.fisktag.client.render.world.LaserImpactRenderer;
import com.fiskmods.fisktag.common.event.ClientEventHandlerFT;
import com.fiskmods.fisktag.common.item.FTItems;
import com.fiskmods.heroes.client.compat.RenderingRegistry;
import com.fiskmods.heroes.client.compat.MinecraftForgeClient;

public class ClientProxyFT extends CommonProxyFT {
   public static final GuiOverlayFT GUI_OVERLAY = new GuiOverlayFT();

   public ClientProxyFT() {
   }

   @Override
   public void preInit() {
      super.preInit();
      this.registerEventHandler(GUI_OVERLAY);
      this.registerEventHandler(ClientEventHandlerFT.INSTANCE);
      this.registerEventHandler(ControlPointRenderer.INSTANCE);
      this.registerEventHandler(FTExplosionRenderer.INSTANCE);
      this.registerEventHandler(LaserImpactRenderer.INSTANCE);
      this.registerEventHandler(FTShieldRenderer.INSTANCE);
      this.registerEventHandler(EliminationTagRenderer.INSTANCE);
      this.registerEventHandler(BountyTagRenderer.INSTANCE);
   }

   @Override
   public void init() {
      super.init();
      MinecraftForgeClient.registerItemRenderer(FTItems.weapon, RenderItemFTWeapon.INSTANCE);
      RenderingRegistry.registerBlockHandler(RenderBlockTeamSpawnMarker.INSTANCE);
      RenderingRegistry.registerBlockHandler(RenderBlockObjectiveMarker.INSTANCE);
   }
}
