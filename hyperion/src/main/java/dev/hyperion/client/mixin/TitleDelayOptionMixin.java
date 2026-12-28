package dev.hyperion.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.hyperion.client.TitleDelay;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

/** Loading and saving both pass every option through here. Send ours along with the first text option. */
@Mixin(Options.class)
abstract class TitleDelayOptionMixin {
    @WrapOperation(method="processOptions",at=@At(value="INVOKE",ordinal=0,
        target="Lnet/minecraft/client/Options$FieldAccess;process(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"))
    private String hyperion$delay(@Coerce Object access,String key,String value,Operation<String> original){
        TitleDelay.text(original.call(access,TitleDelay.KEY,TitleDelay.text()));
        return original.call(access,key,value);
    }
}
