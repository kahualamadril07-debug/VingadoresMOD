package com.fiskmods.fisktag;

/** Port fiel de FiskTagHealthProvider (fisktag 1.7.10): provedor de vida/armadura fisktag. */
public interface FiskTagHealthProvider {
   int getHealth();

   int getMaxHealth();

   int getArmor();

   int getMaxArmor();
}
