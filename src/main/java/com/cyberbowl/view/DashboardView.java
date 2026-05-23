package com.cyberbowl.view;

import com.cyberbowl.model.DataStore;
import com.cyberbowl.model.Lane;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Dashboard: 4 KPI cards + 8-lane grid + side column (clock, queue, activity). */
public class DashboardView extends GridPane {

    private final DataStore data = DataStore.get();

    public DashboardView() {
        setHgap(20);
        setVgap(20);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        ColumnConstraints main = new ColumnConstraints();
        main.setHgrow(Priority.ALWAYS);
        ColumnConstraints side = new ColumnConstraints();
        side.setPrefWidth(320);
        side.setMinWidth(280);
        getColumnConstraints().addAll(main, side);

        RowConstraints fill = new RowConstraints();
        fill.setVgrow(Priority.ALWAYS);
        getRowConstraints().add(fill);

        add(buildMainColumn(), 0, 0);
        add(buildSideColumn(), 1, 0);
    }

    private VBox buildMainColumn() {
        VBox col = new VBox(18);
        col.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        // KPIs row
        long activeLanes = data.lanes.stream().filter(l -> l.getStatus() == Lane.Status.ACTIVE).count();
        long freeLanes   = data.lanes.stream().filter(l -> l.getStatus() == Lane.Status.FREE).count();
        int people = data.lanes.stream().mapToInt(Lane::getPlayers).sum();
        int occPct = (int) Math.round((activeLanes / (double) data.lanes.size()) * 100);

        HBox kpis = new HBox(14);
        kpis.getChildren().addAll(
            UI.kpi("Pistas em jogo", activeLanes + "/" + data.lanes.size(), null,
                    occPct + "% ocupação · " + freeLanes + " livre(s)", "green"),
            UI.kpi("Pessoas no salão", String.valueOf(people), null,
                    "Jogadores ativos nas pistas", "blue"),
            UI.kpi("Na fila", String.valueOf(data.queue.size()), null,
                    "Espera média: ~14 min", "yellow"),
            UI.kpi("Receita do turno", "1.940", "BRL",
                    "Pistas + bar (parcial)", "red")
        );
        for (var n : kpis.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
            if (n instanceof Region r) r.setMaxWidth(Double.MAX_VALUE);
        }

        // Lane grid card
        VBox lanesCard = new VBox();
        lanesCard.getStyleClass().add("card");
        VBox.setVgrow(lanesCard, Priority.ALWAYS);

        HBox hd = new HBox(8);
        hd.getStyleClass().add("card-hd");
        hd.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("MAPA DAS PISTAS · 8 UNIDADES");
        title.getStyleClass().add("card-hd-title");
        hd.getChildren().add(title);
        Region s = new Region(); HBox.setHgrow(s, Priority.ALWAYS);
        hd.getChildren().add(s);

        for (var entry : new String[][]{{"green","ATIVA"},{"blue","LIVRE"},{"yellow","PAUSADA"},{"red","MANUTENÇÃO"}}) {
            HBox legend = new HBox(6, UI.dot("dot-" + entry[0]), new Label(entry[1]) {{
                setStyle("-fx-font-family: 'JetBrains Mono'; -fx-font-size: 10px; -fx-text-fill: -fg-2;");
            }});
            legend.setAlignment(Pos.CENTER_LEFT);
            legend.setPadding(new Insets(0, 16, 0, 0));
            hd.getChildren().add(legend);
        }

        TilePane grid = new TilePane();
        grid.setHgap(14);
        grid.setVgap(14);
        grid.setPrefColumns(3);
        grid.setPadding(new Insets(16));
        grid.setMaxWidth(Double.MAX_VALUE);

        for (Lane lane : data.lanes) {
            grid.getChildren().add(buildLaneCard(lane));
        }

        ScrollPane sp = new ScrollPane(grid);
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(sp, Priority.ALWAYS);

        lanesCard.getChildren().addAll(hd, sp);

        col.getChildren().addAll(kpis, lanesCard);
        VBox.setVgrow(lanesCard, Priority.ALWAYS);
        return col;
    }

