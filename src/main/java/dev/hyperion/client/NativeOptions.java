package dev.hyperion.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
//#if MC>=1_21_00
import net.minecraft.client.gui.screens.options.OptionsScreen;
//#else
//$$ import net.minecraft.client.gui.screens.OptionsScreen;
//#endif
import net.minecraft.network.chat.Component;

/** The original options screen, opened from the panel. PanelScreen.redirect() lets it through. */
final class NativeOptions extends OptionsScreen {
    private final PanelScreen panel;
    private final boolean relay;
    private NativeOptions(PanelScreen panel,boolean relay){
        //#if MC<26_01_00 || MC>=26_03_00
        super(panel,Minecraft.getInstance().options);
        //#else
        //$$ super(panel,Minecraft.getInstance().options,Minecraft.getInstance().level!=null);
        //#endif
        this.panel=panel;this.relay=relay;
    }
    //#if MC>=26_02_00
    static void open(PanelScreen panel){Minecraft.getInstance().gui.setScreen(new NativeOptions(panel,false));}
    //#else
    //$$ static void open(PanelScreen panel){Minecraft.getInstance().setScreen(new NativeOptions(panel,false));}
    //#endif
    /** A page opened through a relay goes back to the panel, or to the game from the wheel, never to the relay itself. */
    Screen target(){return relay?panel:this;}
    /**
     * Press an options button without showing the options screen. Mods such as Sodium replace
     * what the button opens, so this needs no knowledge of any of them. There is no panel on the wheel.
     */
    static boolean press(PanelScreen panel,String label){
        var mc=Minecraft.getInstance();
        try{
            var relay=new NativeOptions(panel,true);
            var win=mc.getWindow();
            //#if MC>=1_21_11
            relay.init(win.getGuiScaledWidth(),win.getGuiScaledHeight());
            //#else
            //$$ relay.init(mc,win.getGuiScaledWidth(),win.getGuiScaledHeight());
            //#endif
            String text=Component.translatable(label).getString();
            for(var child:relay.children())if(child instanceof Button button&&button.active
                    &&button.getMessage().getString().equals(text)){
                //#if MC>=1_21_09
                button.onPress(GameApi.enter());
                //#else
                //$$ button.onPress();
                //#endif
                break;
            }
        }catch(RuntimeException|LinkageError e){HyperionClient.report(e);}
        //#if MC>=26_02_00
        return mc.gui.screen()!=panel;
        //#else
        //$$ return mc.screen!=panel;
        //#endif
    }
}
