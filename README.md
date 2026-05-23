# Cyber Bowl — Operator Console (JavaFX)

Tradução pra JavaFX do protótipo HTML do Cyber Bowl. Mesma identidade visual
(dark + neon vermelho/azul), mesmas 6 telas principais, mesma vibe arcade.

## Tecnologia

- Java 17+
- JavaFX 21 (controles + FXML + graphics)
- Maven
- Nenhuma dependência extra além do JavaFX

## Estrutura

```
javafx/
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/cyberbowl/
    │   ├── App.java                     ← entrypoint da aplicação
    │   ├── model/                       ← Lane, QueueEntry, Reservation, DataStore
    │   └── view/                        ← uma classe por tela / componente
    │       ├── LoginView.java
    │       ├── MainView.java            ← shell (sidebar + topbar + content)
    │       ├── DashboardView.java
    │       ├── QueueView.java
    │       ├── ReservationsView.java
    │       ├── CheckoutView.java
    │       ├── Wordmark.java            ← logo CYBER BOWL
    │       ├── LaneArt.java             ← Canvas com top-down da pista
    │       └── UI.java                  ← helpers (cards, dots, KPIs, badges)
    └── resources/com/cyberbowl/
        └── styles/app.css               ← design tokens + 3 temas
```

## Como rodar

### Opção 1 — Maven (mais fácil)

```bash
cd javafx
mvn clean javafx:run
```

O plugin baixa as dependências do JavaFX e roda. Não precisa instalar nada.

### Opção 2 — IDE (IntelliJ / Eclipse)

1. Abrir a pasta `javafx/` como projeto Maven.
2. Esperar baixar dependências.
3. Run → `com.cyberbowl.App` com JVM args:
   ```
   --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml
   ```
   (não necessário se rodar pelo plugin Maven)

## O que tem pronto

✅ **Tela de Login** — splash com wordmark gigante de fundo, form à direita, qualquer senha entra.

✅ **Shell principal** — sidebar com nav clicável + topbar com relógio ao vivo + status online.

✅ **Dashboard** — 4 KPIs neon (pistas em jogo / pessoas / fila / receita) + grid das 8 pistas com Canvas customizado pra cada pista (top-down view) + relógio, fila resumida e feed de atividade na lateral. Timers tickando em tempo real.

✅ **Fila de espera** — lista ordenada, próximo destacado em verde, botões avisar/alocar/reordenar/remover. Painel lateral com KPIs e tutorial.

✅ **Caixa** — 3 colunas: lista de comandas abertas, detalhamento de itens agrupados (pista/equipamento/bar), desconto/gorjeta/pagamento à direita.

✅ **Reservas** — strip de dias da semana + timeline horizontal com slots por pista, blocos coloridos de reserva e linha vertical do horário atual.

✅ **3 temas** — Arcade Noir (padrão), Strike Red, Hologram. Trocáveis via `App.setTheme()`.

## O que ficou simplificado (vs HTML)

- **Scanlines** — não foi feito (precisaria de Canvas overlay ou imagem PNG tileada). Visualmente "limpo".
- **Backdrop blur dos modais** — JavaFX não tem; modais são opacos sólidos.
- **Modais ao vivo (Iniciar Partida wizard / Partida ao vivo / detalhe de reserva)** — não implementados nesta primeira leva. A estrutura está pronta pra adicioná-los como `Stage` filhos ou overlays no `StackPane` raiz. Quer que eu adicione? É só pedir.
- **Tweaks panel** — em JavaFX a troca de tema fica mais idiomática no menu de configurações ou via teclas de atalho.
- **Fontes Chakra Petch / JetBrains Mono / Orbitron** — o CSS pede essas fontes, mas se o sistema não as tiver instaladas o JavaFX cai pra fonte default. Pra fidelidade total, baixar os TTF do Google Fonts e fazer `Font.loadFont()` no `App.start()`.

## Como trocar tema em runtime

```java
App.get().setTheme(App.Theme.STRIKE);   // vermelho dominante
App.get().setTheme(App.Theme.HOLOGRAM); // balanceado
App.get().setTheme(App.Theme.ARCADE);   // padrão (azul)
```

A classe é aplicada no `StackPane` raiz e o CSS reescreve todas as variáveis de cor.

## Pontos de extensão

- **Persistência** — o `DataStore` é singleton em memória. Trocar por JPA/H2/SQLite quando integrar com backend.
- **Backend real** — `DataStore.lanes` é `ObservableList`, então qualquer view ligada a ele atualiza sozinha quando os dados mudam. Trocar por reactive (RxJava / Project Reactor) é direto.
- **Novas telas** — adicionar em `MainView.nav` e criar a classe em `view/`.
- **Logo SVG real** — substituir `Wordmark.java` por carregar um arquivo `.svg` (use `WebView` ou converta pra `SVGPath`).

## Roadmap sugerido

1. Adicionar os 3 modais (Iniciar partida, Partida ao vivo, Detalhe de reserva)
2. Carregar fontes TTF (Chakra Petch, JetBrains Mono) via classpath
3. Animações: pulsos nos pontos verdes/vermelhos com `Timeline` e `FadeTransition`
4. Persistência local com SQLite + JDBC
5. Integração com impressora térmica (comanda)
6. Integração com pinsetter via WebSocket / serial

Bom desenvolvimento! 🎳
