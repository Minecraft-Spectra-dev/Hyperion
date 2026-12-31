package dev.hyperion.client;

//#if MC>=26_04_00
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
//#elseif MC>=26_03_00
//$$ import com.mojang.renderpearl.api.pipeline.RenderPipeline;
//$$ import net.minecraft.client.renderer.RenderPipelines;
//$$ import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
//#elseif MC>=26_01_00
//$$ import com.mojang.blaze3d.pipeline.RenderPipeline;
//$$ import net.minecraft.client.renderer.RenderPipelines;
//$$ import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
//#else
//$$ import com.mojang.blaze3d.pipeline.RenderPipeline;
//$$ import net.minecraft.client.renderer.RenderPipelines;
//$$ import net.minecraft.client.gui.render.state.GuiElementRenderState;
//#endif

final class GuiDraw {
    //#if MC>=26_04_00
    static final GuiPipeline TEXTURED=GuiPipeline.TEXTURED;
    //#else
    //$$ static final RenderPipeline TEXTURED=RenderPipelines.GUI_TEXTURED;
    //#endif
    interface Solid extends GuiElementRenderState {
        //#if MC>=26_04_00
        @Override default GuiPipeline pipeline(){return GuiPipeline.DEFAULT;}
        //#else
        //$$ @Override default RenderPipeline pipeline(){return RenderPipelines.GUI;}
        //#endif
    }
    interface Image extends GuiElementRenderState {
        //#if MC>=26_04_00
        @Override default GuiPipeline pipeline(){return TEXTURED;}
        //#else
        //$$ @Override default RenderPipeline pipeline(){return TEXTURED;}
        //#endif
    }
    interface Premultiplied extends GuiElementRenderState {
        //#if MC>=26_04_00
        @Override default GuiPipeline pipeline(){return GuiPipeline.TEXTURED_PREMULTIPLIED_ALPHA;}
        //#else
        //$$ @Override default RenderPipeline pipeline(){return RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA;}
        //#endif
    }
}
