package net.vowless.mocapaccessories.test;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public class TestEvents implements ClientModInitializer
{
	@Override public void onInitializeClient()
	{
		Registry.register(BuiltInRegistries.ITEM, ResourceLocation.parse("mocap_accessories_test:crown"), TestSlots.create(true));
		Registry.register(BuiltInRegistries.ITEM, ResourceLocation.parse("mocap_accessories_test:pack"), TestSlots.create(false));
		TestSlots.registerRenderers();
		ClientTickEvents.END_CLIENT_TICK.register((minecraft) -> SlotTest.clientTick());
		ServerTickEvents.END_SERVER_TICK.register(SlotTest::serverTick);
	}
}
