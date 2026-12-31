package dev.hyperion.api;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * Fabric client entrypoint "hyperion:hud". Describes an element that the mod adds to Fabric's {@code HudElementRegistry},
 * so that the layout editor can show it before it has been drawn in the game. Moving and scaling need nothing from the mod.
 * Once the element has been drawn, its real size and look are used instead. All sizes are GUI pixels, and everything
 * runs on the render thread while the editor is open, possibly every frame.
 */
public interface HyperionHud {
    /** The identifier the element is registered with. */
    Identifier id();
    String title();
    int width();
    int height();
    /** Where the element is by default. */
    int x(int screenWidth);
    int y(int screenHeight);
    /** Draws an example from 0, 0 to the size above. Use fixed values: there may be nothing real to show,
     *  and the example is also shown in privacy mode. */
    void preview(GuiGraphicsExtractor graphics);
}
