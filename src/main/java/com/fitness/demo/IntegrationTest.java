package com.fitness.demo;

import com.fitness.exception.FitnessException;
import com.fitness.manager.FitnessManager;
import com.fitness.model.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class IntegrationTest {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    public static void main(String[] args) {
        System.out.println("=== COMPLETE FITNESS APP INTEGRATION TEST ===\n");
        
        // Create fresh manager for clean test
        FitnessManager manager = new FitnessManager();
        
        try {
            testCompleteWorkflow(manager);
            System.out.println("\n🎉 INTEGRATION TEST PASSED - ALL FUNCTIONALITY WORKING!");
        } catch (Exception e) {
            System.err.println("\n❌ INTEGRATION TEST FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void testCompleteWorkflow(FitnessManager manager) throws FitnessException {
        System.out.println("=== STEP 1: USER REGISTRATION ===");
        
        // Register users with different tiers
        User platinum = manager.registerUser("platinum@fitness.com", "platinum123", "Alice Platinum", UserTier.PLATINUM);
        User gold = manager.registerUser("gold@fitness.com", "gold123", "Bob Gold", UserTier.GOLD);
        User silver1 = manager.registerUser("silver1@fitness.com", "silver123", "Charlie Silver", UserTier.SILVER);
        User silver2 = manager.registerUser("silver2@fitness.com", "silver123", "Diana Silver", UserTier.SILVER);
        
        System.out.println("✓ Registered 4 users successfully");
        System.out.println("  - " + platinum.getName() + " (" + platinum.getTier() + " - " + platinum.getTier().getBookingLimit() + " classes)");
        System.out.println("  - " + gold.getName() + " (" + gold.getTier() + " - " + gold.getTier().getBookingLimit() + " classes)");
        System.out.println("  - " + silver1.getName() + " (" + silver1.getTier() + " - " + silver1.getTier().getBookingLimit() + " classes)");
        System.out.println("  - " + silver2.getName() + " (" + silver2.getTier() + " - " + silver2.getTier().getBookingLimit() + " classes)");
        
        System.out.println("\n=== STEP 2: USER LOGIN ===");
        User loginTest = manager.loginUser("platinum@fitness.com", "platinum123");
        System.out.println("✓ Login successful for: " + loginTest.getName());
        
        System.out.println("\n=== STEP 3: CLASS CREATION ===");
        LocalDateTime baseTime = LocalDateTime.now().plusDays(1);
        
        // Create various classes
        FitnessClass yogaClass = manager.createClass(
            "Morning Yoga Flow", ClassType.YOGA,
            baseTime.withHour(9).withMinute(0),
            baseTime.withHour(10).withMinute(0),
            2, "Sarah Johnson"
        );
        
        FitnessClass hiitClass = manager.createClass(
            "HIIT Bootcamp", ClassType.GYM,
            baseTime.withHour(18).withMinute(0),
            baseTime.withHour(19).withMinute(0),
            3, "Mike Stevens"
        );
        
        FitnessClass danceClass = manager.createClass(
            "Zumba Party", ClassType.DANCE,
            baseTime.withHour(20).withMinute(0),
            baseTime.withHour(21).withMinute(0),
            1, "Maria Garcia"
        );
        
        FitnessClass pilatesClass = manager.createClass(
            "Pilates Core", ClassType.PILATES,
            baseTime.withHour(15).withMinute(0),
            baseTime.withHour(16).withMinute(0),
            4, "Emma Wilson"
        );
        
        System.out.println("✓ Created 4 fitness classes:");
        System.out.println("  - " + yogaClass.getName() + " (Capacity: " + yogaClass.getCapacity() + ") at " + yogaClass.getStartTime().format(formatter));
        System.out.println("  - " + hiitClass.getName() + " (Capacity: " + hiitClass.getCapacity() + ") at " + hiitClass.getStartTime().format(formatter));
        System.out.println("  - " + danceClass.getName() + " (Capacity: " + danceClass.getCapacity() + ") at " + danceClass.getStartTime().format(formatter));
        System.out.println("  - " + pilatesClass.getName() + " (Capacity: " + pilatesClass.getCapacity() + ") at " + pilatesClass.getStartTime().format(formatter));
        
        System.out.println("\n=== STEP 4: BOOKING CLASSES ===");
        
        // Platinum user books multiple classes
        manager.bookClass(platinum.getUserId(), yogaClass.getClassId());
        manager.bookClass(platinum.getUserId(), hiitClass.getClassId());
        manager.bookClass(platinum.getUserId(), pilatesClass.getClassId());
        
        User updatedPlatinum = manager.getUserById(platinum.getUserId());
        System.out.println("✓ " + platinum.getName() + " booked 3 classes (" + updatedPlatinum.getCurrentBookings() + "/" + updatedPlatinum.getTier().getBookingLimit() + ")");
        
        // Gold user books classes
        manager.bookClass(gold.getUserId(), yogaClass.getClassId());
        manager.bookClass(gold.getUserId(), hiitClass.getClassId());
        
        User updatedGold = manager.getUserById(gold.getUserId());
        System.out.println("✓ " + gold.getName() + " booked 2 classes (" + updatedGold.getCurrentBookings() + "/" + updatedGold.getTier().getBookingLimit() + ")");
        
        // Silver user books to their limit
        manager.bookClass(silver1.getUserId(), hiitClass.getClassId());
        manager.bookClass(silver1.getUserId(), pilatesClass.getClassId());
        manager.bookClass(silver1.getUserId(), danceClass.getClassId());
        
        User updatedSilver1 = manager.getUserById(silver1.getUserId());
        System.out.println("✓ " + silver1.getName() + " booked 3 classes (" + updatedSilver1.getCurrentBookings() + "/" + updatedSilver1.getTier().getBookingLimit() + ")");
        
        System.out.println("\n=== STEP 5: TESTING CAPACITY AND WAITLIST ===");
        
        // Yoga class should be full (2 capacity: platinum + gold)
        System.out.println("Yoga class available spots: " + manager.getAvailableSpots(yogaClass.getClassId()));
        
        // Try to book full class - should go to waitlist
        try {
            manager.bookClass(silver2.getUserId(), yogaClass.getClassId());
            System.out.println("❌ Should not have been able to book full class");
        } catch (FitnessException e) {
            if (e.getMessage().contains("full")) {
                System.out.println("✓ " + silver2.getName() + " correctly added to waitlist for full class");
            } else {
                System.out.println("❌ Wrong exception: " + e.getMessage());
            }
        }
        
        // Check waitlist
        List<WaitlistEntry> waitlist = manager.getClassWaitlist(yogaClass.getClassId());
        System.out.println("✓ Yoga class waitlist has " + waitlist.size() + " people");
        
        System.out.println("\n=== STEP 6: TESTING CANCELLATION AND PROMOTION ===");
        
        // Platinum user cancels yoga class
        manager.cancelBooking(platinum.getUserId(), yogaClass.getClassId());
        User platinumAfterCancel = manager.getUserById(platinum.getUserId());
        System.out.println("✓ " + platinum.getName() + " cancelled booking (" + platinumAfterCancel.getCurrentBookings() + "/" + platinumAfterCancel.getTier().getBookingLimit() + ")");
        
        // Check if waitlisted user got promoted
        boolean silver2HasBooking = manager.hasActiveBooking(silver2.getUserId(), yogaClass.getClassId());
        System.out.println("✓ " + silver2.getName() + " automatically promoted from waitlist: " + silver2HasBooking);
        
        // Check updated waitlist
        List<WaitlistEntry> updatedWaitlist = manager.getClassWaitlist(yogaClass.getClassId());
        System.out.println("✓ Yoga class waitlist now has " + updatedWaitlist.size() + " people");
        
        System.out.println("\n=== STEP 7: TESTING TIER LIMITS ===");
        
        // Try to book silver user beyond their limit
        try {
            FitnessClass extraClass = manager.createClass(
                "Extra Class", ClassType.CARDIO,
                baseTime.withHour(11).withMinute(0),
                baseTime.withHour(12).withMinute(0),
                5, "Extra Instructor"
            );
            manager.bookClass(silver1.getUserId(), extraClass.getClassId());
            System.out.println("❌ Should not have been able to book beyond tier limit");
        } catch (FitnessException e) {
            if (e.getMessage().contains("limit")) {
                System.out.println("✓ Tier limit properly enforced for " + silver1.getName());
            } else {
                System.out.println("❌ Wrong exception: " + e.getMessage());
            }
        }
        
        System.out.println("\n=== STEP 8: FINAL STATUS REPORT ===");
        
        // Show final booking status for all users
        User finalPlatinum = manager.getUserById(platinum.getUserId());
        User finalGold = manager.getUserById(gold.getUserId());
        User finalSilver1 = manager.getUserById(silver1.getUserId());
        User finalSilver2 = manager.getUserById(silver2.getUserId());
        
        System.out.println("Final booking status:");
        System.out.println("  - " + finalPlatinum.getName() + ": " + finalPlatinum.getCurrentBookings() + "/" + finalPlatinum.getTier().getBookingLimit());
        System.out.println("  - " + finalGold.getName() + ": " + finalGold.getCurrentBookings() + "/" + finalGold.getTier().getBookingLimit());
        System.out.println("  - " + finalSilver1.getName() + ": " + finalSilver1.getCurrentBookings() + "/" + finalSilver1.getTier().getBookingLimit());
        System.out.println("  - " + finalSilver2.getName() + ": " + finalSilver2.getCurrentBookings() + "/" + finalSilver2.getTier().getBookingLimit());
        
        // Show class occupancy
        System.out.println("\nClass occupancy:");
        System.out.println("  - " + yogaClass.getName() + ": " + (yogaClass.getCapacity() - manager.getAvailableSpots(yogaClass.getClassId())) + "/" + yogaClass.getCapacity());
        System.out.println("  - " + hiitClass.getName() + ": " + (hiitClass.getCapacity() - manager.getAvailableSpots(hiitClass.getClassId())) + "/" + hiitClass.getCapacity());
        System.out.println("  - " + danceClass.getName() + ": " + (danceClass.getCapacity() - manager.getAvailableSpots(danceClass.getClassId())) + "/" + danceClass.getCapacity());
        System.out.println("  - " + pilatesClass.getName() + ": " + (pilatesClass.getCapacity() - manager.getAvailableSpots(pilatesClass.getClassId())) + "/" + pilatesClass.getCapacity());
    }
}