package dev.hyperion.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.*;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.locale.Language;
import org.lwjgl.system.MemoryUtil;

final class EarlyApi {
    static final Map<String,String> ENGLISH=english();
    private static Map<String,String> english(){
        var map=new HashMap<String,String>();
        try(var stream=Language.class.getResourceAsStream("/assets/minecraft/lang/en_us.json")){
            if(stream!=null)Language.loadFromJson(stream,map::put);
        }catch(IOException | RuntimeException ex){HyperionClient.report(ex);}
        return map;
    }
    static boolean bound(KeyMapping key,InputConstants.Key value){
        return value.equals(KeyMappingHelper.getBoundKeyOf(key));
    }
    static ByteBuffer pixels(NativeImage image){
        if(image.format()!=NativeImage.Format.RGBA||image.getPointer()==0)
            throw new IllegalStateException("Expected an open RGBA texture");
        int bytes=Math.multiplyExact(Math.multiplyExact(image.getWidth(),image.getHeight()),4);
        return MemoryUtil.memByteBuffer(image.getPointer(),bytes);
    }
    private EarlyApi(){}
}
