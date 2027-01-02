package com.fiskmods.fisktag;

import com.fiskmods.fisktag.common.configuration.FTClassData;
import com.fiskmods.fisktag.common.game.experience.Experience;
import com.fiskmods.fisktag.common.game.experience.ExperienceImpl;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.player.Player;

/** Port fiel de FTJoinData (fisktag 1.7.10): snapshot fisktag do jogador no login (MessagePlayerJoin).
 *  NOTA (1.21.1): strings-chave via SaveHelper (substituto UTF-8 do ByteBufUtils 1.7, molde F7). */
public class FTJoinData {
   private final boolean enabled;
   private final String configKey;
   private final String weaponKey;
   private final FTClassData classData;
   private final int shieldCooldown;
   private final int maxShieldCooldown;
   private final String bountyTarget;
   private final Experience experience;

   public FTJoinData(Player player) {
      FTPlayerData data = FTPlayerData.getData(player);
      FTMapData mapData = FTMapData.get(player.level());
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
      String s = SaveHelper.readUTF8String(buf);
      return s.isEmpty() ? null : s;
   }

   private void writeKey(ByteBuf buf, String key) {
      SaveHelper.writeUTF8String(buf, key != null ? key : "");
   }

   public void accept(Player player) {
      FTPlayerData data = FTPlayerData.getData(player);
      FTMapData mapData = FTMapData.get(player.level());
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
