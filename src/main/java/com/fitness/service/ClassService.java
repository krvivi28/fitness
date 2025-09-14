package com.fitness.service;

import com.fitness.exception.FitnessException;
import com.fitness.model.ClassType;
import com.fitness.model.FitnessClass;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class ClassService {
    private final Map<String, FitnessClass> classes = new ConcurrentHashMap<>();
    
    public FitnessClass createClass(String name, ClassType type, LocalDateTime startTime, 
                                   LocalDateTime endTime, int capacity, String instructor) throws FitnessException {
        if (startTime.isAfter(endTime)) {
            throw new FitnessException("Start time cannot be after end time");
        }
        
        if (startTime.isBefore(LocalDateTime.now())) {
            throw new FitnessException("Cannot schedule class in the past");
        }
        
        if (capacity <= 0) {
            throw new FitnessException("Class capacity must be positive");
        }
        
        String classId = generateClassId();
        FitnessClass fitnessClass = new FitnessClass(classId, name, type, startTime, endTime, capacity, instructor);
        
        classes.put(classId, fitnessClass);
        return fitnessClass;
    }
    
    public void cancelClass(String classId) throws FitnessException {
        FitnessClass fitnessClass = getClassById(classId);
        fitnessClass.cancel();
    }
    
    public FitnessClass getClassById(String classId) throws FitnessException {
        FitnessClass fitnessClass = classes.get(classId);
        if (fitnessClass == null) {
            throw new FitnessException("Class not found");
        }
        return fitnessClass;
    }
    
    public List<FitnessClass> getAllClasses() {
        return classes.values().stream()
                .collect(Collectors.toList());
    }
    
    public List<FitnessClass> getAvailableClasses() {
        return classes.values().stream()
                .filter(FitnessClass::isBookable)
                .collect(Collectors.toList());
    }
    
    public List<FitnessClass> getClassesByType(ClassType type) {
        return classes.values().stream()
                .filter(c -> c.getType() == type && c.isBookable())
                .collect(Collectors.toList());
    }
    
    public List<FitnessClass> getClassesByDateRange(LocalDateTime start, LocalDateTime end) {
        return classes.values().stream()
                .filter(c -> c.getStartTime().isAfter(start) && c.getStartTime().isBefore(end))
                .filter(FitnessClass::isBookable)
                .collect(Collectors.toList());
    }
    
    public boolean classExists(String classId) {
        return classes.containsKey(classId);
    }
    
    private String generateClassId() {
        return "CLASS_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}