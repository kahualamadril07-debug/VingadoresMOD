package com.fiskmods.heroes.common.event;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.config.RuleHandler;
import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.data.world.SHMapData;
import com.fiskmods.heroes.common.entity.EntityTentacle;
import com.fiskmods.heroes.common.fabricator.FabricatorCriteria;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.Heroes;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.ItemCapsShield;
import com.fiskmods.heroes.common.network.MessageApplyMotion;
import com.fiskmods.heroes.common.network.MessageBroadcastState;
import com.fiskmods.heroes.common.network.MessageTentacle;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.common.world.structure.Structure;
import com.fiskmods.heroes.common.world.structure.StructureGenerator;
import com.fiskmods.heroes.common.world.structure.StructureType;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.accessor.JSBlock;
import com.fiskmods.heroes.pack.accessor.JSItem;
import com.fiskmods.heroes.pack.accessor.JSVector3;
import com.fiskmods.heroes.pack.accessor.entity.JSPlayer;
import com.fiskmods.heroes.util.SHHelper;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.eventhandler.Event.Result;
import cpw.mods.fml.common.gameevent.PlayerEvent.ItemCraftedEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.ItemPickupEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.ItemSmeltedEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.WorldTickEvent;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.stats.AchievementList;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.world.storage.WorldInfo;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.EntityEvent.EntityConstructing;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;
import net.minecraftforge.event.entity.player.AchievementEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.BreakSpeed;
import net.minecraftforge.event.entity.player.PlayerEvent.Clone;
import net.minecraftforge.event.entity.player.PlayerEvent.StartTracking;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent.Finish;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent.Tick;
import net.minecraftforge.event.world.BlockEvent.BreakEvent;
import net.minecraftforge.event.world.BlockEvent.PlaceEvent;
import net.minecraftforge.event.world.ChunkDataEvent.Load;
import net.minecraftforge.event.world.ExplosionEvent.Detonate;

public enum CommonEventHandler {
   INSTANCE;

   private Multimap<EntityPlayerMP, EntityPlayerMP> playersToTrack = HashMultimap.create();

   CommonEventHandler() {
   }

   @SubscribeEvent
   public void onEntityConstruct(EntityConstructing event) {
      if (event.entity instanceof EntityLivingBase) {
         event.entity.registerExtendedProperties("FiskHeroesEntity", new SHEntityData());
      }

      if (event.entity instanceof EntityPlayer) {
         event.entity.registerExtendedProperties("FiskHeroesPlayer", new SHPlayerData());
         event.entity.registerExtendedProperties("FiskTagPlayer", new FTPlayerData());
      }
   }

   @SubscribeEvent
   public void onClonePlayer(Clone event) {
      SHPlayerData.getData(event.entityPlayer).copy(SHPlayerData.getData(event.original));
      SHEntityData.getData(event.entityPlayer).copy(SHEntityData.getData(event.original));
      FTPlayerData.getData(event.entityPlayer).copy(FTPlayerData.getData(event.original));
   }

   @SubscribeEvent
   public void onStartTracking(StartTracking event) {
      if (event.entityPlayer != null && !event.entityPlayer.field_70170_p.field_72995_K) {
         if (event.target instanceof EntityPlayerMP) {
            this.playersToTrack.put((EntityPlayerMP)event.entityPlayer, (EntityPlayerMP)event.target);
         } else if (event.target instanceof EntityTentacle && ((EntityTentacle)event.target).getCaster() != event.entityPlayer) {
            SHNetworkManager.wrapper.sendTo(new MessageTentacle.Sync((EntityTentacle)event.target), (EntityPlayerMP)event.entityPlayer);
         }
      }
   }

   @SubscribeEvent
   public void onPlayerLoggedOut(PlayerLoggedOutEvent event) {
      if (!event.player.field_70170_p.field_72995_K) {
         Vars.TENTACLES.set(event.player, null);
      }
   }

   @SubscribeEvent
   public void onPlayerSwitchedDimensions(PlayerChangedDimensionEvent event) {
      if (!event.player.field_70170_p.field_72995_K) {
         Vars.TENTACLES.set(event.player, null).sync();
      }
   }

