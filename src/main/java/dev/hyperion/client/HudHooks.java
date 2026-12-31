package dev.hyperion.client;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.*;
//#if MC>=26_01_00
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
//#elseif MC>=1_21_11
//$$ import net.minecraft.client.gui.GuiGraphics;
//$$ import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.client.gui.GuiGraphics;
//$$ import net.minecraft.resources.ResourceLocation;
//#endif

final class HudHooks {
    //#if MC>=26_04_00
    static void filter(Identifier id,BooleanSupplier visible){
        HudElementRegistry.replaceElement(id,vanilla->new HudElement(){
            @Override public void update(net.minecraft.client.DeltaTracker delta){vanilla.update(delta);}
            @Override public void extractRenderState(GuiGraphicsExtractor g){
                if(visible.getAsBoolean())vanilla.extractRenderState(g);
            }
    //#elseif MC>=26_01_00
    //$$ static void filter(Identifier id,BooleanSupplier visible){
        //$$ HudElementRegistry.replaceElement(id,vanilla->(g,dt)->{
            //$$ if(visible.getAsBoolean())vanilla.extractRenderState(g,dt);
    //#elseif MC>=1_21_11
    //$$ static void filter(Identifier id,BooleanSupplier visible){
        //$$ HudElementRegistry.replaceElement(id,vanilla->(g,dt)->{
            //$$ if(visible.getAsBoolean())vanilla.render(g,dt);
    //#else
    //$$ static void filter(ResourceLocation id,BooleanSupplier visible){
        //$$ HudElementRegistry.replaceElement(id,vanilla->(g,dt)->{
            //$$ if(visible.getAsBoolean())vanilla.render(g,dt);
    //#endif
        });
    }
    //#if MC>=26_04_00
    static void attach(Consumer<GuiGraphicsExtractor> render){
        HudElementRegistry.attachElementAfter(VanillaHudElements.MOB_EFFECTS,
            Identifier.fromNamespaceAndPath("hyperion","information"),render::accept);
    //#elseif MC>=26_01_00
    //$$ static void attach(Consumer<GuiGraphicsExtractor> render){
        //$$ HudElementRegistry.attachElementAfter(VanillaHudElements.MOB_EFFECTS,
            //$$ Identifier.fromNamespaceAndPath("hyperion","information"),(g,dt)->render.accept(g));
    //#elseif MC>=1_21_11
    //$$ static void attach(Consumer<GuiGraphics> render){
        //$$ HudElementRegistry.attachElementAfter(VanillaHudElements.STATUS_EFFECTS,
            //$$ Identifier.fromNamespaceAndPath("hyperion","information"),(g,dt)->render.accept(g));
    //#else
    //$$ static void attach(Consumer<GuiGraphics> render){
        //$$ HudElementRegistry.attachElementAfter(VanillaHudElements.STATUS_EFFECTS,
            //$$ ResourceLocation.fromNamespaceAndPath("hyperion","information"),(g,dt)->render.accept(g));
    //#endif
    }
}
