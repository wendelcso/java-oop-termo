# Java OOP TERMO

A desktop implementation of TERMO (Brazilian Portuguese Wordle) written in Java with Swing for the Object-Oriented Programming course (BCC 221).

## 1. Problem Definition

Given a dictionary of normalized five-letter Portuguese words (`TAMANHO_PALAVRA = 5`), the player must identify a randomly selected secret word within six attempts (`NUM_TENTATIVAS_MAX = 6`). After each valid dictionary guess, the engine returns a five-element feedback vector encoding per-position letter state:

- `0` (`FEEDBACK_AUSENTE`): letter does not appear in the remaining unmatched characters of the secret word (gray).
- `1` (`FEEDBACK_POSICAO_ERRADA`): letter appears in the secret word at a different index (yellow).
- `2` (`FEEDBACK_CORRETA`): letter matches the secret word at the same index (green).

The application also supports local multi-user registration, login, and persistent per-user match statistics across sessions.

## 2. Architecture & Directory Layout

```text
java-oop-termo/
├── .gitignore
├── MANIFEST.MF
├── Makefile
├── README.md
├── data/
│   └── palavras.txt
├── docs/
│   └── media/
│       ├── final-statistics.png
│       ├── gameplay-board.png
│       └── login-screen.png
└── src/
    └── termo/
        ├── Main.java
        ├── core/
        │   └── JogoTermo.java
        ├── model/
        │   ├── Estatisticas.java
        │   └── Usuario.java
        ├── persistence/
        │   ├── BancoDePalavras.java
        │   └── GerenciadorUsuarios.java
        └── ui/
            ├── PainelTentativa.java
            ├── TecladoVirtual.java
            ├── TelaCadastro.java
            ├── TelaLogin.java
            └── TelaPrincipal.java
```

### Execution Flow

1. `termo.Main` loads `data/palavras.txt` via `BancoDePalavras.carregarPalavras` (displaying a `JOptionPane` error dialog and exiting with status `1` on `IOException`) and instantiates `GerenciadorUsuarios`.
2. `TelaLogin` renders the authentication window and optionally opens the modal `TelaCadastro` dialog to register new accounts.
3. Upon successful authentication, `TelaLogin` constructs `JogoTermo(palavrasDoJogo, usuarioLogado)`, calls `iniciarNovaPartida()`, and opens `TelaPrincipal`.
4. `TelaPrincipal` accepts input from both the physical keyboard (`KeyListener`) and `TecladoVirtual`, validates length and dictionary membership before calling `JogoTermo.processarTentativa`, updates `PainelTentativa` rows and letter summaries, and persists `Usuario` statistics through `GerenciadorUsuarios`.

> **Note:** `termo.model.Estatisticas` is an earlier single-player statistics class persisting three integer counters to `data/estatisticas.dat`. It was retained in the codebase for reference and is superseded at runtime by per-user tracking in `Usuario` and `GerenciadorUsuarios`.

## 3. Technical Decisions

- **Duplicate-Safe Two-Pass Feedback (`JogoTermo.processarTentativa`):** Exact matches (`FEEDBACK_CORRETA`) are resolved in a first pass that replaces matched characters in temporary `char[]` buffers with sentinels (`'_'` in the secret word, `'#'` in the guess). A second pass assigns `FEEDBACK_POSICAO_ERRADA` only for remaining unmatched occurrences, preventing over-counting repeated letters.
- **Portuguese Normalization (`BancoDePalavras` and `JogoTermo`):** Both dictionary loading and runtime comparisons normalize words to lowercase and fold accented vowels (`á/à/ã/â -> a`, `é/ê -> e`, `í -> i`, `ó/ô/õ -> o`, `ú -> u`) and `ç -> c`.
- **Non-Repeating Session Word Selection:** `JogoTermo` tracks drawn words in `palavrasUtilizadasNaSessao` so words do not repeat within the same session. Once all 1,000 words are exhausted, `iniciarNovaPartida()` clears the session list, returns `true`, and `TelaPrincipal` notifies the player.
- **Monotonic Keyboard & Summary State:** `TelaPrincipal` merges each letter's feedback using `Math.max` inside `estadoDasLetrasDigitadas` (`0 < 1 < 2`) so confirmed greens are never downgraded to yellow or gray, updates `TecladoVirtual.atualizarCoresTeclas`, and renders alphabetically sorted present/absent letter lists via `TreeSet`.
- **Java Object Serialization:** `GerenciadorUsuarios` stores `Map<String, Usuario>` keyed by `username.toLowerCase()` in `data/usuarios.dat` using `ObjectOutputStream` / `ObjectInputStream`, with `serialVersionUID = 1L` on `Usuario`.

## 4. Prerequisites & Environment Variables

- **Java Development Kit (JDK) 22 or newer:** Required because `TecladoVirtual.java` uses unnamed lambda parameters (`_ ->`, finalized in Java 22 / JEP 456). Compilation and packaging were verified with JDK 24.0.2.
- **Desktop GUI Environment:** A graphical display server (Windows desktop, macOS, or X11/Wayland) is required to run the Swing/AWT interface.
- **GNU Make (optional):** Needed only if using the `Makefile` targets on POSIX shells, WSL, or Git Bash.
- **Environment Variables:** None are used or required by this application.

