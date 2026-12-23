package com.fiskmods.gameboii;

import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.resource.IResourceListener;
import java.util.function.Consumer;

public interface IGame {
   void register(Consumer<IResourceListener> var1);

   void init(int var1, int var2);

   void readSaveData(byte[] var1) throws Exception;

   byte[] writeSaveData() throws Exception;

   void keyPressed(char var1, int var2);

   void draw(float var1);

   void tick();

   void exit();

   int getWidth();

   int getHeight();

   Screen getScreen();

   void displayScreen(Screen var1);
}
