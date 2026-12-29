package dev.hyperion.client.mixin;

import dev.hyperion.client.GameAssist;
import net.minecraft.client.gui.*;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Powder snow and overlays that servers or packs give to other items share this method and stay visible. */
@Mixin(Hud.class)
abstract class AssistOverlayMixin {
    @Unique private static final Identifier hyperion$pumpkin=Identifier.withDefaultNamespace("textures/misc/pumpkinblur.png");
    @Inject(method="extractTextureOverlay",at=@At("HEAD"),cancellable=true)
    private void hyperion$pumpkin(GuiGraphicsExtractor graphics,Identifier texture,float alpha,CallbackInfo callback){
        if(hyperion$pumpkin.equals(texture)&&GameAssist.enabled("no_pumpkin"))callback.cancel();
    }
}
