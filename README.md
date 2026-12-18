# Cobble Roulette (Cobbleverse 1.7.x / Minecraft 1.21.1 / Fabric)

Aperte **Ç** (tecla configurável) -> abre a roleta. Cooldown de 2 min contado a partir da roletada.
Se o tempo não passou, a tela mostra o contador. O Pokémon vai para a party, ou para o PC se a party estiver cheia.

Config: `config/cobbleroulette.json` (cooldownSeconds, shinyChancePercent [padrão 1.0 = 1%], level [padrão 5], blacklist).

## Como compilar (sem instalar nada)
1. Crie um repositório no GitHub e envie esta pasta.
2. Aba **Actions** > workflow "build" > baixe o artefato `cobbleroulette` (o .jar).

## Como compilar localmente
Java 21 + Gradle 8.11+:  `gradle build`  -> `build/libs/cobbleroulette-1.0.0.jar`

## Instalar
Coloque o .jar em `mods/` do Cobbleverse (cliente e, se for servidor, no servidor também).
