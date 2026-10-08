package com.craftbound.oneblock;

import com.craftbound.oneblock.client.OneBlockKeyBindings;
import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod("craftbound_oneblock")
public class CraftboundOneBlock {
   public static final String MOD_ID = "craftbound_oneblock";
   private static final Logger LOGGER = LogUtils.getLogger();

   public CraftboundOneBlock(IEventBus modEventBus, ModContainer modContainer) {
      NeoForge.EVENT_BUS.register(new OneBlockEvents());
      OneBlockMenus.MENU_TYPES.register(modEventBus);
      modEventBus.addListener(OneBlockNetworking::onRegisterPayloadHandlers);
      if (FMLEnvironment.dist == Dist.CLIENT) {
         modEventBus.addListener(OneBlockKeyBindings::onRegisterKeyMappings);
         modEventBus.addListener(OneBlockKeyBindings::onRegisterMenuScreens);
         modEventBus.addListener(OneBlockKeyBindings::onRegisterPayloadHandlers);
      }
      modContainer.registerConfig(Type.COMMON, OneBlockConfig.SPEC);
      modContainer.registerConfig(Type.CLIENT, OneBlockClientConfig.SPEC);
      LOGGER.info("Craftbound OneBlock initialized.");
   }
}
