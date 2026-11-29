package net.lycans.narutocraft.component;

import net.lycans.narutocraft.NarutoCraft;
import net.minecraft.core.component.DataComponentType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.UnaryOperator;

public class ModDataComponent {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES =
            DeferredRegister.createDataComponents(NarutoCraft.MODID);

    // Registra o tipo de componente 'mission_data' no jogo para que os itens possam usá-lo
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MissionsData>> MISSION_DATA =
            register("mission_data", builder -> builder
                    .persistent(MissionsData.CODEC)                 // Usa o CODEC acima para salvar no mundo
                    .networkSynchronized(MissionsData.STREAM_CODEC) // Usa o STREAM_CODEC acima para sincronizar na rede
            );


    public static <T>DeferredHolder<DataComponentType<?>, DataComponentType<T>> register(String name, UnaryOperator<DataComponentType.Builder<T>> builderUnaryOperator){
        return DATA_COMPONENT_TYPES.register(name, ()-> builderUnaryOperator.apply(DataComponentType.builder()).build());
    }

    public static void register(IEventBus eventBus){
        DATA_COMPONENT_TYPES.register(eventBus);
    }
}
