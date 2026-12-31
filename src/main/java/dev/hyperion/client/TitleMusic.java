package dev.hyperion.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.*;
import net.minecraft.locale.Language;
//#if MC>=1_21_11
import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.resources.ResourceLocation;
//#endif
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

/** The tracks behind the title music event: whatever the game has registered, plus the player's own files. */
public final class TitleMusic {
    static final Path DIRECTORY=FabricLoader.getInstance().getConfigDir().resolve("hyperion/title_music").toAbsolutePath().normalize();
    private static final String OFF="title_music.off.",PREFIX="title/";
    /** What can be added. The game itself plays OGG Vorbis, everything else needs FFmpeg. */
    static final List<String> TYPES=List.of("ogg","oga","opus","mp3","m4a","m4b","aac","flac","wav","wma","aiff","aif","aifc",
        "caf","ape","wv","tta","ac3","eac3","mp2","mka","mp4","m4v","mov","mkv","webm","avi","wmv","flv","3gp","ts");
    /** Files that turned out to be undecodable, until the list is refreshed. */
    private static final Set<Path> broken=ConcurrentHashMap.newKeySet();
    /** file is null for tracks registered by the game, a mod or a resource pack. */
    //#if MC>=1_21_11
    record Track(Identifier id,Sound sound,double weight,Path file,boolean vorbis){
    //#else
    //$$ record Track(ResourceLocation id,Sound sound,double weight,Path file,boolean vorbis){
    //#endif
        boolean added(){return file!=null;}
        boolean broken(){return added()&&broken.contains(file);}
        boolean playable(){return !added()||!broken()&&(vorbis||PipedAudio.available());}
        /** Switched on, and something this installation can play. */
        boolean active(){return enabled(this)&&playable();}
        String name(){
            if(added())return stem(file);
            String key=id.toShortLanguageKey().replace('/','.');
            var language=Language.getInstance();
            if(language.has(key))return language.getOrDefault(key,key);
            String path=id.getPath();
            return path.substring(path.lastIndexOf('/')+1).replace('_',' ');
        }
    }
    //#if MC>=1_21_11
    private static volatile Map<Identifier,Path> files=Map.of();
    //#else
    //$$ private static volatile Map<ResourceLocation,Path> files=Map.of();
    //#endif

    private static String stem(Path file){
        String s=file.getFileName().toString();
        int dot=s.lastIndexOf('.');
        return dot<1?s:s.substring(0,dot);
    }
    //#if MC>=1_21_11
    static Identifier event(){return Musics.MENU.sound().value().location();}
    //#elseif MC>=1_21_06
    //$$ static ResourceLocation event(){return Musics.MENU.event().value().location();}
    //#elseif MC>=1_21_02
    //$$ static ResourceLocation event(){return Musics.MENU.getEvent().value().location();}
    //#else
    //$$ static ResourceLocation event(){return Musics.MENU.getEvent().value().getLocation();}
    //#endif

