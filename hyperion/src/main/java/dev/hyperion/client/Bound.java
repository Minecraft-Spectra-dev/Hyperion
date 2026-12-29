package dev.hyperion.client;

import dev.hyperion.api.HyperionSetting;
import java.io.IOException;

/** A panel card whose value lives in options.txt or in the configuration of another mod. */
final class Bound<T> {
    final String icon;
    final int accent;
    private final HyperionSetting<T> setting;
    private T last;
    private boolean failed;
    Bound(HyperionSetting<T> setting,String icon,int accent){
        this.setting=setting;this.icon=icon;this.accent=accent;
        last=setting.initial();
    }
    /** Read on every frame. A failing owner is reported once and must not take the panel down. */
    T get(){
        try{
            T now=setting.reader().get();
            if(now==null)throw new IllegalStateException("No value: "+setting.id());
            last=now;
        }catch(RuntimeException|LinkageError e){
            if(!failed)HyperionClient.report(e);
            failed=true;
        }
        return last;
    }
    T initial(){return setting.initial();}
    @SuppressWarnings("unchecked") private T cast(Object value){return (T)setting.initial().getClass().cast(value);}
    String text(Object value){
        try{
            String text=setting.format().apply(cast(value));
            if(text!=null)return text;
        }catch(RuntimeException|LinkageError e){
            if(!failed)HyperionClient.report(e);
            failed=true;
        }
        return value.toString();
    }
    void set(Object value)throws IOException{
        T next=cast(value);
        if(next.equals(get()))return;
        setting.writer().accept(next);
        setting.saver().save();
    }
}
