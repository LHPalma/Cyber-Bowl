package com.cyberbowl.view;

import com.cyberbowl.model.DataStore;
import com.cyberbowl.model.Reservation;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/** Reservas — agenda visual em timeline horizontal. */
public class ReservationsView extends VBox {

    private final DataStore data = DataStore.get();
    private final int[] HOURS = {14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 0, 1};
    private final double SLOT_W = 80;
    private String selectedDate = "2026-05-21";

    public ReservationsView() {
        setSpacing(18);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        getChildren().addAll(buildHeader(), buildDateStrip(), buildTimeline(), buildFooter());
    }

    private HBox buildHeader() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);

        VBox left = new VBox(6);
        Label crumb = UI.trackerLabel("Operações ▸ Reservas");
        Label title = new Label("Agenda das 8 pistas");
        title.setStyle("-fx-font-family: 'Chakra Petch'; -fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: -fg-0;");
        left.getChildren().addAll(crumb, title);

        Region grow = new Region(); HBox.setHgrow(grow, Priority.ALWAYS);

        Button addBtn = new Button("+ NOVA RESERVA");
        addBtn.getStyleClass().addAll("btn", "btn-primary", "btn-lg");

        header.getChildren().addAll(left, grow, addBtn);
        return header;
    }

    private VBox buildDateStrip() {
        VBox card = new VBox();
        card.setPadding(new Insets(14));
        card.getStyleClass().add("card");

        String[][] dates = {
            {"2026-05-21", "HOJE", "QUI"}, {"2026-05-22", "22", "SEX"},
            {"2026-05-23", "23", "SÁB"}, {"2026-05-24", "24", "DOM"},
            {"2026-05-25", "25", "SEG"}, {"2026-05-26", "26", "TER"},
            {"2026-05-27", "27", "QUA"},
        };
        HBox row = new HBox(8);
        for (String[] d : dates) {
            boolean sel = d[0].equals(selectedDate);
            VBox dayBox = new VBox(2);
            dayBox.setAlignment(Pos.CENTER);
            dayBox.setPadding(new Insets(14, 8, 14, 8));
            dayBox.setStyle(sel
                ? "-fx-background-color: rgba(0,200,232,0.08); -fx-border-color: -primary;" +
                  "-fx-border-width: 1; -fx-effect: dropshadow(gaussian, -primary, 6, 0.15, 0, 0);"
                : "-fx-background-color: -bg-2; -fx-border-color: -line; -fx-border-width: 1;");
            HBox.setHgrow(dayBox, Priority.ALWAYS);
            dayBox.setMaxWidth(Double.MAX_VALUE);

            Label wd = new Label(d[2]);
            wd.setStyle("-fx-font-family: 'JetBrains Mono'; -fx-font-size: 10px; -fx-text-fill: -fg-2;");
            Label dn = new Label(d[1]);
            dn.setStyle("-fx-font-family: 'Chakra Petch'; -fx-font-size: 22px; -fx-font-weight: bold;" +
                        (sel ? "-fx-text-fill: -primary;"
                             : "-fx-text-fill: -fg-0;"));
            int count = (int) data.reservations.stream().filter(r -> r.getDate().equals(d[0])).count();
            javafx.scene.shape.Circle indicator = new javafx.scene.shape.Circle(2.5);
            indicator.setFill(count > 0 ? Color.web("#ff2864") : Color.TRANSPARENT);
            indicator.setEffect(count > 0 ? UI.dropShadow(Color.web("#e8245a")) : null);
            StackPane dot = new StackPane(indicator);
            dot.setPrefHeight(6);

            dayBox.getChildren().addAll(wd, dn, dot);
            row.getChildren().add(dayBox);
        }
        card.getChildren().add(row);
        return card;
    }

    private VBox buildTimeline() {
        VBox card = new VBox();
        card.getStyleClass().add("card");
        VBox.setVgrow(card, Priority.ALWAYS);

        HBox hd = new HBox(8);
        hd.getStyleClass().add("card-hd");
        Label t = new Label("LINHA DO TEMPO — " + selectedDate);
        t.getStyleClass().add("card-hd-title");
        hd.getChildren().add(t);

        // Timeline content
        GridPane timeline = new GridPane();
        timeline.setMinWidth(80 + HOURS.length * SLOT_W);

        // Header row
        Label laneHd = new Label("PISTA");
        laneHd.setStyle("-fx-padding: 10 12; -fx-font-family: 'Chakra Petch'; -fx-font-size: 10px;" +
                        "-fx-font-weight: bold; -fx-text-fill: -fg-2;" +
                        "-fx-border-color: -line; -fx-border-width: 0 1 1 0;" +
                        "-fx-min-width: 80; -fx-pref-width: 80; -fx-background-color: -bg-1;");
        timeline.add(laneHd, 0, 0);

        for (int i = 0; i < HOURS.length; i++) {
            Label h = new Label(String.format("%02d:00", HOURS[i]));
            h.setStyle("-fx-padding: 10 8; -fx-font-family: 'JetBrains Mono'; -fx-font-size: 11px;" +
                       "-fx-font-weight: bold; -fx-text-fill: " + (HOURS[i] == 21 ? "-primary" : "-fg-1") + ";" +
                       "-fx-border-color: -line; -fx-border-width: 0 1 1 0;" +
                       "-fx-min-width: " + SLOT_W + "; -fx-pref-width: " + SLOT_W + ";" +
                       "-fx-alignment: center;" +
                       (HOURS[i] == 21 ? "-fx-effect: " + UI.glowSm("-primary") + ";" : ""));
            timeline.add(h, i + 1, 0);
        }

        // Lane rows
        for (int laneIdx = 0; laneIdx < data.lanes.size(); laneIdx++) {
            var lane = data.lanes.get(laneIdx);
            HBox laneCell = new HBox(8);
            laneCell.setAlignment(Pos.CENTER_LEFT);
            laneCell.setPadding(new Insets(14, 12, 14, 12));
            laneCell.setStyle("-fx-background-color: -bg-1; -fx-border-color: -line;" +
                              "-fx-border-width: 0 1 1 0; -fx-min-width: 80; -fx-pref-width: 80;");
            Label ln = new Label("P" + String.format("%02d", lane.getId()));
            ln.setStyle("-fx-font-family: 'Chakra Petch'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: -fg-0;");
            laneCell.getChildren().addAll(ln, UI.dot("dot-" + UI.statusInfo(lane.getStatus())[1]));
            timeline.add(laneCell, 0, laneIdx + 1);

            // Timeline slots area
            StackPane slotArea = new StackPane();
            slotArea.setMinHeight(56); slotArea.setPrefHeight(56);
            slotArea.setMinWidth(HOURS.length * SLOT_W);
            slotArea.setStyle("-fx-background-color: " +
                "linear-gradient(to right, transparent 0, transparent " + (SLOT_W - 1) + ", -line " + (SLOT_W - 1) + ", -line " + SLOT_W + ", transparent " + SLOT_W + ");" +
                "-fx-background-repeat: repeat-x; -fx-background-size: " + SLOT_W + " 56;" +
                "-fx-border-color: -line; -fx-border-width: 0 0 1 0;");

            // current time marker (21:00 column)
            Rectangle marker = new Rectangle(2, 56);
            marker.setFill(Color.web("#00e0ff"));
            marker.setEffect(UI.dropShadow(Color.web("#00c8e8")));
            StackPane.setAlignment(marker, Pos.CENTER_LEFT);
            StackPane.setMargin(marker, new Insets(0, 0, 0, 7 * SLOT_W));
            slotArea.getChildren().add(marker);

            // Reservations on this lane
            for (int ri = 0; ri < data.reservations.size(); ri++) {
                Reservation r = data.reservations.get(ri);
                if (!r.getDate().equals(selectedDate)) continue;
                // Distribute by lane
                if (((ri % data.lanes.size()) + 1) != lane.getId()) continue;

                int rh = Integer.parseInt(r.getTime().split(":")[0]);
                int rm = Integer.parseInt(r.getTime().split(":")[1]);
                int hourIdx = -1;
                for (int i = 0; i < HOURS.length; i++) if (HOURS[i] == rh) hourIdx = i;
                if (hourIdx < 0) continue;
                double startX = hourIdx * SLOT_W + (rm / 60.0) * SLOT_W;
                double width = 1.5 * SLOT_W;

                boolean pending = r.getStatus() == Reservation.Status.PENDING;

                VBox resBlock = new VBox(2);
                resBlock.setPrefSize(width, 44);
                resBlock.setMaxSize(width, 44);
                resBlock.setPadding(new Insets(6, 10, 6, 10));
                resBlock.setStyle(pending
                    ? "-fx-background-color: linear-gradient(to bottom right, rgba(255,216,61,0.18), rgba(255,216,61,0.06));" +
                      "-fx-border-color: -yellow; -fx-border-width: 1;" +
                      "-fx-effect: " + UI.glow("-yellow") + ";"
                    : "-fx-background-color: linear-gradient(to bottom right, rgba(255,40,100,0.22), rgba(255,40,100,0.08));" +
                      "-fx-border-color: -red; -fx-border-width: 1;" +
                      "-fx-effect: " + UI.glow("-red") + ";");

                Label rname = new Label(r.getName());
                rname.setStyle("-fx-text-fill: -fg-0; -fx-font-size: 12px; -fx-font-weight: bold;");
                Label rmeta = new Label(r.getTime() + " · " + r.getSize() + "p" + (pending ? " · PEND." : ""));
                rmeta.setStyle("-fx-font-family: 'JetBrains Mono'; -fx-font-size: 10px;" +
                               "-fx-text-fill: " + (pending ? "-yellow" : "-red") + ";");
                resBlock.getChildren().addAll(rname, rmeta);

                StackPane.setAlignment(resBlock, Pos.CENTER_LEFT);
                StackPane.setMargin(resBlock, new Insets(0, 0, 0, startX));
                slotArea.getChildren().add(resBlock);
            }

            timeline.add(slotArea, 1, laneIdx + 1, HOURS.length, 1);
        }

        ScrollPane sp = new ScrollPane(timeline);
        sp.setFitToHeight(true);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(sp, Priority.ALWAYS);

        card.getChildren().addAll(hd, sp);
        return card;
    }

    private HBox buildFooter() {
        HBox row = new HBox(14);
        VBox k1 = UI.kpi("Reservas hoje", "2", null, "0 canceladas", "blue");
        VBox k2 = UI.kpi("Pistas reservadas", "4", null, "No dia 21/05", "red");
        VBox k3 = UI.kpi("Pessoas previstas", "14", null, "Aniversário + 1 grupo", "green");
        VBox k4 = UI.kpi("Receita prevista", "1.940", "BRL", "Apenas pistas", "yellow");
        for (var k : new VBox[]{k1, k2, k3, k4}) {
            HBox.setHgrow(k, Priority.ALWAYS);
            k.setMaxWidth(Double.MAX_VALUE);
            row.getChildren().add(k);
        }
        return row;
    }
}
