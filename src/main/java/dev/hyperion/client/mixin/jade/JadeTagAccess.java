package dev.hyperion.client.mixin.jade;

//#if MC>=1_21_11
import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.resources.ResourceLocation;
//#endif
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets="snownee.jade.api.ui.Element",remap=false)
public interface JadeTagAccess {
    //#if MC>=1_21_11
    @Accessor("tag") Identifier hyperion$jadeTag();
    //#else
    //$$ @Accessor("tag") ResourceLocation hyperion$jadeTag();
    //#endif
}
