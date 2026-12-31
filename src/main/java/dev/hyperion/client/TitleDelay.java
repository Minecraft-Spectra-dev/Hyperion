package dev.hyperion.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Tooltip;
//#if MC>=1_21_09
import net.minecraft.client.input.KeyEvent;
//#endif
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Pause between title tracks, stored in options.txt as seconds. Blank means random, like the original.
 * The slider ends at 60, but any number written into the file by hand is honoured.
 */
public final class TitleDelay {
    public static final String KEY="titleMusicDelay";
    private static final int LAST=60,RANDOM=LAST+1;
    /** Exactly what the file says, so that a value we do not touch is written back unchanged. */
    private static String text="";
    private static double seconds=-1;

    public static String text(){return text;}
    public static void text(String value){
        text=value==null?"":value.strip();
        double parsed=-1;
        if(!text.isEmpty())try{parsed=Double.parseDouble(text);}catch(NumberFormatException ignored){}
        seconds=parsed>=0?parsed:-1;
    }
    static boolean random(){return seconds<0;}
    static int ticks(){return (int)Math.min(Integer.MAX_VALUE,Math.round(seconds*20));}

    private static int step(){return random()?RANDOM:(int)Math.min(LAST,Math.round(seconds));}
    private static Component label(){
        Component value=random()?Component.translatable("hyperion.title_music.delay.random"):
            Component.translatable("hyperion.title_music.delay.seconds",
                seconds==Math.rint(seconds)&&seconds<1e15?Long.toString((long)seconds):text);
        return CommonComponents.optionNameValue(Component.translatable("hyperion.title_music.delay"),value);
    }
    //#if MC<1_20_05

    //$$ public static net.minecraft.client.OptionInstance<Integer> option(){
        //$$ return new net.minecraft.client.OptionInstance<>("hyperion.title_music.delay",
            //$$ n->Tooltip.create(Component.translatable("hyperion.title_music.delay.hint")),
            //$$ (name,n)->CommonComponents.optionNameValue(name,n==RANDOM?Component.translatable("hyperion.title_music.delay.random"):
                //$$ Component.translatable("hyperion.title_music.delay.seconds",n)),
            //$$ new net.minecraft.client.OptionInstance.IntRange(0,RANDOM),step(),
            //$$ n->text(n==RANDOM?"":n.toString()));
    //$$ }
    //#endif
    public static AbstractSliderButton slider(){return new Slider();}
    private static final class Slider extends AbstractSliderButton {
        Slider(){
            super(0,0,150,20,label(),(double)step()/RANDOM);
            setTooltip(Tooltip.create(Component.translatable("hyperion.title_music.delay.hint")));
        }
        @Override protected void updateMessage(){setMessage(label());}
        @Override protected void applyValue(){move((int)Math.round(value*RANDOM));}
        private void move(int step){
            //#if MC>=1_20_05
            step=Math.clamp(step,0,RANDOM);
            //#else
            //$$ step=dev.hyperion.client.Java17.clamp(step,0,RANDOM);
            //#endif
            // A larger number from the file also rests at 60. Touching the handle must not replace it.
            if(step!=step())text(step==RANDOM?"":Integer.toString(step));
            value=(double)step/RANDOM;
        }
        //#if MC>=1_21_11
        @Override public boolean keyPressed(KeyEvent e){
            int by=e.key()==InputConstants.KEY_LEFT?-1:e.key()==InputConstants.KEY_RIGHT?1:0;
            if(by==0||!canChangeValue)return super.keyPressed(e);
        //#elseif MC>=1_21_09
        //$$ @Override public boolean keyPressed(KeyEvent e){
            //$$ int by=e.key()==InputConstants.KEY_LEFT?-1:e.key()==InputConstants.KEY_RIGHT?1:0;
            //$$ if(by==0||!((dev.hyperion.client.mixin.SliderAccess)(Object)this).hyperion$editing())return super.keyPressed(e);
        //#else
        //$$ @Override public boolean keyPressed(int key,int scancode,int modifiers){
            //$$ int by=key==InputConstants.KEY_LEFT?-1:key==InputConstants.KEY_RIGHT?1:0;
            //$$ if(by==0||!((dev.hyperion.client.mixin.SliderAccess)(Object)this).hyperion$editing())return super.keyPressed(key,scancode,modifiers);
        //#endif
            move(step()+by);updateMessage();
            return true;
        }
    }
    private TitleDelay(){}
}
