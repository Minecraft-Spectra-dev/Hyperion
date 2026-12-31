package dev.hyperion.client.mixin;

import dev.hyperion.client.GameText;
import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(Font.class)
abstract class TextShadowMixin {
    @ModifyVariable(method="drawInternal",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private boolean hyperion$shadow(boolean shadow){return shadow&&GameText.shadows();}
}