   @SubscribeEvent
   public void onChunkDataLoad(Load event) {
      NBTTagCompound compound = event.getData().func_74775_l("Level");
      NBTTagList list = compound.func_150295_c("TileEntities", 10);
      if (list != null) {
         for (int i = 0; i < list.func_74745_c(); i++) {
            NBTTagCompound tag = list.func_150305_b(i);
            String id = tag.func_74779_i("id");
            if (id.equals("Suit Fabricator") || id.equals("cosmic_suit_fabricator")) {
               ItemStack[] inventory = new ItemStack[6];
               if (!tag.func_150297_b("LoadInventory", 1) || tag.func_74767_n("LoadInventory")) {
                  NBTTagList list1 = tag.func_150295_c("Items", 10);

                  for (int j = 0; j < list1.func_74745_c(); j++) {
                     NBTTagCompound tag1 = list1.func_150305_b(j);
                     byte slot = tag1.func_74771_c("Slot");
                     if (slot >= 0 && slot < inventory.length) {
                        inventory[slot] = ItemStack.func_77949_a(tag1);
                     }
                  }
               }

               int x = tag.func_74762_e("x") - event.getChunk().field_76635_g * 16;
               int y = tag.func_74762_e("y");
               int z = tag.func_74762_e("z") - event.getChunk().field_76647_h * 16;
               ExtendedBlockStorage ext = event.getChunk().func_76587_i()[y >> 4];
               if (ext == null) {
                  ext = event.getChunk().func_76587_i()[y >> 4] = new ExtendedBlockStorage(
                     y >> 4 << 4, !event.getChunk().field_76637_e.field_73011_w.field_76576_e
                  );
               }

               ext.func_150818_a(x, y & 15, z, Blocks.field_150486_ae);
               ext.func_76654_b(x, y & 15, z, 0);
               TileEntityChest chest = new TileEntityChest();
               int index = 0;

               for (ItemStack stack : inventory) {
                  if (stack != null) {
                     chest.func_70299_a(index, inventory[index]);
                     index++;
                  }
               }

               if (id.equals("Suit Fabricator")) {
                  chest.func_70299_a(index, new ItemStack(Blocks.field_150339_S, 4));
                  chest.func_70299_a(++index, new ItemStack(Blocks.field_150333_U, 2));
                  chest.func_70299_a(++index, new ItemStack(Blocks.field_150348_b));
                  chest.func_70299_a(++index, new ItemStack(Blocks.field_150462_ai));
                  chest.func_70299_a(++index, new ItemStack(ModItems.tutridiumGem));
               } else {
                  chest.func_70299_a(index, new ItemStack(ModItems.tutridiumGem, 4));
                  chest.func_70299_a(++index, new ItemStack(Items.field_151043_k, 2));
                  chest.func_70299_a(++index, new ItemStack(ModBlocks.tutridiumBlock));
                  chest.func_70299_a(++index, new ItemStack(ModBlocks.superchargedEternium));
                  chest.func_70299_a(++index, new ItemStack(ModItems.eterniumShard));
               }

               ItemStack stack = new ItemStack(Items.field_151121_aF);
               stack.func_151001_c("Sorry about the mess -Fisk");
               chest.func_70299_a(++index, stack);
               event.getChunk().func_150812_a(x, y, z, chest);
               if (event.getChunk().field_76636_d) {
                  event.world.addTileEntity(chest);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onChunkLoad(net.minecraftforge.event.world.ChunkEvent.Load event) {
      WorldInfo info = event.world.func_72912_H();
      if (event.world.field_73011_w.func_76569_d() && info.func_76067_t() != WorldType.field_77138_c && info.func_76089_r()) {
         ChunkCoordIntPair chunk = event.getChunk().func_76632_l();
         SHMapData data = SHMapData.get(event.world);

         for (StructureType type : StructureType.values()) {
            if (StructureGenerator.canStructureGenerateAtCoords(event.world, chunk.func_77273_a(), chunk.func_77274_b(), type)) {
               StructureType t = data.getStructureAtStrictly(event.world, chunk.field_77276_a, chunk.field_77275_b);
               if (t != type) {
                  Random rand = StructureGenerator.getRandomForCoords(event.world, chunk.func_77273_a(), chunk.func_77274_b());
                  Structure structure = type.construct(event.world);
                  int y = structure.getYGen(rand, chunk.func_77273_a(), chunk.func_77274_b());
                  data.putStructureAt(event.world, chunk.func_77273_a(), y, chunk.func_77274_b(), type);
                  FiskHeroes.LOGGER.info("Regenerated {} structure data at [{} {} {}]", new Object[]{type.key, chunk.func_77273_a(), y, chunk.func_77274_b()});
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onWorldLoad(net.minecraftforge.event.world.WorldEvent.Load event) {
      if (!event.world.field_72995_K && !event.world.func_82736_K().func_82765_e("doWeatherCycle")) {
         event.world.func_82736_K().func_82769_a("doWeatherCycle", "true");
      }
   }

   @SubscribeEvent
   public void onWorldTick(WorldTickEvent event) {
      World world = event.world;
      if (event.phase == Phase.START) {
         SHMapData.get(world).onUpdate(world);
      } else if (event.side.isServer()) {
         if (!this.playersToTrack.isEmpty()) {
            for (Entry<EntityPlayerMP, Collection<EntityPlayerMP>> e : new HashSet(this.playersToTrack.asMap().entrySet())) {
               if (!HeroPackEngine.INSTANCE.isSyncing((Entity)e.getKey())) {
                  e.getValue().forEach(t -> SHNetworkManager.wrapper.sendTo(new MessageBroadcastState(t), e.getKey()));
                  this.playersToTrack.removeAll(e.getKey());
               }
            }
         }

         RuleHandler.INSTANCE.tick();
      }
   }

   @SubscribeEvent
   public void onPlayerBreakSpeed(BreakSpeed event) {
      EntityPlayer player = event.entityPlayer;
      Hero hero = HeroTracker.get(player);
      if (SHHelper.hasLeftClickKey(player, hero)) {
         event.setCanceled(true);
      } else {
         if (!player.field_70122_E && SHHelper.isOnGroundOrFlying(player)) {
            event.newSpeed *= 5.0F;
         }

         if (Vars.SPEEDING.get(player)) {
            event.newSpeed *= 2.0F;
         }

         event.newSpeed = event.newSpeed * ASMHooks.getStrengthScale(player);
      }
   }

   @SubscribeEvent
   public void onBlockBreak(BreakEvent event) {
      EntityPlayer player = event.getPlayer();
      ItemStack stack = player.func_70694_bm();
      if (player.field_71075_bZ.field_75098_d) {
         if (SHHelper.shouldDisableCreativeModeBlockBreaking(player)) {
            event.setCanceled(true);
            return;
         }
      } else if ((stack == null || stack.func_77973_b() != ModItems.tutridiumPickaxe && stack.func_77973_b() != ModItems.tutridiumShovel)
         && SHHelper.isProtectedEternium(event.block)) {
         double x = event.x + 0.5;
         double y = event.y + 0.5;
         double z = event.z + 0.5;
         if (player instanceof EntityPlayerMP && ((EntityPlayerMP)player).field_71135_a != null && !(player instanceof FakePlayer)) {
            double dx = x - player.field_70165_t;
            double dy = y - player.field_70121_D.field_72338_b;
            double dz = z - player.field_70161_v;
            double d = -MathHelper.func_76133_a(dx * dx + dy * dy + dz * dz);
            d *= player.func_70011_f(x, y, z) / 2.0;
            SHNetworkManager.wrapper.sendTo(new MessageApplyMotion(dx / d, dy / d, dz / d), (EntityPlayerMP)player);
         }

         if (!(player instanceof EntityPlayerMP) || ((EntityPlayerMP)player).field_71135_a != null) {
            player.func_145747_a(
               new ChatComponentTranslation("message.eternium.needTutridium." + (1 + player.func_70681_au().nextInt(4)), new Object[0])
                  .func_150255_a(new ChatStyle().func_150238_a(EnumChatFormatting.RED))
            );
         }

         event.world.func_72876_a(null, x, y, z, 2.0F, false);
         event.setCanceled(true);
         return;
      }

      if (!event.world.field_72995_K) {
         FabricatorCriteria.block_broken.trigger(event.getPlayer(), JSPlayer.wrap(event.getPlayer()), JSBlock.wrap(event.world, event.x, event.y, event.z));
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onBlockPlace(PlaceEvent event) {
      if (event.world.field_73011_w.field_76574_g == ModDimensions.MOON_ID && event.placedBlock == Blocks.field_150428_aP) {
         event.world
            .func_147465_d(event.x, event.y, event.z, Blocks.field_150423_aK, event.world.func_72805_g(event.x, event.y, event.z), event.blockSnapshot.flag);
      }

      if (!event.world.field_72995_K) {
         FabricatorCriteria.block_placed.trigger(event.player, JSPlayer.wrap(event.player), JSBlock.wrap(event.world, event.x, event.y, event.z));
      }
   }

   @SubscribeEvent
   public void onAchievement(AchievementEvent event) {
      if (!event.entity.field_70170_p.field_72995_K && event.entityPlayer instanceof EntityPlayerMP) {
         EntityPlayerMP player = (EntityPlayerMP)event.entityPlayer;
         if (!player.func_147099_x().func_77443_a(event.achievement) && player.func_147099_x().func_77442_b(event.achievement)) {
            FabricatorCriteria.achievement.trigger(player, JSPlayer.wrap(player), event.achievement.field_75975_e);
         }
      }
   }

   @SubscribeEvent
   public void onAnvilUpdate(AnvilUpdateEvent event) {
      if (event.left != null
         && event.left.func_77973_b() == ModItems.captainAmericasShield
         && !ItemCapsShield.isElectromagnetic(event.left)
         && event.right != null
         && event.right.func_77973_b() == ModItems.electromagnet) {
         event.output = ItemCapsShield.setElectromagnetic(event.left.func_77946_l(), true);
         event.materialCost = 1;
         event.cost = 30;
      }
   }

   @SubscribeEvent
   public void onExplosionDetonate(Detonate event) {
      List<ChunkPosition> blocks = event.getAffectedBlocks();
      World world = event.world;

      for (int i = 0; i < blocks.size(); i++) {
         ChunkPosition pos = blocks.get(i);
         int x = pos.field_151329_a;
         int y = pos.field_151327_b;
         int z = pos.field_151328_c;
         if (world.func_147439_a(x, y, z) == ModBlocks.iceLayer) {
            ForgeDirection dir = ForgeDirection.getOrientation(world.func_72805_g(x, y, z)).getOpposite();
            x += dir.offsetX;
            y += dir.offsetY;
            z += dir.offsetZ;
            if (!world.func_147437_c(x, y, z) && world.func_147439_a(x, y, z).func_149712_f(world, x, y, z) >= 0.0F) {
               blocks.add(new ChunkPosition(x, y, z));
            }
         }
      }
   }

   @SubscribeEvent
   public void onItemCrafted(ItemCraftedEvent event) {
      EntityPlayer player = event.player;
      ItemStack stack = event.crafting;
      if (stack.func_77973_b() == Item.func_150898_a(ModBlocks.suitFabricator)) {
         player.func_71029_a(SHAchievements.SUIT_FABRICATOR);
      } else if (stack.func_77973_b() == Item.func_150898_a(ModBlocks.suitIterator)) {
         player.func_71029_a(SHAchievements.SUIT_ITERATOR);
      } else if (stack.func_77973_b() == Item.func_150898_a(ModBlocks.cosmicFabricator)) {
         player.func_71029_a(SHAchievements.COSMIC_FABRICATOR);
      } else if (stack.func_77973_b() == Item.func_150898_a(ModBlocks.pizzaOven)) {
         player.func_71029_a(SHAchievements.MASONRY_OVEN);
      } else if (stack.func_77973_b() == ModItems.gameboii) {
         IInventory inventory = event.craftMatrix;
         boolean flag = true;

         for (int i = 0; i < inventory.func_70302_i_(); i++) {
            ItemStack stack1 = inventory.func_70301_a(i);
            if (stack1 != null && (stack1.func_77973_b() == ModItems.gameboiiCartridge || stack1.func_77973_b() == ModItems.gameboii)) {
               flag = false;
               break;
            }
         }

         if (flag) {
            player.func_71029_a(SHAchievements.GAMEBOII);
         }
      } else if (stack.func_77973_b() == ModItems.tachyonPrototype || stack.func_77973_b() == ModItems.tachyonDevice) {
         IInventory inventory = event.craftMatrix;
         boolean flag = true;

         for (int i = 0; i < inventory.func_70302_i_(); i++) {
            ItemStack stack1 = inventory.func_70301_a(i);
            if (stack1 != null && stack1.func_77973_b() == Item.func_150898_a(ModBlocks.unstableQuantumMatter) && stack1.func_77960_j() == 1) {
               flag = false;
               break;
            }
         }

         if (flag) {
            player.func_71029_a(SHAchievements.TACHYONS);
         }
      } else if (stack.func_77973_b() == ModItems.displayCase) {
         IInventory inventory = event.craftMatrix;

         for (int i = 0; i < inventory.func_70302_i_(); i++) {
            ItemStack stack1 = inventory.func_70301_a(i);
            if (stack1 != null && stack1.func_77973_b() == ModItems.displayCase) {
               player.func_71029_a(SHAchievements.DISPLAY_CASE);
               break;
            }
         }
      } else if (stack.func_77973_b() == ModItems.trickArrow
         && player instanceof EntityPlayerMP
         && !((EntityPlayerMP)player).func_147099_x().func_77443_a(SHAchievements.ALL_ARROWS)) {
         ArrowType arrow = ArrowType.getArrowById(stack.func_77960_j());
         if (arrow != null) {
            Map<ArrowType, Integer> map = SHPlayerData.getData(player).arrowCollection;
            int i = Math.min(map.getOrDefault(arrow, 0) + stack.field_77994_a, 32);
            map.put(arrow, i);
            SHPlayerData.getData(player).arrowsNeedUpdate = true;
            if (i >= 16 && DataManager.getArrowsCollected(player) >= DataManager.serverArrows) {
               player.func_71029_a(SHAchievements.ALL_ARROWS);
            }
         }
      }

      if (!player.field_70170_p.field_72995_K) {
         FabricatorCriteria.item_crafted.trigger(player, JSPlayer.wrap(player), JSItem.wrap(stack));
      }
   }

   @SubscribeEvent
   public void onItemSmelted(ItemSmeltedEvent event) {
      if (!event.player.field_70170_p.field_72995_K) {
         FabricatorCriteria.item_smelted.trigger(event.player, JSPlayer.wrap(event.player), JSItem.wrap(event.smelting));
      }
   }

   @SubscribeEvent
   public void onItemToss(ItemTossEvent event) {
      if (!event.player.field_70170_p.field_72995_K) {
         FabricatorCriteria.item_dropped.trigger(event.player, JSPlayer.wrap(event.player), JSItem.wrap(event.entityItem.func_92059_d()));
      }
   }

   @SubscribeEvent
   public void onItemPickup(ItemPickupEvent event) {
      if (!event.player.field_70170_p.field_72995_K) {
         EntityPlayer tosser = event.pickedUp.func_145800_j() == null ? null : event.player.field_70170_p.func_72924_a(event.pickedUp.func_145800_j());
         FabricatorCriteria.item_picked_up
            .trigger(event.player, JSPlayer.wrap(event.player), JSItem.wrap(event.pickedUp.func_92059_d()), JSPlayer.wrap(tosser));
      }
   }

   @SubscribeEvent
   public void onPlayerDestroyItem(PlayerDestroyItemEvent event) {
      if (!event.entity.field_70170_p.field_72995_K) {
         FabricatorCriteria.item_destroyed.trigger(event.entityPlayer, JSPlayer.wrap(event.entityPlayer), JSItem.wrap(event.original));
      }
   }

   @SubscribeEvent
   public void onPlayerUsingItem(Tick event) {
      if (!event.entity.field_70170_p.field_72995_K) {
         FabricatorCriteria.item_used.trigger(event.entityPlayer, JSPlayer.wrap(event.entityPlayer), JSItem.wrap(event.item));
      }
   }

   @SubscribeEvent
   public void onPlayerFinishUsingItem(Finish event) {
      if (!event.entity.field_70170_p.field_72995_K && (!ItemStack.func_77989_b(event.item, event.result) || event.item.func_77973_b() instanceof ItemFood)) {
         FabricatorCriteria.item_consumed.trigger(event.entityPlayer, JSPlayer.wrap(event.entityPlayer), JSItem.wrap(event.item));
      }
   }

   @SubscribeEvent
   public void onServerChat(ServerChatEvent event) {
      EntityPlayer player = event.player;
      if (event.message.equalsIgnoreCase("m'lady") && HeroTracker.get(player) == Heroes.senor_cactus) {
         Vars.HAT_TIP.set(player, 1.0F).sync();
      }
   }

   @SubscribeEvent
   public void onEnderTeleport(EnderTeleportEvent event) {
      if (SHHelper.isEarthCrackTarget(event.entityLiving)) {
         event.setCanceled(true);
      } else {
         if (!event.entity.field_70170_p.field_72995_K) {
            if (DataVar.isTracking(event.entity)) {
               int id = Vars.GRABBED_BY.get(event.entity);
               Entity grabber;
               if (id > -1 && (grabber = event.entity.field_70170_p.func_73045_a(id)) != null) {
                  Vars.GRAB_ID.set(grabber, -1).sync();
                  Vars.GRABBED_BY.set(event.entity, -1).sync();
               }
            } else {
               float r = 32.0F;
               AxisAlignedBB aabb = event.entity.field_70121_D.func_72314_b(r, r, r);

               for (Entity entity : event.entity.field_70170_p.func_72839_b(event.entity, aabb)) {
                  if (Vars.GRAB_ID.get(entity) == event.entity.func_145782_y()) {
                     Vars.GRAB_ID.set(entity, -1).sync();
                  }
               }
            }
         }

         if (!event.entity.field_70170_p.field_72995_K && event.entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)event.entity;
            FabricatorCriteria.ender_teleport.trigger(player, JSPlayer.wrap(player), JSVector3.wrap(event.targetX, event.targetY, event.targetZ));
         }
      }
   }

   @SubscribeEvent
   public void onEntityStruckByLightning(EntityStruckByLightningEvent event) {
      if (!event.entity.field_70170_p.field_72995_K && event.entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)event.entity;
         FabricatorCriteria.struck_by_lightning.trigger(player, JSPlayer.wrap(player));
      }
   }

   @SubscribeEvent
   public void onEntityItemPickup(EntityItemPickupEvent event) {
      EntityPlayer player = event.entityPlayer;
      Hero hero = HeroTracker.get(player);
      if (hero != null
         && (
            Vars.AIMING.get(player)
               || Vars.SHIELD.get(player)
               || Vars.BLADE.get(player)
               || Vars.PUNCHMODE.get(player)
               || Vars.UTILITY_BELT_TYPE.get(player) > -1
               || Vars.WEB_SWINGING.get(player)
         )) {
         ItemStack stack = event.item.func_92059_d();
         int i = stack.field_77994_a;
         event.setCanceled(true);
         if (event.item.field_145804_b <= 0
            && (
               event.item.func_145798_i() == null
                  || event.item.lifespan - event.item.field_70292_b <= 200
                  || event.item.func_145798_i().equals(player.func_70005_c_())
            )
            && (event.getResult() == Result.ALLOW || i <= 0 || this.pickupItem(player.field_71071_by, stack, hero))) {
            if (stack.func_77973_b() == Item.func_150898_a(Blocks.field_150364_r)) {
               player.func_71029_a(AchievementList.field_76005_g);
            }

            if (stack.func_77973_b() == Item.func_150898_a(Blocks.field_150363_s)) {
               player.func_71029_a(AchievementList.field_76005_g);
            }

            if (stack.func_77973_b() == Items.field_151116_aA) {
               player.func_71029_a(AchievementList.field_76022_t);
            }

            if (stack.func_77973_b() == Items.field_151045_i) {
               player.func_71029_a(AchievementList.field_76019_w);
            }

            if (stack.func_77973_b() == Items.field_151072_bj) {
               player.func_71029_a(AchievementList.field_76027_z);
            }

            if (stack.func_77973_b() == Items.field_151045_i && event.item.func_145800_j() != null) {
               EntityPlayer thrower = event.item.field_70170_p.func_72924_a(event.item.func_145800_j());
               if (thrower != null && thrower != player) {
                  thrower.func_71029_a(AchievementList.field_150966_x);
               }
            }

            FMLCommonHandler.instance().firePlayerItemPickupEvent(player, event.item);
            event.item
               .field_70170_p
               .func_72956_a(player, "random.pop", 0.2F, ((player.func_70681_au().nextFloat() - player.func_70681_au().nextFloat()) * 0.7F + 1.0F) * 2.0F);
            player.func_71001_a(event.item, i);
            if (stack.field_77994_a <= 0) {
               event.item.func_70106_y();
            }
         }
      }
   }

   private boolean pickupItem(InventoryPlayer inventory, ItemStack pickup, Hero hero) {
      if (pickup != null && pickup.field_77994_a != 0 && pickup.func_77973_b() != null) {
         try {
            if (pickup.func_77951_h()) {
               int slot = this.getFirstEmptyStack(inventory, null);
               if (slot >= 0) {
                  inventory.field_70462_a[slot] = ItemStack.func_77944_b(pickup);
                  inventory.field_70462_a[slot].field_77992_b = 5;
                  pickup.field_77994_a = 0;
                  return true;
               } else if (inventory.field_70458_d.field_71075_bZ.field_75098_d) {
                  pickup.field_77994_a = 0;
                  return true;
               } else {
                  return false;
               }
            } else {
               int count;
               do {
                  count = pickup.field_77994_a;
                  pickup.field_77994_a = this.storePartialItemStack(inventory, pickup);
               } while (pickup.field_77994_a > 0 && pickup.field_77994_a < count);

               if (pickup.field_77994_a == count && inventory.field_70458_d.field_71075_bZ.field_75098_d) {
                  pickup.field_77994_a = 0;
                  return true;
               } else {
                  return pickup.field_77994_a < count;
               }
            }
         } catch (Throwable t) {
            CrashReport report = CrashReport.func_85055_a(t, "Adding item to inventory");
            CrashReportCategory category = report.func_85058_a("Item being added");
            category.func_71507_a("Item ID", Item.func_150891_b(pickup.func_77973_b()));
            category.func_71507_a("Item data", pickup.func_77960_j());
            category.func_71500_a("Item name", () -> pickup.func_82833_r());
            throw new ReportedException(report);
         }
      } else {
         return false;
      }
   }

   private int storePartialItemStack(InventoryPlayer inventory, ItemStack pickup) {
      Item item = pickup.func_77973_b();
      int count = pickup.field_77994_a;
      if (pickup.func_77976_d() == 1) {
         int slot = this.getFirstEmptyStack(inventory, null);
         if (slot < 0) {
            return count;
         }

         if (inventory.field_70462_a[slot] == null) {
            inventory.field_70462_a[slot] = ItemStack.func_77944_b(pickup);
         }

         return 0;
      } else {
         int slot = this.getFirstEmptyStack(inventory, pickup);
         if (slot < 0) {
            slot = this.getFirstEmptyStack(inventory, null);
         }

         if (slot < 0) {
            return count;
         }

         ItemStack stack = inventory.field_70462_a[slot];
         if (stack == null) {
            stack = new ItemStack(item, 0, pickup.func_77960_j());
            if (pickup.func_77942_o()) {
               stack.func_77982_d((NBTTagCompound)pickup.func_77978_p().func_74737_b());
            }
         }

         int newCount = count;
         if (count > stack.func_77976_d() - stack.field_77994_a) {
            newCount = stack.func_77976_d() - stack.field_77994_a;
         }

         if (newCount > inventory.func_70297_j_() - stack.field_77994_a) {
            newCount = inventory.func_70297_j_() - stack.field_77994_a;
         }

         inventory.field_70462_a[slot] = stack;
         if (newCount == 0) {
            return count;
         }

         count -= newCount;
         stack.field_77994_a += newCount;
         stack.field_77992_b = 5;
         return count;
      }
   }

   private int getFirstEmptyStack(InventoryPlayer inventory, ItemStack pickup) {
      for (int i = 0; i < inventory.field_70462_a.length; i++) {
         ItemStack stack = inventory.field_70462_a[i];
         if (i != inventory.field_70461_c && (pickup == null ? stack == null : this.canMergeStacks(inventory, stack, pickup))) {
            return i;
         }
      }

      return -1;
   }

   private boolean canMergeStacks(InventoryPlayer inventory, ItemStack stack, ItemStack pickup) {
      return stack != null
         && stack.func_77973_b() == pickup.func_77973_b()
         && stack.func_77985_e()
         && stack.field_77994_a < stack.func_77976_d()
         && stack.field_77994_a < inventory.func_70297_j_()
         && (!stack.func_77981_g() || stack.func_77960_j() == pickup.func_77960_j())
         && ItemStack.func_77970_a(stack, pickup);
   }
}
