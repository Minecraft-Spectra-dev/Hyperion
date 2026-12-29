package dev.hyperion.client.mixin.fabric;

import dev.hyperion.client.HudPlaces;
import net.minecraft.client.renderer.state.gui.*;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Everything on the HUD passes through here. If it moves, elements have no size and stay out of the editor. */
@Mixin(GuiRenderState.class)
abstract class HudMeasureMixin {
    @Inject(method="addItem",require=0,at=@At("HEAD"))
    private void hyperion$item(GuiItemRenderState state,CallbackInfo callback){HudPlaces.measure(state.bounds());}
    @Inject(method="addText",require=0,at=@At("HEAD"))
    private void hyperion$text(GuiTextRenderState state,CallbackInfo callback){HudPlaces.measure(state.bounds());}
    @Inject(method="addPicturesInPictureState",require=0,at=@At("HEAD"))
    private void hyperion$picture(PictureInPictureRenderState state,CallbackInfo callback){HudPlaces.measure(state.bounds());}
    @Inject(method="addGuiElement",require=0,at=@At("HEAD"))
    private void hyperion$element(GuiElementRenderState state,CallbackInfo callback){HudPlaces.measure(state.bounds());}
}
