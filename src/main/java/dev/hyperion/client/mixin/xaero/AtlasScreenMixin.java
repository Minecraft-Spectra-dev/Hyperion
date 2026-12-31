package dev.hyperion.client.mixin.xaero;

import dev.hyperion.client.WorldMapStyle;
import dev.hyperion.client.XaeroHud;
//#if MC>=26_04_00
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#elseif MC>=26_03_00
//$$ import com.mojang.renderpearl.api.pipeline.RenderPipeline;
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//#elseif MC>=26_01_00
//$$ import com.mojang.blaze3d.pipeline.RenderPipeline;
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//#elseif MC>=1_21_06
//$$ import com.mojang.blaze3d.pipeline.RenderPipeline;
//$$ import net.minecraft.client.gui.GuiGraphics;
//#else

//$$ import net.minecraft.client.gui.GuiGraphics;
//#endif
import net.minecraft.client.gui.components.Button;
//#if MC>=1_21_11
import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.resources.ResourceLocation;
//#endif
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="xaero.map.gui.GuiMap",remap=false)
abstract class AtlasScreenMixin implements WorldMapStyle.Controls {
    @Shadow private Button settingsButton;
    @Shadow private Button exportButton;
    @Shadow private Button waypointsButton;
    @Shadow private Button renderWaypointsButton;
    @Shadow private Button playersButton;
    @Shadow private Button radarButton;
    @Shadow private Button claimsButton;
    @Shadow private Button zoomInButton;
    @Shadow private Button zoomOutButton;
    @Shadow private Button keybindingsButton;
    @Shadow private Button caveModeButton;
    @Shadow private Button dimensionToggleButton;
    @Shadow private Button hopButton;
    @Shadow private Button attachedCameraButton;
    @Override public String hyperion$icon(Button b){
        if(b==settingsButton)return "mapGear";
        if(b==exportButton)return "mapExport";
        if(b==waypointsButton)return "mapMarker";
        if(b==renderWaypointsButton)return "flag";
        if(b==playersButton)return "mapPlayers";
        if(b==radarButton)return "radar";
        if(b==claimsButton)return "mapArea";
        if(b==zoomInButton)return "plus";
        if(b==zoomOutButton)return "minus";
        if(b==keybindingsButton)return "keyboard";
        if(b==caveModeButton)return "mapMode";
        if(b==dimensionToggleButton)return "mapRoute";
        if(b==hopButton)return "mapHop";
        if(b==attachedCameraButton)return "mapCamera";
        if(b.getClass().getName().equals("xaero.map.gui.GuiMapSwitchingButton"))return "layers";
        return null;
    }
    //#if MC>=26_04_00
    @Inject(method="extractRenderState",at=@At("HEAD"))
    private void hyperion$begin(GuiGraphicsExtractor g,CallbackInfo ci){
    //#elseif MC>=26_01_00
    //$$ @Inject(method="extractRenderState",at=@At("HEAD"))
    //$$ private void hyperion$begin(GuiGraphicsExtractor g,int mx,int my,float dt,CallbackInfo ci){
    //#else
    //$$ @Inject(method="method_25394",at=@At("HEAD"))
    //$$ private void hyperion$begin(GuiGraphics g,int mx,int my,float dt,CallbackInfo ci){
    //#endif
        WorldMapStyle.begin();
    }
    //#if MC>=26_04_00
    @Inject(method="extractRenderState",at=@At(value="INVOKE",target="Lxaero/lib/client/gui/ScreenBase;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private void hyperion$labels(GuiGraphicsExtractor g,CallbackInfo ci){
    //#elseif MC>=26_01_00
    //$$ @Inject(method="extractRenderState",at=@At(value="INVOKE",target="Lxaero/lib/client/gui/ScreenBase;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"))
    //$$ private void hyperion$labels(GuiGraphicsExtractor g,int mx,int my,float dt,CallbackInfo ci){
    //#elseif MC>=1_21_06
    //$$ @Inject(method="method_25394",at=@At(value="INVOKE",target="Lxaero/lib/client/gui/ScreenBase;method_25394(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    //$$ private void hyperion$labels(GuiGraphics g,int mx,int my,float dt,CallbackInfo ci){
    //#else
    //$$ @Inject(method="method_25394",at=@At(value="INVOKE",target="Lxaero/map/gui/ScreenBase;method_25394(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    //$$ private void hyperion$labels(GuiGraphics g,int mx,int my,float dt,CallbackInfo ci){
    //#endif
        WorldMapStyle.finish(g);
    }
    //#if MC>=26_04_00
    @Redirect(method="extractRenderState",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private void hyperion$compass(GuiGraphicsExtractor g,GuiPipeline pipeline,Identifier id,int x,int y,
                                  float u,float v,int w,int h,int tw,int th){
    //#elseif MC>=26_03_00
    //$$ @Redirect(method="extractRenderState",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    //$$ private void hyperion$compass(GuiGraphicsExtractor g,RenderPipeline pipeline,Identifier id,int x,int y,
                                  //$$ float u,float v,int w,int h,int tw,int th){
    //#elseif MC>=26_01_00
    //$$ @Redirect(method="extractRenderState",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    //$$ private void hyperion$compass(GuiGraphicsExtractor g,RenderPipeline pipeline,Identifier id,int x,int y,
                                  //$$ float u,float v,int w,int h,int tw,int th){
    //#elseif MC>=1_21_11
    //$$ @Redirect(method="method_25394",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    //$$ private void hyperion$compass(GuiGraphics g,RenderPipeline pipeline,Identifier id,int x,int y,
                                  //$$ float u,float v,int w,int h,int tw,int th){
    //#elseif MC>=1_21_06
    //$$ @Redirect(method="method_25394",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"))
    //$$ private void hyperion$compass(GuiGraphics g,RenderPipeline pipeline,ResourceLocation id,int x,int y,
                                  //$$ float u,float v,int w,int h,int tw,int th){
    //#else
    //$$ @Redirect(method="method_25394",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"))
    //$$ private void hyperion$compass(GuiGraphics g,ResourceLocation id,int x,int y,
                                  //$$ int u,int v,int w,int h){
    //#endif
        if(XaeroHud.atlas()&&w==32&&h==32)WorldMapStyle.compass(g,x+16,y+16);
        //#if MC>=1_21_06
        else g.blit(pipeline,id,x,y,u,v,w,h,tw,th);
        //#elseif MC>=1_21_02
        //$$ else g.blit(net.minecraft.client.renderer.RenderType::guiTextured,id,x,y,u,v,w,h,256,256);
        //#else
        //$$ else g.blit(id,x,y,u,v,w,h);
        //#endif
    }
}
