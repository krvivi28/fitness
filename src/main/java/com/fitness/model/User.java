package com.fitness.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class User {
    private final String userId;
    private final String email;
    private final String password;
    private final String name;
    private final UserTier tier;
    private final LocalDateTime registrationDate;
    private int currentBookings;
    
    public User(String userId, String email, String password, String name, UserTier tier) {
        this.userId = userId;
        this.email = email;
        this.password = password;
        this.name = name;
        this.tier = tier;
        this.registrationDate = LocalDateTime.now();
        this.currentBookings = 0;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public String getEmail() {
        return email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public String getName() {
        return name;
    }
    
    public UserTier getTier() {
        return tier;
    }
    
    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }
    
    public int getCurrentBookings() {
        return currentBookings;
    }
    
    public void incrementBookings() {
        this.currentBookings++;
    }
    
    public void decrementBookings() {
        if (this.currentBookings > 0) {
            this.currentBookings--;
        }
    }
    
    public boolean canBook() {
        return currentBookings < tier.getBookingLimit();
    }
    
    public int getAvailableBookings() {
        return tier.getBookingLimit() - currentBookings;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(userId, user.userId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }
    
    @Override
    public String toString() {
        return String.format("User{id='%s', name='%s', tier=%s, bookings=%d/%d}", 
                           userId, name, tier, currentBookings, tier.getBookingLimit());
    }
}