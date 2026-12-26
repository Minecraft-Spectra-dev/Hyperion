package dev.hyperion.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.*;
import net.minecraft.locale.Language;
import net.minecraft.resources.Identifier;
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
    /** file is null for tracks registered by the game, a mod or a resource pack. */
    record Track(Identifier id,Sound sound,double weight,Path file){
        boolean added(){return file!=null;}
        String name(){
            if(added())return stem(file);
            String key=id.toShortLanguageKey().replace('/','.');
            var language=Language.getInstance();
            if(language.has(key))return language.getOrDefault(key,key);
            String path=id.getPath();
            return path.substring(path.lastIndexOf('/')+1).replace('_',' ');
        }
    }
    private static volatile Map<Identifier,Path> files=Map.of();

    private static String stem(Path file){
        String s=file.getFileName().toString();
        return s.substring(0,s.length()-4);
    }
    static Identifier event(){return Musics.MENU.sound().value().location();}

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
        var found=new LinkedHashMap<Identifier,Track>();
        var draw=new Draw();
        int left=20000;
        do{
            draw.begin();
            var sound=event.getSound(draw);
            if(sound==SoundManager.EMPTY_SOUND||sound==SoundManager.INTENTIONALLY_EMPTY_SOUND)continue;
            double chance=draw.chance;
            found.merge(sound.getLocation(),new Track(sound.getLocation(),sound,chance,null),
                (a,b)->new Track(a.id,a.sound,a.weight+b.weight,null));
        }while(draw.advance()&&--left>0);
        return List.copyOf(found.values());
    }
    private static List<Track> added(double weight){
        var list=new ArrayList<Track>();
        var paths=new HashMap<Identifier,Path>();
        if(Files.isDirectory(DIRECTORY))try(var entries=Files.list(DIRECTORY)){
            for(Path file:entries.filter(TitleMusic::accepts).filter(Files::isRegularFile)
                    .sorted(Comparator.comparing(p->p.getFileName().toString(),String.CASE_INSENSITIVE_ORDER)).toList()){
                // Identifiers cannot hold every file name, so the name is hashed.
                String hash=UUID.nameUUIDFromBytes(file.getFileName().toString().getBytes(StandardCharsets.UTF_8)).toString().replace("-","");
                var id=Identifier.fromNamespaceAndPath("hyperion",PREFIX+hash);
                var one=ConstantFloat.of(1);
                var sound=new Sound(id,one,one,1,Sound.Type.FILE,true,false,16);
                paths.put(sound.getPath(),file);
                list.add(new Track(id,sound,weight,file));
            }
        }catch(IOException|RuntimeException e){HyperionClient.report(e);}
        files=Map.copyOf(paths);
        return list;
    }
    static boolean enabled(Track track){return HyperionClient.preferences.extra(OFF+track.id,null)==null;}
    static void enable(Track track,boolean on)throws IOException{
        boolean silent=tracks().stream().noneMatch(TitleMusic::enabled);
        HyperionClient.preferences.extraValue(OFF+track.id,on?null:"true");
        changed(silent);
        HyperionClient.preferences.save();
    }
    /** Remove the copy in our folder. The file it was imported from is never touched. */
    static void delete(Track track)throws IOException{
        if(!track.added()||!DIRECTORY.equals(track.file.getParent()))return;
        boolean silent=tracks().stream().noneMatch(TitleMusic::enabled);
        Files.deleteIfExists(track.file);
        HyperionClient.preferences.extraValue(OFF+track.id,null);
        changed(silent);
        HyperionClient.preferences.save();
    }
    static boolean playing(Track track){
        var music=Minecraft.getInstance().getMusicManager();
        return music.isPlayingMusic(Musics.MENU)&&track.id.toShortLanguageKey().equals(music.getCurrentMusicTranslationKey());
    }
    /** Leave a track that is no longer wanted, and end the silence once there is something to play. */
    static void changed(boolean silent){
        var mc=Minecraft.getInstance();
        var music=mc.getMusicManager();
        var enabled=tracks().stream().filter(TitleMusic::enabled).toList();
        if(music.isPlayingMusic(Musics.MENU)){
            if(enabled.stream().anyMatch(TitleMusic::playing))return;
            music.stopPlaying();
        }else if(!silent||mc.level!=null)return;
        if(!enabled.isEmpty())music.startPlaying(Musics.MENU);
    }

    /** Called whenever a music instance has drawn its sound. */
    public static Sound choose(Identifier event,Sound drawn,RandomSource random){
        try{
            if(HyperionClient.preferences==null||!event.equals(event()))return drawn;
            var all=tracks();
            var enabled=all.stream().filter(TitleMusic::enabled).toList();
            if(all.isEmpty()||enabled.size()==all.size()&&all.stream().noneMatch(Track::added))return drawn;
            if(enabled.isEmpty())return SoundManager.INTENTIONALLY_EMPTY_SOUND;
            double at=random.nextDouble()*enabled.stream().mapToDouble(Track::weight).sum();
            for(var track:enabled)if((at-=track.weight)<0)return track.sound;
            return enabled.getLast().sound;
        }catch(RuntimeException|LinkageError e){HyperionClient.report(e);return drawn;}
    }
    /** Stream of an added track, or null for any other sound. */
    public static CompletableFuture<AudioStream> open(Identifier path,boolean loop){
        Path file=files.get(path);
        if(file==null)return null;
        return CompletableFuture.supplyAsync(()->{
            try{
                var in=new BufferedInputStream(Files.newInputStream(file));
                try{return loop?new LoopingAudioStream(JOrbisAudioStream::new,in):new JOrbisAudioStream(in);}
                catch(IOException|RuntimeException e){in.close();throw e;}
            }catch(IOException e){throw new CompletionException(e);}
        },net.minecraft.util.Util.nonCriticalIoPool());
    }
    /** Name of an added track for the "now playing" message, or null. */
    public static String title(String key){
        if(key==null||!key.startsWith("hyperion."))return null;
        for(var entry:files.entrySet()){
            String path=entry.getKey().getPath();
            String hash=path.substring(path.lastIndexOf('/')+1,path.length()-4);
            if(key.endsWith(hash))return stem(entry.getValue());
        }
        return null;
    }

    static boolean accepts(Path path){
        return path!=null&&path.getFileName()!=null&&path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".ogg");
    }
    /** Check that the game can decode the file, then copy it into our folder. */
    static CompletableFuture<Void> add(List<Path> sources){
        return CompletableFuture.runAsync(()->{
            for(Path source:sources)try{
                if(!accepts(source))throw new IOException("Not an OGG file");
                try(var stream=new JOrbisAudioStream(new BufferedInputStream(Files.newInputStream(source)))){
                    if(stream.getFormat().getChannels()>2)throw new IOException("Too many channels");
                }
                Files.createDirectories(DIRECTORY);
                if(DIRECTORY.equals(source.toAbsolutePath().normalize().getParent()))continue;
                String name=stem(source);
                Path target=DIRECTORY.resolve(name+".ogg");
                for(int i=2;Files.exists(target);i++){
                    if(Files.mismatch(source,target)==-1)break;
                    target=DIRECTORY.resolve(name+" ("+i+").ogg");
                }
                if(Files.exists(target))continue;
                Path part=Files.createTempFile(DIRECTORY,"import-",".tmp");
                try{Files.copy(source,part,StandardCopyOption.REPLACE_EXISTING);Files.move(part,target);}
                finally{Files.deleteIfExists(part);}
            }catch(IOException e){throw new CompletionException(e);}
        },net.minecraft.util.Util.nonCriticalIoPool());
    }

    /** Replays each sequence of draws in turn, like the digits of a counter. */
    private static final class Draw implements RandomSource {
        private final ArrayList<int[]> digits=new ArrayList<>();
        private int at;
        double chance;
        void begin(){at=0;chance=1;}
        boolean advance(){
            while(!digits.isEmpty()){
                int[] last=digits.getLast();
                if(++last[0]<last[1])return true;
                digits.removeLast();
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
