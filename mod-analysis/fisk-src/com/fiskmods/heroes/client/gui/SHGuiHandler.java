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
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.IGuiHandler;
import java.awt.FileDialog;
import java.awt.Frame;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class SHGuiHandler implements IGuiHandler {
   public SHGuiHandler() {
   }

   public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
      TileEntity tile = world.func_147438_o(x, y, z);
      switch (id) {
         case 0:
            return InventoryItemFactory.get(x).create(player, y).createContainer(player.field_71071_by);
         case 1:
         case 4:
         case 5:
         case 9:
         case 10:
         default:
            return null;
         case 2:
            return new ContainerDisplayStand(player.field_71071_by, (TileEntityDisplayStand)tile);
         case 3:
            return new ContainerSuitFabricator(player.field_71071_by, (TileEntitySuitFabricator)tile);
         case 6:
            return new ContainerSuitIterator(player.field_71071_by, world, x, y, z);
         case 7:
            return new ContainerAlloySmeltery(player.field_71071_by, (TileEntityAlloySmeltery)tile);
         case 8:
            return new ContainerSuitAugmentor(player.field_71071_by, world, x, y, z);
         case 11:
            return new ContainerBulletPress(player.field_71071_by, (TileEntityBulletPress)tile);
         case 12:
            return new ContainerDisplayHologram(player.field_71071_by, (TileEntityDisplayHologram)tile);
      }
   }

   public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
      TileEntity tile = world.func_147438_o(x, y, z);
      switch (id) {
         case 0:
            return InventoryItemFactory.get(x).create(player, y).createGui(player.field_71071_by);
         case 1:
            return new GuiDisguise();
         case 2:
            return new GuiDisplayStand(player.field_71071_by, (TileEntityDisplayStand)tile);
         case 3:
            return new GuiSuitFabricator(player.field_71071_by, (TileEntitySuitFabricator)tile);
         case 4:
            ItemStack stack = player.func_70694_bm();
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
                                 if (!stack.func_77942_o()) {
                                    stack.func_77982_d(new NBTTagCompound());
                                 }

                                 stack.func_77978_p().func_74778_a("Path", file.getPath());
                                 MessageItemTrigger.IItemDataCallback.sendDataToServer(stack, buf -> ByteBufUtils.writeTag(buf, stack.func_77978_p()));
                              }
                           }
                        }).start();
                        Minecraft mc = Minecraft.func_71410_x();
                        if (mc.func_71356_B() && !mc.func_71401_C().func_71344_c()) {
                           mc.func_147118_V().func_147689_b();
                        }

                        return new GuiIngameMenu();
                     case 1:
                        return new GuiDebugBook(player, stack);
                     default:
                        return new GuiSuitIterator(player.field_71071_by, world, x, y, z);
                  }
               case 2:
                  return new GuiSuperheroesBook(player, stack, ItemCactusJournal.getBook(stack));
            }
         case 6:
            return new GuiSuitIterator(player.field_71071_by, world, x, y, z);
         case 5:
         default:
            return null;
         case 7:
            return new GuiAlloySmeltery(player.field_71071_by, (TileEntityAlloySmeltery)tile);
         case 8:
            return new GuiSuitAugmentor(player.field_71071_by, world, x, y, z);
         case 9:
            return new GuiHeroTree((TileEntitySuitDatabase)tile);
         case 10:
            return new GuiSuitDownload((TileEntitySuitDatabase)tile);
         case 11:
            return new GuiBulletPress(player.field_71071_by, (TileEntityBulletPress)tile);
         case 12:
            return new GuiDisplayHologram(player.field_71071_by, (TileEntityDisplayHologram)tile);
      }
   }
}
