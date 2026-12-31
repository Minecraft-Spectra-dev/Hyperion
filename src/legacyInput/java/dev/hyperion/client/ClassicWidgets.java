//#if MC<1_20_03
package dev.hyperion.client;

import dev.hyperion.client.mixin.WidgetHeight;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;

final class ClassicWidgets {
    static void bounds(AbstractWidget widget,int width,int height,int x,int y){
        widget.setWidth(width);
        ((WidgetHeight)widget).hyperion$height(height);
        widget.setX(x);
        widget.setY(y);
    }
    static void cursor(EditBox field,int position,boolean extend){
        field.setCursorPosition(position);
        if(!extend)field.setHighlightPos(field.getCursorPosition());
    }
    private ClassicWidgets(){}
}
//#endif
