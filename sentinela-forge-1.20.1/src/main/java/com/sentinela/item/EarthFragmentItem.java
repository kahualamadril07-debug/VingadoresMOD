package com.sentinela.item;

import com.sentinela.incursion.IncursionManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EarthFragmentItem extends Item {
	public EarthFragmentItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide) {
			MinecraftServer server = level.getServer();
			if (server == null) {
				return InteractionResultHolder.pass(stack);
			}
			if (IncursionManager.isActive()) {
				player.displayClientMessage(Component.translatable("msg.sentinela.already_active"), true);
				return InteractionResultHolder.fail(stack);
			}
			IncursionManager.start(server);
			if (!player.getAbilities().instabuild) {
				stack.shrink(1);
			}
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}
}
