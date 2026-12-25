package com.fiskmods.heroes.pack;

import net.minecraft.resources.ResourceLocation;

/** Port fiel de HeroPackDomainFilter (1.7.10): filtro de domínio dos heropacks — lógica original integral. */
public interface HeroPackDomainFilter {
   HeroPackDomainFilter ALLOW_ALL = new HeroPackDomainFilter() {
      @Override
      public boolean isAllowedData(String domain) {
         return true;
      }

      @Override
      public boolean isAllowedResource(String domain) {
         return true;
      }

      @Override
      public void log(IHeroPackObjectLoader loader, ResourceLocation id) {
      }
   };

   boolean isAllowedData(String domain);

   boolean isAllowedResource(String domain);

   void log(IHeroPackObjectLoader loader, ResourceLocation id);

   static HeroPackDomainFilter filterAllOrIgnore(final String domain) {
      return new HeroPackDomainFilter() {
         @Override
         public boolean isAllowedData(String otherDomain) {
            return domain.equals(otherDomain);
         }

         @Override
         public boolean isAllowedResource(String otherDomain) {
            return domain.equals(otherDomain);
         }

         @Override
         public void log(IHeroPackObjectLoader loader, ResourceLocation id) {
         }
      };
   }

   static HeroPackDomainFilter filterDataOrWarn(final String domain) {
      return new HeroPackDomainFilter() {
         @Override
         public boolean isAllowedData(String otherDomain) {
            return domain.equals(otherDomain);
         }

         @Override
         public boolean isAllowedResource(String otherDomain) {
            return true;
         }

         @Override
         public void log(IHeroPackObjectLoader loader, ResourceLocation id) {
            HeroPackEngine.getNavigator().push(id.toString());
            HeroPackEngine.warnWithPath("Ignored cross-domain registration by {}: {}", domain, id);
            HeroPackEngine.getNavigator().back();
         }
      };
   }
}
