package dev.hyperion.client;

import dev.hyperion.api.HyperionSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import java.util.List;
import java.util.function.Function;

/** Panel cards for values in options.txt. The game validates, applies and stores them; labels come from option.key. */
final class GameOptions {
    private GameOptions(){}
    private static String title(String key){return "@option."+key;}
    private static String hint(String key){return "@option."+key+".hint";}
    private static void save(){Minecraft.getInstance().options.save();}
    static HyperionSetting<Boolean> toggle(String key,OptionInstance<Boolean> option,boolean initial){
        return HyperionSetting.toggle(key,title(key),hint(key),initial,option::get,option::set,GameOptions::save);
    }
    static HyperionSetting<Integer> slider(String key,OptionInstance<Integer> option,int min,int max,int initial,Function<Integer,String> format){
        return HyperionSetting.slider(key,title(key),hint(key),min,max,initial,option::get,option::set,format,GameOptions::save);
    }
    /** Options stored as a fraction from 0 to 1. */
    static HyperionSetting<Integer> percent(String key,OptionInstance<Double> option,int initial){
        return HyperionSetting.slider(key,title(key),hint(key),0,100,initial,
            ()->(int)Math.round(option.get()*100),n->option.set(n/100d),n->n+"%",GameOptions::save);
    }
    static <T> HyperionSetting<Integer> choice(String key,OptionInstance<T> option,List<T> values,T initial,Function<T,String> format){
        return HyperionSetting.choice(key,title(key),hint(key),values,initial,option::get,option::set,format,GameOptions::save);
    }
}
