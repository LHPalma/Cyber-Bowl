package com.cyberbowl.view;

import com.cyberbowl.model.DataStore;
import com.cyberbowl.model.Lane;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/** Caixa — fechar comanda. */
public class CheckoutView extends GridPane {

    private final DataStore data = DataStore.get();

    public CheckoutView() {
        setHgap(18);
        setVgap(18);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        ColumnConstraints c1 = new ColumnConstraints(); c1.setPrefWidth(260);
        ColumnConstraints c2 = new ColumnConstraints(); c2.setHgrow(Priority.ALWAYS);
        ColumnConstraints c3 = new ColumnConstraints(); c3.setPrefWidth(380);
        getColumnConstraints().addAll(c1, c2, c3);
        RowConstraints r = new RowConstraints(); r.setVgrow(Priority.ALWAYS);
        getRowConstraints().add(r);

        add(buildList(), 0, 0);
        add(buildOrder(), 1, 0);
        add(buildPayment(), 2, 0);
    }

    private VBox buildList() {
        VBox card = new VBox();
        card.getStyleClass().add("card");
        VBox.setVgrow(card, Priority.ALWAYS);

        HBox hd = new HBox(); hd.getStyleClass().add("card-hd");
        Label t = new Label("COMANDAS ABERTAS");
        t.getStyleClass().add("card-hd-title");
        hd.getChildren().add(t);
        Region s = new Region(); HBox.setHgrow(s, Priority.ALWAYS); hd.getChildren().add(s);
        long count = data.lanes.stream().filter(l -> l.getStatus() == Lane.Status.ACTIVE || l.getStatus() == Lane.Status.PAUSED).count();
        Label num = new Label(String.valueOf(count));
        num.setStyle("-fx-text-fill: -green; -fx-font-family: 'JetBrains Mono'; -fx-font-weight: bold;");
        hd.getChildren().add(num);

        VBox rows = new VBox();
        boolean first = true;
        for (Lane l : data.lanes) {
            if (l.getStatus() != Lane.Status.ACTIVE && l.getStatus() != Lane.Status.PAUSED) continue;
            VBox item = new VBox(4);
            item.setPadding(new Insets(14, 16, 14, 16));
            item.setStyle("-fx-border-color: -line; -fx-border-width: 0 0 1 0;" +
                (first ? "-fx-background-color: rgba(0,224,255,0.08);" +
                         "-fx-border-color: -line, -primary; -fx-border-width: 0 0 1 0, 0 0 0 2;" : ""));

            HBox top = new HBox();
            Label name = new Label("P" + String.format("%02d", l.getId()));
            name.setStyle("-fx-font-family: 'Chakra Petch'; -fx-font-size: 14px;" +
                          "-fx-font-weight: bold; -fx-text-fill: -fg-0;");
            Region g = new Region(); HBox.setHgrow(g, Priority.ALWAYS);
            Label price = new Label(estimateLaneTotal(l));
            price.setStyle("-fx-font-family: 'JetBrains Mono'; -fx-font-size: 13px;" +
                           "-fx-font-weight: bold; -fx-text-fill: " + (first ? "-primary" : "-fg-1") + ";");
            top.getChildren().addAll(name, g, price);

            Label party = new Label(l.getParty());
            party.setStyle("-fx-text-fill: -fg-2; -fx-font-size: 12px;");

            Label meta = new Label(l.getPlayers() + " pessoas · 5 itens");
            meta.setStyle("-fx-font-family: 'JetBrains Mono'; -fx-font-size: 10px; -fx-text-fill: -fg-3;");

            item.getChildren().addAll(top, party, meta);
            rows.getChildren().add(item);
            first = false;
        }
        ScrollPane sp = new ScrollPane(rows);
        sp.setFitToWidth(true);
        VBox.setVgrow(sp, Priority.ALWAYS);

        card.getChildren().addAll(hd, sp);
        return card;
    }

    private String estimateLaneTotal(Lane l) {
        double total = (l.getDurationMin() / 60.0) * l.getHourly() + l.getPlayers() * 12.0;
        return String.format("%.2f", total).replace(".", ",");
    }

