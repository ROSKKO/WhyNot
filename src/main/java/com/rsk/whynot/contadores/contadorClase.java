package com.rsk.whynot.contadores;

import java.awt.Color;

import org.apache.logging.log4j.core.pattern.AbstractStyleNameConverter.White;

import com.rsk.whynot.Config;
import com.rsk.whynot.WhyNot;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

@EventBusSubscriber(modid = WhyNot.MODID, value = Dist.CLIENT)
public class contadorClase {
    public int posX;
    public int posY;
    public final String nombre;
    public int tiempo = 0;
    
    public int counterTicks = 0;

    private int ticksRestantes = 0;
    private int segundosRestantes = 0;

    public int inicialY;
    public int finalY;

    static GuiGraphics graficos;


    private boolean loop = Config.Loop.get();
    public  boolean counting = false;
    public int maxTicks = 0;
    private static int completionDisplayTicks = 0; // controla cuánto tiempo se muestra “Tiempo cumplido”
    static boolean showCompletion = false;
    
    public  boolean terminado = false;

    public contadorClase(int x, int y, String nombre){
        this.posX = x;
        this.posY = y;
        this.nombre = nombre;

        this.inicialY = calcularY(posYInicial());
        this.finalY = inicialY - 10;
    }

    public contadorClase(int x, int y, String nombre, int tiempo){
        this.posX = x;
        this.posY = y;
        this.nombre = nombre;
        
        this.inicialY = calcularY(posYInicial());
        this.finalY = inicialY - 10;
        
        this.tiempo = tiempo;
    }

    public int MinsaSegs(int mintos) {return mintos*60;}
    

    public void startCounter(int segundos) {
        counting = true;
        showCompletion = false;
        counterTicks = 0;
        boolean minssts=Config.Minutos.get();
        if(minssts){
            maxTicks=MinsaSegs(segundos)*20;
        } else {
            maxTicks=segundos*20;
        }
        completionDisplayTicks = 0;

    }



    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiLayerEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        // GuiGraphics graphics = event.getGuiGraphics();
        graficos = event.getGuiGraphics();

        for(int c=0; c<WhyNot.contadores.size();c++){
            if(WhyNot.hayContadoresEn(WhyNot.contadores)){
                if(WhyNot.contadores.get(c).counting){
                    drawTextBoxRight(graficos, WhyNot.contadores.get(c).nombre +" ", 10, c);
                }
            }
        }

        // if (counting) {
        //     // int remainingTicks = maxTicks - counterTicks;
        //     // int secondsLeft = Math.max(remainingTicks / 20, 0);
        //     // drawTextBoxRight(graphics, "Tiempo restante: " + secondsLeft + "s", 10);
        //     // drawTextBoxRight(graphics, "ALGUN TEXTO"+ secondsLeft + "s", 10);
        //     // drawTextBoxRight(graficos, "Tiempo Restante " + secondsLeft , 10);
        // } else if (showCompletion) {
        //     drawTextBox(graficos,  " Tiempo cumplido", 10);
        //     completionDisplayTicks++;

        //     // Oculta el mensaje después de ~2 segundos (40 ticks de render aprox)
        //     if (completionDisplayTicks > 20) {
        //         showCompletion = false;
        //         completionDisplayTicks = 0;
        //     }
        // }
    }

    /**
     * TODO: queda por hacer:
     *  - borrar el contador viejo en hudContador.java
     *  - implementar el sonido para los multiples contadores
    */
    public void tick(){
        WhyNot.LOGGER.info("Este es el tick de >> " + this.nombre );
        if(! graficos.equals(null)){
            if(counting){
                counterTicks++;
                this.corregirPosY();
            }
    
        }
    }


    private static void drawTextBox(GuiGraphics graphics, String text, int y) {
        Minecraft mc = Minecraft.getInstance();
        int width = mc.getWindow().getGuiScaledWidth();
        int textWidth = mc.font.width(text);
        int x = (width - textWidth) / 2;

        graphics.fill(x - 4, y, x + textWidth + 4, y + 10 + 2, new Color(0, 0, 0, 150).getRGB());
        graphics.drawString(mc.font, text, x, y, Color.WHITE.getRGB(), true);
    }

    private static void drawTextBoxRight(GuiGraphics graphics, String text, int y, int indexDeLista) {
        contadorClase contador = WhyNot.contadores.get(indexDeLista);
        text += contador.tiempoRestante() + "s";
        
        Minecraft mc = Minecraft.getInstance();
        int width = mc.getWindow().getGuiScaledWidth();
        int textWidth = mc.font.width(text);
        int x = width - textWidth - 10;


        // graphics.fill(x - 4, y - 2, x + textWidth + 4, y + 10 + 2, new Color(0, 0, 0, 150).getRGB());
        graficos.fill(x-4, contador.inicialY, x + textWidth + 4, contador.finalY, Color.BLACK.getRGB());
        // graphics.drawString(mc.font, text, x, y, Color.WHITE.getRGB(), true);
        graficos.drawString(mc.font,text, x, contador.inicialY - 8, Color.WHITE.getRGB(), true);
    }



    // public int largo(){ // NO SE USA
    //     return Minecraft.getInstance().font.width(
    //         Component.translatable(WhyNot.MODID + ".tiempoRestante").toString() + Math.max((maxTicks - counterTicks) / 20, 0) + "s"
    //     );
    // }

    public boolean terminado(){
        return counterTicks >= maxTicks && counting;
    }

    public boolean tieneTiempo(){return tiempo!=0;}

    public int tiempoRestante(){
        return Math.max((maxTicks-counterTicks)/20, 0);
    }


    public int posYInicial(){
        return 22;
    }

    public int tamanioRectangulo(){return posYInicial() - 14;}

    public int tiempo(){return tiempo;}

    public void corregirPosY(){
        inicialY = this.calcularY(this.posYInicial());
        finalY = inicialY - 10;
    }

    
    int calcularY(int y){
        if(WhyNot.contadores.size() > 0){
            return calcularPos(y);
        }
        return y;
    }

    int calcularPos(int posY){
        int nuevaPos = posY;
        for(int i=0;i<WhyNot.contadores.size();i++){
            if(WhyNot.contadores.get(i) == this){
                return nuevaPos;
            }
            nuevaPos += WhyNot.contadores.get(i).tamanioRectangulo() * 2;
        }
        return nuevaPos;
    }

}
