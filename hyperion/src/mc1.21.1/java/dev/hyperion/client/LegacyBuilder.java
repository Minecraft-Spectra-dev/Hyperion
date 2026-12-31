package dev.hyperion.client;

import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.network.chat.Style;

public interface LegacyBuilder {
    boolean hyperion$accept(int index,Style style,BakedGlyph glyph);
}
