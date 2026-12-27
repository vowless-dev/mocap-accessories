package net.vowless.mocapaccessories.test;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public class TestEvents implements ClientModInitializer, FabricClientGameTest
{
	/** Fabric would close the game right after starting it. The test closes it when it's finished. */
	@Override public void runTest(ClientGameTestContext context)
	{
		context.waitFor((minecraft) -> false, ClientGameTestContext.NO_TIMEOUT);
	}

	@Override public void onInitializeClient()
	{
		register("crown", true);
		register("pack", false);
		TestSlots.registerRenderers();
		ClientTickEvents.END_CLIENT_TICK.register((minecraft) -> SlotTest.clientTick());
		ServerTickEvents.END_SERVER_TICK.register(SlotTest::serverTick);
	}

	private static void register(String name, boolean crown)
	{
		ResourceLocation id = ResourceLocation.fromNamespaceAndPath("mocap_accessories_test", name);
		Registry.register(BuiltInRegistries.ITEM, id, TestSlots.create(crown, id));
	}
}
