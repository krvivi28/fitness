package com.fitness.manager;

import com.fitness.exception.FitnessException;
import com.fitness.model.*;
import com.fitness.service.BookingService;
import com.fitness.service.ClassService;
import com.fitness.service.UserService;

import java.time.LocalDateTime;
import java.util.List;

public class FitnessManager {
    private final UserService userService;
    private final ClassService classService;
    private final BookingService bookingService;
    
    public FitnessManager() {
        this.userService = new UserService();
        this.classService = new ClassService();
        this.bookingService = new BookingService(userService, classService);
    }
    
    public User registerUser(String email, String password, String name, UserTier tier) throws FitnessException {
        return userService.register(email, password, name, tier);
    }
    
    public User loginUser(String email, String password) throws FitnessException {
        return userService.login(email, password);
    }
    
    public FitnessClass createClass(String name, ClassType type, LocalDateTime startTime, 
                                   LocalDateTime endTime, int capacity, String instructor) throws FitnessException {
        return classService.createClass(name, type, startTime, endTime, capacity, instructor);
    }
    
    public void cancelClass(String classId) throws FitnessException {
        classService.cancelClass(classId);
        bookingService.cancelClassBookings(classId);
    }
    
    public Booking bookClass(String userId, String classId) throws FitnessException {
        return bookingService.bookClass(userId, classId);
    }
    
    public WaitlistEntry joinWaitlist(String userId, String classId) throws FitnessException {
        return bookingService.addToWaitlist(userId, classId);
    }
    
    public void cancelBooking(String userId, String classId) throws FitnessException {
        bookingService.cancelBooking(userId, classId);
    }
    
    public List<FitnessClass> getAvailableClasses() {
        return classService.getAvailableClasses();
    }
    
    public List<FitnessClass> getClassesByType(ClassType type) {
        return classService.getClassesByType(type);
    }
    
    public List<Booking> getUserBookings(String userId) {
        return bookingService.getUserBookings(userId);
    }
    
    public List<WaitlistEntry> getClassWaitlist(String classId) {
        return bookingService.getWaitlistForClass(classId);
    }
    
    public int getAvailableSpots(String classId) throws FitnessException {
        return bookingService.getAvailableSpots(classId);
    }
    
    public User getUserById(String userId) throws FitnessException {
        return userService.getUserById(userId);
    }
    
    public FitnessClass getClassById(String classId) throws FitnessException {
        return classService.getClassById(classId);
    }
    
    public boolean hasActiveBooking(String userId, String classId) {
        return bookingService.hasActiveBooking(userId, classId);
    }
    
    public boolean isOnWaitlist(String userId, String classId) {
        return bookingService.isOnWaitlist(userId, classId);
    }
}