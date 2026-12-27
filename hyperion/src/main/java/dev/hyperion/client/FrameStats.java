package dev.hyperion.client;

import java.util.Arrays;

/** Average and low frame rates over the last minute, from the duration of every frame. */
public final class FrameStats {
    private static final long WINDOW=60_000_000_000L,INTERVAL=1_000_000_000L;
    record Summary(int average,int low,int lowest){}
    private final long[] samples;
    private int head,size;
    private long total,sinceUpdate;
    private Summary summary;
    FrameStats(int capacity){samples=new long[capacity];}

    private static final FrameStats live=new FrameStats(1<<15);
    /** Called by the game once per frame. */
    public static void frame(long nanos){
        var a=HyperionClient.preferences;
        var mc=net.minecraft.client.Minecraft.getInstance();
        if(a==null||!a.enabled("fps")||!a.enabled("fps_extended")||mc.level==null||mc.gui.overlay()!=null)live.clear();
        else live.add(nanos);
    }
    /** Null until the first second has been measured. */
    static Summary current(){return live.summary;}

    void clear(){head=size=0;total=sinceUpdate=0;summary=null;}
    void add(long nanos){
        if(nanos<=0)return;
        if(size==samples.length)drop();
        samples[(head+size++)%samples.length]=nanos;
        total+=nanos;
        while(size>1&&total-samples[head]>=WINDOW)drop();
        sinceUpdate+=nanos;
        if(sinceUpdate>=INTERVAL){sinceUpdate=0;summary=summarize();}
    }
    private void drop(){total-=samples[head];head=(head+1)%samples.length;size--;}
    Summary summarize(){
        long[] sorted=new long[size];
        for(int i=0;i<size;i++)sorted[i]=samples[(head+i)%samples.length];
        Arrays.sort(sorted);
        return new Summary(rate(total,size),slowest(sorted,100),slowest(sorted,1000));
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
