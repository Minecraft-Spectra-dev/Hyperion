package dev.hyperion.client;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

/** Average and low frame rates over the last minute, from the duration of every frame. */
public final class FrameStats {
    private static final long WINDOW=60_000_000_000L,INTERVAL=1_000_000_000L;
    record Summary(int average,int low,int lowest){}
    private long[] samples;
    private int head,size;
    private long total,sinceUpdate;
    private Summary summary;
    private CompletableFuture<Summary> pending;
    FrameStats(int capacity){samples=new long[capacity];}

    /** Enough for a minute at more than 4000 frames per second. */
    private static final int LIMIT=1<<18;
    private static final FrameStats live=new FrameStats(1<<14);
    /** Called by the game once per frame. */
    public static void frame(long nanos){
        var a=HyperionClient.preferences;
        var mc=net.minecraft.client.Minecraft.getInstance();
        //#if MC>=26_02_00
        if(a==null||!a.enabled("fps")||!a.enabled("fps_extended")||mc.level==null||mc.gui.overlay()!=null)live.clear();
        //#else
        //$$ if(a==null||!a.enabled("fps")||!a.enabled("fps_extended")||mc.level==null||mc.getOverlay()!=null)live.clear();
        //#endif
        else live.add(nanos);
    }
    /** Null until the first second has been measured. */
    static Summary current(){return live.latest();}
    private Summary latest(){
        if(pending!=null&&pending.isDone()){
            summary=pending.join();
            pending=null;
        }
        return summary;
    }

    void clear(){head=size=0;total=sinceUpdate=0;summary=null;pending=null;}
    void add(long nanos){
        if(nanos<=0)return;
        if(size==samples.length){
            if(size<LIMIT)grow();
            else drop();
        }
        samples[(head+size++)%samples.length]=nanos;
        total+=nanos;
        while(size>1&&total-samples[head]>=WINDOW)drop();
        sinceUpdate+=nanos;
        if(sinceUpdate>=INTERVAL){sinceUpdate=0;latest();if(pending==null)pending=measure();}
    }
    private void grow(){
        samples=ordered(samples.length*2);
        head=0;
    }
    /** The frames of the window, oldest first. */
    private long[] ordered(int length){
        long[] copy=new long[length];
        int first=Math.min(size,samples.length-head);
        System.arraycopy(samples,head,copy,0,first);
        System.arraycopy(samples,0,copy,first,size-first);
        return copy;
    }
    private void drop(){total-=samples[head];head=(head+1)%samples.length;size--;}
    /** Sorting a minute of frames takes a while, so it must not become part of the next frame time. */
    private CompletableFuture<Summary> measure(){
        long[] copy=ordered(size);
        long time=total;
        //#if MC>=1_21_11
        return CompletableFuture.supplyAsync(()->summarize(copy,time),net.minecraft.util.Util.backgroundExecutor());
        //#else
        //$$ return CompletableFuture.supplyAsync(()->summarize(copy,time),net.minecraft.Util.backgroundExecutor());
        //#endif
    }
    static Summary summarize(long[] sorted,long total){
        Arrays.sort(sorted);
        return new Summary(rate(total,sorted.length),slowest(sorted,100),slowest(sorted,1000));
    }
    /** Frame rate across the slowest 1/part of all frames, using at least one frame. */
    private static int slowest(long[] sorted,int part){
        int count=Math.max(1,sorted.length/part);
        long time=0;
        for(int i=sorted.length-count;i<sorted.length;i++)time+=sorted[i];
        return rate(time,count);
    }
    private static int rate(long time,int frames){return (int)Math.round(frames*1e9/time);}
}
