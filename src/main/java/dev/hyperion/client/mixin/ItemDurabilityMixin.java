package dev.hyperion.client.mixin;

import dev.hyperion.client.Durability;
import net.minecraft.client.gui.Font;
//#if MC>=26_01_00
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
//$$ import net.minecraft.client.gui.GuiGraphics;
//#endif
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//#if MC>=26_01_00
@Mixin(GuiGraphicsExtractor.class)
//#else
//$$ @Mixin(GuiGraphics.class)
//#endif
abstract class ItemDurabilityMixin {
    //#if MC>=26_01_00
    @Inject(method="itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",at=@At("TAIL"))
    //#else
    //$$ @Inject(method="renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",at=@At("TAIL"))
    //#endif
    private void hyperion$remaining(Font font,ItemStack stack,int x,int y,String count,CallbackInfo callback){
        if(count==null&&stack.getCount()==1&&stack.isDamageableItem())
            //#if MC>=26_01_00
            Durability.render((GuiGraphicsExtractor)(Object)this,font,stack,x,y);
            //#else
            //$$ Durability.render((GuiGraphics)(Object)this,font,stack,x,y);
            //#endif
    }
}
