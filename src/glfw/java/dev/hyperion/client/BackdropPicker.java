package dev.hyperion.client;

import java.nio.file.*;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

/** The pre-SDL clients ship tinyfd. Only dispatch a selection to its original screen. */
final class BackdropPicker {
    static void open(LayoutScreen screen){open(screen,"mp4;webm;mov;m4v;mkv;avi;png;jpg;jpeg",false,screen::pickerFailed);}
    static void open(FontPickerScreen screen){open(screen,"ttf;otf;ttc",false,screen::pickerFailed);}
    static void open(TitleMusicScreen screen){open(screen,String.join(";",TitleMusic.TYPES),true,screen::pickerFailed);}
    private static void open(Screen owner,String extensions,boolean multiple,Runnable failure){
        try(var stack=MemoryStack.stackPush()){
            String[] types=extensions.split(";");
            var patterns=stack.mallocPointer(types.length);
            for(String ext:types)patterns.put(stack.UTF8("*."+ext));
            String names=TinyFileDialogs.tinyfd_openFileDialog("Hyperion","",patterns.flip(),null,multiple);
            //#if MC>=26_02_00
            if(names==null||names.isBlank()||Minecraft.getInstance().gui.screen()!=owner)return;
            //#else
            //$$ if(names==null||names.isBlank()||Minecraft.getInstance().screen!=owner)return;
            //#endif
            owner.onFilesDrop(Arrays.stream(multiple?names.split("\\|"):new String[]{names}).map(Path::of).toList());
        }catch(RuntimeException|LinkageError failed){HyperionClient.report(failed);failure.run();}
    }
    private BackdropPicker(){}
}
