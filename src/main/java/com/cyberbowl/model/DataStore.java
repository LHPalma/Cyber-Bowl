package com.cyberbowl.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/** App state singleton — mock data shaped like a busy Friday night. */
public class DataStore {
    private static DataStore instance;
    public static DataStore get() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    public final ObservableList<Lane> lanes = FXCollections.observableArrayList();
    public final ObservableList<QueueEntry> queue = FXCollections.observableArrayList();
    public final ObservableList<Reservation> reservations = FXCollections.observableArrayList();
    public final int[] occupancyTrend = {3, 4, 4, 5, 6, 5, 7, 8, 8, 6, 6, 5};

    public String employeeName = "A. Moretti";
    public String employeeRole = "Gerente de turno";

    private DataStore() {
        long now = System.currentTimeMillis();
        long min = 60_000;

        // 8 lanes — mixed statuses
        Lane l1 = lane(1, Lane.Status.ACTIVE, "Família Souza", 4, now - 38 * min, 60, 7, 142);
        Lane l2 = lane(2, Lane.Status.ACTIVE, "Crew Neon", 5, now - 12 * min, 90, 3, 58);
        Lane l3 = lane(3, Lane.Status.FREE, "", 0, 0, 0, 0, 0);
        Lane l4 = lane(4, Lane.Status.ACTIVE, "Tech Corp.", 6, now - 54 * min, 60, 9, 187);
        Lane l5 = lane(5, Lane.Status.PAUSED, "Solo: M. Andrade", 1, now - 22 * min, 60, 4, 71);
        Lane l5_ = l5; l5_.setHourly(55);
        Lane l6 = lane(6, Lane.Status.ACTIVE, "Aniversário K.", 8, now - 3 * min, 120, 1, 14);
        Lane l7 = lane(7, Lane.Status.MAINTENANCE, "", 0, 0, 0, 0, 0);
        l7.setNote("Pinsetter travado");
        Lane l8 = lane(8, Lane.Status.FREE, "", 0, 0, 0, 0, 0);
        lanes.addAll(l1, l2, l3, l4, l5, l6, l7, l8);

        queue.add(new QueueEntry("Carolina Vieira", "(11) 9 8421-3322", 4, now - 11 * min, false, "C-481"));
        queue.add(new QueueEntry("Roberto Lins",    "(11) 9 7711-9090", 2, now - 8  * min, false, "C-482"));
        queue.add(new QueueEntry("Yuki & Friends",  "(11) 9 6633-2121", 6, now - 5  * min, true,  "C-483"));
        queue.add(new QueueEntry("Daniel Pessoa",   "(11) 9 5523-7711", 3, now - 2  * min, false, "C-484"));

        reservations.add(new Reservation("r-1", "Aniversário do João", "2026-05-21", "20:00", 8, 2, Reservation.Status.CONFIRMED, "Bolo no balcão"));
        reservations.add(new Reservation("r-2", "Confraria Mensal",    "2026-05-21", "21:30", 6, 2, Reservation.Status.CONFIRMED, ""));
        reservations.add(new Reservation("r-3", "Empresa Volt",        "2026-05-22", "19:00", 12, 3, Reservation.Status.PENDING, "Pacote bar incluso"));
        reservations.add(new Reservation("r-4", "Casal Rocha",         "2026-05-22", "22:00", 2, 1, Reservation.Status.CONFIRMED, ""));
        reservations.add(new Reservation("r-5", "Time RH",             "2026-05-23", "18:00", 10, 2, Reservation.Status.CONFIRMED, ""));
    }

    private Lane lane(int id, Lane.Status s, String party, int players, long started, int dur, int frame, int score) {
        Lane l = new Lane(id, s);
        l.setParty(party); l.setPlayers(players); l.setStartedAt(started);
        l.setDurationMin(dur); l.setFrame(frame); l.setScore(score);
        return l;
    }
}
