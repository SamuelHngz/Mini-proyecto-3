<div align="center">

# ⚡🔥 Pokémon TCG Univalle 💧🔮 

### Simulación con interfaz gráfica (Java Swing) del *Pokémon TCG Pocket* — expansión **Genetic Apex**

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Interfaz](https://img.shields.io/badge/Interfaz-Java%20Swing-blue)
![Curso](https://img.shields.io/badge/Curso-Programaci%C3%B3n%20Orientada%20a%20Eventos-green)

*Mini Proyecto 2 — Programación Orientada a Eventos · Universidad del Valle (Tuluá)*

</div>

---

## 📖 Descripción

**Pokémon TCG Univalle** es un juego de cartas para dos jugadores (en el mismo computador, por turnos) que se maneja completamente con una interfaz gráfica hecha a mano con **Java Swing**. Modela las mecánicas esenciales de la primera expansión de *Pokémon TCG Pocket*, **Genetic Apex**: elegir un mazo, robar cartas, adjuntar energía, jugar cartas de entrenador, mantener un banco de Pokémon, retirar, **evolucionar** y atacar.

El proyecto está construido con **Java 21 estándar** (sin librerías externas). La partida avanza según las acciones que el jugador elige en cada turno con botones, clics sobre las cartas de su mano y diálogos de selección. Las reglas viven en el modelo (`modelo`), que no depende de Swing; la vista (`vista`) solo muestra el estado y llama al modelo.

<div align="center">

![Tablero de juego](docs/tablero.png)

</div>

---

## 👥 Integrantes

| Integrante | Código |
|---|---|
| Juan José Palma | 2569091 |
| Sara Sofía Arcila | 2569267 |
| Samuel Zamora | 2569223 |
| Johan Henao | 2569195 |

---

## 🚀 Instrucciones de ejecución

### Requisitos

- **JDK 21** o superior (`java -version` y `javac -version` deben mostrar 21+).
- Un entorno con pantalla (el juego abre ventanas Swing).

### 1. Clonar el repositorio

```bash
git clone https://github.com/<usuario>/<repositorio>.git
cd <repositorio>
```

### 2. Compilar

**Linux / macOS**

```bash
javac -encoding UTF-8 -d bin $(find src -name "*.java")
```

**Windows (PowerShell)**

```powershell
javac -encoding UTF-8 -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
```

### 3. Ejecutar

Las imágenes de las cartas están en `src/Imagenes`, por eso `src` también va en el classpath.

**Linux / macOS**

```bash
java -cp bin:src modelo.App
```

**Windows (PowerShell)**

```powershell
java -cp "bin;src" modelo.App
```

> 💡 **Con VS Code:** abre la carpeta del proyecto con el *Extension Pack for Java* y ejecuta `App.java` (el código fuente está en `src` y la salida compilada en `bin`).

---

## 🎮 Cómo se juega

1. En la ventana de inicio, cada jugador ingresa su **nombre** y elige uno de los **3 mazos predefinidos**; si falta un nombre se muestra un mensaje y no se inicia la partida.
2. Se reparte una mano inicial de **5 cartas**. Si no hay ningún Pokémon básico, se hace **mulligan** (se devuelve la mano al mazo y se reparte de nuevo).
3. Cada jugador coloca un **Pokémon activo** y, opcionalmente, hasta **2 Pokémon en el banco**.
4. En su turno, el jugador activo puede:

| Botón | Acción | Descripción |
|:-:|---|---|
| **Adjuntar energía** | Adjuntar energía de zona | Adjunta la energía del turno a un Pokémon propio (activo o banco). |
| **Jugar entrenador** | Jugar carta de entrenador | Selecciona la carta en tu mano; objetos ilimitados, soportes máximo 1 por turno. |
| **Poner en banco** | Colocar Pokémon básico | Selecciona un Pokémon básico de tu mano; va al activo si no hay uno, o al banco si hay espacio. |
| **Retirar activo** | Retirar Pokémon activo | Pagando el costo de retirada en energías descartadas. |
| **Evolucionar** | Evolucionar Pokémon | Selecciona la carta de evolución en tu mano y elige el Pokémon a evolucionar. |
| **Atacar** | Atacar | Una sola vez por turno. |
| **Pasar turno** | Pasar turno | Cede el turno; aparece una pantalla de transición ("Continuar") para no mostrar la mano del otro jugador. |

Las acciones que no se pueden realizar muestran un mensaje que explica el motivo (por ejemplo, *"No puedes evolucionar en tu primer turno"*). La mano del jugador actual se ve siempre en la parte inferior y el registro de eventos narra lo que pasa.

### 🌱 Evolución

| Carta | Etapa | Evoluciona de | Tipo | PS | Retirada | Ataque |
|---|:-:|---|:-:|:-:|:-:|---|
| Raichu | Fase 1 | Pikachu | ⚡ Eléctrico | 100 | 1 | Trueno (2⚡) — 60 |
| Charmeleon | Fase 1 | Charmander | 🔥 Fuego | 90 | 2 | Garra Ígnea (2🔥) — 50 |
| Charizard | Fase 2 | Charmeleon | 🔥 Fuego | 150 | 2 | Giro Fuego (4🔥) — 120 |
| Wartortle | Fase 1 | Squirtle | 💧 Agua | 80 | 1 | Salpicadura (2💧) — 40 |
| Blastoise | Fase 2 | Wartortle | 💧 Agua | 150 | 3 | Hidrobomba (3💧) — 100 |
| Wigglytuff | Fase 1 | Jigglypuff | ☆ Incoloro | 110 | 2 | Bofetón (2☆) — 50 |
| Gyarados | Fase 1 | Magikarp | 💧 Agua | 150 | 4 | Hiperrayo (4💧) — 100 |

- Una Fase 1 se coloca sobre su básico y una Fase 2 solo sobre su Fase 1.
- Nadie puede evolucionar en su primer turno, ni evolucionar un Pokémon que entró en juego ese mismo turno, ni evolucionar dos veces al mismo Pokémon en un turno.
- Al evolucionar se conservan las energías y el daño recibido: los PS actuales son los PS de la evolución menos el daño (Charmander con 20/60 pasa a Charmeleon con 50/90).

### 🏆 Condiciones de victoria

- Acumular **3 puntos de premio** (1 por Pokémon derrotado, **2** si es Pokémon-ex).
- Que el rival **no pueda robar** carta al inicio de su turno (mazo vacío).
- Que el rival **se quede sin Pokémon** en juego (ni activo ni banco).

### ⚔️ Debilidades (+20 de daño)

| Atacante | Defensor débil |
|:-:|:-:|
| Fuego 🔥 | Agua 💧 |
| Agua 💧 | Fuego 🔥 |
| Eléctrico ⚡ | Agua 💧 |
| Psíquico 🔮 | Incoloro ☆ |

---

## 🃏 Cartas implementadas

### Pokémon

| Pokémon | Tipo | PS | Ataque 1 | Ataque 2 |
|---|:-:|:-:|---|---|
| Pikachu | ⚡ Eléctrico | 60 | Mordisco (1⚡) — 20 | — |
| Charmander | 🔥 Fuego | 60 | Ascuas (1🔥) — 30 | — |
| Squirtle | 💧 Agua | 60 | Placaje (1💧) — 20 | — |
| Jigglypuff | ☆ Incoloro | 70 | Golpe (1☆) — 20 | — |
| Magikarp | 💧 Agua | 30 | Chapoteo (1💧) — 10 | — |
| Snorlax | ☆ Incoloro | 150 | Golpe Cuerpo (3☆) — 100 | — |
| **Mewtwo ex** | 🔮 Psíquico | 150 | Ataque Psíquico (2🔮) — 50 | Psicorrayo (3🔮) — 150 |
| **Zapdos ex** | ⚡ Eléctrico | 130 | Picotazo (1☆) — 30 | Tormenta Eléctrica (3⚡) — 100 |
| **Moltres ex** | 🔥 Fuego | 130 | Aleteo (1☆) — 30 | Danza Infernal (3🔥) — 70 |
| **Articuno ex** | 💧 Agua | 130 | Viento Helado (1💧) — 30 | Ventisca (3💧) — 100 |

### Entrenadores

| Carta | Tipo | Efecto |
|---|:-:|---|
| Investigación del Profesor | Soporte | Descarta tu mano y roba 2 cartas del mazo. |
| Poción | Objeto | Cura 20 PS al Pokémon activo propio. |
| Poké Ball | Objeto | Busca en tu mazo 1 Pokémon básico y ponlo en tu mano. |
| Turbo Velocidad | Objeto | Reduce en 1 el costo de retirada del Pokémon activo este turno. |
| Misty | Soporte | Adjunta hasta 3 energías 💧 a uno de tus Pokémon de Agua. |

---

## 🗂️ Mazos predefinidos

Cada mazo tiene **20 cartas**, con **máximo 2 copias** de cada una y **12 Pokémon básicos**.

| Mazo | Pokémon | Entrenadores |
|:-:|---|---|
| **1** | Articuno ex, Squirtle, Magikarp, Jigglypuff, Snorlax, Mewtwo ex | Misty, Poké Ball, Inv. del Profesor, Turbo Velocidad |
| **2** | Moltres ex, Charmander, Pikachu, Squirtle, Zapdos ex, Snorlax | Poción, Poké Ball, Inv. del Profesor, Turbo Velocidad |
| **3** | Zapdos ex (1), Mewtwo ex (1), Pikachu, Charmander, Magikarp, Jigglypuff, Snorlax | Poción, Poké Ball, Inv. del Profesor, Turbo Velocidad |

---

## 🧱 Estructura del código

```text
src
├── modelo                       → modelo (no importa javax.swing ni java.awt)
│   ├── App.java                 → punto de entrada (main): abre la ventana de inicio
│   ├── Juego.java               → reglas y estado de la partida (turnos, energía, banco, retirada,
│   │                              evolución, entrenadores, ataque, victoria)
│   ├── Resultado.java           → resultado de una acción (éxito + mensaje para la vista)
│   ├── Jugador.java             → mazo, mano, banco, Pokémon activo, energía y puntos
│   ├── CreadorMazosPDefecto.java→ fábrica de los 3 mazos predefinidos
│   ├── Carta.java               → clase abstracta base de toda carta
│   ├── TipoCarta.java           → enum: POKEMON, ENTRENADOR
│   ├── TipoElementos.java       → enum: FUEGO, AGUA, ELECTRICO, PSIQUICO, INCOLORO
│   ├── pokemones/
│   │   ├── Pokemon.java         → clase abstracta (PS, tipo, energía, ataques, retirada)
│   │   ├── Pikachu, Charmander, Squirtle, Jigglypuff, Magikarp, Snorlax,
│   │   │   Mewtwo, Zapdos, Moltres, Articuno
│   │   └── Evo/                 → PokemonEvo (abstracta) → Fase1 / Fase2 → Raichu, Charmeleon,
│   │                              Charizard, Wartortle, Blastoise, Wigglytuff, Gyarados
│   └── CartasEntrenador/
│       ├── CartaEntrenador.java → clase abstracta (soporte/objeto, ActivarCarta)
│       └── InvestProfe, Pocion, Pokebola, TurboVelocidad, Misty
├── vista                        → interfaz gráfica (Swing escrito a mano)
│   ├── VentanaInicioPokemon.java→ nombres, selección de mazo e inicio de la partida
│   ├── VentanaJuego.java        → tablero: muestra el estado y delega las acciones en Juego
│   └── PanelConFondo.java       → panel con imagen de fondo
└── Imagenes                     → imágenes de las cartas y fondos
```

```text
              Carta  (abstracta)
             /                 \
     Pokemon (abstracta)    CartaEntrenador (abstracta)
       │                          │
  Pokémon básicos           5 entrenadores concretos
  PokemonEvo → Fase1 / Fase2
```

Algunos puntos donde se usa POO:

- **Herencia:** `Carta` → `Pokemon` / `CartaEntrenador` → cartas concretas.
- **Polimorfismo:** cada entrenador sobrescribe `ActivarCarta()` y cada etapa de evolución define `puedeEvolucionarSobre()` (Fase 1 sobre un básico, Fase 2 sobre una Fase 1).
- **Encapsulamiento:** atributos privados o protegidos con getters y setters, por ejemplo en `Jugador` y `Pokemon`.
- **Separación modelo–vista:** `Juego` valida y ejecuta cada acción y devuelve un `Resultado`; `VentanaJuego` solo pregunta al usuario, llama al modelo y muestra el resultado.

---

## 🌿 Flujo de trabajo en GitHub

- La entrega final se encuentra en la rama **`main`**.
- Tuvimos ciertas complicaciones con los **Pull Request**.
- Se usan commits pequeños y descriptivos.

---

<div align="center">

Hecho con ☕ y Java por el equipo de **Pokémon TCG Univalle**

</div>