    static List<Track> tracks(){
        var list=new ArrayList<>(registered(Minecraft.getInstance().getSoundManager().getSoundEvent(event())));
        // An added track is as likely as an average registered one.
        double weight=list.isEmpty()?1:list.stream().mapToDouble(Track::weight).average().orElse(1);
        list.addAll(added(weight));
        return list;
    }
    /**
     * An event draws its sound with random numbers and may refer to other events. Walk through
     * every possible draw, so that nested events, mods and resource packs are all covered.
     */
    static List<Track> registered(WeighedSoundEvents event){
        if(event==null)return List.of();
        //#if MC>=1_21_11
        var found=new LinkedHashMap<Identifier,Track>();
        //#else
        //$$ var found=new LinkedHashMap<ResourceLocation,Track>();
        //#endif
        var draw=new Draw();
        int left=20000;
        do{
            draw.begin();
            var sound=event.getSound(draw);
            if(GameApi.silent(sound))continue;
            double chance=draw.chance;
            found.merge(sound.getLocation(),new Track(sound.getLocation(),sound,chance,null,true),
                (a,b)->new Track(a.id,a.sound,a.weight+b.weight,null,true));
        }while(draw.advance()&&--left>0);
        return List.copyOf(found.values());
    }
    private static List<Track> added(double weight){
        var list=new ArrayList<Track>();
        //#if MC>=1_21_11
        var paths=new HashMap<Identifier,Path>();
        //#else
        //$$ var paths=new HashMap<ResourceLocation,Path>();
        //#endif
        if(Files.isDirectory(DIRECTORY))try(var entries=Files.list(DIRECTORY)){
            for(Path file:entries.filter(TitleMusic::accepts).filter(Files::isRegularFile)
                    .sorted(Comparator.comparing(p->p.getFileName().toString(),String.CASE_INSENSITIVE_ORDER)).toList()){
                // Identifiers cannot hold every file name, so the name is hashed.
                String hash=UUID.nameUUIDFromBytes(file.getFileName().toString().getBytes(StandardCharsets.UTF_8)).toString().replace("-","");
                //#if MC>=1_21_11
                var id=Identifier.fromNamespaceAndPath("hyperion",PREFIX+hash);
                //#elseif MC>=1_21_00
                //$$ var id=ResourceLocation.fromNamespaceAndPath("hyperion",PREFIX+hash);
                //#else
                //$$ var id=new ResourceLocation("hyperion",PREFIX+hash);
                //#endif
                var one=ConstantFloat.of(1);
                //#if MC>=1_21_00
                var sound=new Sound(id,one,one,1,Sound.Type.FILE,true,false,16);
                //#else
                //$$ var sound=new Sound(id.toString(),one,one,1,Sound.Type.FILE,true,false,16);
                //#endif
                paths.put(sound.getPath(),file);
                list.add(new Track(id,sound,weight,file,inspected(file)));
            }
        }catch(IOException|RuntimeException e){HyperionClient.report(e);}
        files=Map.copyOf(paths);
        inspected.keySet().retainAll(paths.values());
        return list;
    }
    static boolean enabled(Track track){return HyperionClient.preferences.extra(OFF+track.id,null)==null;}
    static void enable(Track track,boolean on)throws IOException{
        boolean silent=tracks().stream().noneMatch(Track::active);
        HyperionClient.preferences.extraValue(OFF+track.id,on?null:"true");
        changed(silent);
        HyperionClient.preferences.save();
    }
    /** Remove the copy in our folder. The file it was imported from is never touched. */
    static void delete(Track track)throws IOException{
        if(!track.added()||!DIRECTORY.equals(track.file.getParent()))return;
        boolean silent=tracks().stream().noneMatch(Track::active);
        Files.deleteIfExists(track.file);
        HyperionClient.preferences.extraValue(OFF+track.id,null);
        changed(silent);
        HyperionClient.preferences.save();
    }
    static boolean playing(Track track){
        var music=Minecraft.getInstance().getMusicManager();
        //#if MC>=1_21_06
        return music.isPlayingMusic(Musics.MENU)&&track.id.toShortLanguageKey().equals(music.getCurrentMusicTranslationKey());
        //#else
        //$$ return music.isPlayingMusic(Musics.MENU)&&LegacyMusic.playing(music,track.id);
        //#endif
    }
    /** Leave a track that is no longer wanted, and end the silence once there is something to play. */
    static void changed(boolean silent){
        var mc=Minecraft.getInstance();
        var music=mc.getMusicManager();
        var enabled=tracks().stream().filter(Track::active).toList();
        if(music.isPlayingMusic(Musics.MENU)){
            if(enabled.stream().anyMatch(TitleMusic::playing))return;
            music.stopPlaying();
        }else if(!silent||mc.level!=null)return;
        //#if MC<1_21_04 || MC>=1_21_11
        if(!enabled.isEmpty())music.startPlaying(Musics.MENU);
        //#else
        //$$ if(!enabled.isEmpty())music.startPlaying(new net.minecraft.client.sounds.MusicInfo(Musics.MENU));
        //#endif
    }

