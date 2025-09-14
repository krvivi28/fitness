package com.fitness.demo;

import com.fitness.exception.FitnessException;
import com.fitness.manager.FitnessManager;
import com.fitness.model.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ComprehensiveTest {
    private static int testsPassed = 0;
    private static int testsFailed = 0;
    
    public static void main(String[] args) {
        System.out.println("=== COMPREHENSIVE FITNESS APP TEST SUITE ===\n");
        
        FitnessManager manager = new FitnessManager();
        
        testUserRegistrationAndLogin(manager);
        testClassCreationAndManagement(manager);
        testBookingSystemEdgeCases(manager);
        testWaitlistFunctionality(manager);
        testCancellationScenarios(manager);
        testConcurrencyAndEdgeCases(manager);
        
        System.out.println("\n=== TEST RESULTS ===");
        System.out.println("Tests Passed: " + testsPassed);
        System.out.println("Tests Failed: " + testsFailed);
        System.out.println("Total Tests: " + (testsPassed + testsFailed));
        
        if (testsFailed == 0) {
            System.out.println("🎉 ALL TESTS PASSED!");
        } else {
            System.out.println("❌ Some tests failed. Check output above.");
        }
    }
    
    private static void testUserRegistrationAndLogin(FitnessManager manager) {
        System.out.println("1. TESTING USER REGISTRATION AND LOGIN");
        System.out.println("=====================================");
        
        // Test 1: Valid user registration
        try {
            User user = manager.registerUser("test@example.com", "password123", "Test User", UserTier.GOLD);
            assertNotNull(user, "User registration should return user object");
            assertEquals(user.getEmail(), "test@example.com", "Email should match");
            assertEquals(user.getTier(), UserTier.GOLD, "Tier should match");
            assertEquals(user.getCurrentBookings(), 0, "Initial bookings should be 0");
            testsPassed++;
            System.out.println("✓ Valid user registration");
        } catch (Exception e) {
            testsFailed++;
            System.out.println("✗ Valid user registration: " + e.getMessage());
        }
        
        // Test 2: Duplicate email registration
        try {
            manager.registerUser("test@example.com", "password456", "Another User", UserTier.SILVER);
            testsFailed++;
            System.out.println("✗ Duplicate email registration: Should have thrown exception");
        } catch (FitnessException e) {
            testsPassed++;
            System.out.println("✓ Duplicate email registration properly rejected");
        } catch (Exception e) {
            testsFailed++;
            System.out.println("✗ Duplicate email registration: Wrong exception type");
        }
        
        // Test 3: Valid login
        try {
            User loginUser = manager.loginUser("test@example.com", "password123");
            assertNotNull(loginUser, "Login should return user object");
            assertEquals(loginUser.getEmail(), "test@example.com", "Login email should match");
            testsPassed++;
            System.out.println("✓ Valid login");
        } catch (Exception e) {
            testsFailed++;
            System.out.println("✗ Valid login: " + e.getMessage());
        }
        
        // Test 4: Invalid password login
        try {
            manager.loginUser("test@example.com", "wrongpassword");
            testsFailed++;
            System.out.println("✗ Invalid password login: Should have thrown exception");
        } catch (FitnessException e) {
            testsPassed++;
            System.out.println("✓ Invalid password properly rejected");
        } catch (Exception e) {
            testsFailed++;
            System.out.println("✗ Invalid password: Wrong exception type");
        }
        
        // Test 5: Non-existent user login
        try {
            manager.loginUser("nonexistent@example.com", "password123");
            testsFailed++;
            System.out.println("✗ Non-existent user login: Should have thrown exception");
        } catch (FitnessException e) {
            testsPassed++;
            System.out.println("✓ Non-existent user properly rejected");
        } catch (Exception e) {
            testsFailed++;
            System.out.println("✗ Non-existent user: Wrong exception type");
        }
        
        System.out.println();
    }
    
    private static void testClassCreationAndManagement(FitnessManager manager) {
        System.out.println("2. TESTING CLASS CREATION AND MANAGEMENT");
        System.out.println("========================================");
        
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1);
        
        // Test 1: Valid class creation
        try {
            FitnessClass fitnessClass = manager.createClass(
                "Test Yoga", ClassType.YOGA, 
                futureTime.withHour(10).withMinute(0),
                futureTime.withHour(11).withMinute(0),
                5, "Test Instructor"
            );
            assertNotNull(fitnessClass, "Class creation should return class object");
            assertEquals(fitnessClass.getName(), "Test Yoga", "Class name should match");
            assertEquals(fitnessClass.getCapacity(), 5, "Class capacity should match");
            testsPassed++;
            System.out.println("✓ Valid class creation");
        } catch (Exception e) {
            testsFailed++;
            System.out.println("✗ Valid class creation: " + e.getMessage());
        }
        
        // Test 2: Invalid time range (start after end)
        try {
            manager.createClass(
                "Invalid Class", ClassType.GYM,
                futureTime.withHour(12).withMinute(0),
                futureTime.withHour(11).withMinute(0),
                5, "Test Instructor"
            );
            testsFailed++;
            System.out.println("✗ Invalid time range: Should have thrown exception");
        } catch (FitnessException e) {
            testsPassed++;
            System.out.println("✓ Invalid time range properly rejected");
        } catch (Exception e) {
            testsFailed++;
            System.out.println("✗ Invalid time range: Wrong exception type");
        }
        
        // Test 3: Past time scheduling
        try {
            manager.createClass(
                "Past Class", ClassType.DANCE,
                LocalDateTime.now().minusHours(1),
                LocalDateTime.now(),
                5, "Test Instructor"
            );
            testsFailed++;
            System.out.println("✗ Past time scheduling: Should have thrown exception");
        } catch (FitnessException e) {
            testsPassed++;
            System.out.println("✓ Past time scheduling properly rejected");
        } catch (Exception e) {
            testsFailed++;
            System.out.println("✗ Past time scheduling: Wrong exception type");
        }
        
        // Test 4: Invalid capacity
        try {
            manager.createClass(
                "Zero Capacity", ClassType.YOGA,
                futureTime.withHour(14).withMinute(0),
                futureTime.withHour(15).withMinute(0),
                0, "Test Instructor"
            );
            testsFailed++;
            System.out.println("✗ Invalid capacity: Should have thrown exception");
        } catch (FitnessException e) {
            testsPassed++;
            System.out.println("✓ Invalid capacity properly rejected");
        } catch (Exception e) {
            testsFailed++;
            System.out.println("✗ Invalid capacity: Wrong exception type");
        }
        
        System.out.println();
    }
    
    private static void testBookingSystemEdgeCases(FitnessManager manager) {
        System.out.println("3. TESTING BOOKING SYSTEM EDGE CASES");
        System.out.println("====================================");
        
        try {
            // Setup users and classes
            User platinumUser = manager.registerUser("platinum@test.com", "pass", "Platinum User", UserTier.PLATINUM);
            User goldUser = manager.registerUser("gold@test.com", "pass", "Gold User", UserTier.GOLD);
            User silverUser = manager.registerUser("silver@test.com", "pass", "Silver User", UserTier.SILVER);
            
            LocalDateTime futureTime = LocalDateTime.now().plusDays(1);
            FitnessClass testClass = manager.createClass(
                "Booking Test", ClassType.GYM,
                futureTime.withHour(16).withMinute(0),
                futureTime.withHour(17).withMinute(0),
                2, "Test Instructor"
            );
            
            // Test 1: Valid booking
            Booking booking1 = manager.bookClass(platinumUser.getUserId(), testClass.getClassId());
            assertNotNull(booking1, "Booking should be successful");
            assertEquals(manager.getAvailableSpots(testClass.getClassId()), 1, "Available spots should decrease");
            testsPassed++;
            System.out.println("✓ Valid booking");
            
            // Test 2: Fill class to capacity
            manager.bookClass(goldUser.getUserId(), testClass.getClassId());
            assertEquals(manager.getAvailableSpots(testClass.getClassId()), 0, "Class should be full");
            testsPassed++;
            System.out.println("✓ Class fills to capacity correctly");
            
            // Test 3: Booking full class should add to waitlist
            try {
                manager.bookClass(silverUser.getUserId(), testClass.getClassId());
                testsFailed++;
                System.out.println("✗ Booking full class: Should have thrown exception");
            } catch (FitnessException e) {
                if (e.getMessage().contains("full")) {
                    assertTrue(manager.isOnWaitlist(silverUser.getUserId(), testClass.getClassId()), 
                              "User should be on waitlist");
                    testsPassed++;
                    System.out.println("✓ Full class booking adds to waitlist");
                } else {
                    testsFailed++;
                    System.out.println("✗ Booking full class: Wrong exception message");
                }
            }
            
            // Test 4: Double booking same class
            try {
                manager.bookClass(platinumUser.getUserId(), testClass.getClassId());
                testsFailed++;
                System.out.println("✗ Double booking: Should have thrown exception");
            } catch (FitnessException e) {
                testsPassed++;
                System.out.println("✓ Double booking properly rejected");
            }
            
        } catch (Exception e) {
            testsFailed++;
            System.out.println("✗ Booking system setup failed: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    private static void testWaitlistFunctionality(FitnessManager manager) {
        System.out.println("4. TESTING WAITLIST FUNCTIONALITY");
        System.out.println("=================================");
        
        try {
            // Setup for waitlist testing
            User user1 = manager.registerUser("waitlist1@test.com", "pass", "Waitlist User 1", UserTier.GOLD);
            User user2 = manager.registerUser("waitlist2@test.com", "pass", "Waitlist User 2", UserTier.GOLD);
            User user3 = manager.registerUser("waitlist3@test.com", "pass", "Waitlist User 3", UserTier.SILVER);
            
            LocalDateTime futureTime = LocalDateTime.now().plusDays(2);
            FitnessClass waitlistClass = manager.createClass(
                "Waitlist Test", ClassType.DANCE,
                futureTime.withHour(19).withMinute(0),
                futureTime.withHour(20).withMinute(0),
                1, "Waitlist Instructor"
            );
            
            // Fill the class
            manager.bookClass(user1.getUserId(), waitlistClass.getClassId());
            
            // Add users to waitlist
            try {
                manager.bookClass(user2.getUserId(), waitlistClass.getClassId());
            } catch (FitnessException e) {
                // Expected - should be added to waitlist
            }
            
            try {
                manager.bookClass(user3.getUserId(), waitlistClass.getClassId());
            } catch (FitnessException e) {
                // Expected - should be added to waitlist
            }
            
            List<WaitlistEntry> waitlist = manager.getClassWaitlist(waitlistClass.getClassId());
            assertEquals(waitlist.size(), 2, "Waitlist should have 2 users");
            testsPassed++;
            System.out.println("✓ Waitlist properly maintains order");
            
            // Test cancellation and automatic promotion
            manager.cancelBooking(user1.getUserId(), waitlistClass.getClassId());
            
            // Check if first waitlisted user got promoted
            assertTrue(manager.hasActiveBooking(user2.getUserId(), waitlistClass.getClassId()),
                      "First waitlisted user should be promoted");
            
            List<WaitlistEntry> updatedWaitlist = manager.getClassWaitlist(waitlistClass.getClassId());
            assertEquals(updatedWaitlist.size(), 1, "Waitlist should have 1 user remaining");
            testsPassed++;
            System.out.println("✓ Waitlist automatic promotion works");
            
        } catch (Exception e) {
            testsFailed++;
            System.out.println("✗ Waitlist functionality failed: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    private static void testCancellationScenarios(FitnessManager manager) {
        System.out.println("5. TESTING CANCELLATION SCENARIOS");
        System.out.println("=================================");
        
        try {
            User cancelUser = manager.registerUser("cancel@test.com", "pass", "Cancel User", UserTier.PLATINUM);
            
            LocalDateTime futureTime = LocalDateTime.now().plusDays(1);
            FitnessClass cancelClass = manager.createClass(
                "Cancel Test", ClassType.YOGA,
                futureTime.withHour(12).withMinute(0),
                futureTime.withHour(13).withMinute(0),
                3, "Cancel Instructor"
            );
            
            // Book and cancel
            manager.bookClass(cancelUser.getUserId(), cancelClass.getClassId());
            User userBeforeCancel = manager.getUserById(cancelUser.getUserId());
            int bookingsBeforeCancel = userBeforeCancel.getCurrentBookings();
            
            manager.cancelBooking(cancelUser.getUserId(), cancelClass.getClassId());
            
            User userAfterCancel = manager.getUserById(cancelUser.getUserId());
            assertEquals(userAfterCancel.getCurrentBookings(), bookingsBeforeCancel - 1,
                        "Booking count should decrease after cancellation");
            
            assertFalse(manager.hasActiveBooking(cancelUser.getUserId(), cancelClass.getClassId()),
                       "User should not have active booking after cancellation");
            
            testsPassed++;
            System.out.println("✓ Cancellation properly restores quota");
            
            // Test cancelling non-existent booking
            try {
                manager.cancelBooking(cancelUser.getUserId(), cancelClass.getClassId());
                testsFailed++;
                System.out.println("✗ Cancelling non-existent booking: Should have thrown exception");
            } catch (FitnessException e) {
                testsPassed++;
                System.out.println("✓ Cancelling non-existent booking properly rejected");
            }
            
        } catch (Exception e) {
            testsFailed++;
            System.out.println("✗ Cancellation scenario failed: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    private static void testConcurrencyAndEdgeCases(FitnessManager manager) {
        System.out.println("6. TESTING CONCURRENCY AND EDGE CASES");
        System.out.println("=====================================");
        
        try {
            // Test tier limits - create fresh user to avoid conflicts with previous tests
            User silverLimitUser = manager.registerUser("silverlimit@test.com", "pass", "Silver Limit", UserTier.SILVER);
            
            LocalDateTime futureTime = LocalDateTime.now().plusDays(3); // Use different day to avoid conflicts
            
            // Create enough classes to test limits
            for (int i = 0; i < 5; i++) {
                manager.createClass(
                    "Limit Test " + i, ClassType.CARDIO,
                    futureTime.plusHours(i + 10).withMinute(0), // Different time slots
                    futureTime.plusHours(i + 10).withMinute(30),
                    10, "Limit Instructor " + i
                );
            }
            
            List<FitnessClass> allClasses = manager.getAvailableClasses();
            // Get only the new classes we just created
            List<FitnessClass> limitClasses = allClasses.stream()
                .filter(c -> c.getName().startsWith("Limit Test"))
                .limit(5)
                .collect(java.util.stream.Collectors.toList());
            
            // Check initial state
            User initialUser = manager.getUserById(silverLimitUser.getUserId());
            System.out.println("Initial bookings: " + initialUser.getCurrentBookings());
            
            // Book up to Silver tier limit (3 classes)
            int successfulBookings = 0;
            for (int i = 0; i < limitClasses.size(); i++) {
                try {
                    manager.bookClass(silverLimitUser.getUserId(), limitClasses.get(i).getClassId());
                    successfulBookings++;
                    User currentUser = manager.getUserById(silverLimitUser.getUserId());
                    System.out.println("After booking " + (i+1) + ": " + currentUser.getCurrentBookings());
                } catch (FitnessException e) {
                    System.out.println("Booking failed: " + e.getMessage());
                    break;
                }
            }
            
            User updatedSilverUser = manager.getUserById(silverLimitUser.getUserId());
            System.out.println("Final bookings: " + updatedSilverUser.getCurrentBookings());
            System.out.println("Successful bookings: " + successfulBookings);
            
            assertEquals(updatedSilverUser.getCurrentBookings(), 3, "Silver user should have exactly 3 bookings");
            assertEquals(successfulBookings, 3, "Should successfully book exactly 3 classes");
            testsPassed++;
            System.out.println("✓ Tier limits properly enforced");
            
            // Test concurrent bookings
            User concurrentUser1 = manager.registerUser("concurrent1@test.com", "pass", "Concurrent 1", UserTier.GOLD);
            User concurrentUser2 = manager.registerUser("concurrent2@test.com", "pass", "Concurrent 2", UserTier.GOLD);
            
            FitnessClass concurrentClass = manager.createClass(
                "Concurrent Test", ClassType.DANCE,
                futureTime.plusHours(10),
                futureTime.plusHours(11),
                1, "Concurrent Instructor"
            );
            
            CountDownLatch latch = new CountDownLatch(2);
            ExecutorService executor = Executors.newFixedThreadPool(2);
            
            final boolean[] results = new boolean[2];
            
            executor.submit(() -> {
                try {
                    manager.bookClass(concurrentUser1.getUserId(), concurrentClass.getClassId());
                    results[0] = true;
                } catch (FitnessException e) {
                    results[0] = false;
                } finally {
                    latch.countDown();
                }
            });
            
            executor.submit(() -> {
                try {
                    manager.bookClass(concurrentUser2.getUserId(), concurrentClass.getClassId());
                    results[1] = true;
                } catch (FitnessException e) {
                    results[1] = false;
                } finally {
                    latch.countDown();
                }
            });
            
            latch.await(5, TimeUnit.SECONDS);
            executor.shutdown();
            
            // Exactly one should succeed, one should fail (go to waitlist)
            int successCount = (results[0] ? 1 : 0) + (results[1] ? 1 : 0);
            assertEquals(successCount, 1, "Only one concurrent booking should succeed");
            testsPassed++;
            System.out.println("✓ Concurrent booking handling works correctly");
            
        } catch (Exception e) {
            testsFailed++;
            System.out.println("✗ Concurrency test failed: " + e.getMessage());
        }
        
        System.out.println();
    }
    
    // Helper methods for assertions
    private static void assertNotNull(Object obj, String message) {
        if (obj == null) {
            throw new AssertionError(message);
        }
    }
    
    private static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + " - Expected: " + expected + ", Actual: " + actual);
        }
    }
    
    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
    
    private static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }
}