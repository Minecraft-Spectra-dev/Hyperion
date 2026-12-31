# Minecraft 1.20 uses the pre-1.21 options packages and explicit vertex finalization.
function Convert-HyperionClassic([version]$Version,[string]$File,[string]$Text){
    $Text=$Text -creplace '\bIdentifier\b','ResourceLocation'
    $Text=$Text.Replace('new VideoSettingsScreen(s,mc,opts)','new VideoSettingsScreen(s,opts)')
    $Text=$Text.Replace('new Sound(id,one,one,','new Sound(id.toString(),one,one,')
    $Text=$Text.Replace('net.minecraft.client.gui.screens.options.','net.minecraft.client.gui.screens.')
    $Text=$Text.Replace('net/minecraft/client/gui/screens/options/','net/minecraft/client/gui/screens/')
    $Text=$Text.Replace('ResourceLocation.fromNamespaceAndPath(','new ResourceLocation(')
    $Text=$Text.Replace('ResourceLocation.withDefaultNamespace(','new ResourceLocation(')
    $Text=$Text.Replace('net.minecraft.resources.new ResourceLocation(','new net.minecraft.resources.ResourceLocation(')
    $Text=$Text.Replace('Tesselator.getInstance().begin(','Tesselator.getInstance().getBuilder();out.begin(')
    $Text=$Text.Replace('out.buildOrThrow()','out.end()')
    if($Text.Contains('.addVertex(')){
        $Text=$Text -creplace '(?m)(\.addVertex\([^\r\n;]+);','$1.endVertex();'
        $Text=$Text.Replace('.addVertex(','.vertex(').Replace('.setColor(','.color(').Replace('.setUv(','.uv(').Replace('.setLight(','.uv2(')
    }
    if($File.EndsWith('/ShotFrameMixin.java')){
        $Text=$Text.Replace('render(Lnet/minecraft/client/DeltaTracker;Z)V','render(FJZ)V')
        $Text=$Text.Replace('net.minecraft.client.DeltaTracker delta','float delta,long time')
        $Text=$Text.Replace('original.call(renderer,delta,advance)','original.call(renderer,delta,time,advance)')
    }
    if($File.EndsWith('/PrivacyGuiMixin.java')){$Text=$Text.Replace('DeltaTracker delta','float delta')}
    if($File.EndsWith('/SoundOptionsMixin.java')){
        $Text=$Text.Replace('@Inject(method="addOptions"','@org.spongepowered.asm.mixin.Shadow private net.minecraft.client.gui.components.OptionsList list;
    @Inject(method="init"')
    }
    if($File.EndsWith('/Durability.java')){
        $Text=$Text -creplace '(?s)        var enchantments=stack.getEnchantments\(\);.*?if\(level<=0\)break;', '        int level=net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(Enchantments.UNBREAKING,stack);
        if(level>0){'
        $Text=$Text.Replace('!stack.is(ItemTags.ARMOR_ENCHANTABLE)','!(stack.getItem() instanceof net.minecraft.world.item.ArmorItem)')
    }
    if($Version -lt [version]'1.20.5'){
        $Text=$Text.Replace('import net.minecraft.core.component.DataComponents;','')
        $Text=$Text.Replace('p.hasInfiniteMaterials()','p.getAbilities().instabuild')
        $Text=$Text.Replace('var tool=held.get(DataComponents.TOOL);','int cost=held.getItem() instanceof net.minecraft.world.item.SwordItem?2:
            held.getItem() instanceof net.minecraft.world.item.DiggerItem||held.getItem() instanceof net.minecraft.world.item.ShearsItem?1:0;')
        $Text=$Text.Replace('tool==null||tool.damagePerBlock()<=0','cost<=0').Replace('tool.damagePerBlock()','cost')
        $Text=$Text.Replace('ItemStack.isSameItemSameComponents(','ItemStack.isSameItemSameTags(')
        $Text=$Text.Replace('.getEffect().value()','.getEffect()')
        $Text=$Text.Replace('MobEffects.MOVEMENT_SPEED.value()','MobEffects.MOVEMENT_SPEED')
        $Text=$Text.Replace('MobEffects.DAMAGE_BOOST.value()','MobEffects.DAMAGE_BOOST')
        $Text=$Text.Replace('JOrbisAudioStream','com.mojang.blaze3d.audio.OggAudioStream')
        $Text=$Text.Replace('@Override protected void setInitialFocus()','protected void setInitialFocus()')
        $Text=$Text.Replace('minecraft.options.getMenuBackgroundBlurriness()==0','false')
        $Text=$Text.Replace('renderBlurredBackground(delta);','ClassicBackground.blur(g,delta);')
        $Text=$Text.Replace('renderPanorama(g,delta);','dev.hyperion.client.ClassicBackground.panorama(g,this,delta);')
        $Text=$Text.Replace('LegacyCursor.clear();super.removed();','ClassicBackground.close();LegacyCursor.clear();super.removed();')
        $Text=$Text.Replace('Minecraft.getInstance().screen.setTooltipForNextRenderPass(','Minecraft.getInstance().screen.setTooltipForNextRenderPass(List.of((')
        $Text=$Text.Replace('Component.translatable("title.multiplayer.disabled"));','Component.translatable("title.multiplayer.disabled")).getVisualOrderText()));')
        $Text=$Text.Replace('client.shutdownNow();client=null;','client=null;').Replace('if(client!=null)client.shutdownNow();','client=null;')
        $Text=$Text.Replace('units-=pollFirstEntry().getValue().getCharCount()','units-=remove(keySet().iterator().next()).getCharCount()')
        $Text=$Text -creplace '(\w+)\.pollFirstEntry\(\).getValue\(\)','$1.remove($1.keySet().iterator().next())'
        $Text=$Text -creplace '(\w+)\.pollFirstEntry\(\)','$1.remove($1.keySet().iterator().next())'
        if($File.EndsWith('/SoundOptionsMixin.java')){
            $Text=$Text.Replace('list.addSmall(List.of(TitleDelay.slider()))','list.addBig(TitleDelay.option())')
        }
        if($File.EndsWith('/TitleDelay.java')){
            $Text=$Text.Replace('    public static AbstractSliderButton slider()','
    public static net.minecraft.client.OptionInstance<Integer> option(){
        return new net.minecraft.client.OptionInstance<>("hyperion.title_music.delay",
            n->Tooltip.create(Component.translatable("hyperion.title_music.delay.hint")),
            (name,n)->CommonComponents.optionNameValue(name,n==RANDOM?Component.translatable("hyperion.title_music.delay.random"):
                Component.translatable("hyperion.title_music.delay.seconds",n)),
            new net.minecraft.client.OptionInstance.IntRange(0,RANDOM),step(),
            n->text(n==RANDOM?"":n.toString()));
    }
    public static AbstractSliderButton slider()')
        }
        $Text=$Text.Replace('Math.clamp(','dev.hyperion.client.Java17.clamp(')
        $Text=$Text.Replace('.getFirst()','.get(0)')
        $Text=$Text -creplace '\b(enabled|digits|spans)\.getLast\(\)','$1.get($1.size()-1)'
        $Text=$Text.Replace('digits.removeLast()','digits.remove(digits.size()-1)')
        $Text=$Text -creplace 'Thread\.ofPlatform\(\)\.daemon\((?:true)?\)\.name\(("[^"]+")\)\.factory\(\)','Java17.daemon($1)'
        $Text=$Text -creplace 'Thread\.ofPlatform\(\)\.daemon\((?:true)?\)\.name\(("[^"]+")\)\.unstarted\(','Java17.daemon($1).newThread('
    }
    if($Version -lt [version]'1.20.3'){
        $Text=$Text.Replace('SystemToast.SystemToastId DEBUG_HIDDEN=new SystemToast.SystemToastId()',
            'SystemToast.SystemToastIds DEBUG_HIDDEN=SystemToast.SystemToastIds.PERIODIC_NOTIFICATION')
        $Text=$Text.Replace('Util.nonCriticalIoPool()','Util.ioPool()')
        $Text=$Text.Replace('.withColor(0x81efcd)','.withStyle(style->style.withColor(0x81efcd))')
        $Text=$Text.Replace('world?mc.level.tickRateManager().tickrate():20','20')
        $Text=$Text.Replace('MobEffectUtil.formatDuration(e,1f,rate)','MobEffectUtil.formatDuration(e,1f)')
        $Text=$Text.Replace('!ClientScreen.visible(area)||','')
        $Text=$Text -creplace '(search|action)\.setRectangle\(','ClassicWidgets.bounds($1,'
    }
    if($Version -lt [version]'1.20.2'){
        if($File.EndsWith('/FrameTimeMixin.java')){
            # The integrated server also owns a FrameTimer.
            $Text=$Text.Replace('@Mixin(DebugScreenOverlay.class)','@Mixin(net.minecraft.util.FrameTimer.class)')
            $Text=$Text.Replace('FrameStats.frame(nanos);','if((Object)this==net.minecraft.client.Minecraft.getInstance().getFrameTimer())FrameStats.frame(nanos);')
        }
        $Text=$Text.Replace('mc.isGameLoadFinished()','(mc.getOverlay()==null)')
        $Text=$Text.Replace('mc.getDebugOverlay().showDebugScreen()','mc.options.renderDebug')
        $Text=$Text.Replace('((dev.hyperion.client.mixin.DebugListAccess)mc.getDebugOverlay()).hyperion$visible(false);','mc.options.renderDebug=false;')
        $Text=$Text.Replace('super.renderBackground(g,x,y,delta);','super.renderBackground(g);')
        $Text=$Text -creplace 'void renderBackground\(GuiGraphics g,int x,int y,float delta\)\{\s+drawBackground\(g,x,y,delta\);','void renderBackground(GuiGraphics g){drawBackground(g,0,0,0);'
        $Text=$Text -creplace '(mouseScrolled|hyperion\$wheel)\(double (m?x),double (m?y),double dx,double dy','$1(double $2,double $3,double dy'
        $Text=$Text -creplace '(search|input)\.moveCursorToEnd\(false\)','ClassicWidgets.cursor($1,$1.getValue().length(),false)'
        $Text=$Text.Replace('search.moveCursorTo(','ClassicWidgets.cursor(search,')
    }
    return $Text
}
