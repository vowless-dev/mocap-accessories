package net.vowless.mocapaccessories;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.networking.client.SyncEntireContainer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Reads and changes slots of Accessories. */
public class SlotAccess
{
	private static final ResourceLocation EXTRA_SLOTS = ResourceLocation.fromNamespaceAndPath(MocapAccessories.MOD_ID, "extra_slots");
	private static final Set<Entity> actors = Collections.newSetFromMap(new WeakHashMap<>());

	/** Accessories doesn't tick them, so items of actors have no effects, abilities or attributes. */
	public static boolean isActor(Entity entity)
	{
		return !entity.level().isClientSide() && actors.contains(entity);
	}

	static List<WornItem> get(Player player)
	{
		List<WornItem> items = new ArrayList<>();
		AccessoriesCapability capability = AccessoriesCapability.get(player);
		if (capability == null) { return items; }

		capability.getContainers().forEach((slot, container) ->
		{
			for (int i = 0; i < container.getSize(); i++)
			{
				boolean visible = container.shouldRender(i);
				ItemStack itemStack = container.getAccessories().getItem(i);
				ItemStack cosmetic = container.getCosmeticAccessories().getItem(i);
				if (!itemStack.isEmpty()) { items.add(new WornItem(slot, i, false, visible, itemStack)); }
				if (!cosmetic.isEmpty()) { items.add(new WornItem(slot, i, true, visible, cosmetic)); }
			}
		});
		return items;
	}

	/** Also takes off everything that isn't in the list. */
	static void set(Player actor, List<WornItem> items)
	{
		AccessoriesCapability capability = AccessoriesCapability.get(actor);
		if (capability == null) { return; }
		actors.add(actor);

		Map<String, AccessoriesContainer> slots = capability.getContainers();
		slots.values().forEach(SlotAccess::clear);
		for (WornItem item : items)
		{
			AccessoriesContainer container = slots.get(item.slot()); // slots come from data packs, so it may not exist here
			if (container == null) { continue; }

			// the player could have more slots because of an item or a command
			int missing = item.index() + 1 - container.getSize();
			if (missing > 0) { addSlots(container, missing); }
			if (item.index() >= container.getSize()) { continue; }

			(item.cosmetic() ? container.getCosmeticAccessories() : container.getAccessories()).setItem(item.index(), item.itemStack());
			if (item.index() < container.renderOptions().size()) { container.renderOptions().set(item.index(), item.visible()); }
		}

		// players who come later get the same from Accessories
		if (actor instanceof ServerPlayer serverPlayer) { SyncEntireContainer.syncToAllTrackingAndSelf(serverPlayer); }
	}

	private static void clear(AccessoriesContainer container)
	{
		container.getAccessories().clearContent();
		container.getCosmeticAccessories().clearContent();
		Collections.fill(container.renderOptions(), true);
	}

	private static void addSlots(AccessoriesContainer container, int count)
	{
		AttributeModifier previous = container.getModifiers().get(EXTRA_SLOTS);
		double amount = count + (previous != null ? previous.amount() : 0.0);
		container.removeModifier(EXTRA_SLOTS);
		container.addTransientModifier(new AttributeModifier(EXTRA_SLOTS, amount, AttributeModifier.Operation.ADD_VALUE));
	}
}
