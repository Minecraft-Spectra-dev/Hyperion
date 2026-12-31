package dev.hyperion.client.mixin.voxlumen;

import dev.hyperion.client.VoxLibraryDock;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="dev.voxlumen.LibraryDownloadScreen",remap=false)
abstract class VoxLibraryMixin {
    @Unique private VoxLibraryDock hyperion$dock;
    @Inject(method="init()V",at=@At("TAIL"),require=0)
    private void hyperion$connect(CallbackInfo ci){
        hyperion$dock=VoxLibraryDock.attach((Screen)(Object)this);
    }
    @Inject(method="update(Z)V",at=@At("RETURN"),require=0)
    private void hyperion$layout(boolean force,CallbackInfo ci){
        if(hyperion$dock!=null&&!hyperion$dock.update(force))hyperion$dock=null;
    }
    @Inject(method="extractBackground",at=@At("HEAD"),cancellable=true,require=0)
    private void hyperion$background(GuiGraphicsExtractor graphics,CallbackInfo ci){
        if(hyperion$dock!=null){
            hyperion$dock.background(graphics);
            ci.cancel();
        }
    }
    @Inject(method="extractRenderState",at=@At("HEAD"),cancellable=true,require=0)
    private void hyperion$draw(GuiGraphicsExtractor graphics,CallbackInfo ci){
        if(hyperion$dock!=null){
            hyperion$dock.draw(graphics);
            ci.cancel();
        }
    }
}
