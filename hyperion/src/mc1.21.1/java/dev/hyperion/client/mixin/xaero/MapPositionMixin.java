package dev.hyperion.client.mixin.xaero;

import dev.hyperion.client.MapFrame;
import dev.hyperion.client.XaeroHud;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="xaero.common.minimap.render.MinimapRenderer",remap=false)
abstract class MapPositionMixin {
    // Reset the bounds before Xaero compiles this frame's label rows.
    @Inject(method="renderMinimap",at=@At("HEAD"),require=0)
    private void hyperion$bounds(@Coerce Object session,GuiGraphics graphics,@Coerce Object minimap,
            int x,int y,int width,int height,double scale,int size,float tick,@Coerce Object buffers,CallbackInfo ci){
        XaeroHud.position(x,y,width,height,size,(float)(1/scale));
    }
    @Inject(method="renderMinimap",at=@At("RETURN"),require=0)
    private void hyperion$frame(@Coerce Object session,GuiGraphics graphics,@Coerce Object minimap,
            int x,int y,int width,int height,double scale,int size,float tick,@Coerce Object buffers,CallbackInfo ci){
        MapFrame.frame(graphics,x,y,size,(float)(1/scale));
    }
}
