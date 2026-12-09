# Prison Break 2D

Jogo de fuga em visão superior 2D feito em **Java** com **[FXGL](https://github.com/AlmasB/FXGL)** (JavaFX). Você é um detento que precisa investigar a prisão, reunir três fragmentos e chegar à portaria, sem ser visto pelos guardas.

![Java](https://img.shields.io/badge/Java-25-orange)
![FXGL](https://img.shields.io/badge/FXGL-21.1-blue)
![Maven](https://img.shields.io/badge/build-Maven-red)

## Como jogar

### Objetivo

Concluir todas as missões, em ordem, e chegar à **portaria** para escapar. As missões só avançam enquanto você está dentro do ambiente correspondente; se sair dele, a atividade é pausada.

| # | Missão | Local | Tempo necessário |
|:-:|--------|-------|:----------------:|
| 1 | Uma oportunidade | Oficina | 10 min |
| 2 | Investigar segurança | Segurança | 5 min |
| 3 | Investigar depósito | Depósito | 5 min |
| 4 | Investigar administração | Administração | 5 min |
| 5 | Preparação | Oficina | 20 min |
| 6 | O momento decisivo | Portaria | Basta chegar |

> Os tempos são em **minutos de jogo**. O relógio começa às **07:00** e cada segundo real equivale a **3 minutos** de jogo.

### Fragmentos

A missão **Preparação** só avança se você tiver coletado os **3 fragmentos** espalhados pelo mapa. Basta encostar neles para pegá-los.

| Fragmento | Onde encontrar |
|-----------|----------------|
| Peça metálica | Oficina |
| Bilhete dobrado | Lavanderia |
| Componente eletrônico | Depósito |

O progresso dos fragmentos aparece no painel de missões (`FRAGMENTOS: n/3`).

### Controles

| Tecla | Ação |
|-------|------|
| `W` ou `↑` | Mover para cima |
| `S` ou `↓` | Mover para baixo |
| `A` ou `←` | Mover para a esquerda |
| `D` ou `→` | Mover para a direita |

### Guardas

- Dois guardas patrulham o Bloco A em rotas fixas, cada um com um **cone de visão** amarelo.
- Se o jogador entrar no cone e **não houver parede no caminho**, o guarda passa a persegui-lo.
- Ao alcançar o jogador, ocorre a **captura**: você volta para a cela, **perde todo o progresso** (missões e inventário) e os fragmentos reaparecem no mapa.
- A rotina dos guardas muda conforme o horário:

| Período | Horário | Comportamento |
|---------|---------|---------------|
| Dia | 07:00 às 19:00 | Rota completa e velocidade maior |
| Entardecer | 19:00 às 22:00 | Rota reduzida e velocidade menor |
| Noite | 22:00 às 07:00 | Patrulha curta e bem mais lenta |

### Interface

- **Painel de missões:** lista de missões com estado e tempo acumulado
- **Relógio:** horário atual do jogo
- **Telas finais:** "FUGA CONCLUÍDA!" ao vencer e "VOCÊ FOI CAPTURADO!" (com botão **CONTINUAR**) ao ser pego

## Executando o projeto

### Pré-requisitos

- **JDK 25** (definido em `maven.compiler.release` no `pom.xml`)
- **Maven** 3.x

### Executar

```bash
mvn compile exec:java
```

O Maven baixa o FXGL 21.1 automaticamente. A classe principal configurada é `Main`.

## Estrutura do projeto

```
.
├── pom.xml
└── src/main/java/
    ├── Main.java
    ├── Jogador.java
    ├── NPC.java
    ├── Item.java
    ├── Inventario.java
    ├── Task.java
    ├── SistemaTasks.java
    ├── SistemaRotina.java
    ├── GerenciadorHUD.java
    ├── GerenciadorItens.java
    ├── GerenciadorNPCs.java
    └── environment/
        └── MapaPrisao.java
```

> `MapaPrisao` fica no pacote `environment` e as demais classes no pacote padrão.

### Classes

| Classe | Responsabilidade |
|--------|------------------|
| `Main` | Configura o FXGL, entradas, câmera, movimento do jogador, relógio, progresso das missões, captura e vitória |
| `Jogador` | Visual do personagem (desenhado com formas do JavaFX) |
| `NPC` | Visual, rota, direção, velocidade e estado de perseguição de um guarda |
| `GerenciadorNPCs` | Criação, patrulha, visão, perseguição e rotina dos guardas |
| `MapaPrisao` | Constrói o mapa, os móveis e as paredes usadas nas colisões |
| `Task` | Uma missão: estado, local e tempo acumulado |
| `SistemaTasks` | Lista de missões, ordem de desbloqueio, progresso e reinício |
| `SistemaRotina` | Relógio do jogo e verificação de intervalos de horário |
| `Item` e `Inventario` | Fragmentos coletados, sem permitir duplicatas |
| `GerenciadorItens` | Criação, coleta e reposição dos fragmentos no mapa |
| `GerenciadorHUD` | Painel de missões e painel do horário |

### Detalhes técnicos

- **Mapa:** 1925x1200 px, com a câmera seguindo o jogador em uma janela de 1200x800.
- **Visual:** todos os gráficos (mapa, personagens e itens) são desenhados em código com formas do JavaFX, sem imagens externas.
- **Colisões:** retângulos (AABB) para as paredes, usados pelo jogador e pelos guardas.
- **Estados das missões:** `BLOQUEADA`, `DISPONIVEL`, `EM_ANDAMENTO` e `CONCLUIDA`.
- **Ambientes do mapa:** alojamento com 8 celas, enfermaria, sala dos guardas, segurança, academia, pátio, refeitório, cozinha, oficina, lavanderia, depósito, visitas, portaria e administração.
