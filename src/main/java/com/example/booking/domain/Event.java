package com.example.booking.domain;

import java.time.OffsetDateTime;

/** Fila de la tabla {@code events}. Bean de mapeo MyBatis. */
public class Event {

    private Long id;
    private String name;
    private String description;
    private int capacity;
    private int reservedCount;
    private OffsetDateTime startsAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getReservedCount() { return reservedCount; }
    public void setReservedCount(int reservedCount) { this.reservedCount = reservedCount; }

    public OffsetDateTime getStartsAt() { return startsAt; }
    public void setStartsAt(OffsetDateTime startsAt) { this.startsAt = startsAt; }
}