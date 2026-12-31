package dev.hyperion.client;

import java.util.List;
import net.minecraft.client.Minecraft;

/** HUD callbacks have no layer IDs before 1.21.6. Leave newer placements in the profile untouched. */
public final class HudPlaces {
    static final String HOTBAR_KEY="hotbar",BOSS_BAR="minecraft:boss_bar",EFFECTS="minecraft:status_effects";
    private HudPlaces(){}
    static List<String> savedKeys(List<String> keys){return keys;}
    static boolean external(String key){return false;}
    static boolean allowed(String key){return false;}
    static boolean thirdParty(String key){return false;}
    static boolean live(String key){return false;}
    static String title(String key){return key;}
    public static void frame(Minecraft mc){}
}
