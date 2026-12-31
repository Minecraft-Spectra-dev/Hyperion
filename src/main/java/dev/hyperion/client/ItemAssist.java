package dev.hyperion.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
//#if MC>=1_20_05
import net.minecraft.core.component.DataComponents;
//#endif
import net.minecraft.world.item.ItemStack;

/** Local input guards. Never replace a stack or send an action on the player's behalf. */
public final class ItemAssist {
    private ItemAssist(){}
    private record Drop(LocalPlayer owner,int slot,ItemStack stack,boolean all,long expires) {
        boolean valid(LocalPlayer player,long now){
            //#if MC>=1_21_05
            return owner==player&&now<expires&&player.isAlive()&&player.getInventory().getSelectedSlot()==slot
            //#else
            //$$ return owner==player&&now<expires&&player.isAlive()&&player.getInventory().selected==slot
            //#endif
                &&ItemStack.matches(stack,player.getMainHandItem());
        }
    }
    private static Drop pending;
    private static boolean released;
    private static long lastMiningNotice;
    private static String prompt;

    static void tick(Minecraft mc){
        if(pending==null)return;
        //#if MC>=26_02_00
        if(!GameAssist.enabled("drop_confirm")||mc.gui.screen()!=null||mc.gui.overlay()!=null
        //#else
        //$$ if(!GameAssist.enabled("drop_confirm")||mc.screen!=null||mc.getOverlay()!=null
        //#endif
                ||!pending.valid(mc.player,System.nanoTime())){
            clear();
        }else if(!mc.options.keyDrop.isDown())released=true;
    }
    private static void clear(){
        pending=null;
        released=false;
        if(prompt!=null)HyperionClient.hud.dismiss(prompt);
        prompt=null;
    }
    public static void release(KeyMapping key){
        if(pending!=null&&key==Minecraft.getInstance().options.keyDrop)released=true;
    }
    public static boolean allowDrop(LocalPlayer player,boolean all){
        if(!GameAssist.enabled("drop_confirm")||player.getMainHandItem().isEmpty()){
            if(pending!=null)clear();
            return true;
        }
        long now=System.nanoTime();
        if(pending!=null&&pending.valid(player,now)&&pending.all==all){
            if(!released)return false;
            clear();
            return true;
        }
        var stack=player.getMainHandItem();
        //#if MC>=1_21_05
        pending=new Drop(player,player.getInventory().getSelectedSlot(),stack.copy(),all,now+1_500_000_000L);
        //#else
        //$$ pending=new Drop(player,player.getInventory().selected,stack.copy(),all,now+1_500_000_000L);
        //#endif
        released=!Minecraft.getInstance().options.keyDrop.isDown();
        prompt=all?UiLang.format("hud.drop_stack",stack.getCount()):UiLang.tr("hud.drop_one");
        HyperionClient.hud.notifyUser(prompt);
        return false;
    }
    public static boolean stopMining(LocalPlayer p){
        //#if MC>=1_20_05
        if(!GameAssist.enabled("mining_guard")||p==null||p.hasInfiniteMaterials()||p.isSpectator())return false;
        //#else
        //$$ if(!GameAssist.enabled("mining_guard")||p==null||p.getAbilities().instabuild||p.isSpectator())return false;
        //#endif
        ItemStack held=p.getMainHandItem();
        //#if MC>=1_20_05
        var tool=held.get(DataComponents.TOOL);
        if(!held.isDamageableItem()||tool==null||tool.damagePerBlock()<=0)return false;
        //#else
        //$$ int cost=held.getItem() instanceof net.minecraft.world.item.SwordItem?2:
            //$$ held.getItem() instanceof net.minecraft.world.item.DiggerItem||held.getItem() instanceof net.minecraft.world.item.ShearsItem?1:0;
        //$$ if(!held.isDamageableItem()||cost<=0)return false;
        //#endif
        int left=held.getMaxDamage()-held.getDamageValue();
        //#if MC>=1_20_05
        if(left>HyperionClient.preferences.percent("mining_limit")&&left>tool.damagePerBlock())return false;
        //#else
        //$$ if(left>HyperionClient.preferences.percent("mining_limit")&&left>cost)return false;
        //#endif
        long now=System.nanoTime();
        if(lastMiningNotice==0||now-lastMiningNotice>1_250_000_000L){
            lastMiningNotice=now;
            HyperionClient.hud.notifyUser(UiLang.format("hud.mining_guard",left));
        }
        return true;
    }
}
