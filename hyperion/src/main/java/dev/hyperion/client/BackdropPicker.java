package dev.hyperion.client;

import java.nio.ByteBuffer;
import java.nio.file.*;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.sdl.*;
import static org.lwjgl.system.MemoryUtil.*;

/** SDL may complete on a different thread. Filters, strings and callback must outlive the call. */
final class BackdropPicker {
    private static final class Filter {
        final ByteBuffer label,extensions;
        final SDL_DialogFileFilter.Buffer data=SDL_DialogFileFilter.calloc(1);
        Filter(String name,String types){
            label=memUTF8(name);extensions=memUTF8(types);
            data.get(0).set(label,extensions);
        }
    }
    private record Request(Screen owner,Runnable failure){}
    private static final Filter media=new Filter("Hyperion","mp4;webm;mov;m4v;mkv;avi;png;jpg;jpeg");
    private static final Filter fonts=new Filter("TrueType / OpenType","ttf;otf;ttc");
    private static final Filter music=new Filter("Audio / Video",String.join(";",TitleMusic.TYPES));
    private static final SDL_DialogFileCallback callback=SDL_DialogFileCallback.create(BackdropPicker::selected);
    private static volatile Request pending;
    static void open(LayoutScreen screen){open(screen,media,false,screen::pickerFailed);}
    static void open(FontPickerScreen screen){open(screen,fonts,false,screen::pickerFailed);}
    static void open(TitleMusicScreen screen){open(screen,music,true,screen::pickerFailed);}
    private static void open(Screen owner,Filter filter,boolean many,Runnable failure){
        if(pending!=null)return;
        pending=new Request(owner,failure);
        try{
            long window=Minecraft.getInstance().getWindow().handle();
            SDLDialog.SDL_ShowOpenFileDialog(callback,NULL,window,filter.data,(ByteBuffer)null,many);
        }catch(RuntimeException|LinkageError failed){
            pending=null;failure.run();
        }
    }
    private static void selected(long data,long files,int filter){
        var request=pending;
        if(request==null)return;
        // A null-terminated array, only valid during this call.
        var names=new ArrayList<String>();
        if(files!=NULL)for(long at=files,name;(name=memGetAddress(at))!=NULL;at+=org.lwjgl.system.Pointer.POINTER_SIZE)names.add(memUTF8(name));
        var mc=Minecraft.getInstance();
        mc.execute(()->{
            pending=null;
            if(mc.gui.screen()!=request.owner)return;
            if(files==NULL){request.failure.run();return;}
            if(names.isEmpty())return; // cancelled
            try{request.owner.onFilesDrop(names.stream().map(Path::of).toList());}
            catch(InvalidPathException ignored){request.failure.run();}
        });
    }
    private BackdropPicker(){}
}
