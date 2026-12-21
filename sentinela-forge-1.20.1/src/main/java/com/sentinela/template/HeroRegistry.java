package com.sentinela.template;

import java.util.Collections;
import java.util.Map;

/**
 * TODO TEMPLATE: registro de heróis do futuro sistema de capacetes.
 *
 * REGISTRO PROPOSITALMENTE VAZIO — nenhum herói está cadastrado.
 * No futuro, heróis reais seriam registrados aqui. NÃO cadastrar ninguém agora
 * e NÃO usar nomes de personagens reais como exemplo.
 */
public final class HeroRegistry {
	private HeroRegistry() {}

	// TODO TEMPLATE: o mapa começa vazio; heróis futuros serão adicionados aqui.
	private static final Map<String, TemplateHero> HEROES = Collections.emptyMap();

	public static Map<String, TemplateHero> all() {
		return HEROES;
	}

	/** Verifica se um id de herói existe. Como o registro está vazio, sempre retorna false hoje. */
	public static boolean isRegistered(String id) {
		return HEROES.containsKey(id);
	}
}
