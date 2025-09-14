package com.fitness.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class FitnessClass {
    private final String classId;
    private final String name;
    private final ClassType type;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final int capacity;
    private final String instructor;
    private boolean cancelled;
    
    public FitnessClass(String classId, String name, ClassType type, 
                       LocalDateTime startTime, LocalDateTime endTime, 
                       int capacity, String instructor) {
        this.classId = classId;
        this.name = name;
        this.type = type;
        this.startTime = startTime;
        this.endTime = endTime;
        this.capacity = capacity;
        this.instructor = instructor;
        this.cancelled = false;
    }
    
    public String getClassId() {
        return classId;
    }
    
    public String getName() {
        return name;
    }
    
    public ClassType getType() {
        return type;
    }
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    public int getCapacity() {
        return capacity;
    }
    
    public String getInstructor() {
        return instructor;
    }
    
    public boolean isCancelled() {
        return cancelled;
    }
    
    public void cancel() {
        this.cancelled = true;
    }
    
    public boolean canBeCancelled() {
        return LocalDateTime.now().isBefore(startTime.minusMinutes(30));
    }
    
    public boolean isBookable() {
        return !cancelled && LocalDateTime.now().isBefore(startTime);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FitnessClass that = (FitnessClass) o;
        return Objects.equals(classId, that.classId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(classId);
    }
    
    @Override
    public String toString() {
        return String.format("FitnessClass{id='%s', name='%s', type=%s, time=%s, capacity=%d, instructor='%s', cancelled=%s}", 
                           classId, name, type, startTime, capacity, instructor, cancelled);
    }
}