    private static long started;
    //#if MC>=1_21_11
    public static boolean is(Music music){return music!=null&&music.sound().value().location().equals(event());}
    //#elseif MC>=1_21_06
    //$$ public static boolean is(Music music){return music!=null&&music.event().value().location().equals(event());}
    //#elseif MC>=1_21_02
    //$$ public static boolean is(Music music){return music!=null&&music.getEvent().value().location().equals(event());}
    //#else
    //$$ public static boolean is(Music music){return music!=null&&music.getEvent().value().getLocation().equals(event());}
    //#endif
    /** Ticks until the next title track. */
    public static int pause(Music music,RandomSource random){
        //#if MC>=1_21_06
        return TitleDelay.random()?net.minecraft.util.Mth.nextInt(random,music.minDelay(),music.maxDelay()):limit(0);
        //#else
        //$$ return TitleDelay.random()?net.minecraft.util.Mth.nextInt(random,music.getMinDelay(),music.getMaxDelay()):limit(0);
        //#endif
    }
    /** Longest pause that may remain, so a shorter setting also applies to a pause already running. */
    public static int limit(int original){
        if(TitleDelay.random())return original;
        // Music that ends as soon as it starts, for example when muted, must not restart every tick.
        return System.nanoTime()-started<1_000_000_000L?Math.max(20,TitleDelay.ticks()):TitleDelay.ticks();
    }
    /** Called whenever a music instance has drawn its sound. */
    //#if MC>=1_21_11
    public static Sound choose(Identifier event,Sound drawn,RandomSource random){
    //#else
    //$$ public static Sound choose(ResourceLocation event,Sound drawn,RandomSource random){
    //#endif
        try{
            if(HyperionClient.preferences==null||!event.equals(event()))return drawn;
            started=System.nanoTime();
            var all=tracks();
            var enabled=all.stream().filter(Track::active).toList();
            if(all.isEmpty()||enabled.size()==all.size()&&all.stream().noneMatch(Track::added))return drawn;
            if(enabled.isEmpty())return GameApi.SILENCE;
            double at=random.nextDouble()*enabled.stream().mapToDouble(Track::weight).sum();
            for(var track:enabled)if((at-=track.weight)<0)return track.sound;
            //#if MC>=1_20_05
            return enabled.getLast().sound;
            //#else
            //$$ return enabled.get(enabled.size()-1).sound;
            //#endif
        }catch(RuntimeException|LinkageError e){HyperionClient.report(e);return drawn;}
    }
    /** Stream of an added track, or null for any other sound. */
    //#if MC>=1_21_11
    public static CompletableFuture<AudioStream> open(Identifier path,boolean loop){
    //#else
    //$$ public static CompletableFuture<AudioStream> open(ResourceLocation path,boolean loop){
    //#endif
        Path file=files.get(path);
        if(file==null)return null;
        return CompletableFuture.supplyAsync(()->{
            try{
                if(!inspected(file))return new PipedAudio(file,loop);
                var in=new BufferedInputStream(Files.newInputStream(file));
                //#if MC>=1_20_05
                try{return loop?new LoopingAudioStream(JOrbisAudioStream::new,in):new JOrbisAudioStream(in);}
                //#else
                //$$ try{return loop?new LoopingAudioStream(com.mojang.blaze3d.audio.OggAudioStream::new,in):new com.mojang.blaze3d.audio.OggAudioStream(in);}
                //#endif
                catch(IOException|RuntimeException e){in.close();throw e;}
            }catch(IOException|RuntimeException e){
                // A failed future would leave the music manager waiting forever. End at once and move on.
                broken.add(file);
                HyperionClient.report(e);
                return new Nothing();
            }
        //#if MC>=1_21_11
        },net.minecraft.util.Util.nonCriticalIoPool());
        //#elseif MC>=1_20_03
        //$$ },net.minecraft.Util.nonCriticalIoPool());
        //#else
        //$$ },net.minecraft.Util.ioPool());
        //#endif
    }
    private static final class Nothing implements AudioStream {
        @Override public javax.sound.sampled.AudioFormat getFormat(){return new javax.sound.sampled.AudioFormat(48000,16,2,true,false);}
        @Override public java.nio.ByteBuffer read(int size){return null;}
        @Override public void close(){}
    }
    private record Inspected(long size,java.nio.file.attribute.FileTime modified,boolean vorbis){}
    private static final Map<Path,Inspected> inspected=new ConcurrentHashMap<>();
    /** Opens a file in our folder only when it is new or has changed. */
    private static boolean inspected(Path file){
        try{
            var now=Files.readAttributes(file,java.nio.file.attribute.BasicFileAttributes.class);
            var known=inspected.get(file);
            if(known==null||known.size!=now.size()||!known.modified.equals(now.lastModifiedTime())){
                known=new Inspected(now.size(),now.lastModifiedTime(),vorbis(file));
                inspected.put(file,known);
            }
            return known.vorbis;
        }catch(IOException e){return false;}
    }
    /** An .ogg file can also hold Opus or FLAC, so look inside. */
    private static boolean vorbis(Path file){
        String name=file.getFileName().toString().toLowerCase(Locale.ROOT);
        if(!name.endsWith(".ogg")&&!name.endsWith(".oga"))return false;
        //#if MC>=1_20_05
        try(var stream=new JOrbisAudioStream(new BufferedInputStream(Files.newInputStream(file)))){
        //#else
        //$$ try(var stream=new com.mojang.blaze3d.audio.OggAudioStream(new BufferedInputStream(Files.newInputStream(file)))){
        //#endif
            return stream.getFormat().getChannels()<=2;
        }catch(IOException|RuntimeException e){return false;}
    }
    /** Look again for FFmpeg, and give files that failed another chance. */
    static void retry(){broken.clear();inspected.clear();PipedAudio.locate();}
    /** Name of an added track for the "now playing" message, or null. */
    public static String title(String key){
        if(key==null||!key.startsWith("hyperion."))return null;
        for(var entry:files.entrySet()){
            String path=entry.getKey().getPath();
            String hash=path.substring(path.lastIndexOf('/')+1,path.length()-4); // resource path, always .ogg
            if(key.endsWith(hash))return stem(entry.getValue());
        }
        return null;
    }

