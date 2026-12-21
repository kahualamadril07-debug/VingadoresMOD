package com.sentinela.item;

import com.sentinela.incursion.IncursionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class EarthFragmentItem extends Item {
	public EarthFragmentItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient) {
			MinecraftServer server = world.getServer();
			if (server == null) {
				return TypedActionResult.pass(stack);
			}
			if (IncursionManager.isActive()) {
				user.sendMessage(Text.translatable("msg.sentinela.already_active"), true);
				return TypedActionResult.fail(stack);
			}
			IncursionManager.start(server);
			if (!user.isCreative()) {
				stack.decrement(1);
			}
		}
		return TypedActionResult.success(stack, world.isClient);
	}
}
