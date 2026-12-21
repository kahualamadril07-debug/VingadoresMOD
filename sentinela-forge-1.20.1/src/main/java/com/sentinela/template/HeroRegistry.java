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
		map.put("reed", new TemplateHero("reed", "hero.sentinela.reed", true, false));
		map.put("loki", new TemplateHero("loki", "hero.sentinela.loki", true, false));
		map.put("estranho", new TemplateHero("estranho", "hero.sentinela.estranho", true, false));
		map.put("ferro", new TemplateHero("ferro", "hero.sentinela.ferro", true, true));
		map.put("destino", new TemplateHero("destino", "hero.sentinela.destino", true, true));
		map.put("capitao", new TemplateHero("capitao", "hero.sentinela.capitao", false, false));
		map.put("hulk", new TemplateHero("hulk", "hero.sentinela.hulk", false, false));
		map.put("pantera", new TemplateHero("pantera", "hero.sentinela.pantera", false, true));
		map.put("deadpool", new TemplateHero("deadpool", "hero.sentinela.deadpool", false, true));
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
