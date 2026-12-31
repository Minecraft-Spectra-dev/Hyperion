package dev.hyperion.client;

import com.mojang.blaze3d.systems.RenderSystem;
//#if MC>=26_03_00
import com.mojang.renderpearl.api.textures.FilterMode;
//#elseif MC>=1_21_06
//$$ import com.mojang.blaze3d.textures.FilterMode;
//#endif
import net.minecraft.client.Minecraft;
//#if MC>=1_21_11
import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.resources.ResourceLocation;
//#endif
import static dev.hyperion.client.Canvas.*;

final class MusicIsland {
    //#if MC>=1_21_11
    private static final Identifier COVER=Identifier.fromNamespaceAndPath("hyperion","dynamic/album");
    //#elseif MC>=1_21_00
    //$$ private static final ResourceLocation COVER=ResourceLocation.fromNamespaceAndPath("hyperion","dynamic/album");
    //#else
    //$$ private static final ResourceLocation COVER=new ResourceLocation("hyperion","dynamic/album");
    //#endif
    private static final class Album extends ClientTexture {
        Album(){
            super("Hyperion album",96,96,true);
            //#if MC>=1_21_11
            sampler=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
            //#elseif MC>=1_21_06
            //$$ setFilter(true,false);
            //#else
            //$$ linear();
            //#endif
        }
    }
    private final Appearance a;
    MusicSource source=new MusicSource.Local();
    private Album texture;
    private int[] uploaded;
    private MusicSource.Song current;
    private String headline="",previous="",subtitle="",lastSong="";
    private long lastFrame,now,changed;
    private float progress,open,width=340;
    private boolean preview,art;
    MusicIsland(Appearance settings){this.a=settings;}
    void tick(Minecraft mc){
        boolean active=mc.level!=null&&mc.player!=null&&a.enabled("music")&&!HyperionClient.hiding();
        source.configure(active,a.enabled("album"),a.enabled("lyrics"),a.enabled("online_lyrics"));
        if(!active||!a.enabled("album"))releaseArt(mc);
        if(!active){current=null;open=0;clear();}
    }
    private void releaseArt(Minecraft mc){
        if(texture!=null){ClientTexture.release(COVER);texture=null;}
        uploaded=null;
    }
    private void clear(){headline=previous=subtitle=lastSong="";progress=0;}
    private void upload(int[] pixels){
        //#if MC>=26_01_00
        if(uploaded==pixels&&texture!=null&&!texture.getPixels().isClosed())return;
        if(texture==null||texture.getPixels().isClosed()){
        //#elseif MC>=1_21_06
        //$$ if(uploaded==pixels&&texture!=null&&!(texture.getPixels()==null||texture.getPixels().getPointer()==0))return;
        //$$ if(texture==null||(texture.getPixels()==null||texture.getPixels().getPointer()==0)){
        //#else
        //$$ if(uploaded==pixels&&texture!=null&&!(texture.getPixels()==null||((dev.hyperion.client.mixin.PixelsAccess)(Object)texture.getPixels()).hyperion$pixels()==0))return;
        //$$ if(texture==null||(texture.getPixels()==null||((dev.hyperion.client.mixin.PixelsAccess)(Object)texture.getPixels()).hyperion$pixels()==0)){
        //#endif
            texture=new Album();
            texture.register(COVER);
        }
        var target=texture.getPixels();
        //#if MC>=1_21_02
        for(int y=0;y<96;y++)for(int x=0;x<96;x++)target.setPixel(x,y,pixels[y*96+x]);
        //#else
        //$$ for(int y=0;y<96;y++)for(int x=0;x<96;x++)target.setPixelRGBA(x,y,ClientTexture.abgr(pixels[y*96+x]));
        //#endif
        texture.upload();uploaded=pixels;
    }
    boolean playing(){return source.current()!=null;}
    boolean hasLyrics(){var song=source.current();return song!=null&&!song.lyrics().empty();}
    String lyricStatus(){
        if(HyperionClient.hiding())return UiLang.tr("panel.hidden");
        var song=source.current();
        return song==null?UiLang.tr("panel.wait"):song.status().label();
    }
    float height(){return 68*open;}
    float width(){return width;}
    boolean prepare(Canvas c,boolean editing){
        if(!a.enabled("music")||HyperionClient.hiding())return false;
        now=System.nanoTime();
        //#if MC>=1_20_05
        float dt=Math.clamp((now-lastFrame)*1e-9f,0,.12f);
        //#else
        //$$ float dt=dev.hyperion.client.Java17.clamp((now-lastFrame)*1e-9f,0,.12f);
        //#endif
        lastFrame=now;
        boolean motion=a.enabled("motion")&&!editing;
        MusicSource.Song song=source.current();
        preview=song==null&&editing;
        boolean show=song!=null||preview;
        //#if MC>=1_20_05
        open=motion?Math.clamp(open+(show?5:-6)*dt,0f,1f):show?1:0;
        //#else
        //$$ open=motion?dev.hyperion.client.Java17.clamp(open+(show?5:-6)*dt,0f,1f):show?1:0;
        //#endif
        if(open<=.005f){current=null;clear();releaseArt(Minecraft.getInstance());return false;}
        if(song!=null)current=song;
        art=a.enabled("album")&&(preview||current!=null&&current.cover()!=null);
        if(!show&&current==null)return false;
        String next,identity;
        if(preview){
            next=UiLang.tr("option.music");subtitle=UiLang.tr("hud.playback");progress=.42f;identity="";
        }else{
            long position=current.positionAt(now);
            boolean synced=a.enabled("lyrics")&&(current.status()!=OnlineLyrics.Status.ONLINE||a.enabled("online_lyrics"));
            String line=synced?current.lyrics().at(position,a.percent("lyric_shift")*100):"";
            String title=current.title(),artist=current.artist();
            next=line.isBlank()?title:line;
            subtitle=line.isBlank()?artist:artist.isBlank()?title:title+"   ·   "+artist;
            progress=current.duration()>0?clamp(position/(float)current.duration()):0;
            identity=title+"\n"+artist;
            if(art)upload(current.cover());
        }
        if(!next.equals(headline)||!lastSong.equals(identity)){
            previous=lastSong.equals(identity)&&motion?headline:"";
            changed=now;headline=next;lastSong=identity;
        }
        //#if MC>=1_20_05
        float target=editing?368:Math.clamp(Math.max(c.width(headline,18,true),c.width(subtitle,13,false))+(art?126:88),art?302:268,492);
        //#else
        //$$ float target=editing?368:dev.hyperion.client.Java17.clamp(Math.max(c.width(headline,18,true),c.width(subtitle,13,false))+(art?126:88),art?302:268,492);
        //#endif
        width+=(target-width)*(motion?1-(float)Math.exp(-dt*10):1);
        if(Math.abs(width-target)<.05f)width=target;
        return true;
    }
    void draw(Canvas c){
        float old=c.alpha,t=PanelScreen.bezier(open);
        c.alpha*=PanelScreen.smooth(open);
        c.save(width/2,0,.79f+.21f*t);
        c.draw("island",-12,-12,width+24,92,WHITE,1);
        if(art){
            if(preview){
                c.draw("albumTile",11,10,48,48,a.hue().fill,.76f);
                c.icon("music",35,34,25,WHITE);
            }else{
                c.translate(11,10);
                //#if MC>=1_21_06
                c.g.pose().scale(.5f);
                c.g.blit(GuiDraw.TEXTURED,COVER,0,0,0f,0f,96,96,96,96,0xffffff|(Math.round(255*c.alpha)<<24));
                //#else
                //$$ LegacyPose.of(c.g).scale(.5f);
                //$$ GuiDraw.blit(c.g,COVER,0,0,0f,0f,96,96,96,96,0xffffff|(Math.round(255*c.alpha)<<24));
                //#endif
                c.restore();
            }
            c.draw("albumRim",11,10,48,48,WHITE,.21f);
        }
        float x=art?73:26,room=width-x-53;
        int accent=a.hue().rgb;
        for(int i=0;i<5;i++){
            double wave=a.enabled("motion")?.5+.5*Math.sin(now*6.7e-9+i*1.75):.45;
            float h=5+(float)wave*(i==0||i==4?9:17);
            c.draw("bar",width-42+i*4.6f,33-h/2,2.6f,h,accent,.98f);
        }
        float f=previous.isEmpty()?1:PanelScreen.bezier((now-changed)/270_000_000f);
        float y=subtitle.isBlank()?31:22;
        //#if MC>=1_20_05
        float size=Math.clamp(18*room/Math.max(1,c.width(headline,18,true)),15,18);
        //#else
        //$$ float size=dev.hyperion.client.Java17.clamp(18*room/Math.max(1,c.width(headline,18,true)),15,18);
        //#endif
        if(f<1)c.text(c.fit(previous,size,true,room),x,y-7*f,size,true,BODY,1-f);
        c.text(c.fit(headline,size,true,room),x,y+7*(1-f),size,true,BODY,f);
        if(!subtitle.isBlank())c.text(c.fit(subtitle,13,false,room),x,42,13,false,SUB);
        if(a.enabled("music_progress")&&progress>0){
            c.rail(x,54,room,2,WHITE,.15f);
            c.rail(x,54,Math.max(2,room*progress),2,accent,.95f);
        }
        c.restore();c.alpha=old;
    }
}
