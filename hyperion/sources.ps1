# Source overlays are keyed by the path relative to java/. Later roots override earlier ones.
# Mechanical name changes (including Mixin descriptors) are applied only to temporary sources.
. "$PSScriptRoot/classic.ps1"
function Get-HyperionSources {
    param([string]$Target,[string]$Generated)
    $glfw=$Target -match '^(1\.|26\.[12](\.|$))'
    $early=$Target -match '^(1\.|26\.1(\.|$))'
    $roots=@('main',$(if($Target -eq '26.4'){'mc26.4'}else{'mc26.3'}))
    if($glfw){$roots+='glfw'}
    if($early){$roots+='early'}
    $immediate=$Target.StartsWith('1.') -and [version]$Target -lt [version]'1.21.6'
    $v=[version]$Target
    $batched=$immediate -and $v -ge [version]'1.21.2'
    $combinedShadow=$batched -and $v -ge [version]'1.21.4'
    $gpu=$v -ge [version]'1.21.5'
    $classicKeys=$v -lt [version]'1.21.9'
    $oldNames=$v -lt [version]'1.21.11'
    if($Target.StartsWith('1.')){
        $base=if($immediate){'mc1.21.1'}else{'mc1.21.11'}
        $roots+=@('legacy',$base)
        if($batched){$roots+='batched'}
        if($v -lt [version]'1.20.5'){$roots+='java17'}
        if($v -lt [version]'1.20.3'){$roots+='classic'}
        if($v -lt [version]'1.21.2'){$roots+='softalpha'}
        if($oldNames -and !$immediate){$roots+='deferred'}
        if($base -ne "mc$Target"){$roots+="mc$Target"}
    }
    $sources=[ordered]@{}
    foreach($root in $roots){
        $dir=Join-Path $PSScriptRoot "src/$root/java"
        if(!(Test-Path -LiteralPath $dir)){continue}
        foreach($src in Get-ChildItem -LiteralPath $dir -Recurse -Filter '*.java'){
            $key=[IO.Path]::GetRelativePath($dir,$src.FullName).Replace('\','/')
            if($combinedShadow -and $root -eq 'mc1.21.1' -and $key.EndsWith('/ScrollMixin.java')){continue}
            $sources[$key]=$src.FullName
        }
    }
    if($immediate){
        # The immediate renderer predates Fabric's HUD layer registry.
        foreach($name in 'HudSnapshot','HotbarGroup','mixin/fabric/HudMeasureMixin','mixin/fabric/HudElementMixin'){
            $sources.Remove("dev/hyperion/client/$name.java")
        }
    }
    if($v -lt [version]'1.20.2'){
        $sources.Remove('dev/hyperion/client/mixin/DebugOpenMixin.java')
        $sources.Remove('dev/hyperion/client/mixin/DebugListAccess.java')
    }
    if($oldNames -and !$immediate){
        $reuse=@('mixin/SliderAccess')
        if($classicKeys){
            $reuse+=@('ClientScreen','LegacyKeys','LegacyCursor','TitleDelay','LegacyBuilder','GameText','Typesetter',
                'mixin/DebugOpenMixin','mixin/DebugListAccess','mixin/ChordMixin','mixin/GameFontMixin')
        }
        foreach($name in $reuse){
            $key="dev/hyperion/client/$name.java"
            $sources[$key]=Join-Path $PSScriptRoot "src/mc1.21.1/java/$key"
        }
        if(!$classicKeys){$sources.Remove('dev/hyperion/client/LetterRenderer.java')}
    }
    if(!$glfw){return $sources.Values}
    $aliases=[ordered]@{
        'com.mojang.renderpearl.api.'='com.mojang.blaze3d.'
        'com/mojang/renderpearl/api/'='com/mojang/blaze3d/'
        'InputConstants.Type.KEYBOARD'='InputConstants.Type.KEYSYM'
        'method="getOrResolve"'='method="resolve"'
        'KEY_LGUI'='KEY_LSUPER'
        'KEY_RGUI'='KEY_RSUPER'
        'isKeyDown(KEY_'='isKeyDown(Minecraft.getInstance().getWindow(),KEY_'
        'FT_LOAD_TARGET_LIGHT'='(FT_RENDER_MODE_LIGHT << 16)'
        'null,PREVIEW_TITLE)'='null)'
        'super(panel,Minecraft.getInstance().options);'='super(panel,Minecraft.getInstance().options,Minecraft.getInstance().level!=null);'
        'VanillaHudElements.INFO_BAR_FOREGROUND,'=''
        'w,h,color.getFormat(),null)'='w,h,false,color.getFormat())'
        'target.copyColorFrom(source);'='RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(source.getColorTexture(),target.getColorTexture(),0,0,0,0,0,source.width,source.height);'
    }
    # Minecraft 26.1 and 26.2 still use GLFW cursors. Minecraft 26.3+ switched
    # CursorType to SDL, so keep the diagonal resize cursors on the matching backend.
    $aliases['import org.lwjgl.sdl.SDLMouse;']='import org.lwjgl.glfw.GLFW;'
    $aliases['SDLMouse.SDL_SYSTEM_CURSOR_NWSE_RESIZE']='GLFW.GLFW_RESIZE_NWSE_CURSOR'
    $aliases['SDLMouse.SDL_SYSTEM_CURSOR_NESW_RESIZE']='GLFW.GLFW_RESIZE_NESW_CURSOR'
    if($early){
        $aliases+=[ordered]@{
            '@Mixin(Hud.class)'='@Mixin(Gui.class)'
            '.gui.setScreen('='.setScreen('
            'method="nightVisionScale"'='method="getNightVisionScale"'
            'gameRenderState()'='getGameRenderState()'
            '.gui.screen()'='.screen'
            '.gui.overlay()'='.getOverlay()'
            '.gui.toastManager()'='.getToastManager()'
            '.gui.hud.isHidden()'='.options.hideGui'
            'mc.gui.hud.toggle();'='mc.options.hideGui=!mc.options.hideGui;'
            'var hud=Minecraft.getInstance().gui.hud;'='var hud=Minecraft.getInstance().options;'
            'hud.toggle();'='hud.hideGui=!hud.hideGui;'
            '.gui.hud.get'='.gui.get'
            'net.minecraft.client.gui.Hud;'='net.minecraft.client.gui.Gui;'
            'Hud.getMobEffectSprite'='Gui.getMobEffectSprite'
            'renderer.mainRenderTarget()'='mc.getMainRenderTarget()'
            'w,h,false,color.getFormat())'='w,h,false)'
            'com.mojang.blaze3d.GpuFormat;'='com.mojang.blaze3d.textures.TextureFormat;'
            'GpuFormat.RGBA8_UNORM'='TextureFormat.RGBA8'
            'writeToTexture(target,image,0,0,x,y)'='writeToTexture(target,image,0,0,x,y,image.getWidth(),image.getHeight(),0,0)'
            'texture.getTexture(),scratch,0,0,'='texture.getTexture(),scratch,com.mojang.blaze3d.platform.NativeImage.Format.RGBA,0,0,'
            'texture,bytes,level,0,x'='texture,bytes,com.mojang.blaze3d.platform.NativeImage.Format.RGBA,level,0,x'
            'Language.DEFAULT_INSTANCE'='EarlyApi.ENGLISH'
            'k.matches(key)'='EarlyApi.bound(k,key)'
            'other.matches(key)'='EarlyApi.bound(other,key)'
            'key.matches(getDefaultKey())'='EarlyApi.bound(key,getDefaultKey())'
            'key.matches(candidate)'='EarlyApi.bound(key,candidate)'
            'if(matches(next)'='if(EarlyApi.bound(this,next)'
        }
    }
    if($Target.StartsWith('1.')){
        $aliases+=[ordered]@{
            'client.keymapping.v1.KeyMappingHelper'='client.keybinding.v1.KeyBindingHelper'
            'KeyMappingHelper'='KeyBindingHelper'
            'registerKeyMapping('='registerKeyBinding('
            'GuiGraphicsExtractor'='GuiGraphics'
            'extractRenderState'='render'
            'extractBackground'='renderBackground'
            'extractPanorama'='renderPanorama'
            'extractBlurredBackground'='renderBlurredBackground'
            'extractMenuBackground'='renderMenuBackground'
            'g.text('='g.drawString('
            'g.tooltip(font,'='g.renderTooltip(font,'
            'method="tooltip"'='method="renderTooltip"'
            'method="itemDecorations('='method="renderItemDecorations('
            'method="renderFrame"'='method="runTick"'
            'row.part.extractText('='row.part.renderText('
            'row.part.extractImage('='row.part.renderImage('
            'VanillaHudElements.MOB_EFFECTS'='VanillaHudElements.STATUS_EFFECTS'
            '"minecraft:mob_effects"'='"minecraft:status_effects"'
            'Screens.getWidgets('='Screens.getButtons('
            'mc.level.getOverworldClockTime()'='mc.level.getDayTime()'
            'texture.getPixels().isClosed()'='(texture.getPixels()==null||texture.getPixels().getPointer()==0)'
            'addGuiElement('='submitGuiElement('
            'gui.addItem('='gui.submitItem('
            'gui.addText('='gui.submitText('
            'method="addItem"'='method="submitItem"'
            'method="addText"'='method="submitText"'
            'method="addGuiElement"'='method="submitGuiElement"'
            'method="addPicturesInPictureState"'='method="submitPicturesInPictureState"'
            'HudSnapshot.draw(b,k)'='HudSnapshot.draw(c,b,k)'
            'boolean draw(HudLayout.Box box,float k)'='boolean draw(Canvas c,HudLayout.Box box,float k)'
            'mc.gameRenderer.getGameRenderState().guiRenderState'='((dev.hyperion.client.mixin.GraphicsAccess)(Object)c.g).hyperion$gui()'
            'new GuiItemRenderState(pose.mul(i.pose())'='new GuiItemRenderState(i.name(),pose.mul(i.pose())'
            'addGlyphToCurrentLayer('='submitGlyphToCurrentLayer('
            'renderer.getGameRenderState().guiRenderState'='((dev.hyperion.client.mixin.GraphicsAccess)(Object)c.g).hyperion$gui()'
            '((OptionsScreen)requested).getLastScreen()'='((dev.hyperion.client.mixin.OptionsParent)requested).hyperion$parent()'
            'super(panel,Minecraft.getInstance().options,Minecraft.getInstance().level!=null);'='super(panel,Minecraft.getInstance().options);'
            'import net.minecraft.client.renderer.state.OptionsRenderState;'=''
            'extract(OptionsRenderState options)'='extract()'
            'HttpResponse.BodyHandlers.limiting(HttpResponse.BodyHandlers.ofByteArray(),2L<<20)'='LegacyBody.handler()'
            'net.minecraft.client.renderer.state.gui.'='net.minecraft.client.gui.render.state.'
            'net/minecraft/client/renderer/state/gui/'='net/minecraft/client/gui/render/state/'
            'c.g.centeredText('="c.g.drawCenteredString("
            'c.g.fakeItem('="c.g.renderItem("
            'if(BuiltInRegistries.ITEM.wrapAsHolder(item).areComponentsBound())'=''
            'method="extractTextureOverlay"'='method="renderTextureOverlay"'
        }
    }
    if($oldNames){
        $aliases+=[ordered]@{
            'relay.init(win.getGuiScaledWidth(),'='relay.init(mc,win.getGuiScaledWidth(),'
            'net.minecraft.util.Util'='net.minecraft.Util'
            'net/minecraft/util/Util'='net/minecraft/Util'
            'net.minecraft.resources.Identifier'='net.minecraft.resources.ResourceLocation'
            'net/minecraft/resources/Identifier'='net/minecraft/resources/ResourceLocation'
        }
    }
    if($classicKeys){
        $aliases+=[ordered]@{
            'import net.minecraft.network.chat.FontDescription;'='import net.minecraft.resources.ResourceLocation;'
            'FontDescription.DEFAULT'='net.minecraft.network.chat.Style.DEFAULT_FONT'
            'font instanceof FontDescription.Resource res'='font != null'
            'res.id().getNamespace()'='font.getNamespace()'
            'res.id().getPath()'='font.getPath()'
            'if (!(fontName instanceof FontDescription.Resource fontResource))'='if (fontName == null)'
            'FontDescription'='ResourceLocation'
            'import net.minecraft.client.input.*;'=''
            'import net.minecraft.client.input.KeyEvent;'=''
            'import com.mojang.blaze3d.platform.cursor.CursorTypes;'=''
            'import com.mojang.blaze3d.platform.cursor.CursorType;'=''
            'g.requestCursor(corner.'='LegacyCursor.request(corner.'
            'static final CursorType DOWN=CursorType.createStandardCursor(GLFW.GLFW_RESIZE_NWSE_CURSOR,"nwse-resize",CursorTypes.RESIZE_ALL);'='static final int DOWN=GLFW.GLFW_RESIZE_NWSE_CURSOR;'
            'static final CursorType UP=CursorType.createStandardCursor(GLFW.GLFW_RESIZE_NESW_CURSOR,"nesw-resize",CursorTypes.RESIZE_ALL);'='static final int UP=GLFW.GLFW_RESIZE_NESW_CURSOR;'
            'c.g.requestCursor(CursorTypes.'='LegacyCursor.request(LegacyCursor.'
            'g.requestCursor(CursorTypes.'='LegacyCursor.request(LegacyCursor.'
            'isKeyDown(Minecraft.getInstance().getWindow(),KEY_'='isKeyDown(Minecraft.getInstance().getWindow().getWindow(),KEY_'
            'KEY_LSUPER'='KEY_LWIN'
            'KEY_RSUPER'='KEY_RWIN'
            'InputConstants.getKey(e)'='InputConstants.getKey(e.key(),e.scancode())'
            'search.charTyped(e)'='search.charTyped(e.codepoint(),e.modifiers())'
            'input.charTyped(e)'='input.charTyped(e.codepoint(),e.modifiers())'
            'search.keyPressed(e)'='search.keyPressed(e.key(),e.scancode(),e.modifiers())'
            'input.keyPressed(e)'='input.keyPressed(e.key(),e.scancode(),e.modifiers())'
            '.matches(e)'='.matches(e.key(),e.scancode())'
            '.matchesMouse(e)'='.matchesMouse(e.button())'
            'KeyMapping.Category.MISC'='KeyMapping.CATEGORY_MISC'
            'KeyMapping.get("gui.xaero_minimap_settings")'='LegacyKeys.find("gui.xaero_minimap_settings")'
            'key.getCategory().id().getNamespace()'='LegacyKeys.namespace(key)'
            'k.getCategory().id().getNamespace()'='LegacyKeys.namespace(k)'
            'key.getCategory().id()'='key.getCategory()'
            'cat.getNamespace()'='LegacyKeys.namespace(key)'
            'cat.toLanguageKey("key.category")'='cat'
            'k.getCategory().label()'='Component.translatable(k.getCategory())'
        }
    }
    if($immediate){
        if(!$gpu){
            $aliases['MobEffects.SPEED']='MobEffects.MOVEMENT_SPEED'
            $aliases['MobEffects.STRENGTH']='MobEffects.DAMAGE_BOOST'
        }
        $aliases+=[ordered]@{
            'getCurrentVersion().name()'='getCurrentVersion().getName()'
            'mc.getToastManager()'='mc.getToasts()'
            'mc.debugEntries.isOverlayVisible()'='mc.getDebugOverlay().showDebugScreen()'
            ')mc.debugEntries)'=')mc.getDebugOverlay())'
            'mc.debugEntries.rebuildCurrentList();'=''
            'relay.init(panel.width,panel.height)'='relay.init(mc,panel.width,panel.height)'
            'button.onPress(GameApi.enter())'='button.onPress()'
            '.getSelectedSlot()'='.selected'
            '.mouseHandler.getScaledXPos(win)'='.mouseHandler.xpos()*win.getGuiScaledWidth()/win.getScreenWidth()'
            '.mouseHandler.getScaledYPos(win)'='.mouseHandler.ypos()*win.getGuiScaledHeight()/win.getScreenHeight()'
            'Minecraft.getInstance().getWindow().getGuiScale()'='(float)Minecraft.getInstance().getWindow().getGuiScale()'
            'win.getGuiScale()'='(float)win.getGuiScale()'
            'texture.getPixels().getPointer()'='((dev.hyperion.client.mixin.PixelsAccess)(Object)texture.getPixels()).hyperion$pixels()'
            'image.getPointer()'='((dev.hyperion.client.mixin.PixelsAccess)(Object)image).hyperion$pixels()'
            '.setPixelABGR('='.setPixelRGBA('
            'import com.mojang.blaze3d.textures.FilterMode;'=''
            'sampler=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);'='linear();'
            'import net.minecraft.util.ARGB;'=''
            'net.minecraft.util.ARGB.toABGR('='ClientTexture.abgr('
            'ARGB.toABGR('='ClientTexture.abgr('
            'target.setPixel(x,y,pixels[y*96+x])'='target.setPixelRGBA(x,y,ClientTexture.abgr(pixels[y*96+x]))'
            'renderBlurredBackground(g);'='renderBlurredBackground(delta);'
            '.sound().value().location()'='.getEvent().value().getLocation()'
            'music.minDelay()'='music.getMinDelay()'
            'music.maxDelay()'='music.getMaxDelay()'
            'toasts.ToastManager'='toasts.ToastComponent'
            '@Mixin(ToastManager.class)'='@Mixin(ToastComponent.class)'
            'import net.fabricmc.fabric.api.client.rendering.v1.hud.*;'=''
            'Identifier sprite'='net.minecraft.client.renderer.texture.TextureAtlasSprite sprite'
            'Gui.getMobEffectSprite(e.getEffect())'='Minecraft.getInstance().getMobEffectTextures().get(e.getEffect())'
            'Gui.getMobEffectSprite(MobEffects.'='Minecraft.getInstance().getMobEffectTextures().get(MobEffects.'
            'VanillaHudElements.PLAYER_LIST.toString()'='"minecraft:player_list"'
            'import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;'=''
            'VanillaHudElements.ARMOR_BAR.equals(layer)'='"minecraft:armor_bar".equals(layer.toString())'
            'private static int gui(){return (float)Minecraft.getInstance().getWindow().getGuiScale();}'='private static int gui(){return (int)Minecraft.getInstance().getWindow().getGuiScale();}'
            'c.g.blitSprite(GuiDraw.TEXTURED,row.sprite,0,0,20,20)'='c.g.blit(0,0,0,20,20,row.sprite)'
            'p.getInventory().getNonEquipmentItems()'='p.getInventory().items'
            'id.get().identifier()'='id.get().location()'
            'mc.screen.showsActiveEffects()'='(mc.screen instanceof net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen<?> screen&&screen.canSeeEffects())'
            'e.buttonInfo().button()'='e.button()'
            'track.id.toShortLanguageKey().equals(music.getCurrentMusicTranslationKey())'='LegacyMusic.playing(music,track.id)'
            'c.g.setTooltipForNextFrame('='Minecraft.getInstance().screen.setTooltipForNextRenderPass('
            'disabled"),Math.round(mx*unit),Math.round(my*unit))'='disabled"))'
            'AbstractScrollArea'='AbstractSelectionList'
            'area.maxScrollAmount()'='area.getMaxScroll()'
            'area.scrollAmount()'='area.getScrollAmount()'
            'float hyperion$zoom(float degrees)'='double hyperion$zoom(double degrees)'
            'return result.get();'='return result.getValue();'
            'Integer shadow = style.getShadowColor();'='Integer shadow = null;'
            'style = style.withShadowColor(0);'=''
            'Objects.equals(a.getShadowColor(), b.getShadowColor()) &&'=''
            'g.renderTooltip(font,sample,0,0,'='Tooltips.preview(g,font,sample,0,0,'
            'import net.minecraft.client.gui.render.state.GuiRenderState;'=''
            'GuiGraphics g,GuiRenderState state,'='GuiGraphics g,'
            'TipSkin.paint(g,state,'='TipSkin.paint(g,'
            'state.submitGuiElement(outline)'='outline.buildVertices(g.bufferSource().getBuffer(net.minecraft.client.renderer.RenderType.gui()))'
            '.getHeight(font)'='.getHeight()'
            'row.part.renderText(g,font,sx,sy)'='row.part.renderText(font,sx,sy,LegacyPose.of(g).stack().last().pose(),g.bufferSource())'
            'row.part.renderImage(font,sx,sy,w,h,g)'='row.part.renderImage(font,sx,sy,g)'
            'c.g.pose()'='LegacyPose.of(c.g)'
            'g.pose()'='LegacyPose.of(g)'
            'g.enableScissor('='LegacyPose.clip(g,'
            'g.disableScissor()'='LegacyPose.unclip(g)'
            'hyperion$keepBackdrop(GuiGraphics g,CallbackInfo ci)'='hyperion$keepBackdrop(CallbackInfo ci)'
            'c.g.blit(GuiDraw.TEXTURED,'='GuiDraw.blit(c.g,'
            'g.blit(GuiDraw.TEXTURED,'='GuiDraw.blit(g,'
            'c.g.blitSprite(GuiDraw.TEXTURED,'='c.g.blitSprite('
        }
    }
    if($batched){
        foreach($key in @('mc.getToastManager()','toasts.ToastManager','@Mixin(ToastManager.class)',
            'mc.screen.showsActiveEffects()','.getHeight(font)','row.part.renderImage(font,sx,sy,w,h,g)',
            'float hyperion$zoom(float degrees)')){$aliases.Remove($key)}
        if($combinedShadow){
            foreach($key in @('AbstractScrollArea','area.maxScrollAmount()','area.scrollAmount()',
                'Integer shadow = style.getShadowColor();','style = style.withShadowColor(0);',
                'Objects.equals(a.getShadowColor(), b.getShadowColor()) &&')){$aliases.Remove($key)}
            $aliases['music.startPlaying(Musics.MENU)']='music.startPlaying(new net.minecraft.client.sounds.MusicInfo(Musics.MENU))'
        }
        $aliases['renderBlurredBackground(g);']='renderBlurredBackground();'
        $aliases['.sound().value().location()']='.getEvent().value().location()'
        $aliases['c.g.blitSprite(GuiDraw.TEXTURED,row.sprite,0,0,20,20)']='c.g.blitSprite(net.minecraft.client.renderer.RenderType::guiTextured,row.sprite,0,0,20,20)'
        $aliases['c.g.blitSprite(GuiDraw.TEXTURED,']='c.g.blitSprite(net.minecraft.client.renderer.RenderType::guiTextured,'
        $aliases['.setPixelABGR(']='.setPixel('
        $aliases['target.setPixel(x,y,pixels[y*96+x])']='target.setPixel(x,y,pixels[y*96+x])'
        if($gpu){
            $aliases.Remove('p.getInventory().getNonEquipmentItems()')
            $aliases.Remove('.getSelectedSlot()')
        }
    }
    if($oldNames -and !$immediate){
        $aliases+=[ordered]@{
            'TextRenderable.Styled'='TextRenderable'
            '.sound().value().location()'='.event().value().location()'
            'music.startPlaying(Musics.MENU)'='music.startPlaying(new net.minecraft.client.sounds.MusicInfo(Musics.MENU))'
            'id.get().identifier()'='id.get().location()'
            'relay.init(panel.width,panel.height)'='relay.init(mc,panel.width,panel.height)'
            'return result.get();'='return result.getValue();'
            'FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;'='FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;'
            'boolean shadow,boolean empty,int background'='boolean shadow,int background'
            'color,shadow,empty,background'='color,shadow,background'
            'sampler=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR,levels>1);'='setFilter(true,levels>1);'
            'sampler=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);'='setFilter(true,false);'
            'var sample=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);'=''
            'var sample=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);'='surface.getColorTexture().setTextureFilter(FilterMode.LINEAR,false);'
            'TextureSetup.singleTexture(surface.getColorTextureView(),sample);'='TextureSetup.singleTexture(surface.getColorTextureView());'
            'TextureSetup.singleTexture(view,sample);'='TextureSetup.singleTexture(view);'
            'dropShadow,includeEmpty'='dropShadow'
            'new GuiTextRenderState(font,text,pose,'='new GuiTextRenderState(font,text,new org.joml.Matrix3x2f(pose),'
            '!canChangeValue'='!((dev.hyperion.client.mixin.SliderAccess)(Object)this).hyperion$editing()'
        }
        if($classicKeys){
            $aliases+=[ordered]@{
                'mc.debugEntries.isOverlayVisible()'='mc.getDebugOverlay().showDebugScreen()'
                ')mc.debugEntries)'=')mc.getDebugOverlay())'
                'mc.debugEntries.rebuildCurrentList();'=''
                'button.onPress(GameApi.enter())'='button.onPress()'
                'e.buttonInfo().button()'='e.button()'
            }
        }else{
            $aliases['isOverlayVisible']='isF3Visible'
            $aliases['setOverlayVisible']='setF3Visible'
        }
    }
    foreach($item in $sources.GetEnumerator()){
        if($oldNames -and $item.Key.EndsWith('/GlyphFilterMixin.java')){continue}
        if($immediate -and $item.Key -match '/(ShotElement|GuiBounds|NowPlaying|GlyphFilter|MiniTexture)Mixin.java$'){continue}
        if($classicKeys -and $item.Key -match '/(GlyphPage|BuilderAccess).java$'){continue}
        if($early -and $item.Key -match '/(TitlePauseLimit|ShotHud)Mixin.java$'){continue}
        $text=[IO.File]::ReadAllText($item.Value)
        $nativeSource=$item.Value.Replace('\','/') -match '/src/(mc1\.2[01](\.\d+)?|batched)/'
        if(!$nativeSource){
            foreach($alias in $aliases.GetEnumerator()){$text=$text.Replace($alias.Key,$alias.Value)}
        }
        if($v -lt [version]'1.21'){$text=Convert-HyperionClassic $v $item.Key $text}
        if($v -lt [version]'1.21.2'){
            if($item.Key.EndsWith('/HyperionClient.java')){
                $text=$text.Replace('preferences=new Appearance();','SoftAlpha.register();preferences=new Appearance();')
            }
            if($item.Key -match '/(GuiDraw|LiquidLens)\.java$'){
                $text=$text.Replace('GameRenderer::getPositionTexColorShader','SoftAlpha::shader')
            }
        }
        if($oldNames -and !$nativeSource){
            $text=$text -creplace '\bIdentifier\b','ResourceLocation'
            if($item.Key.EndsWith('/TitleMusicMixin.java')){$text=$text.Replace('identifier','location')}
            if($item.Key.EndsWith('/BindingList.java')){
                # In 1.21.1 the F3 shortcuts do not appear in Options.keyMappings.
                $text=$text -creplace '(?ms)^    private boolean debugChord\(.*?^    \}\r?\n',''
                $text=$text -creplace '(?m)^            if\(debugChord\(row.key\).*\n +row.value=.*\n',''
                $text=$text -creplace '(?m)^ +if\(debugChord\(row.key\)!=.*\n',''
            }
            if($classicKeys -and $item.Key.EndsWith('/Chords.java')){
                $text=$text -creplace '\bMOD_(ALT|SHIFT|SUPER)\b','org.lwjgl.glfw.GLFW.GLFW_MOD_$1'
            }
        }
        if($oldNames -and !$immediate){
            if($v -lt [version]'1.21.8' -and $item.Key.EndsWith('/HotbarGroup.java')){
                # No Fabric height registry on the 1.21.6 and 1.21.7 API baselines.
                $text=$text -creplace '(?ms)^    private static boolean statusBar\(ResourceLocation layer\)\{.*?^    \}', '    private static boolean statusBar(ResourceLocation layer){return false;}'
            }
            if($item.Key.EndsWith('/GuiBoundsMixin.java')){
                $text=$text.Replace('Matrix3x2fc','Matrix3x2f')
            }
            if($item.Key.EndsWith('/MusicStartMixin.java')){
                $text=$text.Replace('forMusic(Lnet/minecraft/sounds/SoundEvent;)','forMusic(Lnet/minecraft/sounds/SoundEvent;F)')
                $text=$text.Replace('hyperion$begin(SoundEvent event,Operation','hyperion$begin(SoundEvent event,float volume,Operation')
                $text=$text.Replace('original.call(event);','original.call(event,volume);')
            }
            if($item.Key.EndsWith('/MapFrame.java')){
                $text=$text.Replace('Matrix3x2fc','Matrix3x2f').Replace('new Surface(state.pose(),','new Surface(new Matrix3x2f(state.pose()),')
            }
            if($item.Key.EndsWith('/GlyphPage.java')){
                $text=$text -creplace '(?s)sampler=com.mojang.blaze3d.systems.RenderSystem.getSamplerCache\(\).getClampToEdge\(.*?\);','setFilter(true,false);'
            }
            if($item.Key.EndsWith('/GameText.java')){
                $text=$text -creplace '(?ms)^    public static GpuSampler sampler\(.*?^    \}\r?\n',''
            }
            if($classicKeys -and $item.Key.EndsWith('/ClientScreen.java')){
                # From 1.21.6 Screen.renderWithTooltip dispatches the background itself.
                $text=$text.Replace('drawBackground(g,x,y,delta);drawPage(g,x,y);g.flush();','drawPage(g,x,y);')
            }
        }
        if($classicKeys -and !$immediate){
            if($item.Key.EndsWith('/HudSnapshot.java')){
                # Tiled sprites are submitted as separate blits before 1.21.9.
                $text=$text -creplace '(?ms)^ +case TiledBlitRenderState b -> .*?;\r?\n',''
            }
            if($item.Key.EndsWith('/MteBridge.java')){
                $text=$text.Replace('import dev.hyperion.client.mixin.BuilderAccess;','').Replace('BuilderAccess','LegacyBuilder')
            }
            if($item.Key.EndsWith('/TypeAtlas.java')){
                $text=$text -creplace '(?m)^import .*?BakedSheetGlyph;\r?\n',''
                $text=$text -creplace '(?s)        BakedSheetGlyph bake\(.*?\n        \}',''
                $text=$text.Replace('private static final int SIDE','static final int SIDE')
                $text=$text.Replace('private final GlyphRenderTypes renderTypes','final GlyphRenderTypes renderTypes')
                $text=$text.Replace('texture,bytes,com.mojang','texture,bytes.asIntBuffer(),com.mojang')
            }
            if($item.Key.EndsWith('/ModernText.java')){
                $text=$text.Replace('texture.getTexture(),scratch,','texture.getTexture(),scratch.order(java.nio.ByteOrder.nativeOrder()).asIntBuffer(),')
            }
            if($item.Key.EndsWith('/GameFontMixin.java')){
                $text=$text.Replace('Font$StringRenderOutput','Font$PreparedTextBuilder')
                $text=$text.Replace('return hyperion$ready!=null?hyperion$ready:set.getGlyph(code);','return hyperion$ready==null?set.getGlyph(code):hyperion$ready.textureView()==null?net.minecraft.client.gui.font.glyphs.EmptyGlyph.INSTANCE:hyperion$ready;')
            }
            if($item.Key.EndsWith('/Typesetter.java')){
                $text=$text.Replace('super(t==null?null:t.page().renderTypes);','super(t,x,y);')
                $text=$text -creplace '(?ms)^        @Override public net.minecraft.client.renderer.RenderType renderType\(.*?^        \}\r?\n',''
            }
            if($item.Key -match '/(TipRim|LiquidLens|MapFrame)\.java$'){
                $text=$text.Replace('buildVertices(VertexConsumer out)','buildVertices(VertexConsumer out,float depth)')
                $text=$text.Replace('VertexConsumer out,','VertexConsumer out,float depth,').Replace('float depth,float depth','float depth')
                $text=$text -creplace '(point|band|strip|vertex)\(out,','$1(out,depth,'
                $text=$text -creplace '(out\.addVertexWith2DPose\([^\r\n]+?)\)\.set(Uv|Color)','$1,depth).set$2'
            }
        }
        if($batched){
            $text=$text.Replace('g.bufferSource()','((dev.hyperion.client.mixin.Buffers)(Object)g).hyperion$buffers()')
            $text=$text.Replace('graphics.bufferSource()','((dev.hyperion.client.mixin.Buffers)(Object)graphics).hyperion$buffers()')
            $text=$text.Replace('new TextureTarget(w,h,false,Minecraft.ON_OSX)','new TextureTarget(w,h,false)')
            $text=$text.Replace('GameRenderer::getPositionTexColorShader','net.minecraft.client.renderer.CoreShaders.POSITION_TEX_COLOR')
            if($combinedShadow){
                $text=$text.Replace('0,x,y,x,y,w,h,smooth,true,false,false','0,x,y,x,y,w,h,false')
                $text=$text.Replace('@Override public void load(ResourceManager resources){}','')
                $text=$text.Replace('getSituationalMusic();','getSituationalMusic().music();')
            }elseif($item.Key.EndsWith('/LetterRenderer.java')){
                $text=$text.Replace('glyph.shadowColor()!=0&&GameText.shadows()','false').Replace('glyph.shadowOffset()','0').Replace('glyph.shadowColor()','0')
            }
            $text=$text.Replace('ClientTooltipPositioner at,CallbackInfo ci','ClientTooltipPositioner at,net.minecraft.resources.ResourceLocation style,CallbackInfo ci')
            $text=$text.Replace('Font$DisplayMode;II)F','Font$DisplayMode;IIZ)F')
            $text=$text.Replace('int light,Operation<Float> original','int light,boolean inverseDepth,Operation<Float> original')
            $text=$text.Replace('mode,background,light);','mode,background,light,inverseDepth);')
            $text=$text.Replace('drawInternal(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;IIZ)I','drawInBatch(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I')
        }
        if($nativeSource){
            $path=Join-Path $Generated $item.Key
            $null=[IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($path))
            [IO.File]::WriteAllText($path,$text)
            $path
            continue
        }
        if($immediate){
            $text=$text -creplace '\bIdentifier\b','ResourceLocation'
            $text=$text.Replace('"MiniTextureMixin",','')
            if($item.Key.EndsWith('/AtlasScreenMixin.java')){
                $text=$text.Replace('import com.mojang.blaze3d.pipeline.RenderPipeline;','').Replace('RenderPipeline pipeline,','')
                $text=$text.Replace('Lcom/mojang/blaze3d/pipeline/RenderPipeline;','').Replace('IIFFIIII)V','IIIIII)V')
                $text=$text.Replace('float u,float v,int w,int h,int tw,int th','int u,int v,int w,int h')
                $text=$text.Replace('g.blit(pipeline,id,x,y,u,v,w,h,tw,th)','g.blit(id,x,y,u,v,w,h)')
                if($batched){$text=$text.Replace('g.blit(id,x,y,u,v,w,h)','g.blit(net.minecraft.client.renderer.RenderType::guiTextured,id,x,y,u,v,w,h,256,256)')}
                $text=$text.Replace('xaero/lib/client/gui/ScreenBase','xaero/map/gui/ScreenBase')
            }
            if($item.Key.EndsWith('/AtlasLabelMixin.java')){
                $text=$text.Replace('IIIFFFF)V','IIIFFFFLcom/mojang/blaze3d/vertex/VertexConsumer;)V')
                $text=$text.Replace('float a,CallbackInfo','float a,com.mojang.blaze3d.vertex.VertexConsumer buffer,CallbackInfo')
            }
            if($item.Key.EndsWith('/MteBridge.java')){
                $text=$text.Replace('import dev.hyperion.client.mixin.BuilderAccess;','').Replace('BuilderAccess','LegacyBuilder')
            }
            if($item.Key.EndsWith('/TitleMusicMixin.java')){$text=$text.Replace('identifier','location')}
            if($item.Key.EndsWith('/Chords.java')){
                $text=$text -creplace '\bMOD_(ALT|SHIFT|SUPER)\b','org.lwjgl.glfw.GLFW.GLFW_MOD_$1'
            }
            if($item.Key.EndsWith('/InfoHud.java')){
                $text=$text -creplace '(?s)HudHooks.filter\(VanillaHudElements.STATUS_EFFECTS,.*?ShotPrivacy.verify\(\);','HudHooks.attach(g->{'
            }
            if($item.Key.EndsWith('/Tooltips.java')){
                $text=$text.Replace('public static boolean draw(',@'
static void preview(GuiGraphics g,Font font,List<ClientTooltipComponent> list,int x,int y,ClientTooltipPositioner at,Object style){
        if(!draw(g,font,list,x,y,at,1)){
            var lines=new ArrayList<net.minecraft.util.FormattedCharSequence>();
            for(var part:list)if(part instanceof TipTextAccess t)lines.add(t.hyperion$line());
            g.renderTooltip(font,lines,at,x,y);
        }
    }
    public static boolean draw(
'@)
            }
            if($item.Key.EndsWith('/ShotFrameMixin.java')){
                $text=$text.Replace("        ShotPrivacy.extracted(mc);",'').Replace('GameText.rendered();','ShotPrivacy.extracted(mc);GameText.rendered();')
            }
            if($item.Key.EndsWith('/ModernText.java')){
                $text=$text -creplace '(?s)if\(scratch==null\|\|scratch.capacity\(\)<bytes\).*?0,0,minX,minY,w,h\);','texture.uploadRegion(minX,minY,w,h);'
            }
            if($item.Key.EndsWith('/TypeAtlas.java')){
                $text=$text -creplace '(?m)^ *(import .*?(BakedSheetGlyph|textures\.\*);|.*GpuTextureView.*|views.add\(textureView\);|var encoder=RenderSystem.*)\r?\n',''
                $text=$text -creplace '(?s)        BakedSheetGlyph bake\(.*?\n        \}',''
                $text=$text.Replace('views.clear();','').Replace('private static final int SIDE','static final int SIDE')
                $text=$text.Replace('private final GlyphRenderTypes renderTypes','final GlyphRenderTypes renderTypes')
                $text=$text.Replace('encoder.writeToTexture(texture,bytes,com.mojang.blaze3d.platform.NativeImage.Format.RGBA,level,0,','uploadBytes(bytes,level,')
            }

        }
        if($Target.StartsWith('1.')){
            # Xaero overrides these vanilla methods in intermediary, outside the remapper's classpath.
            if($item.Key.EndsWith('/AtlasScreenMixin.java')){
                $text=$text.Replace('method="render"','method="method_25394"').Replace('ScreenBase;render(','ScreenBase;method_25394(')
            }
            if($item.Key.EndsWith('/AtlasButtonMixin.java')){
                $text=$text.Replace('method="extractContents"','method="method_48579"')
            }
            if($item.Key.EndsWith('/MiniTextMixin.java')){
                $text=$text.Replace('GuiGraphics;text(','GuiGraphics;drawString(')
            }
            if($item.Key.EndsWith('/GameText.java')){
                $text=$text.Replace('return !Detail.BITMAP.on()', 'return !ExternalText.ACTIVE&&!Detail.BITMAP.on()')
            }
            $text=$text -creplace '(?ms)^    @Override public boolean preeditUpdated\(PreeditEvent e\)\{.*?^    \}\r?\n',''
        }
        if($early){
            $text=$text -creplace '((?:\w+\.)?getPixels\(\))\.getPixelBytes\(\)','EarlyApi.pixels($1)'
            if($item.Key.EndsWith('/OptionsRedirectMixin.java')){
                $text=$text.Replace('@Mixin(Gui.class)','@Mixin(net.minecraft.client.Minecraft.class)')
            }
        }
        $path=Join-Path $Generated $item.Key
        $null=[IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($path))
        [IO.File]::WriteAllText($path,$text)
        $path
    }
}
