//#if MC<26_02_00
package dev.hyperion.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.*;
//#if MC>=26_01_00
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//#else
//$$ import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//#endif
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
        //#if MC>=26_01_00
        return value.equals(KeyMappingHelper.getBoundKeyOf(key));
        //#else
        //$$ return value.equals(KeyBindingHelper.getBoundKeyOf(key));
        //#endif
    }
    static ByteBuffer pixels(NativeImage image){
        //#if MC>=1_21_06
        if(image.format()!=NativeImage.Format.RGBA||image.getPointer()==0)
        //#else
        //$$ if(image.format()!=NativeImage.Format.RGBA||((dev.hyperion.client.mixin.PixelsAccess)(Object)image).hyperion$pixels()==0)
        //#endif
            throw new IllegalStateException("Expected an open RGBA texture");
        int bytes=Math.multiplyExact(Math.multiplyExact(image.getWidth(),image.getHeight()),4);
        //#if MC>=1_21_06
        return MemoryUtil.memByteBuffer(image.getPointer(),bytes);
        //#else
        //$$ return MemoryUtil.memByteBuffer(((dev.hyperion.client.mixin.PixelsAccess)(Object)image).hyperion$pixels(),bytes);
        //#endif
    }
    private EarlyApi(){}
}
//#endif
