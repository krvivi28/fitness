package com.fitness.demo;

import com.fitness.exception.FitnessException;
import com.fitness.manager.FitnessManager;
import com.fitness.model.*;

import java.time.LocalDateTime;

public class ErrorHandlingTest {
    public static void main(String[] args) {
        System.out.println("=== TESTING ERROR HANDLING AND EDGE CASES ===\n");
        
        FitnessManager manager = new FitnessManager();
        int testsRun = 0;
        int testsPassed = 0;
        
        try {
            testsRun++; testsPassed += testDuplicateRegistration(manager);
            testsRun++; testsPassed += testInvalidLogin(manager);
            testsRun++; testsPassed += testNonExistentUser(manager);
            testsRun++; testsPassed += testInvalidClassTimes(manager);
            testsRun++; testsPassed += testZeroCapacityClass(manager);
            testsRun++; testsPassed += testBookingNonExistentClass(manager);
            testsRun++; testsPassed += testBookingNonExistentUser(manager);
            testsRun++; testsPassed += testDoubleBooking(manager);
            testsRun++; testsPassed += testCancelNonExistentBooking(manager);
            testsRun++; testsPassed += testTierLimitExceeded(manager);
            testsRun++; testsPassed += testWaitlistOnNonExistentClass(manager);
            testsRun++; testsPassed += testCancelClassWithBookings(manager);
            
            System.out.println("\n=== ERROR HANDLING TEST RESULTS ===");
            System.out.println("Tests Run: " + testsRun);
            System.out.println("Tests Passed: " + testsPassed);
            System.out.println("Tests Failed: " + (testsRun - testsPassed));
            
            if (testsPassed == testsRun) {
                System.out.println("🎉 ALL ERROR HANDLING TESTS PASSED!");
            } else {
                System.out.println("❌ Some error handling tests failed!");
            }
            
        } catch (Exception e) {
            System.err.println("❌ UNEXPECTED ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static int testDuplicateRegistration(FitnessManager manager) {
        System.out.println("Testing: Duplicate email registration");
        try {
            manager.registerUser("duplicate@test.com", "pass1", "User 1", UserTier.GOLD);
            manager.registerUser("duplicate@test.com", "pass2", "User 2", UserTier.SILVER);
            System.out.println("❌ Should have thrown exception for duplicate email");
            return 0;
        } catch (FitnessException e) {
            if (e.getMessage().contains("already exists")) {
                System.out.println("✓ Duplicate registration properly rejected");
                return 1;
            } else {
                System.out.println("❌ Wrong error message: " + e.getMessage());
                return 0;
            }
        }
    }
    
    private static int testInvalidLogin(FitnessManager manager) {
        System.out.println("Testing: Invalid login credentials");
        try {
            manager.registerUser("login@test.com", "correctpass", "Login User", UserTier.PLATINUM);
            manager.loginUser("login@test.com", "wrongpass");
            System.out.println("❌ Should have thrown exception for wrong password");
            return 0;
        } catch (FitnessException e) {
            if (e.getMessage().contains("Invalid password")) {
                System.out.println("✓ Invalid password properly rejected");
                return 1;
            } else {
                System.out.println("❌ Wrong error message: " + e.getMessage());
                return 0;
            }
        }
    }
    
    private static int testNonExistentUser(FitnessManager manager) {
        System.out.println("Testing: Non-existent user operations");
        try {
            manager.getUserById("INVALID_USER_ID");
            System.out.println("❌ Should have thrown exception for non-existent user");
            return 0;
        } catch (FitnessException e) {
            if (e.getMessage().contains("not found")) {
                System.out.println("✓ Non-existent user properly handled");
                return 1;
            } else {
                System.out.println("❌ Wrong error message: " + e.getMessage());
                return 0;
            }
        }
    }
    
    private static int testInvalidClassTimes(FitnessManager manager) {
        System.out.println("Testing: Invalid class time ranges");
        try {
            LocalDateTime now = LocalDateTime.now();
            manager.createClass(
                "Invalid Time Class", ClassType.YOGA,
                now.plusHours(2), // Start after end
                now.plusHours(1), // End before start
                5, "Test Instructor"
            );
            System.out.println("❌ Should have thrown exception for invalid time range");
            return 0;
        } catch (FitnessException e) {
            if (e.getMessage().contains("Start time cannot be after end time")) {
                System.out.println("✓ Invalid time range properly rejected");
                return 1;
            } else {
                System.out.println("❌ Wrong error message: " + e.getMessage());
                return 0;
            }
        }
    }
    
    private static int testZeroCapacityClass(FitnessManager manager) {
        System.out.println("Testing: Zero capacity class creation");
        try {
            LocalDateTime future = LocalDateTime.now().plusDays(1);
            manager.createClass(
                "Zero Capacity Class", ClassType.GYM,
                future.withHour(10).withMinute(0),
                future.withHour(11).withMinute(0),
                0, "Test Instructor"
            );
            System.out.println("❌ Should have thrown exception for zero capacity");
            return 0;
        } catch (FitnessException e) {
            if (e.getMessage().contains("must be positive")) {
                System.out.println("✓ Zero capacity properly rejected");
                return 1;
            } else {
                System.out.println("❌ Wrong error message: " + e.getMessage());
                return 0;
            }
        }
    }
    
    private static int testBookingNonExistentClass(FitnessManager manager) {
        System.out.println("Testing: Booking non-existent class");
        try {
            User user = manager.registerUser("booking@test.com", "pass", "Booking User", UserTier.GOLD);
            manager.bookClass(user.getUserId(), "INVALID_CLASS_ID");
            System.out.println("❌ Should have thrown exception for non-existent class");
            return 0;
        } catch (FitnessException e) {
            if (e.getMessage().contains("not found")) {
                System.out.println("✓ Non-existent class booking properly rejected");
                return 1;
            } else {
                System.out.println("❌ Wrong error message: " + e.getMessage());
                return 0;
            }
        }
    }
    
    private static int testBookingNonExistentUser(FitnessManager manager) {
        System.out.println("Testing: Booking with non-existent user");
        try {
            LocalDateTime future = LocalDateTime.now().plusDays(1);
            FitnessClass testClass = manager.createClass(
                "User Test Class", ClassType.DANCE,
                future.withHour(15).withMinute(0),
                future.withHour(16).withMinute(0),
                5, "Test Instructor"
            );
            manager.bookClass("INVALID_USER_ID", testClass.getClassId());
            System.out.println("❌ Should have thrown exception for non-existent user");
            return 0;
        } catch (FitnessException e) {
            if (e.getMessage().contains("not found")) {
                System.out.println("✓ Non-existent user booking properly rejected");
                return 1;
            } else {
                System.out.println("❌ Wrong error message: " + e.getMessage());
                return 0;
            }
        }
    }
    
    private static int testDoubleBooking(FitnessManager manager) {
        System.out.println("Testing: Double booking same class");
        try {
            User user = manager.registerUser("double@test.com", "pass", "Double User", UserTier.PLATINUM);
            LocalDateTime future = LocalDateTime.now().plusDays(1);
            FitnessClass testClass = manager.createClass(
                "Double Book Class", ClassType.PILATES,
                future.withHour(12).withMinute(0),
                future.withHour(13).withMinute(0),
                5, "Test Instructor"
            );
            
            manager.bookClass(user.getUserId(), testClass.getClassId()); // First booking
            manager.bookClass(user.getUserId(), testClass.getClassId()); // Second booking
            System.out.println("❌ Should have thrown exception for double booking");
            return 0;
        } catch (FitnessException e) {
            if (e.getMessage().contains("already has an active booking")) {
                System.out.println("✓ Double booking properly rejected");
                return 1;
            } else {
                System.out.println("❌ Wrong error message: " + e.getMessage());
                return 0;
            }
        }
    }
    
    private static int testCancelNonExistentBooking(FitnessManager manager) {
        System.out.println("Testing: Cancel non-existent booking");
        try {
            User user = manager.registerUser("cancel@test.com", "pass", "Cancel User", UserTier.GOLD);
            LocalDateTime future = LocalDateTime.now().plusDays(1);
            FitnessClass testClass = manager.createClass(
                "Cancel Test Class", ClassType.CARDIO,
                future.withHour(17).withMinute(0),
                future.withHour(18).withMinute(0),
                5, "Test Instructor"
            );
            
            manager.cancelBooking(user.getUserId(), testClass.getClassId());
            System.out.println("❌ Should have thrown exception for non-existent booking");
            return 0;
        } catch (FitnessException e) {
            if (e.getMessage().contains("No active booking found")) {
                System.out.println("✓ Non-existent booking cancellation properly rejected");
                return 1;
            } else {
                System.out.println("❌ Wrong error message: " + e.getMessage());
                return 0;
            }
        }
    }
    
    private static int testTierLimitExceeded(FitnessManager manager) {
        System.out.println("Testing: Tier limit exceeded");
        try {
            User silverUser = manager.registerUser("tier@test.com", "pass", "Tier User", UserTier.SILVER);
            
            // Create enough classes for testing
            LocalDateTime future = LocalDateTime.now().plusDays(1);
            for (int i = 0; i < 4; i++) {
                FitnessClass testClass = manager.createClass(
                    "Tier Test Class " + i, ClassType.STRENGTH_TRAINING,
                    future.plusHours(i).withMinute(0),
                    future.plusHours(i).withMinute(30),
                    10, "Test Instructor " + i
                );
                
                try {
                    manager.bookClass(silverUser.getUserId(), testClass.getClassId());
                } catch (FitnessException e) {
                    if (e.getMessage().contains("reached booking limit")) {
                        System.out.println("✓ Tier limit properly enforced");
                        return 1;
                    }
                }
            }
            
            System.out.println("❌ Should have hit tier limit for Silver user (3 classes)");
            return 0;
        } catch (FitnessException e) {
            System.out.println("❌ Unexpected error: " + e.getMessage());
            return 0;
        }
    }
    
    private static int testWaitlistOnNonExistentClass(FitnessManager manager) {
        System.out.println("Testing: Waitlist for non-existent class");
        try {
            User user = manager.registerUser("waitlist@test.com", "pass", "Waitlist User", UserTier.PLATINUM);
            manager.joinWaitlist(user.getUserId(), "INVALID_CLASS_ID");
            System.out.println("❌ Should have thrown exception for non-existent class");
            return 0;
        } catch (FitnessException e) {
            if (e.getMessage().contains("not found")) {
                System.out.println("✓ Waitlist for non-existent class properly rejected");
                return 1;
            } else {
                System.out.println("❌ Wrong error message: " + e.getMessage());
                return 0;
            }
        }
    }
    
    private static int testCancelClassWithBookings(FitnessManager manager) {
        System.out.println("Testing: Cancel class with existing bookings");
        try {
            User user = manager.registerUser("classcancel@test.com", "pass", "Class Cancel User", UserTier.GOLD);
            LocalDateTime future = LocalDateTime.now().plusDays(1);
            FitnessClass testClass = manager.createClass(
                "Cancel This Class", ClassType.YOGA,
                future.withHour(8).withMinute(0),
                future.withHour(9).withMinute(0),
                3, "Cancel Instructor"
            );
            
            // Book the class
            manager.bookClass(user.getUserId(), testClass.getClassId());
            
            // Cancel the class (admin operation)
            manager.cancelClass(testClass.getClassId());
            
            // Verify user's booking count was restored
            User updatedUser = manager.getUserById(user.getUserId());
            if (updatedUser.getCurrentBookings() == 0) {
                System.out.println("✓ Class cancellation properly handled, user quota restored");
                return 1;
            } else {
                System.out.println("❌ User quota not restored after class cancellation");
                return 0;
            }
        } catch (FitnessException e) {
            System.out.println("❌ Error testing class cancellation: " + e.getMessage());
            return 0;
        }
    }
}