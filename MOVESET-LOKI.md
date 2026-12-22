# 🟢 LOKI — DEUS DAS HISTÓRIAS · MOVESET COMPLETO

> Fila de heróis (após os atuais). Estilo: truques, ilusões, tempo e narrativa.
> Cores: **verde esmeralda + dourado + prata** · HUD: verde translúcido · Frase do Modo Total: *"Toda história precisa de um deus."*

---

## ⚡ PASSIVAS (sempre ativas)
| Poder | Efeito |
|---|---|
| **Graça do Trapaceiro** | Queda reduzida em 60% (cai girando, sem dano até 20 blocos) |
| **Linguagem de Todas as Coisas** | Entende e é entendido por qualquer mob (villagers, piglins...) — flavor de fala |
| **Sorte do Escritor** | 5% de chance de anular dano recebido (aparece runa verde no HUD) |
| **Presença Ilusória** | Ao ficar parado 5s, vira uma estátua (mobs perdem o alvo) |

## 🎮 KIT DE TECLAS
| Tecla | Poder | Custo | Efeito |
|---|---|---|---|
| **G** | Levitação Mística | 0 | Voo lento e elegante (nuvem verde nos pés) |
| **X** | Dardo de Seidr | 6/s | Feixe verde/dourado carregável (raio estilizado) |
| **R** | Exército de Ilusões | 18 | Invoca 3 clones que explodem em verde ao serem tocados |
| **F** | Escudo das Histórias | 8 | Barreira hexagonal com runas girando (protege 6s) |
| **C** | Passo no Tempo | 10 | Dash que deixa 3 "yo" no tempo (afterimages que enganam mobs) |
| **B** | Reescrever o Final | 25 | Pulso que congela inimigos no tempo (stun 5s + dano) |
| **V** | Porta do Nexus | 12 | Teleporte para onde a câmera olha (até 40 blocos, efeito de porta) |
| **H** | Olhos do Escritor | 0 | Vê inimigos e baús através de paredes (contorno verde, 10s) |
| **N** | Múltiplos Yo | 15 | Divide-se em 2 clones jogáveis por 20s (dano repartido) |
| **Z** | Soco Encantado | 12 | Soco carregado que aplica "amaldiçoado" (inimigo erra ataques) |
| **Espaço×2** | **DEUS DAS HISTÓRIAS** (Modo Total) | 50 | 90s: céu vira manuscrito, poderes grátis, clones infinitos, dano ×2 |

## 🎨 VISUAL & EFEITOS
- **Traje:** manto verde com gola dourada, couraça prata, chifres dourados (modelo 3D nos ombros/cabeça)
- **Seidr:** partículas verdes com runas douradas (estilo escrita brilhante)
- **Clones:** translúcidos, brilham quando vão explodir (vira runa "!")
- **Modo Total:** o mundo ganha páginas flutuando, letras douradas no HUD, tom mais sério
- **Teleporte:** porta retangular verde se abrindo (estilo Nexus)

## 🗣️ FRASES (chat/kill)
- *"Eu sou o deus das histórias — e essa é a sua última."*
- *"Você não está jogando contra mim. Está dentro da minha história."*
- *"Trapacear é só escrever por fora."*

## 🔧 IMPLEMENTAÇÃO (quando for a hora)
- Clones = `IllusionEntity` (summons que seguem o jogador, explodem com `FX_GLOW` verde)
- Passo no Tempo = `TeleportAction` + afterimages (FlightTrailFx verde)
- Olhos do Escritor = `MobHighlightRenderer` (contorno verde, tipo Spectator)
- Modo Total = mesma máquina do Sentinela com tema verde/manuscrito
- HUD: barra verde esmeralda, ícones com runas (mesmo sistema `AbilityHud.trigger`)
