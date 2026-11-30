package com.rsk.whynot;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();


    public static final ModConfigSpec.ConfigValue<String> FONDO = BUILDER
                .comment("Define el fondo para el contador de la bossbar")
                .translation("whynot.config.fondo")
                .define("fondo", WhyNot.MODID+ ":textures/gui/whynot_bossbar/test_bar_128x16.png");


    public static final ModConfigSpec.BooleanValue Loop = BUILDER
            .comment("ON = El contador volvera a empezar luego de terminar")
            .translation("whynot.config.loop")
            .define("loop", false);

    public static final ModConfigSpec.BooleanValue Minutos = BUILDER
            .comment(" ON = El valor escrito en Editbox se toma como minutos, de forma que se multiplica por 60")
            .translation("whynot.config.minutos")
            .define("mins", false);

        public static final ModConfigSpec.ConfigValue<Integer> tiempo = BUILDER
                .comment("Tiempo en que se actualiza el cartel de progreso")
                .translation("whynot.config.tiempo")
                .define("tiempo", 5);


    static final ModConfigSpec SPEC = BUILDER.build();

}
