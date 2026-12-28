package dev.hyperion.client;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.*;
import net.minecraft.network.chat.Component;
import static dev.hyperion.client.Canvas.*;
import static com.mojang.blaze3d.platform.InputConstants.*;

/** In-panel library of named presets. The renderer owns file access, validation and draft changes. */
final class VoxPresets {
    private static final int LIST=180,END=478,ROW=49;
    private static final int NONE=-1,BACK=-2,BROWSE=-3,ACCEPT=-4,NAME=-5,REFRESH=-6,BAR=-7;
    private static final Path DIR=FabricLoader.getInstance().getConfigDir().resolve("voxlumen/presets");
    private static final String EXT=".properties";
    private static final Pattern FORBIDDEN=Pattern.compile("[\\\\/:*?\"<>|\\p{Cntrl}]");
    private static final Pattern RESERVED=Pattern.compile("(?i)(?:con|prn|aux|nul|com[1-9]|lpt[1-9])(?:\\..*)?");
    private final VoxTools tools;
    private final NameBox name;
    private static final class NameBox extends EditBox {
        private int anchor;
        NameBox(Font font){super(font,0,0,220,25,Component.literal(tr("filename")));}
        @Override public void setHighlightPos(int pos){
            super.setHighlightPos(pos);
            anchor=Math.clamp(pos,0,getValue().length());
        }
    }
    private final Canvas measure;
    private List<Path> files=List.of();
    private CompletableFuture<List<Path>> listing;
    private int selected=NONE,focus,pressed=NONE;
    private float scroll,target,grab,shift;
    private boolean export,visible;
    private String error="",last="";
    private long start;
    VoxPresets(VoxTools tools,Font font){
        this.tools=tools;
        measure=new Canvas(null,font);
        name=new NameBox(font);
        name.setMaxLength(120);
        name.setBordered(false);
    }
    private static String tr(String key){return UiLang.tr("vox."+key);}
    private static String nativeText(String id){return Component.translatable("voxlumen.preset."+id).getString();}
    private static String filename(Path file){return file.getFileName().toString();}
    private static String stem(Path file){String n=filename(file);return n.substring(0,n.length()-EXT.length());}
    boolean visible(){return visible;}
    void open(boolean save) throws ReflectiveOperationException {
        tools.reset();
        if(tools.pending())return;
        visible=true;
        export=save;
        last=tools.status();
        start=System.nanoTime();
        selected=pressed=NONE;
        shift=0;
        focus=save?NAME:BROWSE;
        name.setValue(save?"VoxLumen-preset":"");
        name.setFocused(save);
        name.setHighlightPos(0);
        refresh();
    }
    void close(){
        visible=false;
        name.setFocused(false);
        pressed=NONE;
        listing=null;
    }
    private void refresh(){
        error="";
        if(focus>=0)focus=REFRESH;
        selected=NONE;
        scroll=target=0;
        files=List.of();
        listing=CompletableFuture.supplyAsync(()->{
            if(!Files.exists(DIR))return List.<Path>of();
            try(var stream=Files.list(DIR)){
                return stream.filter(p->filename(p).toLowerCase(Locale.ROOT).endsWith(EXT)
                    &&Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS))
                    .sorted(Comparator.comparing(VoxPresets::filename,String.CASE_INSENSITIVE_ORDER)).toList();
            }catch(IOException ex){throw new java.io.UncheckedIOException(ex);}
        });
    }
    void tick(){
        if(!visible)return;
        if(listing!=null&&listing.isDone()){
            try{files=listing.join();}
            catch(RuntimeException ex){error=tr("folderError");HyperionClient.report(ex);}
            listing=null;
        }
        if(last.equals(tools.status()))return;
        last=tools.status();
        pressed=NONE;
        error="";
        if(tools.confirming()){
            start=System.nanoTime();
            focus=BACK;
            name.setFocused(false);
        }else if(success()){
            if(export)refresh();
            focus=BACK;
            name.setFocused(false);
        }else if(!tools.busy()&&focus==NAME)name.setFocused(true);
    }
    private boolean success(){return tools.status().equals("exported")||tools.status().equals("imported");}
    private String base(){
        String n=name.getValue().strip();
        return n.toLowerCase(Locale.ROOT).endsWith(EXT)?n.substring(0,n.length()-EXT.length()):n;
    }
    private boolean valid(){
        String n=base();
        return !n.isBlank()&&!n.endsWith(".")&&!FORBIDDEN.matcher(n).find()&&!RESERVED.matcher(n).matches();
    }
    private boolean enabled(){
        return !tools.busy()&&(tools.confirming()||(export?valid():selected>=0&&selected<files.size()));
    }
    private void act(int id){
        if(id==NONE||tools.busy())return;
        try{
            if(tools.confirming()){
                if(id==BACK||id==ACCEPT)tools.replace(id==ACCEPT);
                tick();
                return;
            }
            if(id==BACK){close();return;}
            if(id==REFRESH){tools.reset();refresh();return;}
            if(id==BROWSE){tools.transfer(export,null);tick();return;}
            if(id==ACCEPT){
                if(!enabled())return;
                Path targetFile;
                if(export){
                    Files.createDirectories(DIR);
                    targetFile=DIR.resolve(base()+EXT);
                    if(!DIR.equals(targetFile.getParent())||Files.isSymbolicLink(targetFile)){
                        error=tr("badName");return;
                    }
                }else targetFile=files.get(selected);
                tools.transfer(export,targetFile);
                tick();
                return;
            }
            if(id>=0&&id<files.size()){
                selected=id;
                if(export){
                    String value=stem(files.get(id));
                    name.setMaxLength(Math.max(120,value.length()));
                    name.setValue(value);
                    shift=0;
                }
                error="";
                if(!tools.status().equals("drop"))tools.reset();
            }
        }catch(ReflectiveOperationException|IOException|RuntimeException|LinkageError ex){
            error=tr("failed");HyperionClient.report(ex);
        }
    }
    private float limit(){return Math.max(0,files.size()*ROW-(END-LIST));}
    private float thumb(){return Math.max(34,(END-LIST)*(END-LIST)/(END-LIST+limit()));}
    private float thumbY(){return LIST+scroll*(END-LIST-thumb())/Math.max(1,limit());}
    private int hit(float x,float y){
        if(x<20||x>=380||tools.busy())return NONE;
        if(y>=576&&y<616){
            if(x<186)return BACK;
            if(x>=194&&enabled())return ACCEPT;
        }
        if(tools.confirming())return NONE;
        if(y>=68&&y<111)return export?NAME:BROWSE;
        if(y>=122&&y<162){
            if(x>=342)return REFRESH;
            if(export&&x<332)return BROWSE;
        }
        if(y>=LIST&&y<END){
            if(x>=368&&limit()>0)return BAR;
            int i=(int)((y-LIST+scroll)/ROW);
            if(i>=0&&i<files.size()&&x<367)return i;
        }
        return NONE;
    }
    private void position(float x,boolean extend){
        String value=name.getValue();
        var chars=com.ibm.icu.text.BreakIterator.getCharacterInstance(Locale.ROOT);
        chars.setText(value);
        float previous=0;
        int index=0;
        for(int p=chars.next();p!=com.ibm.icu.text.BreakIterator.DONE;p=chars.next()){
            float end=measure.width(value.substring(0,p),15,false);
            if(x-33+shift<(previous+end)*.5f)break;
            previous=end;
            index=p;
        }
        name.moveCursorTo(index,extend);
    }
    void press(float x,float y,boolean twice,boolean extend){
        pressed=hit(x,y);
        if(pressed==NONE)return;
        if(pressed==BAR){
            grab=y>=thumbY()&&y<thumbY()+thumb()?y-thumbY():thumb()*.5f;
            drag(x,y);
            return;
        }
        target=scroll;
        focus=pressed;
        name.setFocused(focus==NAME);
        if(focus==NAME){
            if(twice){
                name.moveCursorToEnd(false);
                name.setHighlightPos(0);
                pressed=NONE;
            }else position(x,extend);
        }
    }
    void drag(float x,float y){
        if(pressed==NAME)position(x,true);
        if(pressed==BAR&&limit()>0)scroll=target=limit()*clamp((y-LIST-grab)/(END-LIST-thumb()));
    }
    void release(float x,float y){
        int id=pressed;
        pressed=NONE;
        if(id==hit(x,y))act(id);
    }
    void scroll(float x,float y,double dy){
        if(tools.pending()||x<12||x>=388||y<LIST||y>=END)return;
        pressed=NONE;
        target=Math.clamp(target-(float)dy*ROW,0,limit());
    }
    void key(KeyEvent e){
        if(tools.busy())return;
        int key=e.key();
        if(key==KEY_ESCAPE){act(BACK);return;}
        if(key==KEY_TAB){
            var stops=new ArrayList<Integer>();
            if(!tools.confirming()){
                if(export)stops.add(NAME);
                stops.add(BROWSE);stops.add(REFRESH);
                if(!files.isEmpty())stops.add(Math.max(0,selected));
            }
            stops.add(BACK);
            if(enabled())stops.add(ACCEPT);
            focus=stops.get(Math.floorMod(stops.indexOf(focus)+(e.hasShiftDown()?-1:1),stops.size()));
            name.setFocused(focus==NAME);
            if(focus>=0)choose(focus);
            return;
        }
        if(key==KEY_RETURN||key==KEY_NUMPADENTER||key==KEY_SPACE&&focus!=NAME){
            act(focus==NAME||focus>=0?ACCEPT:focus);
            return;
        }
        if(tools.confirming())return;
        if(key==KEY_F5){act(REFRESH);return;}
        if(!files.isEmpty()&&(key==KEY_UP||key==KEY_DOWN||key==KEY_PAGEUP||key==KEY_PAGEDOWN)){
            int step=key==KEY_UP?-1:key==KEY_DOWN?1:key==KEY_PAGEUP?-6:6;
            choose(Math.clamp(selected+step,0,files.size()-1));
        }else if(focus==NAME){
            String before=name.getValue();
            name.keyPressed(e);
            if(!before.equals(name.getValue()))edited();
        }
    }
    private void choose(int index){
        focus=index;name.setFocused(false);act(index);
        target=Math.clamp(target,Math.max(0,(index+1)*ROW-(END-LIST)),index*ROW);
    }
    private void edited(){
        selected=NONE;error="";
        if(!tools.status().equals("drop"))try{tools.reset();}
        catch(ReflectiveOperationException ex){HyperionClient.report(ex);}
    }
    void type(CharacterEvent e){
        if(!tools.pending()&&focus==NAME&&name.charTyped(e))edited();
    }
    private void button(Canvas c,int id,int hot,int x,int y,int w,int h,String label,int color){
        boolean primary=id==ACCEPT;
        float a=c.alpha;
        if(tools.busy()||primary&&!enabled())c.alpha*=.42f;
        c.sliced("dockButton",x,y,w,h,10,primary?blend(color,WHITE,hot==id?.10f:0):WHITE,
            primary?1:hot==id?.15f:.075f);
        if(focus==id)c.sliced("hudRim",x,y,w,h,9,blend(color,WHITE,.54f),.95f);
        if(id==REFRESH)c.icon("reset",x+w*.5f,y+h*.5f,18,BODY);
        else c.centered(label,x+w*.5f,y+h*.5f,15,true,BODY,w-14);
        c.alpha=a;
    }
    private void input(Canvas c,int ink){
        String value=name.getValue();
        int cursor=name.getCursorPosition();
        float caret=c.width(value.substring(0,cursor),15,false);
        shift=Math.clamp(shift,Math.max(0,caret-238),caret);
        c.sliced("smallTab",20,68,360,43,10,WHITE,.075f);
        c.sliced("hudRim",20,68,360,43,9,valid()?ink:WARM,focus==NAME?.88f:.18f);
        c.clip(30,71,278,108);
        float x=33-shift;
        if(focus==NAME){
            if(name.anchor!=cursor){
                float end=c.width(value.substring(0,name.anchor),15,false);
                c.line(x+Math.min(caret,end),78,Math.abs(end-caret),23,ink,.36f);
            }
            if(System.nanoTime()/500000000%2==0)c.line(x+caret,80,1.4f,19,WHITE,.95f);
        }
        c.text(value.isEmpty()?tr("filename"):value,x,89,15,false,value.isEmpty()?SUB:BODY);
        c.unclip();
        if(!value.toLowerCase(Locale.ROOT).endsWith(EXT))c.right(EXT,367,89,14,false,SUB);
    }
    private void rows(Canvas c,int hot,int ink,int fill){
        c.line(20,170,360,1,WHITE,.10f);
        if(files.isEmpty()){
            c.icon("folder",200,296,42,ink,.58f);
            c.centered(listing!=null?"…":tr("emptyPresets"),200,342,16,true,BODY,336);
            if(!export)c.centered("config/voxlumen/presets",200,368,14,false,SUB,336);
            return;
        }
        c.clip(18,LIST,381,END);
        for(int i=(int)(scroll/ROW);i<files.size();i++){
            float y=LIST+i*ROW-scroll;
            if(y>=END)break;
            boolean chosen=i==selected;
            c.sliced("smallTab",20,y+2,347,44,10,chosen?fill:WHITE,chosen?.32f:i==hot?.10f:.04f);
            if(i==focus||chosen)c.sliced("hudRim",20,y+2,347,44,9,ink,.74f);
            c.icon(chosen?"check":"sliders",43,y+24,19,chosen?ink:SUB);
            c.bounded(stem(files.get(i)),64,y+24,15,true,BODY,214);
            c.right(EXT,355,y+24,13,false,SUB);
        }
        c.unclip();
        if(limit()>0){
            c.verticalRail(374,LIST,4,END-LIST,WHITE,.10f);
            c.verticalRail(374,thumbY(),4,thumb(),ink,pressed==BAR?1:.65f);
        }
    }
    void draw(Canvas c,float x,float y,int ink,int fill,float easing){
        scroll+=(target-scroll)*easing;
        if(Math.abs(scroll-target)<.05f)scroll=target;
        if(HyperionClient.preferences.enabled("motion"))c.alpha*=PanelScreen.out(clamp((System.nanoTime()-start)/155000000f));
        int hot=hit(x,y);
        if(hot!=NONE)c.g.requestCursor(hot==NAME?CursorTypes.IBEAM:CursorTypes.POINTING_HAND);
        boolean confirm=tools.confirming();
        c.icon(Catalog.VOX,37,31,34,WHITE);
        c.bounded(nativeText(export?"export":"import"),65,22,18,true,BODY,305);
        c.text("VoxLumen",65,43,13,false,SUB);
        if(confirm){
            int amber=0xffcc89;
            c.line(20,64,360,1,WHITE,.10f);
            c.icon("circle",200,222,50,amber,.14f);
            c.verticalRail(198,207,4,19,amber,1);
            c.icon("dot",200,232,5,amber);
            c.centered(tr("overwrite"),200,278,19,true,BODY,350);
            var detail=c.wrap(Component.translatable("voxlumen.hint.preset.replace").getString(),340,3,14);
            for(int i=0;i<detail.size();i++)c.centered(detail.get(i),200,310+19*i,14,false,SUB,344);
            Path path=tools.current();
            if(path!=null){
                var lines=c.wrap(filename(path),326,6,15);
                int top=320+19*detail.size();
                int height=22+20*lines.size();
                c.sliced("smallTab",22,top,356,height,10,amber,.08f);
                for(int i=0;i<lines.size();i++)c.centered(lines.get(i),200,top+21+20*i,15,true,amber,334);
                if(path.getParent()!=null){
                    String folder=DIR.equals(path.getParent())?"config/voxlumen/presets":path.getParent().toString();
                    c.centered(folder,200,Math.min(549,top+height+19),13,false,SUB,354);
                }
            }
        }else{
            if(export){
                input(c,ink);
                button(c,BROWSE,hot,20,122,312,40,tr("saveAs"),fill);
            }else{
                button(c,BROWSE,hot,20,68,360,43,tr("browse"),fill);
                c.text(tr("presets")+"  ·  "+files.size(),21,142,15,true,ink);
            }
            button(c,REFRESH,hot,342,122,38,40,"",fill);
            rows(c,hot,ink,fill);
            String msg=tools.notice();
            int color=tools.busy()?ink:success()?MINT:WARM;
            if(!error.isEmpty()){msg=error;color=WARM;}
            else if(export&&!valid()){msg=tr("badName");color=WARM;}
            else if(tools.status().equals("drop")){
                msg=export?"config/voxlumen/presets":nativeText("drop");color=SUB;
            }
            var lines=c.wrap(msg,350,3,14);
            for(int i=0;i<lines.size();i++)c.centered(lines.get(i),200,522+19*(i-(lines.size()-1)*.5f),14,false,color,352);
        }
        c.line(20,565,360,1,WHITE,.10f);
        button(c,BACK,hot,20,576,166,40,confirm?nativeText("keep"):Component.translatable("gui.back").getString(),fill);
        button(c,ACCEPT,hot,194,576,186,40,nativeText(confirm?"replace":export?"export":"import"),confirm?0xb74739:fill);
        if(hot==REFRESH||focus==REFRESH&&hot==NONE){
            c.sliced("hudBg",240,166,140,30,9,0x39393a,1);
            c.centered(tr("refresh"),310,181,14,true,WHITE,126);
        }
    }
}
