package com.fiskmods.fisktag.common.network;

import com.fiskmods.heroes.common.network.FiskNetworkWrapper;
import com.fiskmods.heroes.common.network.Side;

public class FTNetworkManager extends FiskNetworkWrapper {
   public static FTNetworkManager wrapper;

   private FTNetworkManager() {
      super("fisktag");
      this.registerMessage(MessageReloadChunks.class, Side.CLIENT);
      this.registerMessage(MessageSyncBiomes.class, Side.CLIENT);
      this.registerMessage(MessageSyncHealth.class, Side.CLIENT);
      this.registerMessage(MessageOverlayMessage.class, Side.CLIENT);
      this.registerMessage(MessageSyncMatchInfo.class, Side.CLIENT);
      this.registerMessage(MessageSyncEliminations.class, Side.CLIENT);
      this.registerMessage(MessageSyncPlayerState.class, Side.CLIENT);
      this.registerMessage(MessageSyncExperience.class, Side.CLIENT);
      this.registerMessage(MessageSetConfiguration.class, Side.CLIENT);
      this.registerMessage(MessageDeathMessage.class, Side.CLIENT);
      this.registerMessage(MessageScoreEvent.class, Side.CLIENT);
      this.registerMessage(MessageRoundStart.class, Side.CLIENT);
      this.registerMessage(MessageLaserImpact.class, Side.CLIENT);
      this.registerMessage(MessageShuffleAlert.class, Side.CLIENT);
      this.registerMessage(MessageLoadoutOverride.class, Side.CLIENT);
      this.registerMessage(MessageBounty.class, Side.CLIENT);
      this.registerMessage(MessageSelectClass.class, Side.SERVER);
      this.registerMessage(MessageSelectWeapon.class);
      this.registerMessage(MessageFTSession.Enable.class, Side.CLIENT);
      this.registerMessage(MessageFTSession.SyncGame.class, Side.CLIENT);
      this.registerMessage(MessageFTSession.StopGame.class, Side.CLIENT);
      this.registerMessage(MessageControlPoint.StartWatching.class, Side.CLIENT);
      this.registerMessage(MessageControlPoint.StopWatching.class, Side.CLIENT);
      this.registerMessage(MessageControlPoint.SyncBalance.class, Side.CLIENT);
      this.registerMessage(MessageControlPoint.SyncProgress.class, Side.CLIENT);
      this.registerMessage(MessageControlPoint.Capture.class, Side.CLIENT);
      this.registerMessage(MessageShieldCreate.class, Side.CLIENT);
      this.registerMessage(MessageShieldBarrier.Destroy.class, Side.CLIENT);
      this.registerMessage(MessageShieldBarrier.SyncHealth.class, Side.CLIENT);
      this.registerMessage(MessageFTScoreboard.View.class, Side.SERVER);
      this.registerMessage(MessageFTScoreboard.Sync.class, Side.CLIENT);
   }

   public static void registerPackets() {
      wrapper = new FTNetworkManager();
   }
}
