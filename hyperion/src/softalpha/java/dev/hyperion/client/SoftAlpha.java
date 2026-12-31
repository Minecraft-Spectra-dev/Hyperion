package dev.hyperion.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;

/** Before 1.21.2 the textured vertex colour shader discards opacity below 10%. */
final class SoftAlpha {
    private static ShaderInstance panel;
    static void register(){
        CoreShaderRegistrationCallback.EVENT.register(context->context.register(
            ResourceLocation.fromNamespaceAndPath("hyperion","soft_alpha"),
            DefaultVertexFormat.POSITION_TEX_COLOR,shader->panel=shader));
    }
    static ShaderInstance shader(){
        return panel==null?GameRenderer.getPositionTexColorShader():panel;
    }
    private SoftAlpha(){}
}
