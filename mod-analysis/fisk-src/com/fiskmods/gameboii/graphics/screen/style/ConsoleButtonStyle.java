package com.fiskmods.gameboii.graphics.screen.style;

import com.fiskmods.gameboii.graphics.screen.ConsoleButton;
import com.fiskmods.gameboii.graphics.screen.Screen;
import java.awt.Graphics2D;
import java.util.List;

@FunctionalInterface
public interface ConsoleButtonStyle {
   void draw(Graphics2D var1, Screen var2, List<ConsoleButton> var3);
}
