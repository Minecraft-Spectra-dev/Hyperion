package dev.hyperion.client.mixin;

import com.mojang.blaze3d.font.GlyphInfo;
import dev.hyperion.client.LegacyBuilder;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSink;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

// Feed shaped glyphs through vanilla's color, decoration, alpha and pen handling.
//#if MC>=1_21_06
@Mixin(targets="net.minecraft.client.gui.Font$PreparedTextBuilder")
//#else
//$$ @Mixin(targets="net.minecraft.client.gui.Font$StringRenderOutput")
//#endif
abstract class GameFontMixin implements LegacyBuilder {
    @Unique private BakedGlyph hyperion$ready;
    @Override public boolean hyperion$accept(int index,Style style,BakedGlyph glyph){
        hyperion$ready=glyph;
        try{
            return ((FormattedCharSink)(Object)this).accept(index,style.withItalic(false).withBold(false),32);
        }finally{hyperion$ready=null;}
    }
    @Redirect(method="accept",at=@At(value="INVOKE",
        target="Lnet/minecraft/client/gui/font/FontSet;getGlyphInfo(IZ)Lcom/mojang/blaze3d/font/GlyphInfo;"))
    private GlyphInfo hyperion$info(FontSet set,int code,boolean filtered){
        return hyperion$ready instanceof GlyphInfo info?info:set.getGlyphInfo(code,filtered);
    }
    @Redirect(method="accept",at=@At(value="INVOKE",
        target="Lnet/minecraft/client/gui/font/FontSet;getGlyph(I)Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;"))
    private BakedGlyph hyperion$glyph(FontSet set,int code){
        //#if MC>=1_21_06
        return hyperion$ready==null?set.getGlyph(code):hyperion$ready.textureView()==null?net.minecraft.client.gui.font.glyphs.EmptyGlyph.INSTANCE:hyperion$ready;
        //#else
        //$$ return hyperion$ready!=null?hyperion$ready:set.getGlyph(code);
        //#endif
    }
}
