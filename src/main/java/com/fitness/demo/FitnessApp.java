package com.fitness.demo;

import com.fitness.exception.FitnessException;
import com.fitness.manager.FitnessManager;
import com.fitness.model.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FitnessApp {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    public static void main(String[] args) {
        FitnessManager manager = new FitnessManager();
        
        System.out.println("=== Fitness Class Booking System Demo ===\n");
        
        try {
            demonstrateUserRegistration(manager);
            demonstrateClassCreation(manager);
            demonstrateBookingSystem(manager);
            demonstrateWaitlistSystem(manager);
            demonstrateCancellation(manager);
            demonstrateTierLimits(manager);
            
        } catch (FitnessException e) {
            System.err.println("Demo error: " + e.getMessage());
        }
    }
    
    private static void demonstrateUserRegistration(FitnessManager manager) throws FitnessException {
        System.out.println("1. USER REGISTRATION");
        System.out.println("--------------------");
        
        User platinum = manager.registerUser("john@example.com", "password123", "John Doe", UserTier.PLATINUM);
        User gold = manager.registerUser("jane@example.com", "password123", "Jane Smith", UserTier.GOLD);
        User silver = manager.registerUser("bob@example.com", "password123", "Bob Johnson", UserTier.SILVER);
        
        System.out.println("Registered users:");
        System.out.println("- " + platinum);
        System.out.println("- " + gold);
        System.out.println("- " + silver);
        System.out.println();
        
        User loginTest = manager.loginUser("john@example.com", "password123");
        System.out.println("Login successful for: " + loginTest.getName());
        System.out.println();
    }
    
    private static void demonstrateClassCreation(FitnessManager manager) throws FitnessException {
        System.out.println("2. CLASS CREATION");
        System.out.println("-----------------");
        
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1);
        
        FitnessClass yogaClass = manager.createClass(
            "Morning Yoga", ClassType.YOGA, 
            tomorrow.withHour(9).withMinute(0), 
            tomorrow.withHour(10).withMinute(0), 
            2, "Sarah Wilson"
        );
        
        FitnessClass gymClass = manager.createClass(
            "HIIT Training", ClassType.GYM, 
            tomorrow.withHour(18).withMinute(0), 
            tomorrow.withHour(19).withMinute(0), 
            3, "Mike Johnson"
        );
        
        FitnessClass danceClass = manager.createClass(
            "Zumba Dance", ClassType.DANCE, 
            tomorrow.withHour(20).withMinute(0), 
            tomorrow.withHour(21).withMinute(0), 
            1, "Maria Garcia"
        );
        
        System.out.println("Created classes:");
        System.out.println("- " + yogaClass.getName() + " (" + yogaClass.getStartTime().format(formatter) + 
                         ") - Capacity: " + yogaClass.getCapacity());
        System.out.println("- " + gymClass.getName() + " (" + gymClass.getStartTime().format(formatter) + 
                         ") - Capacity: " + gymClass.getCapacity());
        System.out.println("- " + danceClass.getName() + " (" + danceClass.getStartTime().format(formatter) + 
                         ") - Capacity: " + danceClass.getCapacity());
        System.out.println();
    }
    
    private static void demonstrateBookingSystem(FitnessManager manager) throws FitnessException {
        System.out.println("3. BOOKING SYSTEM");
        System.out.println("-----------------");
        
        List<FitnessClass> availableClasses = manager.getAvailableClasses();
        FitnessClass yogaClass = availableClasses.get(0);
        FitnessClass gymClass = availableClasses.get(1);
        
        User john = manager.loginUser("john@example.com", "password123");
        User jane = manager.loginUser("jane@example.com", "password123");
        
        Booking booking1 = manager.bookClass(john.getUserId(), yogaClass.getClassId());
        Booking booking2 = manager.bookClass(jane.getUserId(), yogaClass.getClassId());
        
        System.out.println("Bookings made:");
        System.out.println("- " + john.getName() + " booked " + yogaClass.getName());
        System.out.println("- " + jane.getName() + " booked " + yogaClass.getName());
        
        System.out.println("Available spots in " + yogaClass.getName() + ": " + 
                         manager.getAvailableSpots(yogaClass.getClassId()));
        System.out.println();
        
        User updatedJohn = manager.getUserById(john.getUserId());
        System.out.println("John's current bookings: " + updatedJohn.getCurrentBookings() + 
                         "/" + updatedJohn.getTier().getBookingLimit());
        System.out.println();
    }
    
    private static void demonstrateWaitlistSystem(FitnessManager manager) throws FitnessException {
        System.out.println("4. WAITLIST SYSTEM");
        System.out.println("------------------");
        
        List<FitnessClass> availableClasses = manager.getAvailableClasses();
        FitnessClass yogaClass = availableClasses.get(0);
        
        User bob = manager.loginUser("bob@example.com", "password123");
        
        try {
            manager.bookClass(bob.getUserId(), yogaClass.getClassId());
            System.out.println("Bob booked " + yogaClass.getName());
        } catch (FitnessException e) {
            if (e.getMessage().contains("full")) {
                System.out.println("Class is full, Bob was automatically added to waitlist");
            } else {
                System.out.println("Booking failed: " + e.getMessage());
            }
        }
        
        List<WaitlistEntry> waitlist = manager.getClassWaitlist(yogaClass.getClassId());
        System.out.println("Waitlist for " + yogaClass.getName() + ": " + waitlist.size() + " people");
        System.out.println();
    }
    
    private static void demonstrateCancellation(FitnessManager manager) throws FitnessException {
        System.out.println("5. CANCELLATION SYSTEM");
        System.out.println("----------------------");
        
        List<FitnessClass> availableClasses = manager.getAvailableClasses();
        FitnessClass yogaClass = availableClasses.get(0);
        
        User john = manager.loginUser("john@example.com", "password123");
        User bob = manager.loginUser("bob@example.com", "password123");
        
        System.out.println("John cancelling booking for " + yogaClass.getName());
        manager.cancelBooking(john.getUserId(), yogaClass.getClassId());
        
        User updatedJohn = manager.getUserById(john.getUserId());
        System.out.println("John's bookings after cancellation: " + updatedJohn.getCurrentBookings());
        
        System.out.println("Available spots after cancellation: " + 
                         manager.getAvailableSpots(yogaClass.getClassId()));
        
        boolean bobHasBooking = manager.hasActiveBooking(bob.getUserId(), yogaClass.getClassId());
        System.out.println("Bob automatically moved from waitlist: " + bobHasBooking);
        System.out.println();
    }
    
    private static void demonstrateTierLimits(FitnessManager manager) throws FitnessException {
        System.out.println("6. TIER LIMITS");
        System.out.println("--------------");
        
        List<FitnessClass> availableClasses = manager.getAvailableClasses();
        User bob = manager.loginUser("bob@example.com", "password123");
        
        System.out.println("Bob (Silver tier) booking limit: " + bob.getTier().getBookingLimit());
        System.out.println("Current bookings: " + bob.getCurrentBookings());
        
        int bookingsToMake = bob.getAvailableBookings();
        System.out.println("Bob can make " + bookingsToMake + " more bookings");
        
        for (int i = 0; i < Math.min(bookingsToMake, availableClasses.size() - 1); i++) {
            FitnessClass classToBook = availableClasses.get(i + 1);
            try {
                manager.bookClass(bob.getUserId(), classToBook.getClassId());
                System.out.println("Booked: " + classToBook.getName());
            } catch (FitnessException e) {
                System.out.println("Failed to book " + classToBook.getName() + ": " + e.getMessage());
            }
        }
        
        User updatedBob = manager.getUserById(bob.getUserId());
        System.out.println("Final bookings: " + updatedBob.getCurrentBookings() + 
                         "/" + updatedBob.getTier().getBookingLimit());
        System.out.println();
        
        System.out.println("=== Demo completed successfully! ===");
    }
}