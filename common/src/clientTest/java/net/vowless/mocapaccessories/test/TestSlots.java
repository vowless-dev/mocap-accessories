package net.vowless.mocapaccessories.test;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.core.AccessoryItem;
import io.wispforest.accessories.api.attributes.AccessoryAttributeBuilder;
import io.wispforest.accessories.api.attributes.SlotAttribute;
import io.wispforest.accessories.api.client.AccessoriesRendererRegistry;
import io.wispforest.accessories.api.client.renderers.AccessoryRenderer;
import io.wispforest.accessories.api.slot.SlotPath;
import io.wispforest.accessories.api.slot.SlotReference;
import io.wispforest.accessories.data.SlotTypeLoader;
import io.wispforest.accessories.impl.core.AccessoriesHolderImpl;
import io.wispforest.accessories.networking.AccessoriesNetworking;
import io.wispforest.accessories.networking.server.SyncCosmeticToggle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

/** Items and slots of Accessories for the test. */
public class TestSlots
{
	static final String HEAD = "hat", BACK = "back", RING = "ring", SPECIAL = "special";
	static final boolean COSMETICS = true;
	static final List<String> DRAWN = List.of("[hat0]", "[back0, hat0]", "[hat0]", "[back0, hat0]", "[back0, hat0 cosmetic]");
	static Item CROWN, PACK;
	static final Map<Integer, TreeSet<String>> rendered = new ConcurrentHashMap<>();
	static volatile int actorTicks = 0, playerTicks = 0;

	static Item create(boolean crown, ResourceLocation id)
	{
		Item item = new TestAccessory(id);
		if (crown) { CROWN = item; }
		else { PACK = item; }
		return item;
	}

	static void registerRenderers()
	{
		AccessoriesRendererRegistry.registerRenderer(CROWN, BlockRenderer::new);
		AccessoriesRendererRegistry.registerRenderer(PACK, BlockRenderer::new);
	}

	static Map<String, ItemStack> worn(Player player)
	{
		Map<String, ItemStack> map = new TreeMap<>();
		AccessoriesCapability.get(player).getContainers().forEach((slot, container) ->
		{
			for (int i = 0; i < container.getSize(); i++)
			{
				String hidden = container.shouldRender(i) ? "" : " hidden";
				ItemStack stack = container.getAccessories().getItem(i), cosmetic = container.getCosmeticAccessories().getItem(i);
				if (!stack.isEmpty()) { map.put(slot + i + hidden, stack); }
				if (!cosmetic.isEmpty()) { map.put(slot + i + " cosmetic" + hidden, cosmetic); }
			}
		});
		return map;
	}

	static boolean hasSlot(Player player, String slot)
	{
		return SlotTypeLoader.getSlotType(player.level(), slot) != null;
	}

	static void put(ServerPlayer player, String slot, int index, boolean cosmetic, ItemStack stack)
	{
		var container = AccessoriesCapability.get(player).getContainers().get(slot);
		(cosmetic ? container.getCosmeticAccessories() : container.getAccessories()).setItem(index, stack);
	}

	/** Like clicking the button in the inventory. */
	static void toggleFromClient(String slot, int index)
	{
		AccessoriesNetworking.sendToServer(new SyncCosmeticToggle(null, slot, index));
	}

	/** This version of Accessories crashes if a slot of a player is removed from the data packs, even if it's empty. */
	static void forgetSlot(Player player, String slot)
	{
		try
		{
			Field field = AccessoriesHolderImpl.class.getDeclaredField("slotContainers");
			field.setAccessible(true);
			((Map<?, ?>)field.get(AccessoriesHolderImpl.getHolder(player))).remove(slot);
		}
		catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
	}

	static Map<String, String> dataPack()
	{
		return Map.of("data/accessories/accessories/slot/special.json", "{ \"amount\": 1, \"operation\": \"set\" }",
				"data/accessories/accessories/entity/special.json", "{ \"entities\": [\"minecraft:player\"], \"slots\": [\"special\"] }");
	}

	/** Gives health and two more rings. */
	static class TestAccessory extends AccessoryItem
	{
		TestAccessory(ResourceLocation id) { super(new Item.Properties().stacksTo(1).setId(ResourceKey.create(Registries.ITEM, id))); }

		@Override public void tick(ItemStack stack, SlotReference slot)
		{
			if (slot.entity().level().isClientSide()) { return; }
			if (slot.entity().getClass() == ServerPlayer.class) { playerTicks++; }
			else { actorTicks++; }
		}

		@Override public void getDynamicModifiers(ItemStack stack, SlotReference slot, AccessoryAttributeBuilder builder)
		{
			if (this != CROWN) { return; }
			ResourceLocation id = ResourceLocation.parse("mocap_accessories_test:crown");
			builder.addStackable(Attributes.MAX_HEALTH, id, 4.0, AttributeModifier.Operation.ADD_VALUE);
			builder.addStackable(SlotAttribute.getAttributeHolder(RING), id, 2.0, AttributeModifier.Operation.ADD_VALUE);
		}
	}

	/** Gold on the head, diamond on the back. */
	static class BlockRenderer implements AccessoryRenderer
	{
		@Override public <S extends LivingEntityRenderState> void render(ItemStack stack, SlotPath slot, PoseStack poses, EntityModel<S> model, S state,
				MultiBufferSource buffers, int light, float partialTicks)
		{
			if (!(state instanceof PlayerRenderState player)) { return; }
			boolean cosmetic = slot.slotName().equals(HEAD) && stack.getItem() == PACK;
			rendered.computeIfAbsent(player.id, (id) -> new TreeSet<>()).add(slot.slotName() + slot.index() + (cosmetic ? " cosmetic" : ""));
			draw(stack.getItem() == CROWN, poses, buffers, light);
		}
	}

	static void draw(boolean crown, PoseStack poses, MultiBufferSource buffers, int light)
	{
		poses.pushPose();
		poses.translate(0.0f, crown ? -0.75f : 0.3f, crown ? 0.0f : 0.35f);
		poses.mulPose(Axis.XP.rotationDegrees(180.0f));
		poses.scale(0.8f, 0.8f, 0.8f);
		Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(crown ? Items.GOLD_BLOCK : Items.DIAMOND_BLOCK), ItemDisplayContext.FIXED,
				light, OverlayTexture.NO_OVERLAY, poses, buffers, Minecraft.getInstance().level, 0);
		poses.popPose();
	}
}
