package dev.hyperion.client;

import com.google.gson.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/** Read the renderer's own page tree on the client thread, without installing a screen or firing a button. */
final class VoxMenus {
    private static final String PAGE="voxlumen.page.";
    private static final String SECTION="voxlumen.section.";
    private final Constructor<? extends Screen> page;
    private final Properties initial;

    private static VoxMenus reader(Class<?> config,Class<? extends Screen> screen) throws ReflectiveOperationException {
        Constructor<? extends Screen> ctor;
        Method properties;
        try{
            ctor=screen.getDeclaredConstructor(Screen.class,Options.class,String.class,Properties.class);
            properties=config.getDeclaredMethod("properties");
        }catch(NoSuchMethodException oldVersion){return null;}
        ctor.setAccessible(true);
        properties.setAccessible(true);
        return new VoxMenus(ctor,(Properties)properties.invoke(config.getMethod("defaults").invoke(null)));
    }
    static VoxSchema discover(Class<?> config,Class<? extends Screen> screen) throws ReflectiveOperationException {
        var menu=reader(config,screen);
        if(menu==null)return null;
        var spec=new JsonObject();
        spec.addProperty("version",1);
        spec.add("menus",menu.menus());
        return new VoxSchema(config,spec,false);
    }

    // Some builds ship the previous five-page descriptor alongside a finer native layout.
    // Only take ordering from native widgets. Never infer values or permissions over the descriptor.
    static JsonObject arrange(Class<?> config,Class<? extends Screen> screen,JsonObject spec) throws ReflectiveOperationException {
        var tree=reader(config,screen);
        if(tree==null||spec.get("version").getAsInt()!=1)return spec;
        var old=spec.getAsJsonArray("menus");
        var pages=new LinkedHashSet<String>();
        for(var w:tree.widgets("")){
            String label=key(w.getMessage());
            if(label.startsWith(PAGE))pages.add(label);
        }
        if(pages.size()<=old.size())return spec;
        var pending=new LinkedHashMap<String,JsonObject>();
        for(var m:old)for(var g:m.getAsJsonObject().getAsJsonArray("groups"))
            for(var o:g.getAsJsonObject().getAsJsonArray("options")){
                var option=o.getAsJsonObject();
                String property=option.get(option.has("property")?"property":"id").getAsString();
                if(pending.putIfAbsent(property,option)!=null)return spec;
            }
        var menus=new JsonArray();
        int declared=pending.size(),sections=0;
        for(String label:pages){
            String id=label.substring(PAGE.length());
            var menu=node(id,label,"groups");
            var groups=menu.getAsJsonArray("groups");
            var group=node("@direct","","options");
            for(var widget:tree.widgets(id)){
                String title=key(widget.getMessage());
                if(title.startsWith(SECTION)){
                    group=node(title.substring(SECTION.length()),title,"options");
                    sections++;
                    continue;
                }
                String property;
                if(widget instanceof AbstractCycleButton<?> button){
                    String name=key((Component)field(AbstractCycleButton.class,button,"name"));
                    if(!name.startsWith("voxlumen."))continue;
                    property=name.substring("voxlumen.".length());
                    if(property.equals("mode")&&button.getValue() instanceof Enum<?>)property="reconstruction";
                }else if(widget instanceof AbstractSliderButton){
                    property=(String)field(widget.getClass(),widget,"key");
                }else continue;
                var desc=pending.remove(property);
                if(desc==null)continue;
                var options=group.getAsJsonArray("options");
                if(options.isEmpty())groups.add(group);
                options.add(desc);
            }
            if(!groups.isEmpty())menus.add(menu);
        }
        if(sections==0||menus.size()<=old.size()||pending.size()*2>=declared)return spec;
        if(!pending.isEmpty()){
            var other=node("_unplaced","hyperion.vox.other","groups");
            var group=node("_unplaced","","options");
            pending.values().forEach(group.getAsJsonArray("options")::add);
            other.getAsJsonArray("groups").add(group);
            menus.add(other);
        }
        var arranged=new JsonObject();
        arranged.add("version",spec.get("version"));
        arranged.add("menus",menus);
        return arranged;
    }

