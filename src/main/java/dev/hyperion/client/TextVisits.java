package dev.hyperion.client;

import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import java.util.Optional;

public interface TextVisits extends FormattedText {
    String text();
    Style style();
    static <T> Optional<T> styled(FormattedText text,StyledContentConsumer<T> consumer,Style base){
        //#if MC>=26_04_00
        return text.visit(consumer,null,base);
        //#else
        //$$ return text.visit(consumer,base);
        //#endif
    }
    //#if MC>=26_04_00
    @Override default <T> Optional<T> visitUnbounded(ContentConsumer<T> consumer){
    //#else
    //$$ @Override default <T> Optional<T> visit(ContentConsumer<T> consumer){
    //#endif
        return consumer.accept(text());
    }
    //#if MC>=26_04_00
    @Override default <T> Optional<T> visitUnbounded(StyledContentConsumer<T> consumer,Style base){
    //#else
    //$$ @Override default <T> Optional<T> visit(StyledContentConsumer<T> consumer,Style base){
    //#endif
        return consumer.accept(style().applyTo(base),text());
    }
}
