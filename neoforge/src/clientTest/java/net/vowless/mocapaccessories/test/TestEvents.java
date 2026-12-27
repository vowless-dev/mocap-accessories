package net.vowless.mocapaccessories.test;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = "mocap_accessories", value = Dist.CLIENT)
public class TestEvents
{
	@SubscribeEvent public static void onClientTick(ClientTickEvent.Post event)
	{
		SlotTest.clientTick();
	}

	@SubscribeEvent(priority = EventPriority.LOWEST) public static void onServerTick(ServerTickEvent.Post event)
	{
		SlotTest.serverTick(event.getServer());
	}

	@EventBusSubscriber(modid = "mocap_accessories", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Setup
	{
		@SubscribeEvent public static void register(RegisterEvent event)
		{
			event.register(Registries.ITEM, ResourceLocation.parse("mocap_accessories:crown"), () -> TestSlots.create(true));
			event.register(Registries.ITEM, ResourceLocation.parse("mocap_accessories:pack"), () -> TestSlots.create(false));
		}

		@SubscribeEvent public static void setup(FMLClientSetupEvent event)
		{
			TestSlots.registerRenderers();
		}
	}
}
