package dev.hyperion.client;

//#if MC>=1_21_09
import com.mojang.blaze3d.platform.cursor.CursorTypes;
//#endif
import net.fabricmc.loader.api.FabricLoader;
//#if MC>=26_01_00
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#else
//$$ import net.minecraft.client.gui.GuiGraphics;
//#endif
import net.minecraft.client.gui.components.EditBox;
//#if MC>=1_21_09
import net.minecraft.client.input.*;
//#endif
import net.minecraft.network.chat.Component;
import java.util.*;
import static com.mojang.blaze3d.platform.InputConstants.*;
import static dev.hyperion.client.Canvas.*;
import static dev.hyperion.client.FrameStyle.Field.*;
import dev.hyperion.client.FrameStyle.Field;

/** A shared editor with two drafts and a live side-by-side style comparison. */
final class FrameScreen extends ClientScreen {
    private static final int[] FILLS={0x101010,0x342e2c,0x303641,0x143a34,0x392d45,0x502b35,0xe3e0d8};
    private static final int[] RIMS={0xffffff,0x92969b,0x79c8ff,0x61e3bc,0xb79aff,0xff89a5,0xffca79};
    private static final int[] INKS={BODY,0x151518,0xade1ff,0x95f5cf,0xd1c4ff,0xffb7c7,0xffdc96};
    private static final String[] MODES={"frame.native","frame.follow","frame.custom"};
    private static final int FIRST=121,STEP=52,START=423,SPAN=171;
    private final PanelScreen parent;
    private final boolean installed=FabricLoader.getInstance().isModLoaded("jade");
    private final FrameStyle hud;
    private final FramePicker picker=new FramePicker();
    private FrameStyle custom;
    private boolean jade,enabled,follow,hasCustom,night;
    private int focus=-1;
    private Field dragging,typing;
    private EditBox input;
    private String status="";
    private long last;
    private final float[] heat=new float[8];
    private float indicator,modeX,dark;
    float k,ox,oy;

