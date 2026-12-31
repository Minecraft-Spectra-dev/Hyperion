package dev.hyperion.client;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/** 1.20 through 1.20.4 ship without LWJGL FreeType. EngineFace owns layout and rasterization. */
final class NativeType {
    static final Path OS=Path.of(Objects.requireNonNullElse(System.getenv("WINDIR"),"C:/Windows"),"Fonts");
    record Glyph(int id,int cluster,float advance,float x,float y){}
    record Raster(int[] argb,int w,int h,int left,int top,boolean color,boolean sdf){}
    interface Face {
        int index(int cp);
        List<Glyph> shape(String text,boolean rtl);
        Raster render(int glyph,int px,boolean bold,boolean italic,boolean emoji,boolean sdf);
    }
    static Face face(String file){return null;}
    static void releasePreviousFont(){}
    static void close(){}
    private NativeType(){}
}
