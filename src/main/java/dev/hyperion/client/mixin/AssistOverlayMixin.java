package dev.hyperion.client.mixin;

import dev.hyperion.client.GameAssist;
import net.minecraft.client.gui.*;
//#if MC>=1_21_11
import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.resources.ResourceLocation;
//#endif
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Powder snow and overlays that servers or packs give to other items share this method and stay visible. */
//#if MC>=26_02_00
@Mixin(Hud.class)
//#else
//$$ @Mixin(Gui.class)
//#endif
abstract class AssistOverlayMixin {
    //#if MC>=26_01_00
    @Unique private static final Identifier hyperion$pumpkin=Identifier.withDefaultNamespace("textures/misc/pumpkinblur.png");
    @Inject(method="extractTextureOverlay",at=@At("HEAD"),cancellable=true)
    private void hyperion$pumpkin(GuiGraphicsExtractor graphics,Identifier texture,float alpha,CallbackInfo callback){
    //#elseif MC>=1_21_11
    //$$ @Unique private static final Identifier hyperion$pumpkin=Identifier.withDefaultNamespace("textures/misc/pumpkinblur.png");
    //$$ @Inject(method="renderTextureOverlay",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$pumpkin(GuiGraphics graphics,Identifier texture,float alpha,CallbackInfo callback){
    //#elseif MC>=1_21_00
    //$$ @Unique private static final ResourceLocation hyperion$pumpkin=ResourceLocation.withDefaultNamespace("textures/misc/pumpkinblur.png");
    //$$ @Inject(method="renderTextureOverlay",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$pumpkin(GuiGraphics graphics,ResourceLocation texture,float alpha,CallbackInfo callback){
    //#else
    //$$ @Unique private static final ResourceLocation hyperion$pumpkin=new ResourceLocation("textures/misc/pumpkinblur.png");
    //$$ @Inject(method="renderTextureOverlay",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$pumpkin(GuiGraphics graphics,ResourceLocation texture,float alpha,CallbackInfo callback){
    //#endif
        if(hyperion$pumpkin.equals(texture)&&GameAssist.enabled("no_pumpkin"))callback.cancel();
    }
}