    FrameScreen(PanelScreen parent,boolean jade){
        super(Component.translatable("hyperion.frame.title"));
        this.parent=parent;
        this.jade=jade;
        var a=parent.appearance;
        hud=new FrameStyle(a,false);
        custom=new FrameStyle(a,true);
        enabled=a.enabled("jade_style");
        follow=a.enabled("jade_follow");
        hasCustom=a.enabled("jade_customized")||!follow;
        indicator=jade?1:0;modeX=mode();
        if(!parent.query.isBlank()){
            String term=UiLang.fold(parent.query.strip());
            for(Field f:rows())if(UiLang.fold(UiLang.searchLabels("@"+f.label)).contains(term)){
                focus=f.ordinal();picker.target(f);break;
            }
        }
    }
    static String terms(boolean jade){
        var terms=new StringBuilder(jade?"Jade 玉 Jade 框体 Jade 边框 Jade 信息框":"HUD 信息框 HUD 颜色 HUD 圆角");
        terms.append(" 样式 颜色 透明度 圆角 描边 阴影 RGB HEX frame style color colour radius outline shadow");
        for(Field f:jade?FrameStyle.JADE:FrameStyle.HUD)terms.append(' ').append(UiLang.searchLabels("@"+f.label));
        return terms.toString();
    }
    private Field[] rows(){return jade?FrameStyle.JADE:FrameStyle.HUD;}
    private int mode(){return !enabled?0:follow?1:2;}
    private boolean editable(){return !jade||mode()==2;}
    private FrameStyle current(){return jade&&!follow?custom:hud;}
    private static int[] swatches(Field f){return f==INK?INKS:f==RIM?RIMS:FILLS;}
    private static int cy(int index,boolean jade){return FIRST+STEP*(index+(jade?1:0));}
    private static String hex(int color){return HexFormat.of().withUpperCase().toHexDigits(color,6);}
    private static String value(Field f,int v){
        return switch(f){
            case STROKE -> v==0?UiLang.tr("detail.no_rim"):v*.25f+" px";
            case CORNER -> v+" px";
            default -> v+"%";
        };
    }
    @Override protected void init(){
        k=Math.min(width/1048f,height/644f);
        ox=(width-1000*k)/2;oy=(height-596*k)/2;
        dragging=null;picker.release();
        String text=input==null?"":input.getValue();
        input=new EditBox(font,0,0,120,22,Component.literal("RGB"));
        input.setMaxLength(8);
        input.setBordered(false);
        input.setValue(text);
        input.setFocused(typing!=null);
        last=System.nanoTime();
    }
    //#if MC>=1_20_05
    @Override protected void setInitialFocus(){}
    //#else
    //$$ protected void setInitialFocus(){}
    //#endif
    private static boolean hit(float x,float y,int left,int top,int w,int h){
        return x>=left&&x<left+w&&y>=top&&y<top+h;
    }
    private int rowAt(float x,float y){
        int i=Math.round((y-FIRST)/STEP)-(jade?1:0);
        return x>=245&&x<685&&i>=0&&i<rows().length&&Math.abs(y-cy(i,jade))<=22?i:-1;
    }
    private int tabAt(float x,float y){
        return hit(x,y,18,102,179,46)?0:hit(x,y,18,156,179,46)?1:-1;
    }
    private int modeAt(float x,float y){
        return jade&&hit(x,y,245,FIRST-22,440,44)?Math.min(2,(int)((x-245)*3/440)):-1;
    }
    private int lightAt(float x,float y){
        return hit(x,y,889,99,81,40)?(x<930?0:1):-1;
    }
    private static int swatchAt(float x){
        int i=Math.round((x-405)/25);
        return i<0||i>6?-1:i;
    }
    private int accent(){return parent.style.light;}
    //#if MC>=26_01_00
    @Override void drawPage(GuiGraphicsExtractor g,int mx,int my){
    //#else
    //$$ @Override void drawPage(GuiGraphics g,int mx,int my){
    //#endif
        Canvas c=new Canvas(g,font);
        float x=(mx-ox)/k,y=(my-oy)/k;
        long now=System.nanoTime();
        float ease=parent.appearance.enabled("motion")?1-(float)Math.exp(-(now-last)*.000000023):1;
        last=now;
        indicator+=((jade?1:0)-indicator)*ease;
        modeX+=(mode()-modeX)*ease;
        dark+=((night?1:0)-dark)*ease;
        int tab=tabAt(x,y),hover=rowAt(x,y);
        //#if MC>=1_21_06
        c.translate(ox,oy);g.pose().scale(k);
        //#else
        //$$ c.translate(ox,oy);LegacyPose.of(g).scale(k);
        //#endif
        try{
            parent.style.shell(c);c.wordmark(20,25,175);
            c.bounded(getTitle().getString(),245,46,25,true,BODY,440);
            c.line(245,85,725,1,WHITE,.13f);
            c.sliced("dockButton",18,102+54*indicator,179,46,12,parent.style.fill,1);
            for(int i=0;i<2;i++){
                boolean active=(i==1)==jade;
                int cy=125+i*54;
                if(tab==i)c.sliced("dockButton",18,cy-23,179,46,12,WHITE,.08f);
                c.icon(i==0?"view":"cube",44,cy,21,active?WHITE:SUB);
                c.bounded(i==0?UiLang.tr("nav.hud"):"Jade",66,cy,17,true,active?WHITE:SUB,123);
            }
            if(editable())picker.draw(c,current());
            if(jade){
                c.sliced("dockButton",245,99,440,44,10,WHITE,.05f);
                c.sliced("dockButton",249+modeX*146,103,140,36,9,parent.style.fill,1);
                for(int i=0;i<3;i++)c.centered(UiLang.tr(MODES[i]),319+146*i,FIRST,16,true,
                        i==mode()?WHITE:modeAt(x,y)==i?accent():SUB,133);
            }
            if(editable()||follow&&enabled){
                c.alpha=editable()?1:.52f;
                Field[] rows=rows();
                for(int i=0;i<rows.length;i++){
                    heat[i]+=((editable()&&hover==i?1:0)-heat[i])*ease;
                    row(c,rows[i],cy(i,jade),i==focus&&editable(),heat[i]);
                }
                c.alpha=1;
            }else{
                c.icon("cube",465,288,40,MINT);
                c.centered(UiLang.tr("frame.native_status"),465,339,18,true,BODY,400);
            }
            c.line(701,100,1,406,WHITE,.1f);
            preview(c);
            int lit=lightAt(x,y);
            if(lit!=-1)c.centered(UiLang.tr(lit==0?"frame.day":"frame.night"),843,492,14,true,accent(),250);
            else if(!installed)c.centered(UiLang.tr("frame.missing"),843,492,14,false,SUB,250);
            //#if MC>=1_21_09
            if(editable()&&(picker.dragging()||picker.hit(x,y)))g.requestCursor(CursorTypes.CROSSHAIR);
            else if(editable()&&hover>=0&&rows()[hover].color()&&x>=573)g.requestCursor(CursorTypes.IBEAM);
            //#else
            //$$ if(editable()&&(picker.dragging()||picker.hit(x,y)))LegacyCursor.request(LegacyCursor.CROSSHAIR);
            //$$ else if(editable()&&hover>=0&&rows()[hover].color()&&x>=573)LegacyCursor.request(LegacyCursor.IBEAM);
            //#endif
            else if(tab!=-1||lit!=-1||modeAt(x,y)>=0||editable()&&hover>=0||
                    hit(x,y,245,544,148,40)||hit(x,y,711,544,120,40)||hit(x,y,844,544,126,40))
                //#if MC>=1_21_09
                g.requestCursor(CursorTypes.POINTING_HAND);
                //#else
                //$$ LegacyCursor.request(LegacyCursor.POINTING_HAND);
                //#endif
            c.icon("reset",263,564,20,accent());
            c.bounded(UiLang.tr("detail.reset"),284,564,15,true,hit(x,y,245,544,148,40)?accent():BODY,108);
            if(!status.isEmpty())c.bounded(status,396,564,15,true,WARM,303);
            c.sliced("dockButton",711,544,120,40,12,WHITE,hit(x,y,711,544,120,40)?.16f:.09f);
            c.centered(UiLang.tr("panel.cancel"),771,564,16,true,BODY,106);
            c.sliced("dockButton",844,544,126,40,12,blend(parent.style.fill,WHITE,hit(x,y,844,544,126,40)?.13f:0),1);
            c.centered(UiLang.tr("panel.done"),907,564,16,true,WHITE,113);
        }finally{c.restore();ModernText.flush();}
    }
    private void row(Canvas c,Field f,int y,boolean selected,float hot){
        int v=current().get(f);
        c.sliced("dockButton",245,y-22,440,44,10,selected?accent():WHITE,(selected?.095f:.044f)+.067f*hot);
        if(editable()&&f==picker.field())c.verticalRail(245,y-11,3,22,accent(),1);
        c.bounded(UiLang.tr(f.label),259,y,16,true,BODY,f.color()?130:149);
        if(!f.color()){
            float progress=(float)v/f.max;
            c.rail(START,y-3,SPAN,6,0x666666,1);
            c.rail(START,y-3,SPAN*progress,6,parent.style.rail,1);
            c.icon("circle",START+SPAN*progress,y,15+hot*2,WHITE);
            c.centered(value(f,v),642,y,15,true,accent(),73);
            return;
        }
        int[] colors=swatches(f);
        for(int n=0;n<colors.length;n++){
            int px=405+25*n;
            c.icon("swatch",px,y,20,colors[n]);
            c.icon("swatchRim",px,y,20,WHITE);
            if(v==colors[n]){
                c.icon("ring",px,y,24,accent());
                int luma=299*(v>>16)+587*(v>>8&255)+114*(v&255);
                c.icon("check",px,y,15,luma<135000?WHITE:0x171717);
            }
        }
        boolean inputHere=typing==f;
        String code=inputHere?input.getValue():"#"+hex(v);
        c.sliced("dockButton",575,y-15,100,30,8,inputHere?accent():0,inputHere?.19f:.23f);
        c.icon("swatch",588,y,14,v);
        c.icon("swatchRim",588,y,14,WHITE);
        float size=c.fitSize(code,14,true,72);
        if(inputHere){
            int pos=input.getCursorPosition(),len=input.getHighlighted().length();
            //#if MC>=1_20_05
            int other=len==0?pos:Math.clamp(pos+(code.startsWith(input.getHighlighted(),pos)?len:-len),0,code.length());
            //#else
            //$$ int other=len==0?pos:dev.hyperion.client.Java17.clamp(pos+(code.startsWith(input.getHighlighted(),pos)?len:-len),0,code.length());
            //#endif
            float at=c.width(code.substring(0,pos),size,true);
            float to=c.width(code.substring(0,other),size,true);
            if(len>0)c.line(599+Math.min(at,to),y-10,Math.abs(at-to),20,parent.style.fill,.86f);
            else if(System.nanoTime()/500000000L%2==0)c.line(599+at,y-8,1,16,WHITE,1);
        }
        c.text(code,599,y,size,true,inputHere&&parsed()<0?WARM:BODY);
    }
    private void preview(Canvas c){
        c.bounded(UiLang.tr("panel.preview"),719,119,17,true,BODY,158);
        c.sliced("dockButton",889,99,81,40,10,WHITE,.06f);
        c.sliced("dockButton",892+dark*39,102,36,34,9,WHITE,.14f);
        c.icon("sun",910,119,19,night?SUB:0xffd090);
        c.icon("moon",949,119,18,night?accent():SUB);
        int sky=blend(0x86c0d6,0x282641,dark);
        c.sliced("dockButton",719,153,251,308,12,sky,1);
        c.icon("circle",918,204,44,blend(0xffedba,0xf4e6cf,dark));
        c.icon("circle",928,197,39,sky,dark);
        int cloud=blend(0xf9f7f0,0x938eaf,dark);
        c.line(719,235,102,12,cloud,.42f);
        c.line(752,223,42,12,cloud,.42f);
        c.line(869,269,101,14,cloud,.34f);
        c.line(907,255,42,14,cloud,.34f);
        c.sliced("dockButton",719,345,251,116,12,blend(0x4b7459,0x1a2b2a,dark),1);
        for(int i=0;i<16;i++){
            float x=719+i*16,w=Math.min(16,970-x);
            float far=295+12*Math.round(2*Math.sin(i*.7)+Math.sin(i*1.3));
            float near=325+12*Math.round(1.6*Math.cos(i*.53));
            c.line(x,far,w,360-far,blend(0x649299,0x414263,dark),1);
            c.line(x,near,w,374-near,blend(0x4b7459,0x1a2b2a,dark),1);
        }
        InfoHud.sample(c,hud,736,171,"gauge","144","FPS",blend(parent.style.accent,WHITE,.28f));
        InfoHud.sample(c,hud,736,208,"clock",night?"21:30":"09:30","",0xffcb7f);
        c.center("Jade",845,331,14,true,WHITE);
        if(enabled){
            FrameStyle j=follow?hud:custom;
            HudPlate.draw(c,750,351,190,65,j,j.opacity());
            c.icon("cube",777,383,30,0x91e6df);
            c.bounded(Component.translatable("block.minecraft.diamond_block").getString(),803,372,16,true,WHITE,124);
            c.text("Minecraft",803,394,14,false,0x9db9ff);
        }else c.centered(UiLang.tr("frame.native"),845,380,16,true,WHITE,190);
    }
    private int originalColor;
    private int parsed(){
        String s=input.getValue().strip();
        if(s.startsWith("#"))s=s.substring(1);
        if(s.length()!=6)return -1;
        for(int i=0;i<6;i++)if(!HexFormat.isHexDigit(s.charAt(i)))return -1;
        return HexFormat.fromHexDigits(s);
    }
    private void edit(Field f){
        typing=f;originalColor=current().get(f);
        input.setValue("#"+hex(originalColor));
        input.setFocused(true);
        //#if MC>=1_20_02
        input.moveCursorToEnd(false);
        //#else
        //$$ ClassicWidgets.cursor(input,input.getValue().length(),false);
        //#endif
        input.setHighlightPos(0);
    }
    private void changed(){
        status="";
        int rgb=parsed();
        if(rgb>=0)current().set(typing,rgb);
    }
    private boolean finish(boolean cancel){
        if(typing==null)return true;
        if(!cancel&&parsed()<0){
            status=UiLang.tr("frame.invalid");
            return false;
        }
        current().set(typing,cancel?originalColor:parsed());
        typing=null;
        input.setFocused(false);
        status="";
        return true;
    }
    private void tab(boolean isJade){
        jade=isJade;
        dragging=null;focus=-1;picker.release();picker.target(FILL);
        Arrays.fill(heat,0);
    }
    private void choose(int m){
        enabled=m!=0;
        if(enabled)follow=m==1;
        if(m==2&&!hasCustom){
            custom=new FrameStyle(hud);
            hasCustom=true;
        }
        focus=-1;dragging=null;picker.release();
    }
    private void reset(){
        if(jade){
            choose(1);
            hasCustom=false;
            for(Field f:FrameStyle.JADE)custom.set(f,f.initial);
        }else for(Field f:FrameStyle.HUD)hud.set(f,f.initial);
    }
    private void slide(float x){current().set(dragging,Math.round(clamp((x-START)/SPAN)*dragging.max));}
    private void adjust(Field f,int sign){
        int v=current().get(f);
        if(f.color()){
            picker.target(f);
            int[] colors=swatches(f);
            int index=0;
            while(index<colors.length&&colors[index]!=v)index++;
            current().set(f,colors[index==colors.length?(sign<0?colors.length-1:0):Math.floorMod(index+sign,colors.length)]);
        }else current().set(f,v+sign);
    }
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean twice){
        float x=((float)e.x()-ox)/k,y=((float)e.y()-oy)/k;
        if(dragging!=null||picker.dragging())return true;
        status="";
        int r=rowAt(x,y),button=e.button();
        if(button==MOUSE_BUTTON_RIGHT){
            if(editable()&&r>=0){
                finish(true);focus=r;
                Field f=rows()[r];
                picker.target(f);current().set(f,f.initial);
            }
            return true;
        }
        if(button!=MOUSE_BUTTON_LEFT)return false;
        if(hit(x,y,711,544,120,40)){onClose();return true;}
        if(hit(x,y,245,544,148,40)){finish(true);reset();return true;}
        int lit=lightAt(x,y);
        if(lit>=0){night=lit==1;return true;}
        boolean picking=editable()&&picker.hit(x,y);
        if(typing!=null&&(picking||r>=0&&typing==rows()[r]&&swatchAt(x)>=0))finish(parsed()<0);
        if(!finish(false))return true;
        if(picking){
            focus=picker.field().ordinal();
            picker.start(current(),x,y);
            return true;
        }
        if(hit(x,y,844,544,126,40)){save();return true;}
        int t=tabAt(x,y),m=modeAt(x,y);
        if(t>=0){tab(t==1);return true;}
        if(m>=0){choose(m);return true;}
        if(!editable()||r<0)return false;
        focus=r;
        Field f=rows()[r];
        if(f.color()){
            picker.target(f);
            int n=swatchAt(x);
            if(n>=0)current().set(f,swatches(f)[n]);
            else if(x>=573)edit(f);
        }else if(x>=START-11&&x<=START+SPAN+11){dragging=f;slide(x);}
        return true;
    }
    @Override public boolean mouseDragged(MouseButtonEvent e,double dx,double dy){
        if(e.button()!=MOUSE_BUTTON_LEFT)return false;
        if(picker.dragging()){
            picker.move(current(),((float)e.x()-ox)/k,((float)e.y()-oy)/k);
            return true;
        }
        if(dragging==null)return false;
        slide(((float)e.x()-ox)/k);
        return true;
    }
    @Override public boolean mouseReleased(MouseButtonEvent e){
        if(e.button()==MOUSE_BUTTON_LEFT){dragging=null;picker.release();}
        return true;
    }
    //#if MC>=1_20_02
    @Override public boolean mouseScrolled(double mx,double my,double dx,double dy){
    //#else
    //$$ @Override public boolean mouseScrolled(double mx,double my,double dy){
    //#endif
        int i=rowAt(((float)mx-ox)/k,((float)my-oy)/k);
        if(i<0||!editable()||typing!=null||dragging!=null||picker.dragging()||dy==0)return false;
        focus=i;adjust(rows()[i],dy>0?1:-1);
        return true;
    }
    @Override public boolean charTyped(CharacterEvent e){
        if(typing==null)return false;
        if(HexFormat.isHexDigit(e.codepoint())||e.codepoint()=='#'){
            //#if MC>=1_21_09
            input.charTyped(e);
            //#else
            //$$ input.charTyped(e.codepoint(),e.modifiers());
            //#endif
            changed();
        }
        return true;
    }
    @Override public boolean keyPressed(KeyEvent e){
        int key=e.key();
        if(typing!=null){
            if(key==KEY_ESCAPE)finish(true);
            else if(key==KEY_RETURN||key==KEY_NUMPADENTER||key==KEY_TAB)finish(false);
            //#if MC>=1_21_09
            else{input.keyPressed(e);changed();}
            //#else
            //$$ else{input.keyPressed(e.key(),e.scancode(),e.modifiers());changed();}
            //#endif
            return true;
        }
        if((dragging!=null||picker.dragging())&&key!=KEY_ESCAPE)return true;
        switch(key){
            case KEY_TAB->tab(!jade);
            case KEY_DOWN,KEY_UP->{
                int low=jade?-1:0,high=editable()?rows().length-1:-1;
                focus=focus<low?(key==KEY_DOWN?low:high):
                        low+Math.floorMod(focus-low+(key==KEY_DOWN?1:-1),high-low+1);
                if(focus>=0)picker.target(rows()[focus]);
            }
            case KEY_SPACE,KEY_LEFT,KEY_RIGHT->{
                int step=key==KEY_LEFT?-1:1;
                if(jade&&focus<0)choose(Math.floorMod(mode()+step,3));
                else if(editable()&&focus>=0)adjust(rows()[focus],step);
            }
            case KEY_RETURN,KEY_NUMPADENTER->{
                if(editable()&&focus>=0&&rows()[focus].color()&&!e.hasControlDown())edit(rows()[focus]);
                else save();
            }
            case KEY_ESCAPE->onClose();
            default->{return super.keyPressed(e);}
        }
        return true;
    }
    private void save(){
        if(!finish(false))return;
        var changes=new LinkedHashMap<String,Object>();
        hud.store(changes,false);custom.store(changes,true);
        changes.put("jade_style",enabled);
        changes.put("jade_follow",follow);
        changes.put("jade_customized",hasCustom);
        try{
            parent.appearance.saveFrames(changes);
            onClose();
        }catch(java.io.IOException|SecurityException ex){status=UiLang.tr("layout.failed");}
    }
    //#if MC>=26_02_00
    @Override public void onClose(){minecraft.gui.setScreen(parent);}
    //#else
    //$$ @Override public void onClose(){minecraft.setScreen(parent);}
    //#endif
}
