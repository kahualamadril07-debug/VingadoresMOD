package com.fiskmods.heroes.client.compat.input;

/** Stub fiel de org.lwjgl.input.Keyboard (1.7.10). */
public class Keyboard {
   public static final int KEY_NONE = 0;
   public static final int KEY_ESCAPE = 1;
   public static final int KEY_1 = 2, KEY_2 = 3, KEY_3 = 4, KEY_4 = 5, KEY_5 = 6;
   public static final int KEY_6 = 7, KEY_7 = 8, KEY_8 = 9, KEY_9 = 10, KEY_0 = 11;
   public static final int KEY_Q = 16, KEY_W = 17, KEY_E = 18, KEY_R = 19, KEY_T = 20;
   public static final int KEY_A = 30, KEY_S = 31, KEY_D = 32, KEY_F = 33, KEY_G = 34;
   public static final int KEY_Z = 44, KEY_X = 45, KEY_C = 46, KEY_V = 47, KEY_B = 48;
   public static final int KEY_LSHIFT = 42, KEY_RSHIFT = 54;
   public static final int KEY_LCONTROL = 29, KEY_RCONTROL = 157;
   public static final int KEY_LMENU = 56, KEY_RMENU = 184;
   public static final int KEY_SPACE = 57, KEY_RETURN = 28, KEY_TAB = 15;
   public static final int KEY_UP = 200, KEY_DOWN = 208, KEY_LEFT = 203, KEY_RIGHT = 205;
   public static final int KEY_F1 = 59, KEY_F2 = 60, KEY_F3 = 61, KEY_F4 = 62, KEY_F5 = 63;
   public static final int KEY_F6 = 64, KEY_F7 = 65, KEY_F8 = 66, KEY_F9 = 67, KEY_F10 = 68;
   public static final int KEY_F11 = 87, KEY_F12 = 88;
   public static boolean isKeyDown(int key) { return false; }
   public static boolean next() { return false; }
   public static int getEventKey() { return 0; }
   public static char getEventCharacter() { return '\0'; }
   public static boolean getEventKeyState() { return false; }
   public static String getKeyName(int key) { return "key" + key; }
   public static int getKeyIndex(String name) { return 0; }
   public static boolean areRepeatEventsEnabled() { return false; }
   public static void enableRepeatEvents(boolean e) { }
   public static boolean isRepeatEvent() { return false; }
   public static int getNumKeyboardEvents() { return 0; }
}
