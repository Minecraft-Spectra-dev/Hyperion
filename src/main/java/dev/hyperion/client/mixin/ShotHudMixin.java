//#if MC>=26_02_00
package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.hyperion.client.ShotPrivacy;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Hud.class)
abstract class ShotHudMixin {
    @ModifyReturnValue(method="isHidden",at=@At("RETURN"))
    private boolean hyperion$shot(boolean hidden){return hidden||ShotPrivacy.hidesHud();}
}
//#endif
