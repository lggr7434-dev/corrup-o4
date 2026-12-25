package com.corrupcao;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Arquivo Infectado (inicia a campanha) e Restaurador (encerra). */
public class ItemCampanha extends Item {
	private final boolean inicia;

	public ItemCampanha(Item.Properties properties, boolean inicia) {
		super(properties);
		this.inicia = inicia;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player instanceof ServerPlayer && level.getServer() != null) {
			if (inicia == Campanha.ativa()) return InteractionResult.FAIL;
			if (inicia) Campanha.iniciar(level.getServer(), player.blockPosition());
			else Campanha.parar(level.getServer());
			player.getItemInHand(hand).consume(1, player);
		}
		return InteractionResult.SUCCESS;
	}
}