    private VoxMenus(Constructor<? extends Screen> page,Properties initial){
        this.page=page;
        this.initial=initial;
    }
    private List<AbstractWidget> widgets(String id) throws ReflectiveOperationException {
        var mc=Minecraft.getInstance();
        var screen=page.newInstance(null,mc.options,id,initial.clone());
        screen.init(mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight());
        var result=new ArrayList<AbstractWidget>();
        for(var child:screen.children())if(child instanceof OptionsList list)
            for(Object row:list.children())if(row instanceof ContainerEventHandler entry)
                for(var element:entry.children())if(element instanceof AbstractWidget w)result.add(w);
        return result;
    }
    private static String key(Component c){
        return c.getContents() instanceof TranslatableContents t?t.getKey():"";
    }
    private static Object field(Class<?> type,Object obj,String name) throws ReflectiveOperationException {
        var member=type.getDeclaredField(name);
        member.setAccessible(true);
        return member.get(obj);
    }
    private static JsonObject node(String id,String label,String children){
        var node=new JsonObject();
        node.addProperty("id",id);
        node.addProperty("label",label);
        node.add(children,new JsonArray());
        return node;
    }
    private JsonArray menus() throws ReflectiveOperationException {
        var menus=new JsonArray();
        for(var button:widgets("")){
            String title=key(button.getMessage());
            if(!title.startsWith(PAGE))continue;
            String id=title.substring(PAGE.length());
            var menu=node(id,title,"groups");
            var groups=menu.getAsJsonArray("groups");
            JsonArray direct=null;
            for(var w:widgets(id)){
                String name=key(w.getMessage());
                if(name.startsWith(SECTION)){
                    var group=node(name.substring(SECTION.length()),name,"options");
                    direct=group.getAsJsonArray("options");
                    groups.add(group);
                }else if(name.startsWith(PAGE)){
                    direct=null;
                    var group=node(name.substring(PAGE.length()),name,"options");
                    for(var option:widgets(name.substring(PAGE.length())))
                        append(group.getAsJsonArray("options"),option);
                    groups.add(group);
                }else{
                    // Preserve runs of inline controls on either side of a submenu.
                    if(direct==null){
                        var group=node("@direct/"+groups.size(),"","options");
                        groups.add(group);
                        direct=group.getAsJsonArray("options");
                    }
                    append(direct,w);
                }
            }
            menus.add(menu);
        }
        return menus;
    }

    private void append(JsonArray options,AbstractWidget widget){
        if(!(widget instanceof AbstractCycleButton<?>||widget instanceof AbstractSliderButton))return;
        try{options.add(describe(widget));}
        catch(ReflectiveOperationException|RuntimeException unavailable){
            // A renamed or unbound widget should not hide the renderer's other settings.
            HyperionClient.report(unavailable);
        }
    }

    @SuppressWarnings("unchecked")
    private JsonObject describe(AbstractWidget widget) throws ReflectiveOperationException {
        var desc=new JsonObject();
        String id,label;
        if(widget instanceof AbstractCycleButton<?> button){
            Class<?> type=AbstractCycleButton.class;
            label=key((Component)field(type,button,"name"));
            if(!label.startsWith("voxlumen."))throw new IllegalArgumentException("Unbound button "+label);
            id=label.substring("voxlumen.".length());
            if(id.equals("mode")&&button.getValue() instanceof Enum<?>)id="reconstruction";
            if(button.getValue() instanceof Boolean)desc.addProperty("type","toggle");
            else{
                desc.addProperty("type","choice");
                var values=(AbstractCycleButton.ValueListSupplier<?>)field(type,button,"values");
                var format=(Function<Object,Component>)field(type,button,"valueStringifier");
                var choices=new JsonArray();
                for(var value:values.getDefaultList()){
                    var choice=new JsonObject();
                    choice.addProperty("value",value instanceof Enum<?> e?e.name():value.toString());
                    var translation=key(format.apply(value));
                    if(!translation.isEmpty()&&!id.equals("reconstruction"))choice.addProperty("label",translation);
                    choices.add(choice);
                }
                desc.add("values",choices);
            }
        }else if(widget instanceof AbstractSliderButton){
            Class<?> type=widget.getClass();
            id=(String)field(type,widget,"key");
            label="voxlumen."+id;
            desc.addProperty("type","slider");
            for(String name:List.of("min","max","step"))desc.addProperty(name,(Number)field(type,widget,name));
            desc.addProperty("unit",(String)field(type,widget,"unit"));
        }else throw new IllegalArgumentException("Unsupported VoxLumen widget: "+widget.getClass().getName());
        if(!initial.containsKey(id))throw new IllegalArgumentException("Unknown VoxLumen property "+id);
        desc.addProperty("id",id);
        desc.addProperty("label",label);
        desc.addProperty("hint","voxlumen.hint."+id);
        desc.addProperty("preview",true);
        desc.addProperty("property",id);
        return desc;
    }
}
