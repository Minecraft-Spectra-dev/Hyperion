//#if MC>=1_21_06
package dev.hyperion.client.mixin.fabric;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.sugar.Local;
import dev.hyperion.client.*;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.impl.client.rendering.hud.HudLayer;
//#if MC>=26_04_00
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
//#elseif MC>=26_01_00
//$$ import net.minecraft.client.DeltaTracker;
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//$$ import net.minecraft.resources.Identifier;
//#elseif MC>=1_21_11
//$$ import net.minecraft.client.DeltaTracker;
//$$ import net.minecraft.client.gui.GuiGraphics;
//$$ import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.client.DeltaTracker;
//$$ import net.minecraft.client.gui.GuiGraphics;
//$$ import net.minecraft.resources.ResourceLocation;
//#endif
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

/** Fabric internals, in an optional config. If they move, every element keeps its place. */
@Pseudo
@Mixin(targets="net.fabricmc.fabric.impl.client.rendering.hud.HudElementRegistryImpl$RootLayer",remap=false)
abstract class HudElementMixin {
    //#if MC>=26_04_00
    @Shadow @Final private Identifier id;
    @WrapOperation(method="extractRenderState",require=0,at=@At(value="INVOKE",
        target="Lnet/fabricmc/fabric/api/client/rendering/v1/hud/HudElement;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private void hyperion$place(HudElement element,GuiGraphicsExtractor graphics,Operation<Void> original,@Local HudLayer layer){
    //#elseif MC>=26_01_00
    //$$ @Shadow @Final private Identifier id;
    //$$ @WrapOperation(method="extractRenderState",require=0,at=@At(value="INVOKE",
        //$$ target="Lnet/fabricmc/fabric/api/client/rendering/v1/hud/HudElement;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"))
    //$$ private void hyperion$place(HudElement element,GuiGraphicsExtractor graphics,DeltaTracker delta,Operation<Void> original,@Local HudLayer layer){
    //#elseif MC>=1_21_11
    //$$ @Shadow @Final private Identifier id;
    //$$ @WrapOperation(method="render",require=0,at=@At(value="INVOKE",
        //$$ target="Lnet/fabricmc/fabric/api/client/rendering/v1/hud/HudElement;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
    //$$ private void hyperion$place(HudElement element,GuiGraphics graphics,DeltaTracker delta,Operation<Void> original,@Local HudLayer layer){
    //#else
    //$$ @Shadow @Final private ResourceLocation id;
    //$$ @WrapOperation(method="render",require=0,at=@At(value="INVOKE",
        //$$ target="Lnet/fabricmc/fabric/api/client/rendering/v1/hud/HudElement;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
    //$$ private void hyperion$place(HudElement element,GuiGraphics graphics,DeltaTracker delta,Operation<Void> original,@Local HudLayer layer){
    //#endif
        if(HotbarGroup.hidden(layer.id()))return;
        var pass=HudPlaces.begin(id,layer.id(),graphics);
        //#if MC>=26_04_00
        try{original.call(element,graphics);}
        //#else
        //$$ try{original.call(element,graphics,delta);}
        //#endif
        finally{HudPlaces.end(pass,graphics);}
    }
}
//#endif
