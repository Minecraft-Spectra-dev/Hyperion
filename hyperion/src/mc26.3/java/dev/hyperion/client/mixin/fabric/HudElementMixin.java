package dev.hyperion.client.mixin.fabric;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.sugar.Local;
import dev.hyperion.client.HotbarGroup;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.impl.client.rendering.hud.HudLayer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

/** Fabric internals, in an optional config. If they move, the hotbar keeps its place. */
@Pseudo
@Mixin(targets="net.fabricmc.fabric.impl.client.rendering.hud.HudElementRegistryImpl$RootLayer",remap=false)
abstract class HudElementMixin {
    @Shadow @Final private Identifier id;
    @WrapOperation(method="extractRenderState",require=0,at=@At(value="INVOKE",
        target="Lnet/fabricmc/fabric/api/client/rendering/v1/hud/HudElement;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"))
    private void hyperion$place(HudElement element,GuiGraphicsExtractor graphics,DeltaTracker delta,Operation<Void> original,@Local HudLayer layer){
        if(HotbarGroup.hidden(layer.id()))return;
        boolean moved=HotbarGroup.push(id,layer.id(),graphics);
        try{original.call(element,graphics,delta);}
        finally{if(moved)graphics.pose().popMatrix();}
    }
}