    private VBox buildOrder() {
        VBox card = new VBox();
        card.getStyleClass().add("card");
        VBox.setVgrow(card, Priority.ALWAYS);

        HBox hd = new HBox(8);
        hd.getStyleClass().add("card-hd");
        hd.setAlignment(Pos.CENTER_LEFT);
        Label t = new Label("COMANDA PISTA 04 · TECH CORP.");
        t.getStyleClass().add("card-hd-title");
        hd.getChildren().add(t);
        Region g = new Region(); HBox.setHgrow(g, Priority.ALWAYS); hd.getChildren().add(g);
        Label num = new Label("#4827");
        num.getStyleClass().addAll("mono", "dim");
        num.setStyle("-fx-font-size: 11px;");
        hd.getChildren().add(num);

        VBox body = new VBox(20);
        body.setPadding(new Insets(24));

        body.getChildren().addAll(
            itemGroup("Pista", new String[][]{
                {"Pista 04 · 1,00h", "1×", "R$ 65,00", "R$ 65,00"}}),
            itemGroup("Equipamento", new String[][]{
                {"Aluguel de sapatos", "6×", "R$ 12,00", "R$ 72,00"}}),
            itemGroup("Bar & Cozinha", new String[][]{
                {"Chopp Pilsen 400ml", "8×", "R$ 18,00", "R$ 144,00"},
                {"Porção batata G", "2×", "R$ 32,00", "R$ 64,00"},
                {"Hamburguer Classic", "3×", "R$ 38,00", "R$ 114,00"}})
        );

        ScrollPane sp = new ScrollPane(body);
        sp.setFitToWidth(true);
        VBox.setVgrow(sp, Priority.ALWAYS);

        HBox foot = new HBox(14);
        foot.setPadding(new Insets(14, 24, 14, 24));
        foot.setStyle("-fx-border-color: -line; -fx-border-width: 1 0 0 0; -fx-background-color: -bg-2;");
        foot.setAlignment(Pos.CENTER_LEFT);
        Label at = new Label("Atendente: " + data.employeeName);
        at.getStyleClass().addAll("mono", "dim");
        at.setStyle("-fx-font-size: 11px;");
        Region s = new Region(); HBox.setHgrow(s, Priority.ALWAYS);
        Button addItem = new Button("+ Adicionar item");
        addItem.getStyleClass().addAll("btn", "btn-sm");
        foot.getChildren().addAll(at, s, addItem);

        card.getChildren().addAll(hd, sp, foot);
        return card;
    }

    private VBox itemGroup(String label, String[][] items) {
        VBox box = new VBox(8);
        Label l = new Label(label.toUpperCase());
        l.setStyle("-fx-font-family: 'Chakra Petch'; -fx-font-size: 10px; -fx-font-weight: bold;" +
                   "-fx-text-fill: -primary;");
        box.getChildren().add(l);
        for (String[] it : items) {
            HBox r = new HBox();
            r.setPadding(new Insets(10, 0, 10, 0));
            r.setStyle("-fx-border-color: -line; -fx-border-width: 0 0 1 0; -fx-border-style: dashed;");
            r.setAlignment(Pos.CENTER_LEFT);
            Label name = new Label(it[0]);
            name.setStyle("-fx-text-fill: -fg-0; -fx-font-size: 14px;");
            HBox.setHgrow(name, Priority.ALWAYS); name.setMaxWidth(Double.MAX_VALUE);
            Label qty = new Label(it[1]);
            qty.setStyle("-fx-text-fill: -fg-1; -fx-font-family: 'JetBrains Mono'; -fx-font-size: 13px; -fx-min-width: 50;");
            qty.setAlignment(Pos.CENTER_RIGHT);
            Label unit = new Label(it[2]);
            unit.setStyle("-fx-text-fill: -fg-2; -fx-font-family: 'JetBrains Mono'; -fx-font-size: 13px; -fx-min-width: 90;");
            unit.setAlignment(Pos.CENTER_RIGHT);
            Label tot = new Label(it[3]);
            tot.setStyle("-fx-text-fill: -fg-0; -fx-font-family: 'JetBrains Mono'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-min-width: 110;");
            tot.setAlignment(Pos.CENTER_RIGHT);
            r.getChildren().addAll(name, qty, unit, tot);
            box.getChildren().add(r);
        }
        return box;
    }

