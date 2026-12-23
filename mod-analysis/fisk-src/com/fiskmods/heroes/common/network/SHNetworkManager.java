package com.fiskmods.heroes.common.network;

import cpw.mods.fml.relauncher.Side;

public class SHNetworkManager extends FiskNetworkWrapper {
   public static SHNetworkManager wrapper;

   private SHNetworkManager() {
      super("fiskheroes");
      this.registerMessage(MessageData.Sync.class);
      this.registerMessage(MessageInteraction.class);
      this.registerMessage(MessageTileTrigger.class);
      this.registerMessage(MessageSwingOffhand.class);
      this.registerMessage(MessageTriggerSpell.class);
      this.registerMessage(MessageKeyFuncPress.class);
      this.registerMessage(MessageSoundDispatch.AtEntity.class);
      this.registerMessage(MessageSoundDispatch.AtPos.class);
      this.registerMessage(MessageWallCrawl.class);
      this.registerMessage(MessageBroadcastState.class, Side.CLIENT);
      this.registerMessage(MessagePlayerJoin.class, Side.CLIENT);
      this.registerMessage(MessageData.Broadcast.class, Side.CLIENT);
      this.registerMessage(MessageUpdateArmor.class, Side.CLIENT);
      this.registerMessage(MessageUpdateEffects.class, Side.CLIENT);
      this.registerMessage(MessageUpdateStepHeight.class, Side.CLIENT);
      this.registerMessage(MessageUpdateArrows.class, Side.CLIENT);
      this.registerMessage(MessageUpdateVanity.class, Side.CLIENT);
      this.registerMessage(MessageUpdateWornSuit.class, Side.CLIENT);
      this.registerMessage(MessageUpdateUnlockedSuits.class, Side.CLIENT);
      this.registerMessage(MessageHeroPacks.Sync.class, Side.CLIENT);
      this.registerMessage(MessageSyncRules.class, Side.CLIENT);
      this.registerMessage(MessageKnockback.class, Side.CLIENT);
      this.registerMessage(MessageAddArrowToEntity.class, Side.CLIENT);
      this.registerMessage(MessageSetTemperature.class, Side.CLIENT);
      this.registerMessage(MessageGrappleArrowCut.class, Side.CLIENT);
      this.registerMessage(MessageTeleport.class, Side.CLIENT);
      this.registerMessage(MessageApplyMotion.class, Side.CLIENT);
      this.registerMessage(MessageHookEntity.class, Side.CLIENT);
      this.registerMessage(MessageGameboii.Open.class, Side.CLIENT);
      this.registerMessage(MessageGameboii.Load.class, Side.CLIENT);
      this.registerMessage(MessageForceSlow.class, Side.CLIENT);
      this.registerMessage(MessageTentacle.Anchor.class, Side.CLIENT);
      this.registerMessage(MessageTentacle.Sync.class, Side.CLIENT);
      this.registerMessage(MessageFreezeExplosion.class, Side.CLIENT);
      this.registerMessage(MessageSHSound.class, Side.CLIENT);
      this.registerMessage(MessageOnGround.class, Side.CLIENT);
      this.registerMessage(MessagePlayAnimation.class, Side.CLIENT);
      this.registerMessage(MessageFabricator.Load.class, Side.CLIENT);
      this.registerMessage(MessageCompleteObjective.class, Side.CLIENT);
      this.registerMessage(MessageProjectile.Cast.class, Side.CLIENT);
      this.registerMessage(MessageProjectile.Discard.class, Side.CLIENT);
      this.registerMessage(MessageProjectile.Execute.class, Side.CLIENT);
      this.registerMessage(MessageSFX.class, Side.CLIENT);
      this.registerMessage(MessageMarketplaceLicense.Query.class, Side.CLIENT);
      this.registerMessage(MessageMarketplaceMissing.class, Side.CLIENT);
      this.registerMessage(MessageItemTrigger.class, Side.SERVER);
      this.registerMessage(MessageSuitIteration.class, Side.SERVER);
      this.registerMessage(MessageSuitUpgrade.class, Side.SERVER);
      this.registerMessage(MessageGameboii.Save.class, Side.SERVER);
      this.registerMessage(MessageGameboii.RequestStats.class, Side.SERVER);
      this.registerMessage(MessageBatfish.class, Side.SERVER);
      this.registerMessage(MessageHeroPacks.FinishSync.class, Side.SERVER);
      this.registerMessage(MessageWebRappel.class, Side.SERVER);
      this.registerMessage(MessageFabricator.Request.class, Side.SERVER);
      this.registerMessage(MessageFabricator.Unlock.class, Side.SERVER);
      this.registerMessage(MessageEquipment.class, Side.SERVER);
      this.registerMessage(MessageMarketplaceLicense.Respond.class, Side.SERVER);
   }

   public static void registerPackets() {
      wrapper = new SHNetworkManager();
   }
}
