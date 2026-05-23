package com.cyberbowl.view;

import com.cyberbowl.model.DataStore;
import com.cyberbowl.model.QueueEntry;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

public class QueueView extends GridPane {

    private final DataStore data = DataStore.get();

    public QueueView() {
        setHgap(24);
        setVgap(18);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        ColumnConstraints main = new ColumnConstraints();
        main.setHgrow(Priority.ALWAYS);
        ColumnConstraints side = new ColumnConstraints();
        side.setPrefWidth(360);
        getColumnConstraints().addAll(main, side);
        RowConstraints fill = new RowConstraints();
        fill.setVgrow(Priority.ALWAYS);
        getRowConstraints().add(fill);

        add(buildMain(), 0, 0);
        add(buildSide(), 1, 0);
    }

    private VBox buildMain() {
        VBox col = new VBox(18);
        VBox.setVgrow(col, Priority.ALWAYS);

        // Header strip
        HBox head = new HBox();
        head.setAlignment(Pos.CENTER_LEFT);
        VBox left = new VBox(6);
        Label crumb = UI.trackerLabel("Operações ▸ Fila");
        Label countBig = new Label(String.valueOf(data.queue.size()));
        countBig.setStyle("-fx-font-family: 'Chakra Petch'; -fx-font-size: 36px;" +
                          "-fx-font-weight: bold; -fx-text-fill: -primary;" +
                          "-fx-effect: " + UI.glow("-primary") + ";");
        Label cap = new Label("grupos aguardando · espera média ~14 min");
        cap.setStyle("-fx-text-fill: -fg-1; -fx-font-size: 14px;");
        HBox bigRow = new HBox(18, countBig, cap);
        bigRow.setAlignment(Pos.BASELINE_LEFT);
        left.getChildren().addAll(crumb, bigRow);

        Region grow = new Region(); HBox.setHgrow(grow, Priority.ALWAYS);

        Button add = new Button("+ CADASTRAR GRUPO");
        add.getStyleClass().addAll("btn", "btn-primary", "btn-lg");

        head.getChildren().addAll(left, grow, add);

        // Queue list
        VBox listCard = new VBox();
        listCard.getStyleClass().add("card");
        VBox.setVgrow(listCard, Priority.ALWAYS);

        HBox listHd = new HBox(8);
        listHd.getStyleClass().add("card-hd");
        listHd.setAlignment(Pos.CENTER_LEFT);
        Label lt = new Label("ORDEM DE ESPERA");
        lt.getStyleClass().add("card-hd-title");
        listHd.getChildren().add(lt);

        VBox rows = new VBox();
        for (int i = 0; i < data.queue.size(); i++) {
            rows.getChildren().add(queueRow(i, data.queue.get(i)));
        }
        ScrollPane sp = new ScrollPane(rows);
        sp.setFitToWidth(true);
        VBox.setVgrow(sp, Priority.ALWAYS);

        listCard.getChildren().addAll(listHd, sp);

        col.getChildren().addAll(head, listCard);
        return col;
    }

    private HBox queueRow(int i, QueueEntry q) {
        HBox row = new HBox(18);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(16, 22, 16, 22));
        row.setStyle("-fx-border-color: -line; -fx-border-width: 0 0 1 0;");

        boolean isNext = i == 0;
        if (isNext) row.setStyle(row.getStyle() +
            "-fx-background-color: linear-gradient(to right, rgba(0,255,157,0.06), transparent);");

        Label pos = new Label(String.valueOf(i + 1));
        pos.setStyle((isNext ?
            "-fx-text-fill: -green; -fx-border-color: -green;" +
            "-fx-effect: " + UI.glow("-green") + ";"
            : "-fx-text-fill: -fg-0; -fx-border-color: -line-strong;") +
            "-fx-border-width: 1.5; -fx-min-width: 48; -fx-min-height: 48;" +
            "-fx-max-width: 48; -fx-max-height: 48; -fx-alignment: center;" +
            "-fx-font-family: 'Chakra Petch'; -fx-font-size: 22px; -fx-font-weight: bold;");

