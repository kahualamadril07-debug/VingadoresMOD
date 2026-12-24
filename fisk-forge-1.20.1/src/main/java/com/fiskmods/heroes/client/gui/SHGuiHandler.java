package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.client.gui.nodes.GuiHeroTree;
import com.fiskmods.heroes.client.gui.nodes.GuiSuitDownload;
import com.fiskmods.heroes.common.container.ContainerAlloySmeltery;
import com.fiskmods.heroes.common.container.ContainerBulletPress;
import com.fiskmods.heroes.common.container.ContainerDisplayHologram;
import com.fiskmods.heroes.common.container.ContainerDisplayStand;
import com.fiskmods.heroes.common.container.ContainerSuitAugmentor;
import com.fiskmods.heroes.common.container.ContainerSuitFabricator;
import com.fiskmods.heroes.common.container.ContainerSuitIterator;
import com.fiskmods.heroes.common.container.InventoryItemFactory;
import com.fiskmods.heroes.common.item.ItemCactusJournal;
import com.fiskmods.heroes.common.item.ItemMetahumanLog;
import com.fiskmods.heroes.common.network.MessageItemTrigger;
import com.fiskmods.heroes.common.tileentity.TileEntityAlloySmeltery;
import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayHologram;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitDatabase;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import com.fiskmods.heroes.common.network.IGuiHandler;
import java.awt.FileDialog;
import java.awt.Frame;
import java.io.File;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.GuiScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;

public class SHGuiHandler implements IGuiHandler {
   public SHGuiHandler() {
   }

   public Object getServerGuiElement(int id, Player player, Level world, int x, int y, int z) {
      BlockEntity tile = world.getBlockEntity(x, y, z);
      switch (id) {
         case 0:
            return InventoryItemFactory.get(x).create(player, y).createContainer(player.getInventory());
         case 1:
         case 4:
         case 5:
         case 9:
         case 10:
         default:
            return null;
         case 2:
            return new ContainerDisplayStand(player.getInventory(), (TileEntityDisplayStand)tile);
         case 3:
            return new ContainerSuitFabricator(player.getInventory(), (TileEntitySuitFabricator)tile);
         case 6:
            return new ContainerSuitIterator(player.getInventory(), world, x, y, z);
         case 7:
            return new ContainerAlloySmeltery(player.getInventory(), (TileEntityAlloySmeltery)tile);
         case 8:
            return new ContainerSuitAugmentor(player.getInventory(), world, x, y, z);
         case 11:
            return new ContainerBulletPress(player.getInventory(), (TileEntityBulletPress)tile);
         case 12:
            return new ContainerDisplayHologram(player.getInventory(), (TileEntityDisplayHologram)tile);
      }
   }

   public Object getClientGuiElement(int id, Player player, Level world, int x, int y, int z) {
      BlockEntity tile = world.getBlockEntity(x, y, z);
      switch (id) {
         case 0:
            return InventoryItemFactory.get(x).create(player, y).createGui(player.getInventory());
         case 1:
            return new GuiDisguise();
         case 2:
            return new GuiDisplayStand(player.getInventory(), (TileEntityDisplayStand)tile);
         case 3:
            return new GuiSuitFabricator(player.getInventory(), (TileEntitySuitFabricator)tile);
         case 4:
            ItemStack stack = player.getMainHandItem();
            switch (x) {
               case 0:
                  return new GuiSuperheroesBook(player, stack, ItemMetahumanLog.getBook(stack));
               case 1:
                  switch (y) {
                     case 0:
                        new Thread(() -> {
                           try {
                              Thread.sleep(500L);
                           } catch (InterruptedException e) {
                              e.printStackTrace();
                           }

                           FileDialog dialog = new FileDialog((Frame)null, "Select File", 0);
                           dialog.setFile("*.json");
                           dialog.setVisible(true);
                           String dir = dialog.getDirectory();
                           String name = dialog.getFile();
                           if (dir != null && name != null) {
                              File file = new File(dir, name);
                              if (file != null && file.isFile() && file.exists()) {
                                 if (!stack.hasTag()) {
                                    stack.setTag(new CompoundTag());
                                 }

                                 stack.getTag().putString("Path", file.getPath());
                                 MessageItemTrigger.IItemDataCallback.sendDataToServer(stack, buf -> ByteBufUtils.writeTag(buf, stack.getTag()));
                              }
                           }
                        }).start();
                        Minecraft mc = Minecraft.getInstance();
                        if (mc.isSingleplayer() && !mc.getIntegratedServer().getPublic()) {
                           mc.getSoundHandler().pauseSounds();
                        }

                        return new GuiIngameMenu();
                     case 1:
                        return new GuiDebugBook(player, stack);
                     default:
                        return new GuiSuitIterator(player.getInventory(), world, x, y, z);
                  }
               case 2:
                  return new GuiSuperheroesBook(player, stack, ItemCactusJournal.getBook(stack));
            }
         case 6:
            return new GuiSuitIterator(player.getInventory(), world, x, y, z);
         case 5:
         default:
            return null;
         case 7:
            return new GuiAlloySmeltery(player.getInventory(), (TileEntityAlloySmeltery)tile);
         case 8:
            return new GuiSuitAugmentor(player.getInventory(), world, x, y, z);
         case 9:
            return new GuiHeroTree((TileEntitySuitDatabase)tile);
         case 10:
            return new GuiSuitDownload((TileEntitySuitDatabase)tile);
         case 11:
            return new GuiBulletPress(player.getInventory(), (TileEntityBulletPress)tile);
         case 12:
            return new GuiDisplayHologram(player.getInventory(), (TileEntityDisplayHologram)tile);
      }
   }
}
