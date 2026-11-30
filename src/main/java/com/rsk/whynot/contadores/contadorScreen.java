package com.rsk.whynot.contadores;

import java.util.LinkedList;

import com.rsk.whynot.WhyNot;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class contadorScreen extends Screen {

    private final int CANT_MAX = 3;
    private LinkedList<contadorClase> contadoresCola = new LinkedList<contadorClase>();

    private final Screen parent;
    public contadorScreen(Screen parent){
        super(Component.translatable(WhyNot.MODID + ".contadorScreen"));
        this.parent=parent;
    }


    @Override
    protected void init(){
        int width = this.width/2;
        int height = this.height/2;
        EditBox lugarTexto = new EditBox(Minecraft.getInstance().font, width - 60, height - 10,80,20, title);
        EditBox tiempo = new EditBox(Minecraft.getInstance().font, width - 60, height - 40 , 80, 20, title);

        this.addRenderableWidget(lugarTexto);

        this.addRenderableWidget(tiempo);

        this.addRenderableWidget(
           Button.builder(
            Component.translatable(WhyNot.MODID + ".empezar"),
            b -> {
                if(WhyNot.contadores.size() < CANT_MAX &&
                    !lugarTexto.getValue().isEmpty()){
                    WhyNot.LOGGER.info("Se crea un nuevo contador");
                    contadorClase contadorNuevo = new contadorClase(width, height , lugarTexto.getValue());
                    contadoresCola.add(contadorNuevo);
                    addNuevoContador(contadorNuevo);
                    lugarTexto.setValue("");
                } else {
                    WhyNot.LOGGER.info("[!!] No se puede crear nuevo contador");
                }
            }
        ).bounds(width + 25, height - 15, 50, 30)
        .build()
        ); 

        // TODO: agregar un boton para ajustar el tiempo del contador creado

        // this.addRenderableWidget(
        //     Button.builder(
        //         Component.translatable(WhyNot.MODID + ".enter"), null)
        // )
        
    }

    @Override
    public void onClose() {
        // Stop any handlers here
        WhyNot.LOGGER.info("los contadores en cola >> ");

        for(int c = 0; c < contadoresCola.size() ; c++){
            WhyNot.LOGGER.info(contadoresCola.get(c).nombre);
            // addNuevoContador(contadoresCola.get(c));
            contadoresCola.get(c).startCounter(5);
        }
        WhyNot.LOGGER.info("Se cerro la ventana de contadores");

        // Call last in case it interferes with the override
        super.onClose();
    }

    private void addNuevoContador(contadorClase contador){
        WhyNot.contadores.add(contador);
    }
}
