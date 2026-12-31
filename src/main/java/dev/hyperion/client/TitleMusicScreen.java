package dev.hyperion.client;

//#if MC>=26_01_00
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.options.SoundOptionsScreen;
import net.minecraft.client.input.*;
//#elseif MC>=1_21_09
//$$ import com.mojang.blaze3d.platform.cursor.CursorTypes;
//$$ import net.minecraft.client.gui.GuiGraphics;
//$$ import net.minecraft.client.gui.screens.options.SoundOptionsScreen;
//$$ import net.minecraft.client.input.*;
//#elseif MC>=1_21_00

//$$ import net.minecraft.client.gui.GuiGraphics;
//$$ import net.minecraft.client.gui.screens.options.SoundOptionsScreen;

//#else

//$$ import net.minecraft.client.gui.GuiGraphics;
//$$ import net.minecraft.client.gui.screens.SoundOptionsScreen;

//#endif
import net.minecraft.network.chat.Component;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import static com.mojang.blaze3d.platform.InputConstants.*;
import static dev.hyperion.client.Canvas.*;
import static dev.hyperion.client.UiLang.tr;

/** Every change applies and saves at once. */
final class TitleMusicScreen extends PanelPage {
    private static final int TOP=101,ROW=58,HEIGHT=406,LEFT=245,RIGHT=957,NAME=LEFT+52,SWITCH=RIGHT-66;
    private final PanelScreen panel;
    private record Row(TitleMusic.Track track,String name,String detail){}
    private List<Row> rows=List.of();
    private final Map<Object,Float> knobs=new HashMap<>();
    private CompletableFuture<Void> importing;
    private String warning="";
    private float k,ox,oy,scroll,goal,grab;
    private long previousFrame;
    private int cursor=-1;
    private boolean dragBar;
    /** The first press on the bin asks, the second one deletes. */
    private Path doomed;

    TitleMusicScreen(PanelScreen panel){
        super(Component.translatable("hyperion.option.title_music"));
        this.panel=panel;
        TitleMusic.retry();
        refresh();
    }
    private void refresh(){
        doomed=null;
        rows=TitleMusic.tracks().stream().map(t->new Row(t,t.added()?t.file().getFileName().toString():t.name(),t.added()?tr("title_music.added"):t.id().toString())).toList();
        cursor=Math.min(cursor,rows.size()-1);
        //#if MC>=1_20_05
        goal=Math.clamp(goal,0,max());
        //#else
        //$$ goal=dev.hyperion.client.Java17.clamp(goal,0,max());
        //#endif
    }
    private void reload(){
        boolean silent=rows.stream().noneMatch(r->r.track.active());
        warning="";TitleMusic.retry();refresh();TitleMusic.changed(silent);
    }
    @Override protected void init(){
        k=Math.min(width/1048f,height/644f);ox=(width-1000*k)/2;oy=(height-596*k)/2;
        dragBar=false;previousFrame=System.nanoTime();
    }
    private int max(){return Math.max(0,rows.size()*ROW-HEIGHT);}
    private float thumb(){return Math.max(34,HEIGHT*(float)HEIGHT/(HEIGHT+max()));}
    private float barY(){return TOP+(HEIGHT-thumb())*scroll/Math.max(1,max());}
    private void scrollTo(float y){if(max()>0)scroll=goal=clamp((y-TOP-grab)/(HEIGHT-thumb()))*max();}
    private static boolean inside(float x,float y,float left,float top,float w,float h){
        return x>=left&&x<left+w&&y>=top&&y<top+h;
    }
    private int rowAt(float x,float y){
        if(!inside(x,y,LEFT,TOP,RIGHT-LEFT,HEIGHT))return -1;
        int row=(int)((y-TOP+scroll)/ROW);
        return row>=rows.size()||(y-TOP+scroll)%ROW>=54?-1:row;
    }
    private void toggle(Row row){
        doomed=null;warning="";
        try{TitleMusic.enable(row.track,!TitleMusic.enabled(row.track));}
        catch(IOException|RuntimeException e){warning="layout.failed";HyperionClient.report(e);}
    }
    private void delete(Row row){
        if(!row.track.added())return;
        warning="";
        if(!row.track.file().equals(doomed)){doomed=row.track.file();return;}
        try{TitleMusic.delete(row.track);}
        catch(IOException|RuntimeException e){warning="title_music.delete_error";HyperionClient.report(e);}
        refresh();
    }
    @Override public void onFilesDrop(List<Path> paths){
        if(paths.isEmpty()||importing!=null)return;
        doomed=null;warning="";
        importing=TitleMusic.add(List.copyOf(paths));
    }
    @Override public void tick(){
        if(importing==null||!importing.isDone())return;
        boolean silent=rows.stream().noneMatch(r->r.track.active());
        try{importing.join();}
        catch(RuntimeException e){warning="title_music.import_error";HyperionClient.report(e);}
        importing=null;
        int before=rows.size();
        refresh();
        if(rows.size()>before){goal=max();TitleMusic.changed(silent);}
    }
    void pickerFailed(){warning="title_music.dialog_error";}
    private void openFolder(){
        try{
            Path dir=Files.createDirectories(TitleMusic.DIRECTORY);
            if(System.getProperty("os.name","").toLowerCase(Locale.ROOT).startsWith("windows"))
                new ProcessBuilder("explorer.exe",dir.toString()).start();
            else java.awt.Desktop.getDesktop().open(dir.toFile());
        }catch(IOException|RuntimeException|java.awt.AWTError failure){warning="title_music.folder_error";}
    }
    //#if MC>=26_02_00
    @Override public void onClose(){minecraft.gui.setScreen(panel);}
    //#else
    //$$ @Override public void onClose(){minecraft.setScreen(panel);}
    //#endif

