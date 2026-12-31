package dev.hyperion.client;

import java.util.concurrent.ThreadFactory;

public final class Java17 {
    private Java17(){}
    static ThreadFactory daemon(String name){
        return task->{
            var thread=new Thread(task,name);
            thread.setDaemon(true);
            return thread;
        };
    }
    public static int clamp(long value,int low,int high){return (int)Math.max(low,Math.min(value,high));}
    public static long clamp(long value,long low,long high){return Math.max(low,Math.min(value,high));}
    public static float clamp(float value,float low,float high){return Math.max(low,Math.min(value,high));}
    public static double clamp(double value,double low,double high){return Math.max(low,Math.min(value,high));}
}
