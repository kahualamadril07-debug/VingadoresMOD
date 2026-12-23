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
import com.fiskmods.heroes.common.compat.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import net.minecraftforge.event.PlayerEvent.ItemCraftedEvent;
import net.minecraftforge.event.PlayerEvent.ItemPickupEvent;
import net.minecraftforge.event.PlayerEvent.ItemSmeltedEvent;
import net.minecraftforge.event.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.event.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.WorldTickEvent;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.entity.player.Inventory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemFood;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import com.fiskmods.heroes.common.compat.AchievementList;
import net.minecraft.world.level.block.entity.TileEntityChest;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.ChatStyle;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.util.ReportedException;
import net.minecraft.world.level.ChunkCoordIntPair;
import com.fiskmods.heroes.common.compat.ChunkPosition;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.WorldType;
import net.minecraft.world.level.level.chunk.storage.ExtendedBlockStorage;
import net.minecraft.world.level.level.storage.WorldInfo;
import net.minecraftforge.common.util.FakePlayer;
import com.fiskmods.heroes.common.compat.ForgeDirection;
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

   private Multimap<ServerPlayer, ServerPlayer> playersToTrack = HashMultimap.create();

   CommonEventHandler() {
   }

   @SubscribeEvent
   public void onEntityConstruct(EntityConstructing event) {
      if (event.entity instanceof LivingEntity) {
         com.fiskmods.heroes.common.compat.ExtendedEntityProps.register(event.entity, "FiskHeroesEntity", new SHEntityData());
      }

      if (event.entity instanceof Player) {
         com.fiskmods.heroes.common.compat.ExtendedEntityProps.register(event.entity, "FiskHeroesPlayer", new SHPlayerData());
         com.fiskmods.heroes.common.compat.ExtendedEntityProps.register(event.entity, "FiskTagPlayer", new FTPlayerData());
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
      if (event.entityPlayer != null && !event.entityPlayer.worldObj.isRemote) {
         if (event.target instanceof ServerPlayer) {
            this.playersToTrack.put((ServerPlayer)event.entityPlayer, (ServerPlayer)event.target);
         } else if (event.target instanceof EntityTentacle && ((EntityTentacle)event.target).getCaster() != event.entityPlayer) {
            SHNetworkManager.wrapper.sendTo(new MessageTentacle.Sync((EntityTentacle)event.target), (ServerPlayer)event.entityPlayer);
         }
      }
   }

   @SubscribeEvent
   public void onPlayerLoggedOut(PlayerLoggedOutEvent event) {
      if (!event.player.worldObj.isRemote) {
         Vars.TENTACLES.set(event.player, null);
      }
   }

   @SubscribeEvent
   public void onPlayerSwitchedDimensions(PlayerChangedDimensionEvent event) {
      if (!event.player.worldObj.isRemote) {
         Vars.TENTACLES.set(event.player, null).sync();
      }
   }

   @SubscribeEvent
   public void onChunkDataLoad(Load event) {
      CompoundTag compound = event.getData().getCompoundTag("Level");
      ListTag list = compound.getTagList("TileEntities", 10);
      if (list != null) {
         for (int i = 0; i < list.tagCount(); i++) {
            CompoundTag tag = list.getCompoundTagAt(i);
            String id = tag.getString("id");
            if (id.equals("Suit Fabricator") || id.equals("cosmic_suit_fabricator")) {
               ItemStack[] inventory = new ItemStack[6];
               if (!tag.hasKey("LoadInventory", 1) || tag.getBoolean("LoadInventory")) {
                  ListTag list1 = tag.getTagList("Items", 10);

                  for (int j = 0; j < list1.tagCount(); j++) {
                     CompoundTag tag1 = list1.getCompoundTagAt(j);
                     byte slot = tag1.getByte("Slot");
                     if (slot >= 0 && slot < inventory.length) {
                        inventory[slot] = ItemStack.loadItemStackFromNBT(tag1);
                     }
                  }
               }

               int x = tag.getInteger("x") - event.getChunk().xPosition * 16;
               int y = tag.getInteger("y");
               int z = tag.getInteger("z") - event.getChunk().zPosition * 16;
               ExtendedBlockStorage ext = event.getChunk().getBlockStorageArray()[y >> 4];
               if (ext == null) {
                  ext = event.getChunk().getBlockStorageArray()[y >> 4] = new ExtendedBlockStorage(
                     y >> 4 << 4, !event.getChunk().worldObj.provider.hasNoSky
                  );
               }

               ext.setExtBlockID(x, y & 15, z, Blocks.chest);
               ext.setExtBlockMetadata(x, y & 15, z, 0);
               TileEntityChest chest = new TileEntityChest();
               int index = 0;

               for (ItemStack stack : inventory) {
                  if (stack != null) {
                     chest.setInventorySlotContents(index, inventory[index]);
                     index++;
                  }
               }

               if (id.equals("Suit Fabricator")) {
                  chest.setInventorySlotContents(index, new ItemStack(Blocks.iron_block, 4));
                  chest.setInventorySlotContents(++index, new ItemStack(Blocks.stone_slab, 2));
                  chest.setInventorySlotContents(++index, new ItemStack(Blocks.stone));
                  chest.setInventorySlotContents(++index, new ItemStack(Blocks.crafting_table));
                  chest.setInventorySlotContents(++index, new ItemStack(ModItems.tutridiumGem));
               } else {
                  chest.setInventorySlotContents(index, new ItemStack(ModItems.tutridiumGem, 4));
                  chest.setInventorySlotContents(++index, new ItemStack(Items.gold_ingot, 2));
                  chest.setInventorySlotContents(++index, new ItemStack(ModBlocks.tutridiumBlock));
                  chest.setInventorySlotContents(++index, new ItemStack(ModBlocks.superchargedEternium));
                  chest.setInventorySlotContents(++index, new ItemStack(ModItems.eterniumShard));
               }

               ItemStack stack = new ItemStack(Items.paper);
               stack.setStackDisplayName("Sorry about the mess -Fisk");
               chest.setInventorySlotContents(++index, stack);
               event.getChunk().setBlockTileEntityInChunk(x, y, z, chest);
               if (event.getChunk().isChunkLoaded) {
                  event.world.addTileEntity(chest);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onChunkLoad(net.minecraftforge.event.world.ChunkEvent.Load event) {
      LevelData info = event.world.getWorldInfo();
      if (event.world.provider.isSurfaceWorld() && info.getTerrainType() != WorldType.FLAT && info.isMapFeaturesEnabled()) {
         ChunkCoordIntPair chunk = event.getChunk().getChunkCoordIntPair();
         SHMapData data = SHMapData.get(event.world);

         for (StructureType type : StructureType.values()) {
            if (StructureGenerator.canStructureGenerateAtCoords(event.world, chunk.getCenterXPos(), chunk.getCenterZPosition(), type)) {
               StructureType t = data.getStructureAtStrictly(event.world, chunk.chunkXPos, chunk.chunkZPos);
               if (t != type) {
                  Random rand = StructureGenerator.getRandomForCoords(event.world, chunk.getCenterXPos(), chunk.getCenterZPosition());
                  Structure structure = type.construct(event.world);
                  int y = structure.getYGen(rand, chunk.getCenterXPos(), chunk.getCenterZPosition());
                  data.putStructureAt(event.world, chunk.getCenterXPos(), y, chunk.getCenterZPosition(), type);
                  FiskHeroes.LOGGER.info("Regenerated {} structure data at [{} {} {}]", new Object[]{type.key, chunk.getCenterXPos(), y, chunk.getCenterZPosition()});
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onWorldLoad(net.minecraftforge.event.world.WorldEvent.Load event) {
      if (!event.world.isRemote && !event.world.getGameRules().hasRule("doWeatherCycle")) {
         event.world.getGameRules().addGameRule("doWeatherCycle", "true");
      }
   }

   @SubscribeEvent
   public void onWorldTick(WorldTickEvent event) {
      Level world = event.world;
      if (event.phase == Phase.START) {
         SHMapData.get(world).onUpdate(world);
      } else if (event.side.isServer()) {
         if (!this.playersToTrack.isEmpty()) {
            for (Entry<ServerPlayer, Collection<ServerPlayer>> e : new HashSet(this.playersToTrack.asMap().entrySet())) {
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
      Player player = event.entityPlayer;
      Hero hero = HeroTracker.get(player);
      if (SHHelper.hasLeftClickKey(player, hero)) {
         event.setCanceled(true);
      } else {
         if (!player.onGround && SHHelper.isOnGroundOrFlying(player)) {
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
      Player player = event.getPlayer();
      ItemStack stack = player.getHeldItem();
      if (player.capabilities.isCreativeMode) {
         if (SHHelper.shouldDisableCreativeModeBlockBreaking(player)) {
            event.setCanceled(true);
            return;
         }
      } else if ((stack == null || stack.getItem() != ModItems.tutridiumPickaxe && stack.getItem() != ModItems.tutridiumShovel)
         && SHHelper.isProtectedEternium(event.block)) {
         double x = event.x + 0.5;
         double y = event.y + 0.5;
         double z = event.z + 0.5;
         if (player instanceof ServerPlayer && ((ServerPlayer)player).playerNetServerHandler != null && !(player instanceof FakePlayer)) {
            double dx = x - player.posX;
            double dy = y - player.boundingBox.minY;
            double dz = z - player.posZ;
            double d = -Mth.sqrt_double(dx * dx + dy * dy + dz * dz);
            d *= player.getDistance(x, y, z) / 2.0;
            SHNetworkManager.wrapper.sendTo(new MessageApplyMotion(dx / d, dy / d, dz / d), (ServerPlayer)player);
         }

         if (!(player instanceof ServerPlayer) || ((ServerPlayer)player).playerNetServerHandler != null) {
            player.addChatMessage(
               new ChatComponentTranslation("message.eternium.needTutridium." + (1 + player.getRNG().nextInt(4)), new Object[0])
                  .setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED))
            );
         }

         event.world.createExplosion(null, x, y, z, 2.0F, false);
         event.setCanceled(true);
         return;
      }

      if (!event.world.isRemote) {
         FabricatorCriteria.block_broken.trigger(event.getPlayer(), JSPlayer.wrap(event.getPlayer()), JSBlock.wrap(event.world, event.x, event.y, event.z));
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onBlockPlace(PlaceEvent event) {
      if (event.world.provider.dimensionId == ModDimensions.MOON_ID && event.placedBlock == Blocks.lit_pumpkin) {
         event.world
            .setBlock(event.x, event.y, event.z, Blocks.pumpkin, event.world.getBlockMetadata(event.x, event.y, event.z), event.blockSnapshot.flag);
      }

      if (!event.world.isRemote) {
         FabricatorCriteria.block_placed.trigger(event.player, JSPlayer.wrap(event.player), JSBlock.wrap(event.world, event.x, event.y, event.z));
      }
   }

   @SubscribeEvent
   public void onAchievement(AchievementEvent event) {
      if (!event.entity.worldObj.isRemote && event.entityPlayer instanceof ServerPlayer) {
         ServerPlayer player = (ServerPlayer)event.entityPlayer;
         if (!player.getStatFile().hasAchievementUnlocked(event.achievement) && player.getStatFile().canUnlockAchievement(event.achievement)) {
            FabricatorCriteria.achievement.trigger(player, JSPlayer.wrap(player), event.achievement.statId);
         }
      }
   }

   @SubscribeEvent
   public void onAnvilUpdate(AnvilUpdateEvent event) {
      if (event.left != null
         && event.left.getItem() == ModItems.captainAmericasShield
         && !ItemCapsShield.isElectromagnetic(event.left)
         && event.right != null
         && event.right.getItem() == ModItems.electromagnet) {
         event.output = ItemCapsShield.setElectromagnetic(event.left.copy(), true);
         event.materialCost = 1;
         event.cost = 30;
      }
   }

   @SubscribeEvent
   public void onExplosionDetonate(Detonate event) {
      List<ChunkPosition> blocks = event.getAffectedBlocks();
      Level world = event.world;

      for (int i = 0; i < blocks.size(); i++) {
         ChunkPosition pos = blocks.get(i);
         int x = pos.chunkPosX;
         int y = pos.chunkPosY;
         int z = pos.chunkPosZ;
         if (world.getBlock(x, y, z) == ModBlocks.iceLayer) {
            ForgeDirection dir = ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z)).getOpposite();
            x += dir.offsetX;
            y += dir.offsetY;
            z += dir.offsetZ;
            if (!world.isAirBlock(x, y, z) && world.getBlock(x, y, z).getBlockHardness(world, x, y, z) >= 0.0F) {
               blocks.add(new ChunkPosition(x, y, z));
            }
         }
      }
   }

   @SubscribeEvent
   public void onItemCrafted(ItemCraftedEvent event) {
      Player player = event.player;
      ItemStack stack = event.crafting;
      if (stack.getItem() == Item.getItemFromBlock(ModBlocks.suitFabricator)) {
         player.triggerAchievement(SHAchievements.SUIT_FABRICATOR);
      } else if (stack.getItem() == Item.getItemFromBlock(ModBlocks.suitIterator)) {
         player.triggerAchievement(SHAchievements.SUIT_ITERATOR);
      } else if (stack.getItem() == Item.getItemFromBlock(ModBlocks.cosmicFabricator)) {
         player.triggerAchievement(SHAchievements.COSMIC_FABRICATOR);
      } else if (stack.getItem() == Item.getItemFromBlock(ModBlocks.pizzaOven)) {
         player.triggerAchievement(SHAchievements.MASONRY_OVEN);
      } else if (stack.getItem() == ModItems.gameboii) {
         Container inventory = event.craftMatrix;
         boolean flag = true;

         for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack stack1 = inventory.getStackInSlot(i);
            if (stack1 != null && (stack1.getItem() == ModItems.gameboiiCartridge || stack1.getItem() == ModItems.gameboii)) {
               flag = false;
               break;
            }
         }

         if (flag) {
            player.triggerAchievement(SHAchievements.GAMEBOII);
         }
      } else if (stack.getItem() == ModItems.tachyonPrototype || stack.getItem() == ModItems.tachyonDevice) {
         Container inventory = event.craftMatrix;
         boolean flag = true;

         for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack stack1 = inventory.getStackInSlot(i);
            if (stack1 != null && stack1.getItem() == Item.getItemFromBlock(ModBlocks.unstableQuantumMatter) && stack1.getMetadata() == 1) {
               flag = false;
               break;
            }
         }

         if (flag) {
            player.triggerAchievement(SHAchievements.TACHYONS);
         }
      } else if (stack.getItem() == ModItems.displayCase) {
         Container inventory = event.craftMatrix;

         for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack stack1 = inventory.getStackInSlot(i);
            if (stack1 != null && stack1.getItem() == ModItems.displayCase) {
               player.triggerAchievement(SHAchievements.DISPLAY_CASE);
               break;
            }
         }
      } else if (stack.getItem() == ModItems.trickArrow
         && player instanceof ServerPlayer
         && !((ServerPlayer)player).getStatFile().hasAchievementUnlocked(SHAchievements.ALL_ARROWS)) {
         ArrowType arrow = ArrowType.getArrowById(stack.getMetadata());
         if (arrow != null) {
            Map<ArrowType, Integer> map = SHPlayerData.getData(player).arrowCollection;
            int i = Math.min(map.getOrDefault(arrow, 0) + stack.stackSize, 32);
            map.put(arrow, i);
            SHPlayerData.getData(player).arrowsNeedUpdate = true;
            if (i >= 16 && DataManager.getArrowsCollected(player) >= DataManager.serverArrows) {
               player.triggerAchievement(SHAchievements.ALL_ARROWS);
            }
         }
      }

      if (!player.worldObj.isRemote) {
         FabricatorCriteria.item_crafted.trigger(player, JSPlayer.wrap(player), JSItem.wrap(stack));
      }
   }

   @SubscribeEvent
   public void onItemSmelted(ItemSmeltedEvent event) {
      if (!event.player.worldObj.isRemote) {
         FabricatorCriteria.item_smelted.trigger(event.player, JSPlayer.wrap(event.player), JSItem.wrap(event.smelting));
      }
   }

   @SubscribeEvent
   public void onItemToss(ItemTossEvent event) {
      if (!event.player.worldObj.isRemote) {
         FabricatorCriteria.item_dropped.trigger(event.player, JSPlayer.wrap(event.player), JSItem.wrap(event.entityItem.getEntityItem()));
      }
   }

   @SubscribeEvent
   public void onItemPickup(ItemPickupEvent event) {
      if (!event.player.worldObj.isRemote) {
         Player tosser = event.pickedUp.getThrower() == null ? null : event.player.worldObj.getPlayerEntityByName(event.pickedUp.getThrower());
         FabricatorCriteria.item_picked_up
            .trigger(event.player, JSPlayer.wrap(event.player), JSItem.wrap(event.pickedUp.getEntityItem()), JSPlayer.wrap(tosser));
      }
   }

   @SubscribeEvent
   public void onPlayerDestroyItem(PlayerDestroyItemEvent event) {
      if (!event.entity.worldObj.isRemote) {
         FabricatorCriteria.item_destroyed.trigger(event.entityPlayer, JSPlayer.wrap(event.entityPlayer), JSItem.wrap(event.original));
      }
   }

   @SubscribeEvent
   public void onPlayerUsingItem(Tick event) {
      if (!event.entity.worldObj.isRemote) {
         FabricatorCriteria.item_used.trigger(event.entityPlayer, JSPlayer.wrap(event.entityPlayer), JSItem.wrap(event.item));
      }
   }

   @SubscribeEvent
   public void onPlayerFinishUsingItem(Finish event) {
      if (!event.entity.worldObj.isRemote && (!ItemStack.areItemStacksEqual(event.item, event.result) || event.item.getItem() instanceof ItemFood)) {
         FabricatorCriteria.item_consumed.trigger(event.entityPlayer, JSPlayer.wrap(event.entityPlayer), JSItem.wrap(event.item));
      }
   }

   @SubscribeEvent
   public void onServerChat(ServerChatEvent event) {
      Player player = event.player;
      if (event.message.equalsIgnoreCase("m'lady") && HeroTracker.get(player) == Heroes.senor_cactus) {
         Vars.HAT_TIP.set(player, 1.0F).sync();
      }
   }

   @SubscribeEvent
   public void onEnderTeleport(EnderTeleportEvent event) {
      if (SHHelper.isEarthCrackTarget(event.entityLiving)) {
         event.setCanceled(true);
      } else {
         if (!event.entity.worldObj.isRemote) {
            if (DataVar.isTracking(event.entity)) {
               int id = Vars.GRABBED_BY.get(event.entity);
               Entity grabber;
               if (id > -1 && (grabber = event.entity.worldObj.getEntityByID(id)) != null) {
                  Vars.GRAB_ID.set(grabber, -1).sync();
                  Vars.GRABBED_BY.set(event.entity, -1).sync();
               }
            } else {
               float r = 32.0F;
               AABB aabb = event.entity.boundingBox.expand(r, r, r);

               for (Entity entity : event.entity.worldObj.getEntitiesWithinAABBExcludingEntity(event.entity, aabb)) {
                  if (Vars.GRAB_ID.get(entity) == event.entity.getEntityId()) {
                     Vars.GRAB_ID.set(entity, -1).sync();
                  }
               }
            }
         }

         if (!event.entity.worldObj.isRemote && event.entity instanceof Player) {
            Player player = (Player)event.entity;
            FabricatorCriteria.ender_teleport.trigger(player, JSPlayer.wrap(player), JSVector3.wrap(event.targetX, event.targetY, event.targetZ));
         }
      }
   }

   @SubscribeEvent
   public void onEntityStruckByLightning(EntityStruckByLightningEvent event) {
      if (!event.entity.worldObj.isRemote && event.entity instanceof Player) {
         Player player = (Player)event.entity;
         FabricatorCriteria.struck_by_lightning.trigger(player, JSPlayer.wrap(player));
      }
   }

   @SubscribeEvent
   public void onEntityItemPickup(EntityItemPickupEvent event) {
      Player player = event.entityPlayer;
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
         ItemStack stack = event.item.getEntityItem();
         int i = stack.stackSize;
         event.setCanceled(true);
         if (event.item.delayBeforeCanPickup <= 0
            && (
               event.item.getOwner() == null
                  || event.item.lifespan - event.item.age <= 200
                  || event.item.getOwner().equals(player.getCommandSenderName())
            )
            && (event.getResult() == Result.ALLOW || i <= 0 || this.pickupItem(player.inventory, stack, hero))) {
            if (stack.getItem() == Item.getItemFromBlock(Blocks.log)) {
               player.triggerAchievement(AchievementList.mineWood);
            }

            if (stack.getItem() == Item.getItemFromBlock(Blocks.log2)) {
               player.triggerAchievement(AchievementList.mineWood);
            }

            if (stack.getItem() == Items.leather) {
               player.triggerAchievement(AchievementList.killCow);
            }

            if (stack.getItem() == Items.diamond) {
               player.triggerAchievement(AchievementList.diamonds);
            }

            if (stack.getItem() == Items.blaze_rod) {
               player.triggerAchievement(AchievementList.blazeRod);
            }

            if (stack.getItem() == Items.diamond && event.item.getThrower() != null) {
               Player thrower = event.item.worldObj.getPlayerEntityByName(event.item.getThrower());
               if (thrower != null && thrower != player) {
                  thrower.triggerAchievement(AchievementList.field_150966_x);
               }
            }

            FMLCommonHandler.instance().firePlayerItemPickupEvent(player, event.item);
            event.item
               .worldObj
               .playSoundAtEntity(player, "random.pop", 0.2F, ((player.getRNG().nextFloat() - player.getRNG().nextFloat()) * 0.7F + 1.0F) * 2.0F);
            player.onItemPickup(event.item, i);
            if (stack.stackSize <= 0) {
               event.item.setDead();
            }
         }
      }
   }

   private boolean pickupItem(InventoryPlayer inventory, ItemStack pickup, Hero hero) {
      if (pickup != null && pickup.stackSize != 0 && pickup.getItem() != null) {
         try {
            if (pickup.isItemDamaged()) {
               int slot = this.getFirstEmptyStack(inventory, null);
               if (slot >= 0) {
                  inventory.mainInventory[slot] = ItemStack.copyItemStack(pickup);
                  inventory.mainInventory[slot].animationsToGo = 5;
                  pickup.stackSize = 0;
                  return true;
               } else if (inventory.player.capabilities.isCreativeMode) {
                  pickup.stackSize = 0;
                  return true;
               } else {
                  return false;
               }
            } else {
               int count;
               do {
                  count = pickup.stackSize;
                  pickup.stackSize = this.storePartialItemStack(inventory, pickup);
               } while (pickup.stackSize > 0 && pickup.stackSize < count);

               if (pickup.stackSize == count && inventory.player.capabilities.isCreativeMode) {
                  pickup.stackSize = 0;
                  return true;
               } else {
                  return pickup.stackSize < count;
               }
            }
         } catch (Throwable t) {
            CrashReport report = CrashReport.makeCrashReport(t, "Adding item to inventory");
            CrashReportCategory category = report.makeCategory("Item being added");
            category.addCrashSection("Item ID", Item.getIdFromItem(pickup.getItem()));
            category.addCrashSection("Item data", pickup.getMetadata());
            category.addCrashSectionCallable("Item name", () -> pickup.getDisplayName());
            throw new ReportedException(report);
         }
      } else {
         return false;
      }
   }

   private int storePartialItemStack(InventoryPlayer inventory, ItemStack pickup) {
      Item item = pickup.getItem();
      int count = pickup.stackSize;
      if (pickup.getMaxStackSize() == 1) {
         int slot = this.getFirstEmptyStack(inventory, null);
         if (slot < 0) {
            return count;
         }

         if (inventory.mainInventory[slot] == null) {
            inventory.mainInventory[slot] = ItemStack.copyItemStack(pickup);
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

         ItemStack stack = inventory.mainInventory[slot];
         if (stack == null) {
            stack = new ItemStack(item, 0, pickup.getMetadata());
            if (pickup.hasTagCompound()) {
               stack.setTagCompound((CompoundTag)pickup.getTagCompound().copy());
            }
         }

         int newCount = count;
         if (count > stack.getMaxStackSize() - stack.stackSize) {
            newCount = stack.getMaxStackSize() - stack.stackSize;
         }

         if (newCount > inventory.getInventoryStackLimit() - stack.stackSize) {
            newCount = inventory.getInventoryStackLimit() - stack.stackSize;
         }

         inventory.mainInventory[slot] = stack;
         if (newCount == 0) {
            return count;
         }

         count -= newCount;
         stack.stackSize += newCount;
         stack.animationsToGo = 5;
         return count;
      }
   }

   private int getFirstEmptyStack(InventoryPlayer inventory, ItemStack pickup) {
      for (int i = 0; i < inventory.mainInventory.length; i++) {
         ItemStack stack = inventory.mainInventory[i];
         if (i != inventory.currentItem && (pickup == null ? stack == null : this.canMergeStacks(inventory, stack, pickup))) {
            return i;
         }
      }

      return -1;
   }

   private boolean canMergeStacks(InventoryPlayer inventory, ItemStack stack, ItemStack pickup) {
      return stack != null
         && stack.getItem() == pickup.getItem()
         && stack.isStackable()
         && stack.stackSize < stack.getMaxStackSize()
         && stack.stackSize < inventory.getInventoryStackLimit()
         && (!stack.getHasSubtypes() || stack.getMetadata() == pickup.getMetadata())
         && ItemStack.areItemStackTagsEqual(stack, pickup);
   }
}
