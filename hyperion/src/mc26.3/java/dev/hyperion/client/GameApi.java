package dev.hyperion.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.SoundManager;

/** Small differences between game versions. */
final class GameApi {
    /** What a sound event draws when nothing should be heard. */
    static final Sound SILENCE=SoundManager.INTENTIONALLY_EMPTY_SOUND;
    static boolean silent(Sound sound){return sound==SoundManager.EMPTY_SOUND||sound==SILENCE;}
    static KeyEvent enter(){return new KeyEvent(InputConstants.KEY_RETURN,0,0);}
    private GameApi(){}
}
