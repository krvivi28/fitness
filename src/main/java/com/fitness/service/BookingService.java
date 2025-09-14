package com.fitness.service;

import com.fitness.exception.FitnessException;
import com.fitness.model.Booking;
import com.fitness.model.FitnessClass;
import com.fitness.model.User;
import com.fitness.model.WaitlistEntry;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

public class BookingService {
    private final Map<String, Booking> bookings = new ConcurrentHashMap<>();
    private final Map<String, Queue<WaitlistEntry>> waitlists = new ConcurrentHashMap<>();
    private final Map<String, Integer> classBookingCounts = new ConcurrentHashMap<>();
    private final ReentrantLock bookingLock = new ReentrantLock();
    
    private final UserService userService;
    private final ClassService classService;
    
    public BookingService(UserService userService, ClassService classService) {
        this.userService = userService;
        this.classService = classService;
    }
    
    public Booking bookClass(String userId, String classId) throws FitnessException {
        bookingLock.lock();
        try {
            User user = userService.getUserById(userId);
            FitnessClass fitnessClass = classService.getClassById(classId);
            
            if (!fitnessClass.isBookable()) {
                throw new FitnessException("Class is not available for booking");
            }
            
            if (!user.canBook()) {
                throw new FitnessException("User has reached booking limit for their tier");
            }
            
            int currentBookings = classBookingCounts.getOrDefault(classId, 0);
            if (currentBookings >= fitnessClass.getCapacity()) {
                addToWaitlist(userId, classId);
                throw new FitnessException("Class is full. Added to waitlist.");
            }
            
            if (hasActiveBooking(userId, classId)) {
                throw new FitnessException("User already has an active booking for this class");
            }
            
            String bookingId = generateBookingId();
            Booking booking = new Booking(bookingId, userId, classId);
            
            bookings.put(bookingId, booking);
            classBookingCounts.put(classId, currentBookings + 1);
            user.incrementBookings();
            
            return booking;
        } finally {
            bookingLock.unlock();
        }
    }
    
    public WaitlistEntry addToWaitlist(String userId, String classId) throws FitnessException {
        User user = userService.getUserById(userId);
        FitnessClass fitnessClass = classService.getClassById(classId);
        
        if (!fitnessClass.isBookable()) {
            throw new FitnessException("Class is not available for waitlisting");
        }
        
        if (hasActiveBooking(userId, classId) || isOnWaitlist(userId, classId)) {
            throw new FitnessException("User already has booking or is on waitlist for this class");
        }
        
        String entryId = generateWaitlistEntryId();
        WaitlistEntry entry = new WaitlistEntry(entryId, userId, classId);
        
        waitlists.computeIfAbsent(classId, k -> new ConcurrentLinkedQueue<>()).offer(entry);
        
        return entry;
    }
    
    public void cancelBooking(String userId, String classId) throws FitnessException {
        bookingLock.lock();
        try {
            Booking booking = getActiveBooking(userId, classId);
            FitnessClass fitnessClass = classService.getClassById(classId);
            
            if (!fitnessClass.canBeCancelled()) {
                throw new FitnessException("Cannot cancel booking less than 30 minutes before class starts");
            }
            
            booking.cancel();
            
            User user = userService.getUserById(userId);
            user.decrementBookings();
            
            int currentBookings = classBookingCounts.get(classId);
            classBookingCounts.put(classId, currentBookings - 1);
            
            processWaitlist(classId);
        } finally {
            bookingLock.unlock();
        }
    }
    
    public void cancelClassBookings(String classId) throws FitnessException {
        bookingLock.lock();
        try {
            List<Booking> classBookings = getBookingsForClass(classId);
            
            for (Booking booking : classBookings) {
                if (!booking.isCancelled()) {
                    booking.cancel();
                    User user = userService.getUserById(booking.getUserId());
                    user.decrementBookings();
                }
            }
            
            classBookingCounts.put(classId, 0);
            waitlists.remove(classId);
        } finally {
            bookingLock.unlock();
        }
    }
    
    private void processWaitlist(String classId) throws FitnessException {
        Queue<WaitlistEntry> waitlist = waitlists.get(classId);
        if (waitlist == null || waitlist.isEmpty()) {
            return;
        }
        
        WaitlistEntry nextEntry = waitlist.poll();
        if (nextEntry != null) {
            try {
                User user = userService.getUserById(nextEntry.getUserId());
                if (user.canBook()) {
                    String bookingId = generateBookingId();
                    Booking booking = new Booking(bookingId, nextEntry.getUserId(), classId);
                    
                    bookings.put(bookingId, booking);
                    int currentBookings = classBookingCounts.get(classId);
                    classBookingCounts.put(classId, currentBookings + 1);
                    user.incrementBookings();
                } else {
                    processWaitlist(classId);
                }
            } catch (FitnessException e) {
                processWaitlist(classId);
            }
        }
    }
    
    public List<Booking> getUserBookings(String userId) {
        return bookings.values().stream()
                .filter(b -> b.getUserId().equals(userId) && !b.isCancelled())
                .collect(Collectors.toList());
    }
    
    public List<Booking> getBookingsForClass(String classId) {
        return bookings.values().stream()
                .filter(b -> b.getClassId().equals(classId))
                .collect(Collectors.toList());
    }
    
    public List<WaitlistEntry> getWaitlistForClass(String classId) {
        Queue<WaitlistEntry> waitlist = waitlists.get(classId);
        return waitlist != null ? waitlist.stream().collect(Collectors.toList()) : List.of();
    }
    
    public int getAvailableSpots(String classId) throws FitnessException {
        FitnessClass fitnessClass = classService.getClassById(classId);
        int bookedSpots = classBookingCounts.getOrDefault(classId, 0);
        return Math.max(0, fitnessClass.getCapacity() - bookedSpots);
    }
    
    public boolean hasActiveBooking(String userId, String classId) {
        return bookings.values().stream()
                .anyMatch(b -> b.getUserId().equals(userId) && 
                         b.getClassId().equals(classId) && 
                         !b.isCancelled());
    }
    
    public boolean isOnWaitlist(String userId, String classId) {
        Queue<WaitlistEntry> waitlist = waitlists.get(classId);
        return waitlist != null && waitlist.stream()
                .anyMatch(entry -> entry.getUserId().equals(userId));
    }
    
    private Booking getActiveBooking(String userId, String classId) throws FitnessException {
        return bookings.values().stream()
                .filter(b -> b.getUserId().equals(userId) && 
                        b.getClassId().equals(classId) && 
                        !b.isCancelled())
                .findFirst()
                .orElseThrow(() -> new FitnessException("No active booking found"));
    }
    
    private String generateBookingId() {
        return "BOOKING_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private String generateWaitlistEntryId() {
        return "WAITLIST_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}