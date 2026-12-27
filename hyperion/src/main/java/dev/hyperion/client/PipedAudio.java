package dev.hyperion.client;

import net.minecraft.client.sounds.AudioStream;
import org.lwjgl.BufferUtils;
import javax.sound.sampled.AudioFormat;
import java.io.*;
import java.lang.ref.Cleaner;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

/** Audio decoded by FFmpeg while it plays. The source file is only read, and nothing is written to disk. */
final class PipedAudio implements AudioStream {
    private static final AudioFormat FORMAT=new AudioFormat(48000,16,2,true,false);
    /** Playlists and other formats that refer to further files stay out. */
    private static final String DEMUXERS="ogg,mp3,mov,mp4,m4a,3gp,3g2,mj2,aac,flac,wav,w64,asf,aiff,caf,ape,wv,tta,ac3,eac3,"+
        "matroska,webm,avi,flv,mpegts";
    private static final Cleaner cleaner=Cleaner.create();
    private static volatile Optional<Path> decoder;

    static boolean available(){
        var found=decoder;
        return (found==null?locate():found).isPresent();
    }
    static Optional<Path> locate(){
        Optional<Path> found;
        try{found=Optional.of(MenuVideo.executable());}
        catch(IOException|RuntimeException e){found=Optional.empty();}
        return decoder=found;
    }
    private static Process launch(Path file,boolean loop,String... output)throws IOException{
        if(!available())throw new MenuVideo.MissingDecoder();
        var args=new ArrayList<>(List.of(decoder.orElseThrow(MenuVideo.MissingDecoder::new).toString(),
            "-nostdin","-hide_banner","-loglevel","error","-protocol_whitelist","file,pipe","-format_whitelist",DEMUXERS));
        if(loop)Collections.addAll(args,"-stream_loop","-1");
        Collections.addAll(args,"-i",file.toAbsolutePath().toString(),"-map","0:a:0","-vn","-sn","-dn");
        Collections.addAll(args,output);
        return new ProcessBuilder(args).redirectError(ProcessBuilder.Redirect.DISCARD).start();
    }
    /** Decode the first second, to find out whether there is any usable audio. */
    static void validate(Path file)throws IOException{
        var process=launch(file,false,"-t","1","-abort_on","empty_output","-f","null","-");
        try{
            if(!process.waitFor(12,TimeUnit.SECONDS)||process.exitValue()!=0)
                throw new IOException("No playable audio in "+file.getFileName());
        }catch(InterruptedException e){Thread.currentThread().interrupt();throw new InterruptedIOException();}
        finally{process.destroyForcibly();}
    }

    private final Process process;
    private final InputStream in;
    private byte[] ahead;
    PipedAudio(Path file,boolean loop)throws IOException{
        var child=process=launch(file,loop,"-ar","48000","-ac","2","-c:a","pcm_s16le","-f","s16le","pipe:1");
        // The game drops a stream without closing it if the music is stopped while it is still opening.
        cleaner.register(this,child::destroyForcibly);
        in=child.getInputStream();
        try{
            // Wait for the first samples here, off the sound thread.
            ahead=in.readNBytes(FORMAT.getFrameSize()*4096);
            if(ahead.length<FORMAT.getFrameSize())throw new IOException("No playable audio in "+file.getFileName());
        }catch(IOException|RuntimeException e){close();throw e;}
    }
    @Override public AudioFormat getFormat(){return FORMAT;}
    @Override public ByteBuffer read(int size)throws IOException{
        int frame=FORMAT.getFrameSize(),wanted=Math.max(frame,size-size%frame);
        byte[] first=ahead;ahead=null;
        if(first==null)first=new byte[0];
        byte[] rest=first.length<wanted?in.readNBytes(wanted-first.length):new byte[0];
        int length=first.length+rest.length;
        length-=length%frame;
        if(length==0)return null;
        var data=BufferUtils.createByteBuffer(first.length+rest.length).put(first).put(rest).flip();
        return data.limit(length);
    }
    @Override public void close(){process.destroyForcibly();}
}
