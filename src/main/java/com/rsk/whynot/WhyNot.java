package com.rsk.whynot;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.rsk.whynot.contadores.contadorClase;
import com.rsk.whynot.sonidos.sonidos;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;


// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(WhyNot.MODID)
public class WhyNot {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "whynot";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    public static int segundos = 5;
    // public static final String sorpresa = "natalia";
    public static final String SOR = "na";

    public static LinkedList<contadorClase> contadores = new LinkedList<contadorClase>();


    public WhyNot(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        sonidos.SOUND_EVENTS.register(modEventBus);

        NeoForge.EVENT_BUS.register(this);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Some common setup code
        ;
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event){;}

    public static void chequearContadores(){
        // if( hayContadoresEn(contadores) ){
        //     for(int c=0;c < contadores.size();c++){
                // WhyNot.LOGGER.info("Contador >> " + contadores.get(c).nombre +
                // " Tiempo >> " + contadores.get(c).counterTicks + 
                // " Terminado? >> " + contadores.get(c).terminado());
        //         if(contadores.get(c).terminado()){
        //             contadores.remove(c);
        //             contadores.get(c).counting = false;
        //             continue;
        //         }
        //         contadores.get(c).counterTicks++;

        //     }
        // }

        if( hayContadoresEn(contadores) ){
            for(int c=0;c < contadores.size() && contadores.get(c).counting; c++){
                if(contadores.get(c).terminado()){
                    contadores.get(c).counting = false;
                    contadores.remove(contadores.get(c));
                    continue;
                }
                contadores.get(c).tick();

            }
            revisarContadores(contadores);
        }
    }

    public static boolean hayContadoresEn(LinkedList<contadorClase> lista){
        return lista.size() > 0;
    }

    static void revisarContadores(LinkedList<contadorClase>lista){
        int index;
        List<String> terminadosNombres = lista.stream().filter(c -> c.terminado()).map(c -> c.nombre).collect(Collectors.toList());
        for(int n=0; n < terminadosNombres.size(); n++){
            index = indexNombre(lista, terminadosNombres.get(n));
            if(index != -1){
                contadores.get(index).counting = false;
                contadores.remove(contadores.get(index));
            }
        }
    }

    public static void imprimir(String texto){LOGGER.info(texto);}

    static int indexNombre(LinkedList<contadorClase> lista, String nombre){
        for(int l=0; l < lista.size(); l++){
            if(lista.get(l).nombre == nombre){
                return l;
            }
        }
        return -1;
    }
}