    private void button(Canvas c,float x,float y,float w,String icon,String label,boolean primary,boolean over){
        //#if MC>=1_21_09
        if(over)c.g.requestCursor(CursorTypes.POINTING_HAND);
        //#else
        //$$ if(over)LegacyCursor.request(LegacyCursor.POINTING_HAND);
        //#endif
        c.sliced("dockButton",x,y,w,42,11,primary?panel.style.fill:WHITE,primary?(over?1:.93f):over?.145f:.073f);
        if(icon!=null)c.icon(icon,x+23,y+21,18,primary?WHITE:panel.style.light);
        c.centered(label,x+w/2+(icon==null?0:11),y+21,16,true,primary?WHITE:BODY,w-(icon==null?16:48));
    }
    //#if MC>=26_01_00
    @Override void drawPage(GuiGraphicsExtractor g,int mx,int my){
    //#else
    //$$ @Override void drawPage(GuiGraphics g,int mx,int my){
    //#endif
        long now=System.nanoTime();
        //#if MC>=1_20_05
        float dt=Math.clamp((now-previousFrame)*1e-9f,0,.1f);previousFrame=now;
        //#else
        //$$ float dt=dev.hyperion.client.Java17.clamp((now-previousFrame)*1e-9f,0,.1f);previousFrame=now;
        //#endif
        float ease=panel.appearance.enabled("motion")?1-(float)Math.exp(-22*dt):1;
        scroll+=(goal-scroll)*ease;
        if(Math.abs(goal-scroll)<.05f)scroll=goal;
        float x=(mx-ox)/k,y=(my-oy)/k;
        int accent=panel.style.light,over=rowAt(x,y);
        var c=new Canvas(g,font);
        //#if MC>=1_21_06
        c.translate(ox,oy);g.pose().scale(k);
        //#else
        //$$ c.translate(ox,oy);LegacyPose.of(g).scale(k);
        //#endif
        try{
            panel.style.shell(c);c.wordmark(20,25,175);
            c.bounded(getTitle().getString(),LEFT,46,25,true,BODY,500);
            c.line(LEFT,85,725,1,WHITE,.13f);
            var help=c.wrap(tr("title_music.help"),172,9,14);
            for(int i=0;i<help.size();i++)c.text(help.get(i),22,116+i*22,14,false,SUB);
            button(c,19,416,180,"folder",tr("title_music.folder"),false,inside(x,y,19,416,180,42));
            button(c,19,466,180,"plus",tr("title_music.add"),true,inside(x,y,19,466,180,42));
            c.clip(LEFT,TOP,RIGHT,TOP+HEIGHT);
            try{
                int first=Math.max(0,(int)(scroll/ROW));
                for(int i=first;i<Math.min(rows.size(),first+9);i++)row(c,i,TOP+i*ROW-scroll,x,over==i,ease);
                if(rows.isEmpty())c.centered(tr("title_music.empty"),(LEFT+RIGHT)/2f,291,17,false,SUB,500);
            }finally{c.unclip();}
            if(max()>0){
                boolean hot=inside(x,y,960,TOP,20,HEIGHT);
                //#if MC>=1_21_09
                if(hot)g.requestCursor(CursorTypes.POINTING_HAND);
                //#else
                //$$ if(hot)LegacyCursor.request(LegacyCursor.POINTING_HAND);
                //#endif
                c.verticalRail(967,TOP,4,HEIGHT,WHITE,.06f);
                c.verticalRail(967,barY(),4,thumb(),accent,dragBar||hot?.96f:.57f);
            }
            boolean reload=inside(x,y,LEFT,543,118,42);
            //#if MC>=1_21_09
            if(reload)g.requestCursor(CursorTypes.POINTING_HAND);
            //#else
            //$$ if(reload)LegacyCursor.request(LegacyCursor.POINTING_HAND);
            //#endif
            c.icon("reset",LEFT+14,564,18,reload?WHITE:accent);
            c.bounded(tr("fonts.refresh"),LEFT+31,564,15,true,BODY,85);
            long on=rows.stream().filter(r->r.track.active()).count();
            String message=!warning.isEmpty()?tr(warning):importing!=null?tr("title_music.importing"):
                on==0&&!rows.isEmpty()?tr("title_music.silent"):UiLang.format("title_music.count",on,rows.size());
            var lines=c.wrap(message,264,2,15);
            for(int i=0;i<lines.size();i++)c.text(lines.get(i),372,564+(i-(lines.size()-1)/2f)*19,15,false,warning.isEmpty()?SUB:WARM);
            button(c,652,543,178,"volume",tr("option.sound"),false,inside(x,y,652,543,178,42));
            button(c,844,543,126,null,tr("panel.done"),true,inside(x,y,844,543,126,42));
        }finally{c.restore();ModernText.flush();}
    }
    private void row(Canvas c,int i,float top,float x,boolean hot,float ease){
        var row=rows.get(i);
        var track=row.track;
        boolean on=TitleMusic.enabled(track),playing=TitleMusic.playing(track),asking=track.added()&&track.file().equals(doomed);
        boolean overBin=hot&&track.added()&&x<NAME-6,overSwitch=hot&&x>=SWITCH-14;
        //#if MC>=1_21_09
        if(overBin||overSwitch)c.g.requestCursor(CursorTypes.POINTING_HAND);
        //#else
        //$$ if(overBin||overSwitch)LegacyCursor.request(LegacyCursor.POINTING_HAND);
        //#endif
        float middle=top+27;
        c.sliced("dockButton",LEFT,top,RIGHT-LEFT,54,12,i==cursor?panel.style.accent:WHITE,i==cursor?.12f:hot?.09f:.045f);
        if(track.added())c.icon("trash",LEFT+27,middle,20,asking?0xff7b83:overBin?WHITE:SUB);
        else c.icon("dot",LEFT+27,middle,8,playing?panel.style.light:SUB);
        boolean usable=track.playable();
        float room=SWITCH-NAME-30,size=c.fitSize(row.name,17,true,room);
        String name=c.fit(row.name,size,true,room);
        int color=!usable?SUB:playing?panel.style.light:on?BODY:SUB;
        c.text(name,NAME,top+17,size,true,color);
        if(!usable)c.line(NAME-2,top+17,c.width(name,size,true)+4,1.5f,color,1);
        String detail=asking?tr("title_music.confirm"):!usable?tr(track.broken()?"title_music.broken":"title_music.no_decoder"):playing?tr("title_music.playing"):row.detail;
        c.bounded(detail,NAME,top+38,13,false,asking?0xff9a9f:SUB,SWITCH-NAME-30);
        float knob=knobs.getOrDefault(track.id(),on?1f:0f);
        knob+=((on?1:0)-knob)*ease;
        knobs.put(track.id(),knob);
        if(panel.style.bedrock){c.translate(SWITCH-285,middle-35);BedrockStyle.toggle(c,knob);c.restore();}
        else{
            c.draw("track",SWITCH,middle-14,50,28,blend(0x626262,panel.style.toggle,knob),1);
            c.draw("knob",SWITCH-2+knob*22,middle-16,32,32);
        }
    }
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean twice){
        if(e.button()!=MOUSE_BUTTON_LEFT)return false;
        float x=((float)e.x()-ox)/k,y=((float)e.y()-oy)/k;
        int i=rowAt(x,y);
        if(i>=0){
            cursor=i;
            var row=rows.get(i);
            if(x>=SWITCH-14)toggle(row);
            else if(x<NAME-6&&row.track.added())delete(row);
            else doomed=null;
            return true;
        }
        doomed=null;
        if(inside(x,y,960,TOP,20,HEIGHT)&&max()>0){
            grab=y>=barY()&&y<barY()+thumb()?y-barY():thumb()/2;
            dragBar=true;scrollTo(y);
        }else if(inside(x,y,19,416,180,42))openFolder();
        else if(inside(x,y,19,466,180,42))BackdropPicker.open(this);
        else if(inside(x,y,LEFT,543,118,42))reload();
        //#if MC>=26_02_00
        else if(inside(x,y,652,543,178,42))minecraft.gui.setScreen(new SoundOptionsScreen(this,minecraft.options));
        //#else
        //$$ else if(inside(x,y,652,543,178,42))minecraft.setScreen(new SoundOptionsScreen(this,minecraft.options));
        //#endif
        else if(inside(x,y,844,543,126,42))onClose();
        return true;
    }
    @Override public boolean mouseDragged(MouseButtonEvent e,double dx,double dy){
        if(!dragBar)return false;
        scrollTo(((float)e.y()-oy)/k);return true;
    }
    @Override public boolean mouseReleased(MouseButtonEvent e){dragBar=false;return true;}
    //#if MC>=1_20_05
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(!dragBar)goal=Math.clamp(goal-(float)dy*ROW*2,0,max());
    //#elseif MC>=1_20_02
    //$$ @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        //$$ if(!dragBar)goal=dev.hyperion.client.Java17.clamp(goal-(float)dy*ROW*2,0,max());
    //#else
    //$$ @Override public boolean mouseScrolled(double x,double y,double dy){
        //$$ if(!dragBar)goal=dev.hyperion.client.Java17.clamp(goal-(float)dy*ROW*2,0,max());
    //#endif
        return true;
    }
    @Override public boolean keyPressed(KeyEvent e){
        switch(e.key()){
            case KEY_ESCAPE->{if(doomed!=null)doomed=null;else onClose();}
            case KEY_RETURN,KEY_NUMPADENTER->onClose();
            case KEY_F5->reload();
            case KEY_UP,KEY_DOWN->{
                if(rows.isEmpty())break;
                doomed=null;
                //#if MC>=1_20_05
                cursor=cursor<0?0:Math.clamp(cursor+(e.key()==KEY_UP?-1:1),0,rows.size()-1);
                goal=Math.clamp(Math.clamp(goal,Math.max(0,(cursor+1)*ROW-HEIGHT),Math.max(0,cursor*ROW)),0,max());
                //#else
                //$$ cursor=cursor<0?0:dev.hyperion.client.Java17.clamp(cursor+(e.key()==KEY_UP?-1:1),0,rows.size()-1);
                //$$ goal=dev.hyperion.client.Java17.clamp(dev.hyperion.client.Java17.clamp(goal,Math.max(0,(cursor+1)*ROW-HEIGHT),Math.max(0,cursor*ROW)),0,max());
                //#endif
            }
            case KEY_SPACE->{if(cursor>=0)toggle(rows.get(cursor));}
            case KEY_DELETE->{if(cursor>=0)delete(rows.get(cursor));}
            default->{
                if(e.key()!=KEY_O||!e.hasControlDown())return super.keyPressed(e);
                BackdropPicker.open(this);
            }
        }
        return true;
    }
}
