package dev.hyperion.client;

import com.mojang.blaze3d.platform.InputConstants;
//#if MC>=1_21_09
import net.minecraft.client.input.KeyEvent;
//#endif
import net.minecraft.client.resources.sounds.Sound;
//#if MC<26_04_00
//$$ import net.minecraft.client.sounds.SoundManager;
//#endif

/** Small differences between game versions. */
final class GameApi {
    /** What a sound event draws when nothing should be heard. */
    //#if MC>=26_04_00
    static final Sound SILENCE=null;
    static boolean silent(Sound sound){return sound==null;}
    static KeyEvent enter(){return new KeyEvent(InputConstants.KEY_RETURN,0,0,false);}
    //#else
    //$$ static final Sound SILENCE=SoundManager.INTENTIONALLY_EMPTY_SOUND;
    //$$ static boolean silent(Sound sound){return sound==SoundManager.EMPTY_SOUND||sound==SILENCE;}
    //$$ static KeyEvent enter(){return new KeyEvent(InputConstants.KEY_RETURN,0,0);}
    //#endif
    private GameApi(){}
}
