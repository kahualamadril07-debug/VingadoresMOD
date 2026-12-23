package com.fiskmods.heroes.common.entity.player;

import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHHelper;
import com.mojang.authlib.GameProfile;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.EntityOtherPlayerMP;
import net.minecraft.world.level.entity.player.Player;

@SideOnly(Side.CLIENT)
public class EntityRenderItemPlayer extends EntityOtherPlayerMP implements IHeroTrackedEntity, DisplayEntity {
   private HeroIteration wornSuit;
   private DisplayEntity.Type displayType;

   public EntityRenderItemPlayer(Minecraft mc) {
      super(mc.theWorld, new GameProfile(UUID.randomUUID(), "ClientRenderPlayer"));
      this.width = 0.6F;
      this.height = 1.8F;
      this.yOffset = 0.0F;
      this.capabilities.isFlying = true;
      this.rotationYawHead = 0.0F;
      this.setDead();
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

   public void onUpdate() {
      this.ticksExisted++;
   }

   public boolean isInvisibleToPlayer(Player player) {
      return true;
   }

   public boolean isInvisible() {
      return true;
   }
}
