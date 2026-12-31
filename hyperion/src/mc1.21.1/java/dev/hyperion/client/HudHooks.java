package dev.hyperion.client;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class HudHooks {
    static void attach(Consumer<GuiGraphics> render){
        HudRenderCallback.EVENT.register((graphics,tick)->{
            if(!ShotPrivacy.shooting())render.accept(graphics);
        });
    }
    public static boolean suppressEffects(){
        return HyperionClient.noEffectIcons()||Minecraft.getInstance().screen instanceof LayoutScreen;
    }
    private HudHooks(){}
}
