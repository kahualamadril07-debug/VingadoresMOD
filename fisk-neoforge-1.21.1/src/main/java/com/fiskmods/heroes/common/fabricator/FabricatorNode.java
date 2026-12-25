package com.fiskmods.heroes.common.fabricator;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.google.common.collect.LinkedListMultimap;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

/** Port fiel de FabricatorNode (1.7.10): nó da árvore do fabricador — lógica original integral. */
public class FabricatorNode implements Comparable<FabricatorNode> {
   private final String suitName;
   public final Component description;
   public final boolean hideUntilAvailable;
   public final boolean autoUnlock;
   public final boolean isLevelable;
   private final LinkedListMultimap<FabricatorCriteria, Condition> conditions;
   public final Set<String> requirements;
   private final int[] priceArray;
   private Component displayName;
   private NodeIcon icon;
   private String name;
   private Hero suit;

   public FabricatorNode(
      String suit,
      Component name,
      Component desc,
      NodeIcon nodeIcon,
      boolean hide,
      boolean unlock,
      boolean levelable,
      Set<String> req,
      LinkedListMultimap<FabricatorCriteria, Condition> criteria,
      int[] price
   ) {
      this.suitName = suit;
      this.displayName = name;
      this.description = desc;
      this.icon = nodeIcon;
      this.hideUntilAvailable = hide;
      this.autoUnlock = unlock;
      this.isLevelable = levelable;
      this.requirements = req;
      this.conditions = criteria;
      this.priceArray = price;
   }

   public void register(ResourceLocation id) {
      if (this.name == null) {
         this.name = id.toString();
         if (this.suitName != null && (this.suit = Hero.getHeroFromName(this.suitName)) != null) {
            if (this.icon == null) {
               this.icon = new NodeIcon(this.suit.getDefault().createArmor(this.suit.getCorePieceOfSet()), null, null);
            }

            PriceType[] group = PriceType.values();
            int aint = group.length;
            int var4 = 0;

            while (true) {
               if (var4 >= aint) {
                  int groupx = this.suit.getTier().tier / 2;
                  int[][] aintx = new int[][]{{1, 10}, {1, 10}, {2, 15}, {3, 15}, {4, 20}, {5, 30}};
                  this.priceArray[PriceType.IRID_GOLD.ordinal()] = aintx[groupx][0];
                  this.priceArray[PriceType.XP_LEVELS.ordinal()] = aintx[groupx][1];
                  break;
               }

               PriceType type = group[var4];
               if (this.getPriceRequirement(type) > 0) {
                  break;
               }

               var4++;
            }
         }

         if (this.displayName == null) {
            this.displayName = Component.literal("Unnamed");
         }
      }
   }

   public String getName() {
      return this.name;
   }

   public Hero getSuit() {
      return this.suit;
   }

   public Component getDisplayName() {
      return this.displayName;
   }

   public NodeIcon getIcon() {
      return this.icon;
   }

   public String getLocalizedName() {
      return this.suit != null ? SHFormatHelper.formatHero(this.suit.getDefault()) : this.getDisplayName().getString();
   }

   public List<Condition> getConditions() {
      return this.conditions.values();
   }

   public Condition getCondition(String key) {
      return this.conditions.values().stream().filter(t -> key.equals(t.key)).findFirst().orElse(null);
   }

   public List<Condition> getConditions(FabricatorCriteria key) {
      return this.conditions.get(key);
   }

   public int getPriceRequirement(PriceType type) {
      return this.priceArray[type.ordinal()];
   }

   public FabricatorData.NodeEntry get(Player player) {
      return FabricatorData.get(player).get(this.name);
   }

   public int compareTo(FabricatorNode o) {
      return this.name.compareTo(o.name);
   }

   // fiel: desserializador JSON dos nós (estrutura original integral)
   public static class Adapter extends JsonTypeDeserializer<FabricatorNode> {
      public Adapter() {
      }

      @Override
      public FabricatorNode deserialize(JsonReader in) throws IOException {
         String suit = null;
         Component displayName = null;
         Component desc = null;
         NodeIcon icon = null;
         boolean hide = false;
         boolean unlock = false;
         boolean levelable = false;
         Set<String> requirements = new java.util.TreeSet<>();
         LinkedListMultimap<FabricatorCriteria, Condition> criteria = LinkedListMultimap.create();
         int[] price = new int[PriceType.values().length];
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("suit") && in.peek() == JsonToken.STRING) {
                  suit = in.nextString();
                  continue;
               }

               if (name.equals("display") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        name = in.nextName();
                        if (name.equals("name")) {
                           displayName = com.fiskmods.heroes.client.pack.json.JsonHelper.readChatComponent(in);
                           continue;
                        }

                        if (name.equals("description")) {
                           desc = com.fiskmods.heroes.client.pack.json.JsonHelper.readChatComponent(in);
                           continue;
                        }

                        if (name.equals("icon")) {
                           icon = NodeIcon.read(in);
                           continue;
                        }

                        if (name.equals("hideUntilAvailable") && in.peek() == JsonToken.BOOLEAN) {
                           hide = in.nextBoolean();
                           continue;
                        }

                        if (name.equals("isLevelable") && in.peek() == JsonToken.BOOLEAN) {
                           levelable = in.nextBoolean();
                           continue;
                        }
                     }

                     in.skipValue();
                  }

                  in.endObject();
                  continue;
               }

               if (name.equals("autoUnlock") && in.peek() == JsonToken.BOOLEAN) {
                  unlock = in.nextBoolean();
                  continue;
               }

               if (name.equals("requirements") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  in.beginArray();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.STRING) {
                        requirements.add(in.nextString());
                     } else {
                        in.skipValue();
                     }
                  }

                  in.endArray();
                  continue;
               }

               if (name.equals("price") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        name = in.nextName();
                        if (in.peek() == JsonToken.NUMBER) {
                           try {
                              price[PriceType.valueOf(name).ordinal()] = (int)in.nextDouble();
                           } catch (IllegalArgumentException e) {
                              HeroPackEngine.warnWithPath("Unknown PriceType '{}'", name);
                           }
                           continue;
                        }
                     }

                     in.skipValue();
                  }

                  in.endObject();
                  continue;
               }

               if (name.equals("criteria") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        Condition c = Condition.read(in, in.nextName());
                        if (c != null) {
                           criteria.put(c.criteria, c);
                        }
                     } else {
                        in.skipValue();
                     }
                  }

                  in.endObject();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return new FabricatorNode(suit, displayName, desc, icon, hide, unlock, levelable, requirements, criteria, price);
      }
   }
}
