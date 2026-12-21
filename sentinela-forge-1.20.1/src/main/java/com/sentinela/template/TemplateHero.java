package com.sentinela.template;

/**
 * Definição de um herói do menu de seleção (abas escolhidas ao criar o mapa).
 *
 * IMPORTANTE: isto é só a IDENTIDADE do herói (nome, categoria, rosto).
 * Nenhum poder, moveset, atributo ou traje está implementado — os poderes
 * chegam um herói por vez, sempre com plano aprovado antes (PLANO-PROJETO.md).
 */
public class TemplateHero {
	private final String id;
	private final String nameKey;
	private final boolean route;
	private final boolean coversFace;

	/**
	 * @param id         id curto (ex.: "sentinela")
	 * @param nameKey    chave de tradução do nome (ex.: "hero.sentinela.sentinela")
	 * @param route      true = herói de ROTA (final próprio na Incursão); false = APOIO
	 * @param coversFace true = máscara/capacete cobre o rosto; false = rosto do jogador aparece
	 */
	public TemplateHero(String id, String nameKey, boolean route, boolean coversFace) {
		this.id = id;
		this.nameKey = nameKey;
		this.route = route;
		this.coversFace = coversFace;
	}

	public String id() {
		return id;
	}

	public String nameKey() {
		return nameKey;
	}

	public boolean isRoute() {
		return route;
	}

	public boolean coversFace() {
		return coversFace;
	}
}
