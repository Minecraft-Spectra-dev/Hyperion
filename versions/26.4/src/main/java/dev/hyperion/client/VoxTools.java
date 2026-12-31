package dev.hyperion.client;

import java.lang.reflect.*;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Optional adapter to the same draft and asynchronous file transfer used by VoxLumen's host mixin. */
final class VoxTools {
    private final Object panel,files;
    private final Field restore,missing,caption;
    private final Method manager,active,snapshot,configPath,choose,picker,confirm,message,file,busy,fileMessage,clear;
    private boolean working,needsLibraries;
    private String title="",status="drop",notice="";
    private Path current;
    static Field field(Class<?> type,String name) throws NoSuchFieldException {
        Field f=type.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }
    static Method method(Class<?> type,String name,Class<?>... args) throws NoSuchMethodException {
        Method m=type.getDeclaredMethod(name,args);
        m.setAccessible(true);
        return m;
    }
    static VoxTools connect(VoxPanel owner){
        try{
            var host=Class.forName("dev.voxlumen.HyperionPanel$Host");
            if(!host.isInstance(owner)||!(boolean)host.getMethod("vl$managesLibraries").invoke(owner))return null;
            var ui=host.getMethod("vl$qualityPanel").invoke(owner);
            if(ui==null||field(ui.getClass(),"values").get(ui)==null)return null;
            return new VoxTools(ui);
        }catch(ClassNotFoundException|NoSuchMethodException|NoSuchFieldException legacy){
            return null;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ex){
            HyperionClient.report(ex);
            return null;
        }
    }
    private VoxTools(Object ui) throws ReflectiveOperationException {
        panel=ui;
        Class<?> p=panel.getClass();
        files=field(p,"files").get(panel);
        var type=files.getClass();
        restore=field(p,"restorePreview");
        missing=field(p,"missing");
        caption=field(p,"caption");
        manager=method(Class.forName("dev.voxlumen.LibraryDownloadScreen"),"forManager",Screen.class);
        active=method(p,"active");
        snapshot=method(p,"snapshot");
        Class<?> config=snapshot.getReturnType();
        configPath=method(config,"path");
        picker=method(Class.forName("dev.voxlumen.PresetPicker"),"choose",long.class,boolean.class);
        choose=method(type,"choose",CompletableFuture.class,config,Path.class);
        confirm=method(type,"confirm",boolean.class);
        message=method(type,"message");
        file=method(type,"file");
        busy=method(type,"busy");
        clear=method(type,"clear");
        fileMessage=method(Class.forName("dev.voxlumen.SettingsScreen"),"fileMessage",type);
        update();
    }
    boolean update() throws ReflectiveOperationException {
        if(!(boolean)active.invoke(panel))return false;
        needsLibraries=!((List<?>)missing.get(panel)).isEmpty();
        title=Objects.toString(caption.get(panel),"");
        working=(boolean)busy.invoke(files);
        var next=(String)message.invoke(files);
        var path=(Path)file.invoke(files);
        if(!next.equals(status)||!Objects.equals(path,current)){
            current=path;
            status=next;
            notice=((Component)fileMessage.invoke(null,files)).getString();
        }
        return true;
    }
    boolean missing(){return needsLibraries;}
    String caption(){return title;}
    String status(){return status;}
    String notice(){return notice;}
    Path current(){return current;}
    boolean confirming(){return "confirm".equals(status);}
    boolean busy(){return working;}
    boolean pending(){return working||confirming();}
    void libraries(Screen owner) throws ReflectiveOperationException {
        if(!update()||pending())return;
        Screen screen=(Screen)manager.invoke(null,owner);
        restore.setBoolean(panel,true);
        Minecraft.getInstance().gui.setScreen(screen);
    }
    void transfer(boolean export,Path path) throws ReflectiveOperationException {
        if(!update()||pending())return;
        Object draft=Objects.requireNonNull(snapshot.invoke(panel));
        Object target=export?configPath.invoke(null):null;
        Object future=path==null?picker.invoke(null,Minecraft.getInstance().getWindow().handle(),export)
            :CompletableFuture.completedFuture(Optional.of(path));
        choose.invoke(files,future,draft,target);
        update();
    }
    void replace(boolean overwrite) throws ReflectiveOperationException {
        if(!update()||!confirming())return;
        confirm.invoke(files,overwrite);
        update();
    }
    void reset() throws ReflectiveOperationException {
        if(update()&&!pending()){
            clear.invoke(files);
            update();
        }
    }
}
