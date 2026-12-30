package dev.hyperion.api;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A value owned by the game or by another mod and edited in the panel. Hyperion keeps no copy:
 * it reads through {@code reader}, writes through {@code writer} and then asks the owner to save.
 * Everything runs on the client thread and {@code reader} runs every frame, so it must not touch the disk.
 *
 * @param id lower-case letters, digits, dot, underscore and dash; unique within the mod
 * @param initial restored by a right click
 * @param saver stores the owner's configuration after a change
 */
public record HyperionSetting<T>(String id,String title,String description,int min,int max,T initial,
        Supplier<T> reader,Consumer<T> writer,Function<T,String> format,Saver saver){
    @FunctionalInterface public interface Saver { void save() throws IOException; }

    public HyperionSetting {
        if(!id.matches("[a-z0-9_.-]+"))throw new IllegalArgumentException("Invalid setting id: "+id);
        Objects.requireNonNull(title);Objects.requireNonNull(description);
        Objects.requireNonNull(reader);Objects.requireNonNull(writer);Objects.requireNonNull(saver);
        if(initial instanceof Integer n){
            if(min>=max||n<min||n>max)throw new IllegalArgumentException("Invalid range: "+id);
            Objects.requireNonNull(format);
        }else if(!(initial instanceof Boolean))throw new IllegalArgumentException("Unsupported type: "+id);
    }
    public static HyperionSetting<Boolean> toggle(String id,String title,String description,boolean initial,
            Supplier<Boolean> reader,Consumer<Boolean> writer,Saver saver){
        return new HyperionSetting<>(id,title,description,0,0,initial,reader,writer,null,saver);
    }
    /** Whole numbers from min to max, both included. */
    public static HyperionSetting<Integer> slider(String id,String title,String description,int min,int max,int initial,
            Supplier<Integer> reader,Consumer<Integer> writer,Function<Integer,String> format,Saver saver){
        return new HyperionSetting<>(id,title,description,min,max,initial,reader,writer,format,saver);
    }
    /** One of at least two values, shown as a slider with one step per value and stored here as its index. */
    public static <V> HyperionSetting<Integer> choice(String id,String title,String description,List<V> values,V initial,
            Supplier<V> reader,Consumer<V> writer,Function<V,String> format,Saver saver){
        var list=List.copyOf(values);
        return slider(id,title,description,0,list.size()-1,list.indexOf(initial),()->{
            V now=reader.get();
            int index=list.indexOf(now);
            if(index<0)throw new IllegalStateException("Unlisted value of "+id+": "+now);
            return index;
        },n->writer.accept(list.get(n)),n->format.apply(list.get(n)),saver);
    }
}
