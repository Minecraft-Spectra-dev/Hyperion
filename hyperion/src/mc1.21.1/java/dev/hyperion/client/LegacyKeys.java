package dev.hyperion.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import static org.lwjgl.glfw.GLFW.*;

final class LegacyKeys {
    static String namespace(KeyMapping key){
        String name=key.getCategory().toLowerCase(java.util.Locale.ROOT);
        if(name.contains("xaero"))return name.contains("world")?"xaeroworldmap":"xaerominimap";
        return name.contains("jei")?"jei":"minecraft";
    }
    static KeyMapping find(String name){
        for(var key:Minecraft.getInstance().options.keyMappings)if(name.equals(key.getName()))return key;
        return null;
    }
    static int modifiers(){
        long window=Minecraft.getInstance().getWindow().getWindow();
        return (Screen.hasControlDown()?GLFW_MOD_CONTROL:0)|(Screen.hasAltDown()?GLFW_MOD_ALT:0)
            |(Screen.hasShiftDown()?GLFW_MOD_SHIFT:0)
            |(glfwGetKey(window,GLFW_KEY_LEFT_SUPER)==GLFW_PRESS||glfwGetKey(window,GLFW_KEY_RIGHT_SUPER)==GLFW_PRESS?GLFW_MOD_SUPER:0);
    }
    private LegacyKeys(){}
}

record KeyEvent(int key,int scancode,int modifiers){
    boolean hasControlDown(){return (modifiers&GLFW_MOD_CONTROL)!=0;}
    boolean hasShiftDown(){return (modifiers&GLFW_MOD_SHIFT)!=0;}
    boolean hasAltDown(){return (modifiers&GLFW_MOD_ALT)!=0;}
}

record CharacterEvent(char codepoint,int modifiers){}

record MouseButtonEvent(double x,double y,int button,int modifiers){
    boolean hasShiftDown(){return (modifiers&GLFW_MOD_SHIFT)!=0;}
    boolean hasAltDown(){return (modifiers&GLFW_MOD_ALT)!=0;}
}
