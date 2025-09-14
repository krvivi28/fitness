package com.fitness.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Booking {
    private final String bookingId;
    private final String userId;
    private final String classId;
    private final LocalDateTime bookingTime;
    private boolean cancelled;
    
    public Booking(String bookingId, String userId, String classId) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.classId = classId;
        this.bookingTime = LocalDateTime.now();
        this.cancelled = false;
    }
    
    public String getBookingId() {
        return bookingId;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public String getClassId() {
        return classId;
    }
    
    public LocalDateTime getBookingTime() {
        return bookingTime;
    }
    
    public boolean isCancelled() {
        return cancelled;
    }
    
    public void cancel() {
        this.cancelled = true;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Booking booking = (Booking) o;
        return Objects.equals(bookingId, booking.bookingId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(bookingId);
    }
    
    @Override
    public String toString() {
        return String.format("Booking{id='%s', userId='%s', classId='%s', time=%s, cancelled=%s}", 
                           bookingId, userId, classId, bookingTime, cancelled);
    }
}