package dev.hyperion.client.mixin.xaero;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.hyperion.client.MapFrame;
import dev.hyperion.client.XaeroHud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets="xaero.hud.minimap.info.render.InfoDisplayRenderer",remap=false)
abstract class MiniTextMixin {
    @WrapOperation(method="render",at=@At(value="INVOKE",target="Lxaero/hud/render/util/RenderBufferUtil;addColoredRect(Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/vertex/VertexConsumer;FFIII)V"))
    private void hyperion$clear(Matrix4f pose,VertexConsumer buffer,float x,float y,int w,int h,int color,Operation<Void> original){
        if(!XaeroHud.mini())original.call(pose,buffer,x,y,w,h,color);
    }
    @WrapOperation(method="render",at=@At(value="INVOKE",target="Lxaero/common/misc/Misc;drawNormalText(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/network/chat/Component;FFIZLnet/minecraft/client/renderer/MultiBufferSource$BufferSource;)V"))
    private void hyperion$text(PoseStack pose,Component label,float x,float y,int color,boolean shadow,
            MultiBufferSource.BufferSource buffers,Operation<Void> original,@Local(argsOnly=true) GuiGraphics g){
        if(XaeroHud.mini())MapFrame.info(g,Minecraft.getInstance().font,label,Math.round(x),Math.round(y),color);
        else original.call(pose,label,x,y,color,shadow,buffers);
    }
}
