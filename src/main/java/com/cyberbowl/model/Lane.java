package com.cyberbowl.model;

import javafx.beans.property.*;

/** A single bowling lane. Mutable so UI can bind to it. */
public class Lane {
    public enum Status { ACTIVE, FREE, PAUSED, MAINTENANCE }

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final ObjectProperty<Status> status = new SimpleObjectProperty<>(Status.FREE);
    private final StringProperty party = new SimpleStringProperty("");
    private final IntegerProperty players = new SimpleIntegerProperty(0);
    private final LongProperty startedAt = new SimpleLongProperty(0);
    private final IntegerProperty durationMin = new SimpleIntegerProperty(60);
    private final IntegerProperty frame = new SimpleIntegerProperty(0);
    private final IntegerProperty score = new SimpleIntegerProperty(0);
    private final IntegerProperty hourly = new SimpleIntegerProperty(65);
    private final StringProperty note = new SimpleStringProperty("");

    public Lane(int id, Status status) {
        this.id.set(id);
        this.status.set(status);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public Status getStatus() { return status.get(); }
    public ObjectProperty<Status> statusProperty() { return status; }
    public void setStatus(Status s) { status.set(s); }

    public String getParty() { return party.get(); }
    public StringProperty partyProperty() { return party; }
    public void setParty(String p) { party.set(p); }

    public int getPlayers() { return players.get(); }
    public IntegerProperty playersProperty() { return players; }
    public void setPlayers(int p) { players.set(p); }

    public long getStartedAt() { return startedAt.get(); }
    public LongProperty startedAtProperty() { return startedAt; }
    public void setStartedAt(long t) { startedAt.set(t); }

    public int getDurationMin() { return durationMin.get(); }
    public IntegerProperty durationMinProperty() { return durationMin; }
    public void setDurationMin(int d) { durationMin.set(d); }

    public int getFrame() { return frame.get(); }
    public IntegerProperty frameProperty() { return frame; }
    public void setFrame(int f) { frame.set(f); }

    public int getScore() { return score.get(); }
    public IntegerProperty scoreProperty() { return score; }
    public void setScore(int s) { score.set(s); }

    public int getHourly() { return hourly.get(); }
    public IntegerProperty hourlyProperty() { return hourly; }
    public void setHourly(int h) { hourly.set(h); }

    public String getNote() { return note.get(); }
    public StringProperty noteProperty() { return note; }
    public void setNote(String n) { note.set(n); }
}
