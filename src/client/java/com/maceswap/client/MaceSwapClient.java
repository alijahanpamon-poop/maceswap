package com.maceswap.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

/**
 * Mace Swap: when you attack another player and there is a mace in your hotbar,
 * the mace is selected for that hit. Afterwards your previous slot is restored.
 */
public class MaceSwapClient implements ClientModInitializer {
	// ---- Settings (edit and rebuild) ----

	/** Only swap while falling far enough for a smash attack (fall distance > 1.5). */
	private static final boolean ONLY_WHEN_FALLING = true;
	/** Go back to the slot you were on after the hit. */
	private static final boolean SWAP_BACK = true;

	// ---- State ----

	private static boolean enabled = true;
	private static int previousSlot = -1;
	private static int maceSlot = -1;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("maceswap", "main"));
		KeyMapping toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.maceswap.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_M, category));

		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			// Only react to the local player; the integrated server fires this event too.
			if (!enabled || !(player instanceof LocalPlayer local)) return InteractionResult.PASS;
			if (!(entity instanceof Player target) || target == player || target.isSpectator()) return InteractionResult.PASS;
			if (local.isSpectator()) return InteractionResult.PASS;
			if (ONLY_WHEN_FALLING && local.fallDistance <= 1.5) return InteractionResult.PASS;

			Inventory inventory = local.getInventory();
			int current = inventory.getSelectedSlot();
			if (inventory.getItem(current).is(Items.MACE)) return InteractionResult.PASS;

			int slot = findMaceInHotbar(inventory);
			if (slot < 0) return InteractionResult.PASS;

			inventory.setSelectedSlot(slot);
			// This event fires after vanilla already synced the held slot, so tell the
			// server about the swap ourselves; it is sent before the attack packet.
			Minecraft mc = Minecraft.getInstance();
			if (mc.getConnection() != null) {
				mc.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
			}

			if (SWAP_BACK) {
				previousSlot = current;
				maceSlot = slot;
			}
			return InteractionResult.PASS; // let the normal attack continue
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			LocalPlayer player = client.player;
			if (player == null) {
				previousSlot = -1;
				return;
			}

			while (toggleKey.consumeClick()) {
				enabled = !enabled;
				player.sendSystemMessage(Component.literal("Mace Swap: " + (enabled ? "ON" : "OFF")));
			}

			// Restore the old slot the tick after the hit (attack packet is already sent).
			if (previousSlot >= 0) {
				Inventory inventory = player.getInventory();
				// Only restore if the player has not changed slot manually in the meantime.
				if (inventory.getSelectedSlot() == maceSlot) {
					inventory.setSelectedSlot(previousSlot);
				}
				// The game does not know about our manual slot packet, so it would not
				// re-send the slot when we return to the old one. Tell the server the final
				// slot ourselves, otherwise the server keeps the mace selected and items
				// like wind charges stop working.
				if (client.getConnection() != null) {
					client.getConnection().send(new ServerboundSetCarriedItemPacket(inventory.getSelectedSlot()));
				}
				previousSlot = -1;
				maceSlot = -1;
			}
		});
	}

	private static int findMaceInHotbar(Inventory inventory) {
		for (int i = 0; i < 9; i++) {
			if (inventory.getItem(i).is(Items.MACE)) return i;
		}
		return -1;
	}
}
package com.maceswap.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

/**
 * Mace Swap: when you attack another player and there is a mace in your hotbar,
 * the mace is selected for that hit. Afterwards your previous slot is restored.
 */
public class MaceSwapClient implements ClientModInitializer {
	// ---- Settings (edit and rebuild) ----

	/** Only swap while falling far enough for a smash attack (fall distance > 1.5). */
	private static final boolean ONLY_WHEN_FALLING = true;
	/** Go back to the slot you were on after the hit. */
	private static final boolean SWAP_BACK = true;

	// ---- State ----

	private static boolean enabled = true;
	private static int previousSlot = -1;
	private static int maceSlot = -1;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("maceswap", "main"));
		KeyMapping toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.maceswap.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_M, category));

		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			// Only react to the local player; the integrated server fires this event too.
			if (!enabled || !(player instanceof LocalPlayer local)) return InteractionResult.PASS;
			if (!(entity instanceof Player target) || target == player || target.isSpectator()) return InteractionResult.PASS;
			if (local.isSpectator()) return InteractionResult.PASS;
			if (ONLY_WHEN_FALLING && local.fallDistance <= 1.5) return InteractionResult.PASS;

			Inventory inventory = local.getInventory();
			int current = inventory.getSelectedSlot();
			if (inventory.getItem(current).is(Items.MACE)) return InteractionResult.PASS;

			int slot = findMaceInHotbar(inventory);
			if (slot < 0) return InteractionResult.PASS;

			inventory.setSelectedSlot(slot);
			// This event fires after vanilla already synced the held slot, so tell the
			// server about the swap ourselves; it is sent before the attack packet.
			Minecraft mc = Minecraft.getInstance();
			if (mc.getConnection() != null) {
				mc.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
			}

			if (SWAP_BACK) {
				previousSlot = current;
				maceSlot = slot;
			}
			return InteractionResult.PASS; // let the normal attack continue
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			LocalPlayer player = client.player;
			if (player == null) {
				previousSlot = -1;
				return;
			}

			while (toggleKey.consumeClick()) {
				enabled = !enabled;
				player.sendSystemMessage(Component.literal("Mace Swap: " + (enabled ? "ON" : "OFF")));
			}

			// Restore the old slot the tick after the hit (attack packet is already sent).
			if (previousSlot >= 0) {
				Inventory inventory = player.getInventory();
				// Only restore if the player has not changed slot manually in the meantime.
				if (inventory.getSelectedSlot() == maceSlot) {
					inventory.setSelectedSlot(previousSlot);
				}
				previousSlot = -1;
				maceSlot = -1;
			}
		});
	}

	private static int findMaceInHotbar(Inventory inventory) {
		for (int i = 0; i < 9; i++) {
			if (inventory.getItem(i).is(Items.MACE)) return i;
		}
		return -1;
	}
}
