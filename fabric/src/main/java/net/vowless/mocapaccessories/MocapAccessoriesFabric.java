package net.vowless.mocapaccessories;

import net.fabricmc.api.ModInitializer;

public class MocapAccessoriesFabric implements ModInitializer
{
	@Override public void onInitialize()
	{
		MocapAccessories.init();
	}
}
