package dev.hyperion.client.mixin;

import dev.hyperion.client.Tooltips;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.inventory.tooltip.*;
//#if MC>=26_01_00
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
//#elseif MC>=1_21_11
//$$ import net.minecraft.resources.Identifier;
//$$ import net.minecraft.client.gui.render.state.GuiRenderState;
//#elseif MC>=1_21_06
//$$ import net.minecraft.resources.ResourceLocation;
//$$ import net.minecraft.client.gui.render.state.GuiRenderState;
//#endif
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.List;

//#if MC>=26_01_00
@Mixin(GuiGraphicsExtractor.class)
//#else
//$$ @Mixin(GuiGraphics.class)
//#endif
abstract class TooltipMixin {
    //#if MC>=26_04_00
    @Shadow @Final private GuiRenderState guiRenderState;
    @Inject(method="tooltip",at=@At("HEAD"),cancellable=true)
    private void hyperion$tip(Font font,List<ClientTooltipComponent> lines,int x,int y,ClientTooltipPositioner at,
                              Identifier style,int title,CallbackInfo ci){
        if(Tooltips.draw((GuiGraphicsExtractor)(Object)this,guiRenderState,font,lines,x,y,at,title))ci.cancel();
    //#elseif MC>=26_03_00
    //$$ @Shadow @Final private GuiRenderState guiRenderState;
    //$$ @Inject(method="tooltip",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$tip(Font font,List<ClientTooltipComponent> lines,int x,int y,ClientTooltipPositioner at,
                              //$$ Identifier style,boolean title,CallbackInfo ci){
        //$$ if(Tooltips.draw((GuiGraphicsExtractor)(Object)this,guiRenderState,font,lines,x,y,at,title?1:0))ci.cancel();
    //#elseif MC>=26_01_00
    //$$ @Shadow @Final private GuiRenderState guiRenderState;
    //$$ @Inject(method="tooltip",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$tip(Font font,List<ClientTooltipComponent> lines,int x,int y,ClientTooltipPositioner at,
                              //$$ Identifier style,CallbackInfo ci){
        //$$ if(Tooltips.draw((GuiGraphicsExtractor)(Object)this,guiRenderState,font,lines,x,y,at,lines.size()>1?1:0))ci.cancel();
    //#elseif MC>=1_21_11
    //$$ @Shadow @Final private GuiRenderState guiRenderState;
    //$$ @Inject(method="renderTooltip",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$tip(Font font,List<ClientTooltipComponent> lines,int x,int y,ClientTooltipPositioner at,
                              //$$ Identifier style,CallbackInfo ci){
        //$$ if(Tooltips.draw((GuiGraphics)(Object)this,guiRenderState,font,lines,x,y,at,lines.size()>1?1:0))ci.cancel();
    //#elseif MC>=1_21_06
    //$$ @Shadow @Final private GuiRenderState guiRenderState;
    //$$ @Inject(method="renderTooltip",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$tip(Font font,List<ClientTooltipComponent> lines,int x,int y,ClientTooltipPositioner at,
                              //$$ ResourceLocation style,CallbackInfo ci){
        //$$ if(Tooltips.draw((GuiGraphics)(Object)this,guiRenderState,font,lines,x,y,at,lines.size()>1?1:0))ci.cancel();
    //#elseif MC>=1_21_02
    //$$ @Inject(method="renderTooltipInternal",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$tip(Font font,List<ClientTooltipComponent> lines,int x,int y,ClientTooltipPositioner at,net.minecraft.resources.ResourceLocation style,CallbackInfo ci){
        //$$ GuiGraphics g=(GuiGraphics)(Object)this;
        //$$ g.flush();
        //$$ g.pose().pushPose();
        //$$ try{
            //$$ g.pose().translate(0,0,400);
            //$$ if(Tooltips.draw(g,font,lines,x,y,at,lines.size()>1?1:0))ci.cancel();
            //$$ g.flush();
        //$$ }finally{g.pose().popPose();}
    //#else
    //$$ @Inject(method="renderTooltipInternal",at=@At("HEAD"),cancellable=true)
    //$$ private void hyperion$tip(Font font,List<ClientTooltipComponent> lines,int x,int y,ClientTooltipPositioner at,CallbackInfo ci){
        //$$ GuiGraphics g=(GuiGraphics)(Object)this;
        //$$ g.flush();
        //$$ g.pose().pushPose();
        //$$ try{
            //$$ g.pose().translate(0,0,400);
            //$$ if(Tooltips.draw(g,font,lines,x,y,at,lines.size()>1?1:0))ci.cancel();
            //$$ g.flush();
        //$$ }finally{g.pose().popPose();}
    //#endif
    }
}
