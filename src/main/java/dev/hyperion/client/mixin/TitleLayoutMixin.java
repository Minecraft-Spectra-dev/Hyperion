package dev.hyperion.client.mixin;

import dev.hyperion.client.HomeMenu;
//#if MC>=26_01_00
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
//$$ import net.minecraft.client.gui.GuiGraphics;
//#endif
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
abstract class TitleLayoutMixin extends Screen {
    @Unique private HomeMenu hyperion$page;
    protected TitleLayoutMixin(Component title){super(title);}
    @Inject(method="init",at=@At("TAIL"))
    private void hyperion$attach(CallbackInfo ci){hyperion$page=HomeMenu.attach((TitleScreen)(Object)this);}
    //#if MC>=26_04_00
    @Inject(method="extractRenderState",at=@At("HEAD"),cancellable=true)
    private void hyperion$layout(GuiGraphicsExtractor g,CallbackInfo ci){
    //#elseif MC>=26_01_00
    //$$ @Inject(method="extractRenderState",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$layout(GuiGraphicsExtractor g,int mx,int my,float delta,CallbackInfo ci){
    //#else
    //$$ @Inject(method="render",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$layout(GuiGraphics g,int mx,int my,float delta,CallbackInfo ci){
    //#endif
        if(hyperion$page==null)return;
        //#if MC>=26_04_00
        extractPanorama(g);
        hyperion$page.render(g,g.mouseX(),g.mouseY(),g.deltaTracker().getGameTimeDeltaPartialTick(false),width,height);
        //#elseif MC>=26_01_00
        //$$ extractPanorama(g,delta);
        //$$ hyperion$page.render(g,mx,my,delta,width,height);
        //#elseif MC>=1_20_05
        //$$ renderPanorama(g,delta);
        //$$ hyperion$page.render(g,mx,my,delta,width,height);
        //#else
        //$$ dev.hyperion.client.ClassicBackground.panorama(g,this,delta);
        //$$ hyperion$page.render(g,mx,my,delta,width,height);
        //#endif
        ci.cancel();
    }
}
