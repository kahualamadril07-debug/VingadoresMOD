// Port fiel de EntityRenderItemPlayer (1.7.10) — fake player dos ícones de item renderizados em 3D.
// NOTA (1.21.1): EntityOtherPlayerMP -> RemotePlayer; perfil aleatório como no original.
package com.fiskmods.heroes.common.entity.player;

import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHHelper;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.player.Player;

public class EntityRenderItemPlayer extends RemotePlayer implements IHeroTrackedEntity, DisplayEntity {
   private HeroIteration wornSuit;
   private DisplayEntity.Type displayType;

   public EntityRenderItemPlayer() {
      super((ClientLevel)Minecraft.getInstance().level, new GameProfile(UUID.randomUUID(), "ClientRenderPlayer"));
      this.getAbilities().mayfly = true;
      this.yBodyRot = 0.0F;
      this.discard();
   }

   @Override
   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   @Override
   public DisplayEntity.Type getDisplayType() {
      return this.displayType;
   }

   public void setup(HeroIteration iter, DisplayEntity.Type type) {
      this.wornSuit = iter;
      this.displayType = type;
   }

   public void setup(DisplayEntity.Type type) {
      this.setup(HeroTracker.getHeroIter(SHHelper.getEquipment(this), null), type);
   }

   // fiel: onUpdate original (func_70071_h_) — só avança o contador
   @Override
   public void tick() {
      this.tickCount++;
   }

   // fiel: func_98034_c (isInvisibleToPlayer)
   @Override
   public boolean isInvisibleTo(Player player) {
      return true;
   }

   // fiel: func_82150_aj (isInvisible)
   @Override
   public boolean isInvisible() {
      return true;
   }
}
