package com.sentinela.template;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Registro dos heróis do menu de seleção (as "abas" escolhidas ao criar o mapa).
 *
 * Os 10 heróis vêm do PLANO-PROJETO.md (regras 6 e 7): 6 de ROTA com final
 * próprio na Incursão e 4 de APOIO. Poderes NÃO estão implementados ainda —
 * isto é só a identidade de cada aba. Os ícones dos capacetes são placeholder
 * até o usuário enviar os definitivos.
 */
public final class HeroRegistry {
	private HeroRegistry() {}

	private static final Map<String, TemplateHero> HEROES;

	static {
		Map<String, TemplateHero> map = new LinkedHashMap<>();
		// id, chave do nome, é de rota?, cobre o rosto?
		map.put("sentinela", new TemplateHero("sentinela", "hero.sentinela.sentinela", true, false));
		map.put("homem_de_ferro", new TemplateHero("homem_de_ferro", "hero.sentinela.homem_de_ferro", false, true));
		HEROES = Collections.unmodifiableMap(map);
	}

	/** Todos os heróis, na ordem das abas do menu. */
	public static Map<String, TemplateHero> all() {
		return HEROES;
	}

	/** Verifica se um id de herói existe. Ids desconhecidos são sempre rejeitados. */
	public static boolean isRegistered(String id) {
		return HEROES.containsKey(id);
	}

	/** Devolve o herói pelo id, ou null se não existir. */
	public static TemplateHero get(String id) {
		return HEROES.get(id);
	}

	/** Id do item capacete do herói: "helmet_" + id (registrado em ModItems). */
	public static String helmetItemId(String id) {
		return "helmet_" + id;
	}
}
