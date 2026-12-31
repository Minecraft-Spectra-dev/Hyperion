//#if MC>=1_20_02
package dev.hyperion.client.mixin;

//#if MC>=1_21_09
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
//#else
//$$ import net.minecraft.client.gui.components.DebugScreenOverlay;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//#if MC>=1_21_09
@Mixin(DebugScreenEntryList.class)
//#else
//$$ @Mixin(DebugScreenOverlay.class)
//#endif
public interface DebugListAccess {
    //#if MC>=1_21_11
    @Accessor("isOverlayVisible") void hyperion$visible(boolean visible);
    //#elseif MC>=1_21_09
    //$$ @Accessor("isF3Visible") void hyperion$visible(boolean visible);
    //#else
    //$$ @Accessor("renderDebug") void hyperion$visible(boolean visible);
    //#endif
}
//#endif
