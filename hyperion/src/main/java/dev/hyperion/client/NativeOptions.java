package dev.hyperion.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/** The original options screen, opened from the panel. PanelScreen.redirect() lets it through. */
final class NativeOptions extends OptionsScreen {
    private final PanelScreen panel;
    private final boolean relay;
    private NativeOptions(PanelScreen panel,boolean relay){
        super(panel,Minecraft.getInstance().options);
        this.panel=panel;this.relay=relay;
    }
    static void open(PanelScreen panel){Minecraft.getInstance().gui.setScreen(new NativeOptions(panel,false));}
    /** A page opened through a relay goes back to the panel, never to the relay itself. */
    Screen target(){return relay?panel:this;}
    /**
     * Press an options button without showing the options screen. Mods such as Sodium replace
     * what the button opens, so this needs no knowledge of any of them.
     */
    static boolean press(PanelScreen panel,String label){
        var mc=Minecraft.getInstance();
        try{
            var relay=new NativeOptions(panel,true);
            relay.init(panel.width,panel.height);
            String text=Component.translatable(label).getString();
            for(var child:relay.children())if(child instanceof Button button&&button.active
                    &&button.getMessage().getString().equals(text)){
                button.onPress(new KeyEvent(com.mojang.blaze3d.platform.InputConstants.KEY_RETURN,0,0));
                break;
            }
        }catch(RuntimeException|LinkageError e){HyperionClient.report(e);}
        return mc.gui.screen()!=panel;
    }
}
