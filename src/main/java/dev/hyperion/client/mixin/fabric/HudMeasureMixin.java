//#if MC>=1_21_06
package dev.hyperion.client.mixin.fabric;

import dev.hyperion.client.HudPlaces;
//#if MC>=26_01_00
import net.minecraft.client.renderer.state.gui.*;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
//#else
//$$ import net.minecraft.client.gui.render.state.*;
//$$ import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Everything on the HUD passes through here. If it moves, elements have no size and stay out of the editor. */
@Mixin(GuiRenderState.class)
abstract class HudMeasureMixin {
    //#if MC>=26_01_00
    @Inject(method="addItem",require=0,at=@At("HEAD"))
    //#else
    //$$ @Inject(method="submitItem",require=0,at=@At("HEAD"))
    //#endif
    private void hyperion$item(GuiItemRenderState state,CallbackInfo callback){HudPlaces.measure(state);}
    //#if MC>=26_01_00
    @Inject(method="addText",require=0,at=@At("HEAD"))
    //#else
    //$$ @Inject(method="submitText",require=0,at=@At("HEAD"))
    //#endif
    private void hyperion$text(GuiTextRenderState state,CallbackInfo callback){HudPlaces.measure(state);}
    //#if MC>=26_01_00
    @Inject(method="addPicturesInPictureState",require=0,at=@At("HEAD"))
    //#else
    //$$ @Inject(method="submitPicturesInPictureState",require=0,at=@At("HEAD"))
    //#endif
    private void hyperion$picture(PictureInPictureRenderState state,CallbackInfo callback){HudPlaces.picture();}
    //#if MC>=26_01_00
    @Inject(method="addGuiElement",require=0,at=@At("HEAD"))
    //#else
    //$$ @Inject(method="submitGuiElement",require=0,at=@At("HEAD"))
    //#endif
    private void hyperion$element(GuiElementRenderState state,CallbackInfo callback){HudPlaces.measure(state);}
}
//#endif
