package com.fiskmods.heroes.pack.exception;

import com.fiskmods.heroes.marketplace.MarketplaceInstallation;

/** Port fiel de HeroPackMarketplaceException (1.7.10): pacote removido do marketplace — campos/construtores originais. */
public class HeroPackMarketplaceException extends HeroPackException {
   private static final long serialVersionUID = 0L;
   public final HeroPackMarketplaceException.MissingInfo info;

   public HeroPackMarketplaceException(String msg) {
      super(msg);
      this.info = null;
   }

   public HeroPackMarketplaceException(String msg, Throwable cause) {
      super(msg, cause);
      this.info = null;
   }

   public HeroPackMarketplaceException(MarketplaceInstallation installation, String removalReason) {
      super("Marketplace installation no longer exists: " + installation.domain);
      this.info = new MissingInfo(installation, removalReason);
   }

   public HeroPackMarketplaceException.MissingInfo getInfo() {
      return this.info;
   }

   // fiel: informação de pacote faltante (original)
   public static class MissingInfo {
      public final MarketplaceInstallation installation;
      public final String removalReason;

      public MissingInfo(MarketplaceInstallation installation, String removalReason) {
         this.installation = installation;
         this.removalReason = removalReason;
      }

      // NOTA (1.21.1): codec adaptado aos campos do port (installation.domain + removalReason);
      // o original serializava domain/version/reason.
      public void toBytes(io.netty.buffer.ByteBuf buf) {
         com.fiskmods.heroes.util.SaveHelper.writeUTF8String(buf, this.installation != null ? this.installation.domain : "");
         buf.writeBoolean(this.removalReason != null);
         if (this.removalReason != null) {
            com.fiskmods.heroes.util.SaveHelper.writeUTF8String(buf, this.removalReason);
         }
      }

      public static MissingInfo fromBytes(io.netty.buffer.ByteBuf buf) {
         String domain = com.fiskmods.heroes.util.SaveHelper.readUTF8String(buf);
         String reason = buf.readBoolean() ? com.fiskmods.heroes.util.SaveHelper.readUTF8String(buf) : null;
         // NOTA (1.21.1): MarketplaceInstallation nao e reconstruivel do fio (ctor exige CFFile);
         // via rede a instalacao fica null (consumidor atual e so a GUI, adiada) — dominio lido e descartado.
         return new MissingInfo(null, reason);
      }
   }
}
