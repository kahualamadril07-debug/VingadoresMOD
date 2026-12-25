package com.fiskmods.heroes.marketplace;

import com.fiskmods.heroes.marketplace.curse.schemas.CFMod;
import com.google.common.base.Preconditions;
import java.util.Comparator;
import java.util.Objects;

/** Port fiel de MarketplacePack (1.7.10): pacote do marketplace — lógica original integral. */
public class MarketplacePack implements Comparable<MarketplacePack> {
   public static final Comparator<MarketplacePack> AVAILABLE = Comparator.comparing(t -> !t.getMod().allowModDistribution);
   public static final Comparator<MarketplacePack> OLDEST = Comparator.comparing(t -> t.getMod().dateReleased);
   public static final Comparator<MarketplacePack> DOMAIN = Comparator.comparing(t -> t.domain);
   public final String domain;
   public final int projectId;
   private CFMod mod;

   public MarketplacePack(String domain, int projectId) {
      this.domain = domain;
      this.projectId = projectId;
   }

   public void query() throws MarketplaceException {
      this.mod = CFMod.query(this.projectId);
   }

   public CFMod getMod() {
      return (CFMod)Preconditions.checkNotNull(this.mod, "Cannot get pack before it has been queried!");
   }

   public int compareTo(MarketplacePack o) {
      return AVAILABLE.thenComparing(OLDEST.reversed()).compare(this, o);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.domain, this.projectId);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      }

      if (!(obj instanceof MarketplacePack)) {
         return false;
      }

      MarketplacePack other = (MarketplacePack)obj;
      return Objects.equals(this.domain, other.domain) && this.projectId == other.projectId;
   }

   @Override
   public String toString() {
      return "MarketplacePack [domain=" + this.domain + ", projectId=" + this.projectId + "]";
   }
}
