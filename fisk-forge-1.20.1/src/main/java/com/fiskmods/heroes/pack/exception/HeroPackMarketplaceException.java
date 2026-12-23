package com.fiskmods.heroes.pack.exception;

import com.fiskmods.heroes.marketplace.MarketplaceInstallation;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;

public class HeroPackMarketplaceException extends HeroPackException {
   public final MarketplaceInstallation installation;

   public HeroPackMarketplaceException(MarketplaceInstallation installation, String reason) {
      super(reason);
      this.installation = installation;
   }

   public HeroPackMarketplaceException.MissingInfo getInfo() {
      return new HeroPackMarketplaceException.MissingInfo(this.installation.domain, this.installation.displayName, this.getMessage());
   }

   public static class MissingInfo {
      public final String domain;
      public final String version;
      public final String reason;

      public MissingInfo(String domain, String version, String reason) {
         this.domain = domain;
         this.version = version;
         this.reason = reason != null && !reason.isEmpty() ? reason : null;
      }

      public void toBytes(ByteBuf buf) {
         ByteBufUtils.writeUTF8String(buf, this.domain);
         ByteBufUtils.writeUTF8String(buf, this.version);
         buf.writeBoolean(this.reason != null);
         if (this.reason != null) {
            ByteBufUtils.writeUTF8String(buf, this.reason);
         }
      }

      public static HeroPackMarketplaceException.MissingInfo fromBytes(ByteBuf buf) {
         String domain = ByteBufUtils.readUTF8String(buf);
         String version = ByteBufUtils.readUTF8String(buf);
         String reason = buf.readBoolean() ? ByteBufUtils.readUTF8String(buf) : null;
         return new HeroPackMarketplaceException.MissingInfo(domain, version, reason);
      }
   }
}
