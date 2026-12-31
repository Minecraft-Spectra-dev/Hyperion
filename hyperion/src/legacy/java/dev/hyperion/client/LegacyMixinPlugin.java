package dev.hyperion.client;

import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.*;

public final class LegacyMixinPlugin implements IMixinConfigPlugin {
    private static final Set<String> TEXT=Set.of("GameFontMixin","TextShadowMixin","GlyphFilterMixin",
        "MatrixTextMixin","BuilderAccess","ShapeMixin","LanguageOrderMixin","MeasureMixin");
    private boolean external;
    @Override public void onLoad(String pkg){external=FabricLoader.getInstance().isModLoaded("modernui");}
    @Override public boolean shouldApplyMixin(String target,String name){
        return !external||!TEXT.contains(name.substring(name.lastIndexOf('.')+1));
    }
    @Override public List<String> getMixins(){return List.of();}
    @Override public String getRefMapperConfig(){return null;}
    @Override public void acceptTargets(Set<String> own,Set<String> others){}
    @Override public void preApply(String target,ClassNode node,String mixin,IMixinInfo info){}
    @Override public void postApply(String target,ClassNode node,String mixin,IMixinInfo info){}
}
