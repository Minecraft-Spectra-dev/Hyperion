package dev.hyperion.client.mixin.xaero;

import dev.hyperion.client.WorldMapStyle;
//#if MC>=26_01_00
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
//$$ import net.minecraft.client.gui.GuiGraphics;
//#endif
import net.minecraft.client.gui.components.Button;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="xaero.map.gui.GuiTexturedButton",remap=false)
abstract class AtlasButtonMixin {
    @Shadow protected int textureX;
    @Shadow protected int textureY;
    //#if MC>=26_04_00
    @Inject(method="extractContents",at=@At("HEAD"),cancellable=true)
    private void hyperion$button(GuiGraphicsExtractor g,CallbackInfo ci){
    //#elseif MC>=26_01_00
    //$$ @Inject(method="extractContents",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$button(GuiGraphicsExtractor g,int mx,int my,float delta,CallbackInfo ci){
    //#else
    //$$ @Inject(method="method_48579",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$button(GuiGraphics g,int mx,int my,float delta,CallbackInfo ci){
    //#endif
        if(WorldMapStyle.button(g,(Button)(Object)this,textureX,textureY))ci.cancel();
    }
}
