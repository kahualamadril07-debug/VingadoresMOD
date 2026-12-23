package com.fiskmods.fisktag;

import com.fiskmods.fisktag.common.configuration.FTClassData;
import com.fiskmods.fisktag.common.game.experience.Experience;
import com.fiskmods.fisktag.common.game.experience.ExperienceImpl;
import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;

public class FTJoinData {
   private final boolean enabled;
   private final String configKey;
   private final String weaponKey;
   private final FTClassData classData;
   private final int shieldCooldown;
   private final int maxShieldCooldown;
   private final String bountyTarget;
   private final Experience experience;

   public FTJoinData(EntityPlayer player) {
      FTPlayerData data = FTPlayerData.getData(player);
      FTMapData mapData = FTMapData.get(player.field_70170_p);
      this.enabled = mapData.isActive();
      this.configKey = mapData.getConfigKey();
      this.weaponKey = data.weapon.getKey();
      this.classData = data.classData;
      this.shieldCooldown = data.shieldCooldown;
      this.maxShieldCooldown = data.maxShieldCooldown;
      this.bountyTarget = data.bountyTarget;
      this.experience = data.getExperience();
   }

   public FTJoinData(ByteBuf buf) {
      this.enabled = buf.readBoolean();
      this.configKey = this.readKey(buf);
      this.weaponKey = this.readKey(buf);
      this.classData = new FTClassData();
      this.classData.fromBytes(buf);
      this.shieldCooldown = buf.readUnsignedShort();
      this.maxShieldCooldown = buf.readUnsignedShort();
      this.bountyTarget = this.readKey(buf);
      this.experience = new ExperienceImpl();
      this.experience.fromBytes(buf);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeBoolean(this.enabled);
      this.writeKey(buf, this.configKey);
      this.writeKey(buf, this.weaponKey);
      this.classData.toBytes(buf);
      buf.writeShort(this.shieldCooldown);
      buf.writeShort(this.maxShieldCooldown);
      this.writeKey(buf, this.bountyTarget);
      this.experience.toBytes(buf);
   }

   private String readKey(ByteBuf buf) {
      String s = ByteBufUtils.readUTF8String(buf);
      return s.isEmpty() ? null : s;
   }

   private void writeKey(ByteBuf buf, String key) {
      ByteBufUtils.writeUTF8String(buf, key != null ? key : "");
   }

   public void accept(EntityPlayer player) {
      FTPlayerData data = FTPlayerData.getData(player);
      FTMapData mapData = FTMapData.get(player.field_70170_p);
      mapData.setEnabled(this.enabled);
      mapData.setConfig(this.configKey);
      data.weapon.set(this.weaponKey);
      data.classData.copyFrom(this.classData);
      data.shieldCooldown = this.shieldCooldown;
      data.maxShieldCooldown = this.maxShieldCooldown;
      data.bountyTarget = this.bountyTarget;
      this.experience.markDirty(false);
      data.getExperience().copyFrom(this.experience);
   }
}
