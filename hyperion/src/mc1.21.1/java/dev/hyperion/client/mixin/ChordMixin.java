package dev.hyperion.client.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.hyperion.client.Chords;
import dev.hyperion.client.ItemAssist;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import java.util.Map;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(KeyMapping.class)
abstract class ChordMixin {
    @Shadow @Final private static Map<String,KeyMapping> ALL;
    @Shadow private int clickCount;
    @Shadow private InputConstants.Key key;
    // 1.21.1 normally dispatches to a single mapping. Only take over keys with variants.
    @Unique private static boolean hyperion$dispatch(InputConstants.Key input,Consumer<KeyMapping> action){
        if(!Chords.hasVariants(input))return false;
        for(var mapping:ALL.values()){
            var entry=(ChordMixin)(Object)mapping;
            if(entry.key.equals(input))action.accept(mapping);
        }
        return true;
    }
    @Inject(method="click",at=@At("HEAD"),cancellable=true)
    private static void hyperion$click(InputConstants.Key input,CallbackInfo ci){
        if(hyperion$dispatch(input,k->{
            if(Chords.accepts(k,-1))((ChordMixin)(Object)k).clickCount++;
        }))ci.cancel();
    }
    @Inject(method="set",at=@At("HEAD"),cancellable=true)
    private static void hyperion$set(InputConstants.Key input,boolean down,CallbackInfo ci){
        if(hyperion$dispatch(input,k->k.setDown(down&&Chords.accepts(k,-1))))ci.cancel();
    }
    @Inject(method="setDown",at=@At("HEAD"),cancellable=true)
    private void hyperion$restore(boolean down,CallbackInfo ci){
        if(!down)ItemAssist.release((KeyMapping)(Object)this);
        if(down&&!Chords.accepts((KeyMapping)(Object)this,-1))ci.cancel();
    }
    @Inject(method="matches(II)Z",at=@At("RETURN"),cancellable=true)
    private void hyperion$key(int code,int scan,CallbackInfoReturnable<Boolean> cir){
        if(cir.getReturnValueZ()&&!Chords.accepts((KeyMapping)(Object)this,-1))cir.setReturnValue(false);
    }
    @Inject(method="matchesMouse",at=@At("RETURN"),cancellable=true)
    private void hyperion$mouse(int button,CallbackInfoReturnable<Boolean> cir){
        if(cir.getReturnValueZ()&&!Chords.accepts((KeyMapping)(Object)this,-1))cir.setReturnValue(false);
    }
    @Inject(method="getTranslatedKeyMessage",at=@At("RETURN"),cancellable=true)
    private void hyperion$label(CallbackInfoReturnable<Component> cir){
        int mask=Chords.required((KeyMapping)(Object)this);
        if(mask!=0)cir.setReturnValue(Component.literal(Chords.prefix(mask)).append(cir.getReturnValue()));
    }
    @Inject(method="same",at=@At("RETURN"),cancellable=true)
    private void hyperion$conflict(KeyMapping other,CallbackInfoReturnable<Boolean> cir){
        if(cir.getReturnValueZ()&&Chords.required((KeyMapping)(Object)this)!=Chords.required(other))cir.setReturnValue(false);
    }
    @Inject(method="isDefault",at=@At("HEAD"),cancellable=true)
    private void hyperion$changed(CallbackInfoReturnable<Boolean> cir){
        if(Chords.required((KeyMapping)(Object)this)!=0)cir.setReturnValue(false);
    }
    @Inject(method="setKey",at=@At("HEAD"))
    private void hyperion$clear(InputConstants.Key binding,CallbackInfo ci){Chords.clear((KeyMapping)(Object)this);}
}