    static boolean accepts(Path path){
        if(path==null||path.getFileName()==null)return false;
        String name=path.getFileName().toString();
        int dot=name.lastIndexOf('.');
        return dot>0&&TYPES.contains(name.substring(dot+1).toLowerCase(Locale.ROOT));
    }
    private static void add(Path source)throws IOException{
        if(!accepts(source)||!Files.isRegularFile(source))throw new IOException("Unsupported file: "+source.getFileName());
        // Without FFmpeg the file is still added. It is skipped until it can be played.
        if(!vorbis(source)&&PipedAudio.available())PipedAudio.validate(source);
        Files.createDirectories(DIRECTORY);
        if(DIRECTORY.equals(source.toAbsolutePath().normalize().getParent()))return;
        String file=source.getFileName().toString(),name=stem(source),type=file.substring(name.length());
        Path target=DIRECTORY.resolve(file);
        for(int i=2;Files.exists(target);i++){
            if(Files.mismatch(source,target)==-1)return;
            target=DIRECTORY.resolve(name+" ("+i+")"+type);
        }
        Path part=Files.createTempFile(DIRECTORY,"import-",".tmp");
        try{Files.copy(source,part,StandardCopyOption.REPLACE_EXISTING);Files.move(part,target);}
        finally{Files.deleteIfExists(part);}
    }
    /** Copy files into our folder unchanged. One bad file does not hold back the others. */
    static CompletableFuture<Void> add(List<Path> sources){
        return CompletableFuture.runAsync(()->{
            IOException failure=null;
            for(Path source:sources)try{add(source);}
            catch(IOException e){if(failure==null)failure=e;else failure.addSuppressed(e);}
            if(failure!=null)throw new CompletionException(failure);
        //#if MC>=1_21_11
        },net.minecraft.util.Util.nonCriticalIoPool());
        //#elseif MC>=1_20_03
        //$$ },net.minecraft.Util.nonCriticalIoPool());
        //#else
        //$$ },net.minecraft.Util.ioPool());
        //#endif
    }

    /** Replays each sequence of draws in turn, like the digits of a counter. */
    private static final class Draw implements RandomSource {
        private final ArrayList<int[]> digits=new ArrayList<>();
        private int at;
        double chance;
        void begin(){at=0;chance=1;}
        boolean advance(){
            while(!digits.isEmpty()){
                //#if MC>=1_20_05
                int[] last=digits.getLast();
                //#else
                //$$ int[] last=digits.get(digits.size()-1);
                //#endif
                if(++last[0]<last[1])return true;
                //#if MC>=1_20_05
                digits.removeLast();
                //#else
                //$$ digits.remove(digits.size()-1);
                //#endif
            }
            return false;
        }
        @Override public int nextInt(int bound){
            if(at==digits.size())digits.add(new int[]{0,bound});
            chance/=bound;
            return digits.get(at++)[0];
        }
        @Override public RandomSource fork(){return this;}
        @Override public PositionalRandomFactory forkPositional(){throw new UnsupportedOperationException();}
        @Override public void setSeed(long seed){}
        @Override public int nextInt(){return 0;}
        @Override public long nextLong(){return 0;}
        @Override public boolean nextBoolean(){return false;}
        @Override public float nextFloat(){return 0;}
        @Override public double nextDouble(){return 0;}
        @Override public double nextGaussian(){return 0;}
    }
    private TitleMusic(){}
}