## 5. Installation, Build & Run Commands

### Clone the Repository

```bash
git clone https://github.com/wendelcso/java-oop-termo.git
cd java-oop-termo
```

### Build and Run Directly with JDK Tools (Cross-Platform)

Compile all sources into `build/`, package `bin/termo.jar` with `MANIFEST.MF`, and run from the repository root so relative paths (`data/palavras.txt` and `data/usuarios.dat`) resolve correctly:

```bash
mkdir -p build bin
javac -encoding UTF-8 -d build src/termo/Main.java src/termo/core/JogoTermo.java src/termo/model/Usuario.java src/termo/model/Estatisticas.java src/termo/persistence/BancoDePalavras.java src/termo/persistence/GerenciadorUsuarios.java src/termo/ui/PainelTentativa.java src/termo/ui/TecladoVirtual.java src/termo/ui/TelaCadastro.java src/termo/ui/TelaLogin.java src/termo/ui/TelaPrincipal.java
jar cfm bin/termo.jar MANIFEST.MF -C build .
java -jar bin/termo.jar
```

On Windows PowerShell:

```powershell
New-Item -ItemType Directory -Force build, bin | Out-Null
javac -encoding UTF-8 -d build src/termo/Main.java src/termo/core/JogoTermo.java src/termo/model/Usuario.java src/termo/model/Estatisticas.java src/termo/persistence/BancoDePalavras.java src/termo/persistence/GerenciadorUsuarios.java src/termo/ui/PainelTentativa.java src/termo/ui/TecladoVirtual.java src/termo/ui/TelaCadastro.java src/termo/ui/TelaLogin.java src/termo/ui/TelaPrincipal.java
jar cfm bin/termo.jar MANIFEST.MF -C build .
java -jar bin/termo.jar
```

### Build Targets via `Makefile` (POSIX / Git Bash / WSL)

- `make` or `make bjar`: compiles `.class` files into `build/` and packages `bin/termo.jar`.
- `make bclasses`: compiles `.class` files into `build/` only.
- `make run`: executes `java -jar ./bin/termo.jar`, or exits with code `1` if `./bin/termo.jar` has not been built.
- `make clean`: removes `./build` and all files under `./bin/`.

### Dictionary Input Format & Runtime Output

- `data/palavras.txt` contains 1,003 lines (1,000 unique five-letter Portuguese words and 3 blank lines). Lines whose trimmed length is not `5` are skipped with a warning printed to `stderr`.
- At runtime, user accounts and statistics (`totalDeJogos`, `partidasGanhas`, `partidasPerdidas`, `sequenciaVitoriasAtual`, `melhorSequenciaVitorias`) are serialized to `data/usuarios.dat` (gitignored).

## 6. Screenshots & Media

### Gameplay Board & Virtual Keyboard

<p align="center">
  <img src="docs/media/gameplay-board.png" alt="Gameplay Board" width="360" />
</p>

<table>
  <tr>
    <th align="center">Login &amp; Registration</th>
    <th align="center">End-of-Session Statistics</th>
  </tr>
  <tr>
    <td align="center" valign="middle">
      <img src="docs/media/login-screen.png" alt="Login Screen" width="360" />
    </td>
    <td align="center" valign="middle">
      <img src="docs/media/final-statistics.png" alt="Final Statistics" width="240" />
    </td>
  </tr>
</table>

## 7. Limitations & Next Steps

- **Plaintext Credential Storage:** `Usuario` stores `senha` as a plaintext `String` serialized via Java object serialization in `data/usuarios.dat`. Replace with salted password hashing (e.g., PBKDF2 or BCrypt) and a structured storage format such as JSON or SQLite.
- **Linear Dictionary Lookup:** `TelaPrincipal` validates guesses using `List.contains` ($O(n)$) against `palavrasDisponiveis`. Indexing normalized words in a `Set<String>` reduces lookup to $O(1)$.
- **Console Debug Output:** `JogoTermo.selecionarNovaPalavraSecreta` prints the secret word to `stdout` (`DEBUG: Palavra Secreta (apenas para teste): ...`), which should be gated behind a debug flag or removed.
- **Swing EDT Dispatch:** `termo.Main` initializes `TelaLogin` directly on the main thread rather than wrapping UI creation in `SwingUtilities.invokeLater`.
- **Code Duplication & Legacy Symbols:** `normalizarPalavra` is duplicated between `BancoDePalavras` and `JogoTermo`, `TecladoVirtual.atualizarCoresDasTeclas` is an unused overload alongside `atualizarCoresTeclas`, and `Estatisticas` is no longer wired into the active flow.
- **Automated Testing:** There is currently no JUnit test suite covering edge cases such as duplicate-letter feedback, session dictionary exhaustion, or serialization error handling.