        VBox name = new VBox(4);
        HBox nameRow = new HBox(10);
        Label nm = new Label(q.getName());
        nm.setStyle("-fx-text-fill: -fg-0; -fx-font-size: 15px; -fx-font-weight: bold;");
        nameRow.getChildren().add(nm);
        if (isNext) {
            Label nx = new Label("PRÓXIMO");
            nx.getStyleClass().addAll("badge", "badge-green");
            nx.setStyle("-fx-font-size: 9px;");
            nameRow.getChildren().add(nx);
        }
        nameRow.setAlignment(Pos.CENTER_LEFT);
        Label meta = new Label("Código " + q.getCode() + " · " + q.getPhone());
        meta.getStyleClass().addAll("mono", "dim");
        meta.setStyle("-fx-font-size: 11px;");
        name.getChildren().addAll(nameRow, meta);
        HBox.setHgrow(name, Priority.ALWAYS);

        VBox sizeBox = sideMetric("JOGADORES", q.getSize() + "p", "-blue");
        long waitMin = (System.currentTimeMillis() - q.getJoinedAt()) / 60_000;
        VBox waitBox = sideMetric("ESPERANDO", waitMin + "min",
            waitMin >= 15 ? "-yellow" : "-fg-0");

        HBox actions = new HBox(6);
        if (q.isNotified()) {
            Label smsBadge = new Label("✓ SMS ENVIADO");
            smsBadge.getStyleClass().addAll("badge", "badge-green");
            smsBadge.setStyle("-fx-padding: 6 10 6 10;");
            actions.getChildren().add(smsBadge);
        } else {
            Button notify = new Button("◯ Avisar");
            notify.getStyleClass().addAll("btn", "btn-sm");
            actions.getChildren().add(notify);
        }
        Button alloc = new Button("▸ Alocar");
        alloc.getStyleClass().addAll("btn", "btn-sm", "btn-primary");
        Button up = new Button("↑");
        up.getStyleClass().addAll("btn", "btn-sm", "btn-ghost");
        Button rm = new Button("✕");
        rm.getStyleClass().addAll("btn", "btn-sm", "btn-ghost");
        rm.setStyle("-fx-text-fill: -red;");
        actions.getChildren().addAll(alloc, up, rm);

        row.getChildren().addAll(pos, name, sizeBox, waitBox, actions);
        return row;
    }

    private VBox sideMetric(String label, String value, String colorVar) {
        Label l = new Label(label);
        l.getStyleClass().addAll("mono", "dim");
        l.setStyle("-fx-font-size: 10px;");
        Label v = new Label(value);
        v.setStyle("-fx-font-family: 'JetBrains Mono'; -fx-font-size: 18px;" +
                   "-fx-font-weight: bold; -fx-text-fill: " + colorVar + ";" +
                   (colorVar.equals("-yellow") ? "-fx-effect: " + UI.glow("-yellow") + ";" : ""));
        VBox box = new VBox(2, l, v);
        box.setPrefWidth(110);
        return box;
    }

    private VBox buildSide() {
        VBox col = new VBox(14);

        VBox waitKpi = UI.kpi("Espera média", "14", "min", "Últimas 4 horas", "yellow");
        VBox nextKpi = UI.kpi("Próxima liberação", "~7", "min", "Pista 4 finaliza em 7 min", "green");
        col.getChildren().addAll(waitKpi, nextKpi);

        // How it works card
        VBox how = new VBox(12);
        how.setPadding(new Insets(18));
        how.getStyleClass().add("card");
        Label htitle = UI.trackerLabel("Como funciona");
        how.getChildren().add(htitle);
        String[][] steps = {
            {"1", "Cliente informa nome, telefone e tamanho do grupo"},
            {"2", "Sistema gera código (ex: C-485) e estima espera"},
            {"3", "5min antes de liberar, dispara SMS automático"},
            {"4", "Atendente clica ▸ Alocar e segue para iniciar partida"},
        };
        for (String[] s : steps) {
            HBox r = new HBox(12);
            r.setAlignment(Pos.TOP_LEFT);
            Label n = new Label(s[0]);
            n.setStyle("-fx-border-color: -primary; -fx-text-fill: -primary;" +
                       "-fx-border-width: 1; -fx-min-width: 24; -fx-min-height: 24;" +
                       "-fx-alignment: center; -fx-font-family: 'JetBrains Mono';" +
                       "-fx-font-size: 11px; -fx-font-weight: bold;");
            Label t = new Label(s[1]);
            t.setStyle("-fx-text-fill: -fg-1; -fx-font-size: 12px; -fx-wrap-text: true;");
            t.setMaxWidth(260);
            HBox.setHgrow(t, Priority.ALWAYS);
            r.getChildren().addAll(n, t);
            how.getChildren().add(r);
        }
        col.getChildren().add(how);

        return col;
    }
}
