package purplecreate.tramways;

import com.simibubi.create.foundation.data.CreateRegistrate;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.network.chat.Component;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import purplecreate.tramways.config.TConfigs;
import purplecreate.tramways.content.announcements.engine.tts.TTSVoices;
import purplecreate.tramways.util.Env;

import static net.createmod.catnip.lang.LangBuilder.resolveBuilders;

@Mod(Tramways.ID)
public class Tramways {
  public static final String ID = "tramways";
  public static final CreateRegistrate REGISTRATE =
    CreateRegistrate.create(ID)
      .defaultCreativeTab(TCreativeTabs.getBaseTab());
  public static final Logger LOGGER = LogUtils.getLogger();

  public Tramways(FMLJavaModLoadingContext context) {
    IEventBus modEventBus = context.getModEventBus();

    Tramways.REGISTRATE.registerEventListeners(modEventBus);

    TBlocks.register();
    TBlockEntities.register();
    TTags.register();
    TConfigs.register(context);
    TCreativeTabs.register(modEventBus);
    TExtras.register();

    modEventBus.addListener(this::commonSetup);
    modEventBus.addListener(this::clientSetup);

    Env.unsafeRunWhenOn(Env.CLIENT, () ->
      TPartialModels::register
    );
  }

  public void commonSetup(FMLCommonSetupEvent event) {
    event.enqueueWork(() -> {
      TNetworking.register();
    });
  }

  public void clientSetup(FMLClientSetupEvent event) {
    event.enqueueWork(() -> {
      PonderIndex.addPlugin(new TPonders());
      TTSVoices.init();
    });
  }

  public static MutableComponent translatable(String path, Object... o) {
    return Component.translatable(Tramways.ID + "." + path, resolveBuilders(o));
  }

  public static ResourceLocation rl(String path) {
    return ResourceLocation.fromNamespaceAndPath(ID, path);
  }
}
