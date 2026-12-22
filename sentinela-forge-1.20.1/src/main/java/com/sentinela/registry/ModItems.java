package com.sentinela.registry;

import com.sentinela.SentinelaMod;
import com.sentinela.item.EarthFragmentItem;
import com.sentinela.template.HeroRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
	private ModItems() {}

	public static final DeferredRegister<Item> ITEMS =
			DeferredRegister.create(ForgeRegistries.ITEMS, SentinelaMod.MOD_ID);

	/** Lista dos capacetes de herói, na ordem do registro (para limpar/entregar). */
	private static final java.util.List<RegistryObject<Item>> HERO_HELMETS = new java.util.ArrayList<>();

	/** Registra um capacete-herói "helmet_<id>" (identidade visual, sem poderes). */
	private static RegistryObject<Item> registerHeroHelmet(String id) {
		RegistryObject<Item> reg = ITEMS.register(HeroRegistry.helmetItemId(id),
				() -> new com.sentinela.template.TemplateHelmetItem(new Item.Properties(), id));
		HERO_HELMETS.add(reg);
		return reg;
	}

	/** Devolve o capacete do herói pelo id, ou null se o herói não existir. */
	public static Item heroHelmet(String id) {
		for (RegistryObject<Item> reg : HERO_HELMETS) {
			com.sentinela.template.TemplateHelmetItem item = (com.sentinela.template.TemplateHelmetItem) reg.get();
			if (id.equals(item.heroId())) {
				return item;
			}
		}
		return null;
	}

	/** Todos os capacetes de herói (usado na aba criativa e para limpar o inventário). */
	public static java.util.List<Item> heroHelmets() {
		return HERO_HELMETS.stream().map(RegistryObject::get).toList();
	}

	/** Usar este item inicia a incursao (alternativa ao comando /incursao start). */
	public static final RegistryObject<Item> EARTH_FRAGMENT = ITEMS.register("earth_fragment",
			() -> new EarthFragmentItem(new Item.Properties()
					.stacksTo(1)
					.rarity(Rarity.EPIC)));

	// TODO TEMPLATE: capacete placeholder de TESTE (sem poderes/atributos).
	// NAO e um herói; obter apenas por /give ou aba criativa de teste.
	public static final RegistryObject<Item> TEMPLATE_HELMET = ITEMS.register("template_helmet",
			() -> new com.sentinela.template.TemplateHelmetItem(new Item.Properties()));

	/** Pistolas do Deadpool (modelo 3D nas mãos; entregues com o capacete dele). */
	public static final RegistryObject<Item> PISTOLA = ITEMS.register("pistola",
			() -> new Item(new Item.Properties().stacksTo(2)));

	public static final RegistryObject<Item> KATANAS = ITEMS.register("katana",
			() -> new net.minecraft.world.item.SwordItem(net.minecraft.world.item.Tiers.IRON, 4, -2.4f,
					new Item.Properties().stacksTo(2)));

	// Capacetes dos 10 herois do menu (PLANO-PROJETO.md). Identidade visual SEM
	// poderes ainda; icones placeholder ate o usuario enviar os definitivos.
	public static final RegistryObject<Item> HELMET_SENTINELA = registerHeroHelmet("sentinela");
	public static final RegistryObject<Item> HELMET_REED = registerHeroHelmet("reed");
	public static final RegistryObject<Item> HELMET_LOKI = registerHeroHelmet("loki");
	public static final RegistryObject<Item> HELMET_ESTRANHO = registerHeroHelmet("estranho");
	public static final RegistryObject<Item> HELMET_FERRO = registerHeroHelmet("ferro");
	public static final RegistryObject<Item> HELMET_DESTINO = registerHeroHelmet("destino");
	public static final RegistryObject<Item> HELMET_CAPITAO = registerHeroHelmet("capitao");
	public static final RegistryObject<Item> HELMET_HULK = registerHeroHelmet("hulk");
	public static final RegistryObject<Item> HELMET_PANTERA = registerHeroHelmet("pantera");
	public static final RegistryObject<Item> HELMET_DEADPOOL = registerHeroHelmet("deadpool");
}
