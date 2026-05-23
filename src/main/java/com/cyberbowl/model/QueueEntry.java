package com.cyberbowl.model;

import javafx.beans.property.*;

public class QueueEntry {
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty phone = new SimpleStringProperty();
    private final IntegerProperty size = new SimpleIntegerProperty();
    private final LongProperty joinedAt = new SimpleLongProperty();
    private final BooleanProperty notified = new SimpleBooleanProperty(false);
    private final StringProperty code = new SimpleStringProperty();

    public QueueEntry(String name, String phone, int size, long joinedAt, boolean notified, String code) {
        this.name.set(name);
        this.phone.set(phone);
        this.size.set(size);
        this.joinedAt.set(joinedAt);
        this.notified.set(notified);
        this.code.set(code);
    }

    public String getName() { return name.get(); }
    public StringProperty nameProperty() { return name; }

    public String getPhone() { return phone.get(); }
    public StringProperty phoneProperty() { return phone; }

    public int getSize() { return size.get(); }
    public IntegerProperty sizeProperty() { return size; }

    public long getJoinedAt() { return joinedAt.get(); }
    public LongProperty joinedAtProperty() { return joinedAt; }

    public boolean isNotified() { return notified.get(); }
    public BooleanProperty notifiedProperty() { return notified; }
    public void setNotified(boolean v) { notified.set(v); }

    public String getCode() { return code.get(); }
    public StringProperty codeProperty() { return code; }
}
