package dev.hyperion.client;

import dev.hyperion.client.mixin.TipTextAccess;
import net.minecraft.client.gui.*;
//#if MC>=26_01_00
import net.minecraft.client.renderer.state.gui.GuiRenderState;
//#elseif MC>=1_21_06
//$$ import net.minecraft.client.gui.render.state.GuiRenderState;
//#endif
import net.minecraft.client.gui.screens.inventory.tooltip.*;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import java.util.*;
import static dev.hyperion.client.Detail.*;

public final class Tooltips {
    private static long last,started;
    private static int lastKey;
    private static boolean rendering;
    private record Span(int at,Style style){}
    private record Row(ClientTooltipComponent part,int w,int h,boolean title){}
    private static final class Text {
        final StringBuilder value=new StringBuilder();
        final List<Span> spans=new ArrayList<>();
        int color;
        Text(FormattedCharSequence line){
            line.accept((i,style,cp)->{
                //#if MC>=1_20_05
                if(spans.isEmpty()||!spans.getLast().style.equals(style))spans.add(new Span(value.length(),style));
                //#else
                //$$ if(spans.isEmpty()||!spans.get(spans.size()-1).style.equals(style))spans.add(new Span(value.length(),style));
                //#endif
                if(color==0&&style.getColor()!=null)color=style.getColor().getValue();
                value.appendCodePoint(cp);return true;
            });
        }
        FormattedCharSequence slice(int l,int r){
            List<FormattedCharSequence> parts=new ArrayList<>();
            for(int j=0;j<spans.size();j++){
                int start=Math.max(l,spans.get(j).at);
                int end=Math.min(r,j+1<spans.size()?spans.get(j+1).at:value.length());
                if(end>start)parts.add(FormattedCharSequence.forward(value.substring(start,end),spans.get(j).style));
                if(end==r)break;
            }
            return FormattedCharSequence.composite(parts);
        }
        void wrap(Font font,int width,boolean title,List<Row> out){
            String s=value.toString();
            var words=com.ibm.icu.text.BreakIterator.getLineInstance(Locale.ROOT);
            var chars=com.ibm.icu.text.BreakIterator.getCharacterInstance(Locale.ROOT);
            words.setText(s);chars.setText(s);
            int start=0;
            while(start<s.length()){
                int end=start;
                for(int p=words.following(start);p!=-1;p=words.next()){
                    if(font.width(slice(start,p))>width)break;
                    end=p;if(s.charAt(p-1)=='\n')break;
                }
                if(end==start)for(int p=chars.following(start);p!=-1;p=chars.next()){
                    if(end!=start&&font.width(slice(start,p))>width)break;
                    end=p;
                }
                if(end==start)break;
                int trim=end;
                while(trim>start&&Character.isWhitespace(s.charAt(trim-1)))trim--;
                var part=new ClientTextTooltip(slice(start,trim));
                //#if MC>=1_21_02
                out.add(new Row(part,part.getWidth(font),part.getHeight(font),title));start=end;
                //#else
                //$$ out.add(new Row(part,part.getWidth(font),part.getHeight(),title));start=end;
                //#endif
            }
        }
    }
    //#if MC>=26_01_00
    public static boolean draw(GuiGraphicsExtractor g,GuiRenderState state,Font font,List<ClientTooltipComponent> list,int x,int y,ClientTooltipPositioner at,int titleLines){
    //#elseif MC>=1_21_06
    //$$ public static boolean draw(GuiGraphics g,GuiRenderState state,Font font,List<ClientTooltipComponent> list,int x,int y,ClientTooltipPositioner at,int titleLines){
    //#else
    //$$ static void preview(GuiGraphics g,Font font,List<ClientTooltipComponent> list,int x,int y,ClientTooltipPositioner at,Object style){
        //$$ if(!draw(g,font,list,x,y,at,1)){
            //$$ var lines=new ArrayList<net.minecraft.util.FormattedCharSequence>();
            //$$ for(var part:list)if(part instanceof TipTextAccess t)lines.add(t.hyperion$line());
            //$$ g.renderTooltip(font,lines,at,x,y);
        //$$ }
    //$$ }
    //$$ public static boolean draw(GuiGraphics g,Font font,List<ClientTooltipComponent> list,int x,int y,ClientTooltipPositioner at,int titleLines){
    //#endif
        if(!TOOLTIPS.on()||rendering||list.isEmpty()||g.guiWidth()<40||g.guiHeight()<40)return false;
        rendering=true;
        try{
            int sw=g.guiWidth(),sh=g.guiHeight();
            int edge=Math.min(MARGIN.get(),Math.max(0,(Math.min(sw,sh)-40)/2));
            int px=Math.min(padding(PAD_X.get()),(sw-2*edge-24)/2),py=Math.min(padding(PAD_Y.get()),(sh-2*edge-16)/2);
            int limit=Math.min(TIP_WIDTH.get(),sw-2*(edge+px)),ink=0,key=1;
            boolean rtl=RTL.rtl();
            var rows=new ArrayList<Row>();
            for(int i=0;i<list.size();i++){
                var p=list.get(i);
                boolean heading=i<titleLines;
                //#if MC>=1_21_02
                int w=p.getWidth(font),h=p.getHeight(font);
                //#else
                //$$ int w=p.getWidth(font),h=p.getHeight();
                //#endif
                if(p instanceof TipTextAccess access){
                    Text text=new Text(access.hyperion$line());
                    if(i==0){
                        ink=text.color;
                        if(RTL.get()==3)rtl=!new java.text.Bidi(text.value.toString(),java.text.Bidi.DIRECTION_DEFAULT_LEFT_TO_RIGHT).baseIsLeftToRight();
                    }
                    key=key*31+text.value.toString().hashCode();
                    if(w>limit||text.value.indexOf("\n")>=0){text.wrap(font,limit,heading,rows);continue;}
                }
                rows.add(new Row(p,w,h,heading));
            }
            if(rows.isEmpty())return false;
            int w=16,h=0,divider=-1;
            for(int i=0;i<rows.size();i++){
                Row row=rows.get(i);w=Math.max(w,row.w);h+=row.h;
                if(row.title&&i+1<rows.size()&&!rows.get(i+1).title){divider=h;h+=SEPARATOR.on()?6:3;}
            }
            // Non-text components such as bundles may need a little extra room.
            if(w>sw-4)return false;
            px=Math.min(px,(sw-w)/2);
            int side=Math.min(edge,(sw-w)/2-px);
            int show=Math.min(h,sh-2*(edge+py));
            int outerW=w+2*px,outerH=show+2*py;
            var pos=at.positionTooltip(sw,sh,x,y,outerW,outerH);
            //#if MC>=1_20_05
            int left=Math.clamp(pos.x(),side,sw-outerW-side)+px;
            int top=Math.clamp(pos.y(),edge,sh-outerH-edge)+py;
            //#else
            //$$ int left=dev.hyperion.client.Java17.clamp(pos.x(),side,sw-outerW-side)+px;
            //$$ int top=dev.hyperion.client.Java17.clamp(pos.y(),edge,sh-outerH-edge)+py;
            //#endif
            int scroll=scroll(key,h-show);
            //#if MC>=1_21_06
            TipSkin.paint(g,state,left-px,top-py,outerW,outerH,ink);
            if(show<h)g.enableScissor(left-2,top-1,left+w+2,top+show+1);
            //#else
            //$$ TipSkin.paint(g,left-px,top-py,outerW,outerH,ink);
            //$$ if(show<h)LegacyPose.clip(g,left-2,top-1,left+w+2,top+show+1);
            //#endif
            try{
                if(divider>=0&&SEPARATOR.on()){
                    int line=top+divider+1-scroll;
                    g.fill(left,line,left+w,line+1,0x54000000|(RARITY.on()&&ink!=0?ink:EDGE_TOP.get()));
                }
                for(int pass=0;pass<2;pass++){
                    int sy=top-scroll;
                    for(int i=0;i<rows.size();i++){
                        var row=rows.get(i);
                        int sx=left+(row.title&&CENTER.on()?(w-row.w)/2:rtl?w-row.w:0);
                        if(sy+row.h>=top&&sy<=top+show){
                            //#if MC>=26_01_00
                            if(pass==0)row.part.extractText(g,font,sx,sy);
                            else row.part.extractImage(font,sx,sy,w,h,g);
                            //#elseif MC>=1_21_06
                            //$$ if(pass==0)row.part.renderText(g,font,sx,sy);
                            //$$ else row.part.renderImage(font,sx,sy,w,h,g);
                            //#elseif MC>=1_21_02
                            //$$ if(pass==0)row.part.renderText(font,sx,sy,LegacyPose.of(g).stack().last().pose(),((dev.hyperion.client.mixin.Buffers)(Object)g).hyperion$buffers());
                            //$$ else row.part.renderImage(font,sx,sy,w,h,g);
                            //#else
                            //$$ if(pass==0)row.part.renderText(font,sx,sy,LegacyPose.of(g).stack().last().pose(),g.bufferSource());
                            //$$ else row.part.renderImage(font,sx,sy,g);
                            //#endif
                        }
                        sy+=row.h;
                        if(row.title&&i+1<rows.size()&&!rows.get(i+1).title)sy+=SEPARATOR.on()?6:3;
                    }
                }
            //#if MC>=1_21_06
            }finally{if(show<h)g.disableScissor();}
            //#else
            //$$ }finally{if(show<h)LegacyPose.unclip(g);}
            //#endif
            return true;
        }finally{rendering=false;}
    }
    static int scroll(int key,int travel){
        long now=System.nanoTime();
        if(key!=lastKey||now-last>300_000_000L){started=now;lastKey=key;}
        last=now;
        if(travel<=0)return 0;
        double speed=SPEED.get(),half=travel/speed+.95;
        double phase=(now-started)*1e-9%(half*2);
        //#if MC>=1_20_05
        return Math.clamp((int)Math.round((half-Math.abs(phase-half)-.475)*speed),0,travel);
        //#else
        //$$ return dev.hyperion.client.Java17.clamp((int)Math.round((half-Math.abs(phase-half)-.475)*speed),0,travel);
        //#endif
    }
    private Tooltips(){}
}
