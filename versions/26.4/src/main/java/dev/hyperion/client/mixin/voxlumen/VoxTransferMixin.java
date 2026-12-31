package dev.hyperion.client.mixin.voxlumen;

import dev.hyperion.client.VoxLumen;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="dev.voxlumen.HyperionPanel",remap=false)
abstract class VoxTransferMixin {
    @Inject(method="notifyTransfer()V",at=@At("HEAD"),cancellable=true,require=0)
    private void hyperion$useInlineNotice(CallbackInfo ci){
        if(VoxLumen.showingTransfer())ci.cancel();
    }
}
