package dev.hyperion.client.mixin;

import dev.hyperion.client.Tooltips;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.inventory.tooltip.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.List;

@Mixin(GuiGraphics.class)
abstract class TooltipMixin {
    @Inject(method="renderTooltipInternal",at=@At("HEAD"),cancellable=true)
    private void hyperion$tip(Font font,List<ClientTooltipComponent> lines,int x,int y,ClientTooltipPositioner at,CallbackInfo ci){
        GuiGraphics g=(GuiGraphics)(Object)this;
        g.flush();
        g.pose().pushPose();
        try{
            g.pose().translate(0,0,400);
            if(Tooltips.draw(g,font,lines,x,y,at,lines.size()>1?1:0))ci.cancel();
            g.flush();
        }finally{g.pose().popPose();}
    }
}
