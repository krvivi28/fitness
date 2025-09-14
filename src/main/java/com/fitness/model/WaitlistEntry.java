package com.fitness.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class WaitlistEntry {
    private final String entryId;
    private final String userId;
    private final String classId;
    private final LocalDateTime joinTime;
    
    public WaitlistEntry(String entryId, String userId, String classId) {
        this.entryId = entryId;
        this.userId = userId;
        this.classId = classId;
        this.joinTime = LocalDateTime.now();
    }
    
    public String getEntryId() {
        return entryId;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public String getClassId() {
        return classId;
    }
    
    public LocalDateTime getJoinTime() {
        return joinTime;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WaitlistEntry that = (WaitlistEntry) o;
        return Objects.equals(entryId, that.entryId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(entryId);
    }
    
    @Override
    public String toString() {
        return String.format("WaitlistEntry{id='%s', userId='%s', classId='%s', joinTime=%s}", 
                           entryId, userId, classId, joinTime);
    }
}