    private VBox buildPayment() {
        VBox col = new VBox(14);
        VBox.setVgrow(col, Priority.ALWAYS);

        // discounts & tips
        VBox disc = new VBox(12);
        disc.setPadding(new Insets(20));
        disc.getStyleClass().add("card");
        disc.getChildren().addAll(
            UI.trackerLabel("Desconto e gorjeta"),
            pctButtons("Desconto", new int[]{0, 5, 10, 15, 20}, 0),
            pctButtons("Gorjeta", new int[]{0, 5, 10, 15, 20}, 10));

        // total + payment
        VBox totalCard = new VBox(12);
        totalCard.setPadding(new Insets(20));
        totalCard.getStyleClass().add("card");

        VBox summary = new VBox(10);
        summary.getChildren().addAll(
            sumRow("Subtotal", "R$ 459,00", "-fg-1"),
            sumRow("Gorjeta 10%", "+ R$ 45,90", "-fg-1"));
        totalCard.getChildren().add(summary);

        Region divider = new Region();
        divider.setMinHeight(1); divider.setMaxHeight(1);
        divider.setStyle("-fx-background-color: -line-strong;");
        totalCard.getChildren().add(divider);

        Label totLabel = UI.trackerLabel("Total a pagar");
        Label totVal = new Label("R$ 504,90");
        totVal.setStyle("-fx-font-family: 'Chakra Petch'; -fx-font-size: 44px;" +
                        "-fx-font-weight: bold; -fx-text-fill: -green;" +
                        "-fx-effect: dropshadow(gaussian, -green, 7, 0.2, 0, 0);");
        totalCard.getChildren().addAll(totLabel, totVal);

        // payment methods
        Label pl = UI.trackerLabel("Forma de pagamento");
        VBox.setMargin(pl, new Insets(8, 0, 0, 0));
        totalCard.getChildren().add(pl);

        GridPane methods = new GridPane();
        methods.setHgap(6); methods.setVgap(6);
        String[][] ms = {{"▭", "Crédito"}, {"▭", "Débito"}, {"◊", "PIX"}, {"$", "Dinheiro"}};
        for (int i = 0; i < ms.length; i++) {
            VBox mb = new VBox(4);
            mb.setAlignment(Pos.CENTER);
            Label ic = new Label(ms[i][0]);
            ic.setStyle("-fx-font-size: 18px;");
            mb.getChildren().addAll(ic, new Label(ms[i][1]));
            Button b = new Button();
            b.setGraphic(mb);
            b.getStyleClass().addAll("btn", i == 0 ? "btn-primary" : "");
            b.setMaxWidth(Double.MAX_VALUE);
            b.setStyle("-fx-padding: 14 8 14 8;");
            methods.add(b, i % 2, i / 2);
            GridPane.setHgrow(b, Priority.ALWAYS);
        }
        totalCard.getChildren().add(methods);

        Button submit = new Button("▸ FECHAR COMANDA · R$ 504,90");
        submit.getStyleClass().addAll("btn", "btn-primary", "btn-lg");
        submit.setMaxWidth(Double.MAX_VALUE);

        col.getChildren().addAll(disc, totalCard, submit);
        return col;
    }

    private VBox pctButtons(String label, int[] values, int selected) {
        Label l = new Label(label);
        l.setStyle("-fx-font-size: 11px; -fx-text-fill: -fg-2;");
        HBox row = new HBox(4);
        for (int v : values) {
            Button b = new Button(v + "%");
            b.getStyleClass().addAll("btn", "btn-sm");
            if (v == selected) b.getStyleClass().add("btn-primary");
            HBox.setHgrow(b, Priority.ALWAYS);
            b.setMaxWidth(Double.MAX_VALUE);
            row.getChildren().add(b);
        }
        return new VBox(6, l, row);
    }

    private HBox sumRow(String label, String value, String colorVar) {
        Label l = new Label(label);
        l.setStyle("-fx-text-fill: -fg-2; -fx-font-size: 13px;");
        Region g = new Region(); HBox.setHgrow(g, Priority.ALWAYS);
        Label v = new Label(value);
        v.setStyle("-fx-text-fill: " + colorVar + "; -fx-font-family: 'JetBrains Mono';" +
                   "-fx-font-size: 13px; -fx-font-weight: bold;");
        HBox r = new HBox(l, g, v);
        r.setAlignment(Pos.CENTER_LEFT);
        return r;
    }
}
