package com.fiskmods.heroes.marketplace.curse.schemas;

import com.google.gson.annotations.SerializedName;

/** Port fiel de CFReleaseType (1.7.10). */
public enum CFReleaseType {
   @SerializedName("1")
   RELEASE,
   @SerializedName("2")
   BETA,
   @SerializedName("3")
   ALPHA;

   CFReleaseType() {
   }
}
