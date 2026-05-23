package com.cyberbowl.model;

import javafx.beans.property.*;

public class Reservation {
    public enum Status { CONFIRMED, PENDING, CANCELLED }

    private final StringProperty id = new SimpleStringProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty date = new SimpleStringProperty();
    private final StringProperty time = new SimpleStringProperty();
    private final IntegerProperty size = new SimpleIntegerProperty();
    private final IntegerProperty lanes = new SimpleIntegerProperty();
    private final ObjectProperty<Status> status = new SimpleObjectProperty<>(Status.CONFIRMED);
    private final StringProperty notes = new SimpleStringProperty("");

    public Reservation(String id, String name, String date, String time,
                       int size, int lanes, Status status, String notes) {
        this.id.set(id);
        this.name.set(name);
        this.date.set(date);
        this.time.set(time);
        this.size.set(size);
        this.lanes.set(lanes);
        this.status.set(status);
        this.notes.set(notes);
    }

    public String getId() { return id.get(); }
    public String getName() { return name.get(); }
    public String getDate() { return date.get(); }
    public String getTime() { return time.get(); }
    public int getSize() { return size.get(); }
    public int getLanes() { return lanes.get(); }
    public Status getStatus() { return status.get(); }
    public String getNotes() { return notes.get(); }
    public StringProperty nameProperty() { return name; }
}
