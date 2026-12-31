package dev.hyperion.client.mixin;

//#if MC>=1_21_09
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//#endif
import com.mojang.blaze3d.platform.InputConstants;
import dev.hyperion.client.Chords;
import dev.hyperion.client.ItemAssist;
import net.minecraft.client.KeyMapping;
//#if MC>=1_21_09
import net.minecraft.client.input.*;
//#else
//$$ import org.spongepowered.asm.mixin.Shadow;
//$$ import org.spongepowered.asm.mixin.Final;
//$$ import java.util.Map;
//#endif
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(KeyMapping.class)
abstract class ChordMixin {
    //#if MC>=1_21_09
    @Unique private static final String EACH="Lnet/minecraft/client/KeyMapping;forAllKeyMappings("
        +"Lcom/mojang/blaze3d/platform/InputConstants$Key;Ljava/util/function/Consumer;)V";
    // The loop over all mappings has a name of its own, unlike the bodies the compiler generates for it.
    @WrapOperation(method="click",at=@At(value="INVOKE",target=EACH))
    private static void hyperion$click(InputConstants.Key input,Consumer<KeyMapping> action,Operation<Void> original){
        Consumer<KeyMapping> filtered=key->{if(Chords.accepts(key,-1))action.accept(key);};
        original.call(input,filtered);
    //#else
    //$$ @Shadow @Final private static Map<String,KeyMapping> ALL;
    //$$ @Shadow private int clickCount;
    //$$ @Shadow private InputConstants.Key key;
    //$$ // 1.21.1 normally dispatches to a single mapping. Only take over keys with variants.
    //$$ @Unique private static boolean hyperion$dispatch(InputConstants.Key input,Consumer<KeyMapping> action){
        //$$ if(!Chords.hasVariants(input))return false;
        //$$ for(var mapping:ALL.values()){
            //$$ var entry=(ChordMixin)(Object)mapping;
            //$$ if(entry.key.equals(input))action.accept(mapping);
        //$$ }
        //$$ return true;
    //#endif
    }
    //#if MC>=1_21_09
    @WrapOperation(method="set",at=@At(value="INVOKE",target=EACH))
    private static void hyperion$press(InputConstants.Key input,Consumer<KeyMapping> action,Operation<Void> original,
                                       InputConstants.Key pressed,boolean down){
        Consumer<KeyMapping> filtered=key->{if(!down||Chords.accepts(key,-1))action.accept(key);};
        original.call(input,filtered);
    //#else
    //$$ @Inject(method="click",at=@At("HEAD"),cancellable=true)
    //$$ private static void hyperion$click(InputConstants.Key input,CallbackInfo ci){
        //$$ if(hyperion$dispatch(input,k->{
            //$$ if(Chords.accepts(k,-1))((ChordMixin)(Object)k).clickCount++;
        //$$ }))ci.cancel();
    //$$ }
    //$$ @Inject(method="set",at=@At("HEAD"),cancellable=true)
    //$$ private static void hyperion$set(InputConstants.Key input,boolean down,CallbackInfo ci){
        //$$ if(hyperion$dispatch(input,k->k.setDown(down&&Chords.accepts(k,-1))))ci.cancel();
    //#endif
    }
    @Inject(method="setDown",at=@At("HEAD"),cancellable=true)
    private void hyperion$restore(boolean down,CallbackInfo ci){
        if(!down)ItemAssist.release((KeyMapping)(Object)this);
        if(down&&!Chords.accepts((KeyMapping)(Object)this,-1))ci.cancel();
    }
    //#if MC>=1_21_09
    @Inject(method="matches(Lnet/minecraft/client/input/KeyEvent;)Z",at=@At("RETURN"),cancellable=true)
    private void hyperion$key(KeyEvent e,CallbackInfoReturnable<Boolean> cir){
        if(cir.getReturnValueZ()&&!Chords.accepts((KeyMapping)(Object)this,e.modifiers()))cir.setReturnValue(false);
    //#else
    //$$ @Inject(method="matches(II)Z",at=@At("RETURN"),cancellable=true)
    //$$ private void hyperion$key(int code,int scan,CallbackInfoReturnable<Boolean> cir){
        //$$ if(cir.getReturnValueZ()&&!Chords.accepts((KeyMapping)(Object)this,-1))cir.setReturnValue(false);
    //#endif
    }
    @Inject(method="matchesMouse",at=@At("RETURN"),cancellable=true)
    //#if MC>=1_21_09
    private void hyperion$mouse(MouseButtonEvent e,CallbackInfoReturnable<Boolean> cir){
        if(cir.getReturnValueZ()&&!Chords.accepts((KeyMapping)(Object)this,e.modifiers()))cir.setReturnValue(false);
    //#else
    //$$ private void hyperion$mouse(int button,CallbackInfoReturnable<Boolean> cir){
        //$$ if(cir.getReturnValueZ()&&!Chords.accepts((KeyMapping)(Object)this,-1))cir.setReturnValue(false);
    //#endif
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