    private VBox buildLaneCard(Lane lane) {
        VBox card = new VBox(0);
        card.getStyleClass().addAll("lane-card", "status-" + lane.getStatus().name().toLowerCase());
        card.setPrefWidth(180);

        // header
        HBox cardHd = new HBox();
        cardHd.setPadding(new Insets(10, 14, 10, 14));
        cardHd.setStyle("-fx-border-color: -line; -fx-border-width: 0 0 1 0;");
        cardHd.setAlignment(Pos.CENTER_LEFT);

        Label num = new Label("P" + String.format("%02d", lane.getId()));
        num.getStyleClass().addAll("display", "lane-num");

        Region grow = new Region(); HBox.setHgrow(grow, Priority.ALWAYS);
        HBox pill = UI.statusPill(lane.getStatus());

        cardHd.getChildren().addAll(num, grow, pill);

        // body
        VBox body = new VBox(10);
        body.setPadding(new Insets(14));
        body.setPrefHeight(180);

        LaneArt art = new LaneArt(lane, 150, 64);
        body.getChildren().add(art);

        if (lane.getStatus() == Lane.Status.ACTIVE || lane.getStatus() == Lane.Status.PAUSED) {
            HBox row = new HBox();
            Label party = new Label(lane.getParty());
            party.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: -fg-0;");
            party.setMaxWidth(120);
            Region g = new Region(); HBox.setHgrow(g, Priority.ALWAYS);
            Label players = new Label(lane.getPlayers() + "p");
            players.getStyleClass().addAll("mono", "dim");
            players.setStyle("-fx-font-size: 11px;");
            row.getChildren().addAll(party, g, players);
            row.setAlignment(Pos.CENTER_LEFT);
            body.getChildren().add(row);

            // Time + score
            HBox metrics = new HBox();
            metrics.setAlignment(Pos.CENTER_LEFT);

            VBox left = new VBox(2);
            Label tl = new Label("RESTANTE");
            tl.getStyleClass().addAll("mono", "dim");
            tl.setStyle("-fx-font-size: 10px;");
            Label remaining = new Label("--:--");
            remaining.setStyle("-fx-font-family: 'JetBrains Mono'; -fx-font-size: 18px;" +
                               "-fx-font-weight: bold; -fx-text-fill: -fg-0;");
            left.getChildren().addAll(tl, remaining);

            Region gg = new Region(); HBox.setHgrow(gg, Priority.ALWAYS);

            VBox right = new VBox(2);
            right.setAlignment(Pos.CENTER_RIGHT);
            Label fl = new Label("FRAME " + lane.getFrame() + "/10");
            fl.getStyleClass().addAll("mono", "dim");
            fl.setStyle("-fx-font-size: 10px;");
            Label score = new Label(String.valueOf(lane.getScore()));
            score.setStyle("-fx-font-family: 'JetBrains Mono'; -fx-font-size: 18px;" +
                           "-fx-font-weight: bold; -fx-text-fill: -green;" +
                           "-fx-effect: dropshadow(gaussian, -green, 5, 0.2, 0, 0);");
            right.getChildren().addAll(fl, score);

            metrics.getChildren().addAll(left, gg, right);
            body.getChildren().add(metrics);

            ProgressBar progress = new ProgressBar();
            progress.setMaxWidth(Double.MAX_VALUE);
            progress.setPrefHeight(4);
            body.getChildren().add(progress);

            // Live ticking timer
            Timeline t = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
                long now = System.currentTimeMillis();
                long elapsed = now - lane.getStartedAt();
                long total = lane.getDurationMin() * 60_000L;
                long remMs = Math.max(0, total - elapsed);
                long m = remMs / 60_000;
                long s = (remMs / 1000) % 60;
                remaining.setText(String.format("%02d:%02d", m, s));
                progress.setProgress(elapsed / (double) total);
            }));
            t.setCycleCount(Timeline.INDEFINITE);
            t.play();
        } else if (lane.getStatus() == Lane.Status.MAINTENANCE) {
            Label warn = new Label("⚠ Manutenção");
            warn.setStyle("-fx-text-fill: -red; -fx-font-size: 13px; -fx-font-weight: bold;");
            Label note = new Label(lane.getNote().isEmpty() ? "Pista offline" : lane.getNote());
            note.getStyleClass().addAll("mono", "dim");
            note.setStyle("-fx-font-size: 11px; -fx-padding: 4 0 12 0;");
            Button release = new Button("Liberar pista");
            release.getStyleClass().addAll("btn", "btn-sm");
            body.getChildren().addAll(warn, note, release);
        } else {
            Label ready = new Label("READY — sem partida ativa");
            ready.setStyle("-fx-text-fill: -fg-2; -fx-font-size: 13px; -fx-padding: 4 0 12 0;");
            Button start = new Button("▸ INICIAR PARTIDA");
            start.getStyleClass().addAll("btn", "btn-primary", "btn-sm");
            start.setMaxWidth(Double.MAX_VALUE);
            body.getChildren().addAll(ready, start);
        }

        card.getChildren().addAll(cardHd, body);
        return card;
    }

    private VBox buildSideColumn() {
        VBox col = new VBox(14);
        col.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        // Clock card
        VBox clockCard = new VBox(6);
        clockCard.setPadding(new Insets(16));
        clockCard.getStyleClass().add("card");
        Label shift = UI.trackerLabel("Turno em andamento");
        Label clock = new Label();
        clock.setStyle("-fx-font-family: 'JetBrains Mono'; -fx-font-size: 36px;" +
                       "-fx-font-weight: bold; -fx-text-fill: -fg-0;");
        Timeline tl = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            clock.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        }));
        tl.setCycleCount(Timeline.INDEFINITE); tl.play();
        clock.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));

        Label date = new Label("QUI · 21 MAIO 2026 · NOITE");
        date.getStyleClass().addAll("mono", "dim");
        date.setStyle("-fx-font-size: 11px;");
        clockCard.getChildren().addAll(shift, clock, date);

        // Queue mini
        VBox queueCard = new VBox();
        queueCard.getStyleClass().add("card");

        HBox queueHd = new HBox(8);
        queueHd.getStyleClass().add("card-hd");
        queueHd.setAlignment(Pos.CENTER_LEFT);
        Label qt = new Label("FILA DE ESPERA");
        qt.getStyleClass().add("card-hd-title");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Label qct = new Label(data.queue.size() + " GRUPOS");
        qct.setStyle("-fx-text-fill: -yellow; -fx-font-family: 'JetBrains Mono';" +
                     "-fx-font-size: 11px; -fx-font-weight: bold;");
        queueHd.getChildren().addAll(qt, sp, qct);

        VBox queueList = new VBox();
        for (int i = 0; i < Math.min(4, data.queue.size()); i++) {
            var q = data.queue.get(i);
            HBox row = new HBox(10);
            row.setPadding(new Insets(12, 14, 12, 14));
            row.setStyle("-fx-border-color: -line; -fx-border-width: 0 0 1 0;");
            row.setAlignment(Pos.CENTER_LEFT);

            boolean isFirst = i == 0;
            Label posL = new Label(String.valueOf(i + 1));
            posL.setStyle((isFirst ?
                "-fx-text-fill: -green; -fx-border-color: -green;" +
                "-fx-effect: " + UI.glow("-green") + ";"
                : "-fx-text-fill: -fg-1; -fx-border-color: -line-strong;") +
                "-fx-border-width: 1; -fx-min-width: 32; -fx-min-height: 32;" +
                "-fx-max-width: 32; -fx-max-height: 32; -fx-alignment: center;" +
                "-fx-font-family: 'JetBrains Mono'; -fx-font-size: 13px; -fx-font-weight: bold;");

            VBox info = new VBox(2);
            Label name = new Label(q.getName());
            name.setStyle("-fx-text-fill: -fg-0; -fx-font-size: 13px; -fx-font-weight: bold;");
            long waitMin = (System.currentTimeMillis() - q.getJoinedAt()) / 60_000;
            Label meta = new Label(q.getSize() + "p · " + q.getCode() + " · ~" + waitMin + "min");
            meta.getStyleClass().addAll("mono", "dim");
            meta.setStyle("-fx-font-size: 11px;");
            info.getChildren().addAll(name, meta);
            HBox.setHgrow(info, Priority.ALWAYS);

            row.getChildren().addAll(posL, info);
            if (q.isNotified()) {
                Label smsBadge = new Label("SMS");
                smsBadge.getStyleClass().addAll("badge", "badge-green");
                smsBadge.setStyle("-fx-font-size: 9px;");
                row.getChildren().add(smsBadge);
            }
            queueList.getChildren().add(row);
        }
        queueCard.getChildren().addAll(queueHd, queueList);

        // Activity feed
        VBox activity = new VBox();
        activity.getStyleClass().add("card");
        VBox.setVgrow(activity, Priority.ALWAYS);
        HBox aHd = new HBox();
        aHd.getStyleClass().add("card-hd");
        Label aT = new Label("ATIVIDADE AO VIVO");
        aT.getStyleClass().add("card-hd-title");
        aHd.getChildren().add(aT);
        activity.getChildren().add(aHd);

        String[][] activities = {
            {"21:42:18", "green", "Pista 4 ▸ STRIKE — frame 9"},
            {"21:41:55", "yellow", "Pista 7 ▸ alerta pinsetter"},
            {"21:40:02", "blue", "Reserva ▸ Família Souza chegou"},
            {"21:38:30", "blue", "Fila ▸ C-484 cadastrado (3p)"},
            {"21:36:12", "green", "Pista 6 ▸ partida iniciada (8p)"},
            {"21:34:01", "red", "Caixa ▸ -R$ 240,00 (Pista 1)"},
            {"21:30:00", "blue", "Sistema ▸ snapshot diário"},
        };

        VBox actList = new VBox(0);
        actList.setPadding(new Insets(4, 0, 4, 0));
        for (String[] a : activities) {
            HBox row = new HBox(10);
            row.setPadding(new Insets(6, 14, 6, 14));
            row.setAlignment(Pos.CENTER_LEFT);
            Label ts = new Label(a[0]);
            ts.setStyle("-fx-text-fill: -fg-3; -fx-font-family: 'JetBrains Mono'; -fx-font-size: 11px;");
            row.getChildren().addAll(ts, UI.dot("dot-" + a[1]),
                new Label(a[2]) {{
                    setStyle("-fx-text-fill: -fg-1; -fx-font-family: 'JetBrains Mono'; -fx-font-size: 11px;");
                }});
            actList.getChildren().add(row);
        }
        ScrollPane sp2 = new ScrollPane(actList);
        sp2.setFitToWidth(true);
        sp2.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(sp2, Priority.ALWAYS);
        activity.getChildren().add(sp2);

        col.getChildren().addAll(clockCard, queueCard, activity);
        return col;
    }
}
