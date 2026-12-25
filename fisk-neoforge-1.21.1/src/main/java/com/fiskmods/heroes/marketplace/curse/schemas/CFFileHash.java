package com.fiskmods.heroes.marketplace.curse.schemas;

import com.google.gson.annotations.SerializedName;

/** Port fiel de CFFileHash (1.7.10). */
public class CFFileHash {
   public String value;
   public CFFileHash.CFHashAlgorithm algo;

   public CFFileHash() {
   }

   public enum CFHashAlgorithm {
      @SerializedName("1")
      SHA1,
      @SerializedName("2")
      MD5;

      CFHashAlgorithm() {
      }
   }
}
