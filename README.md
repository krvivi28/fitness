# Fitness Class Booking System

A comprehensive Java application for managing fitness class bookings with user tiers, waitlists, and booking management.

## Quick Start

### Prerequisites
- Java 17 or higher
- Command line terminal

### How to Start the Application

1. **Navigate to the project directory:**
   ```bash
   cd ~/Desktop/fitness
   ```

2. **Compile the application:**
   ```bash
   javac -d . src/main/java/com/fitness/**/*.java
   ```

3. **Run the application:**
   
   **Option 1: Basic Demo (Recommended for first run)**
   ```bash
   java com.fitness.demo.FitnessApp
   ```
   
   **Option 2: Complete Integration Test**
   ```bash
   java com.fitness.demo.IntegrationTest
   ```
   
   **Option 3: Comprehensive Test Suite**
   ```bash
   java com.fitness.demo.ComprehensiveTest
   ```

### What Each Demo Shows

- **FitnessApp**: Basic workflow demonstration with user registration, class creation, booking, and cancellation
- **IntegrationTest**: Complete end-to-end test showing all features working together
- **ComprehensiveTest**: Detailed test suite covering edge cases and error scenarios (19 test cases)

## API Testing with Postman

A Postman collection is included in the root directory: `Fitness_Booking_System.postman_collection.json`

### How to Use the Postman Collection:

1. **Import the Collection:**
   - Open Postman
   - Click "Import" 
   - Select `Fitness_Booking_System.postman_collection.json` from the project root
   - The collection will be imported with all endpoints ready to test

2. **Collection Contents:**
   - **User Management**: Register, login, get user details, get user bookings
   - **Class Management**: Create classes, get all classes, get by type, cancel classes
   - **Booking Management**: Book classes, cancel bookings, get class bookings
   - **Waitlist Management**: Join waitlist, get waitlist, check status
   - **Status Checks**: Health check, booking status verification

3. **Note:** 
   - This is a command-line Java application, so the Postman collection is provided as a reference for API endpoints
   - To actually use these endpoints, you would need to add REST API controllers to the application
   - The collection shows the expected request/response format for each operation

## Features

### ✅ User Management
- **Registration & Login**: Users can register with email/password and login securely
- **User Tiers**: Three tier system with different booking limits:
  - **Platinum**: 10 classes
  - **Gold**: 5 classes  
  - **Silver**: 3 classes
- **Booking Quota Tracking**: Real-time tracking of current bookings vs tier limits

### ✅ Class Management
- **Class Creation**: Admin can create classes with type, time, capacity, and instructor
- **Class Types**: Support for Yoga, Gym, Dance, Pilates, Cardio, Strength Training
- **Time Validation**: Prevents scheduling classes in the past or with invalid time ranges
- **Capacity Management**: Each class has a maximum attendee limit

### ✅ Booking System
- **Real-time Booking**: Users can book available classes within their tier limits
- **Capacity Enforcement**: Prevents overbooking beyond class capacity
- **Duplicate Prevention**: Users cannot book the same class twice
- **Tier Limit Enforcement**: Users cannot exceed their tier's booking limit

### ✅ Waitlist Functionality
- **Automatic Waitlisting**: When classes are full, users are automatically added to waitlist
- **FIFO Queue**: Waitlist maintains first-in-first-out order
- **Automatic Promotion**: When spots become available, first waitlisted user is automatically booked
- **Tier-aware Promotion**: Respects user tier limits during automatic promotion

### ✅ Cancellation System
- **30-minute Rule**: Users can cancel bookings up to 30 minutes before class starts
- **Quota Restoration**: Cancelled bookings restore user's available booking count
- **Automatic Backfill**: Cancellations trigger automatic waitlist promotion
- **Admin Cancellation**: Admins can cancel entire classes, affecting all bookings

### ✅ Concurrency Management
- **Thread-safe Operations**: Uses `ConcurrentHashMap` and `ReentrantLock` for thread safety
- **Race Condition Prevention**: Booking operations are properly synchronized
- **Concurrent User Support**: Multiple users can book simultaneously without conflicts

## Project Structure

```
src/main/java/com/fitness/
├── model/                 # Core entities
│   ├── User.java         # User with tier and booking tracking
│   ├── FitnessClass.java # Class with scheduling and capacity
│   ├── Booking.java      # Individual booking records
│   ├── WaitlistEntry.java# Waitlist queue entries
│   ├── UserTier.java     # Enum for user tier definitions
│   └── ClassType.java    # Enum for class types
├── service/              # Business logic services
│   ├── UserService.java  # User registration/login
│   ├── ClassService.java # Class creation/management
│   └── BookingService.java # Booking/waitlist management
├── manager/              # Application facade
│   └── FitnessManager.java # Main application interface
├── exception/            # Custom exceptions
│   └── FitnessException.java # Domain-specific exceptions
├── demo/                 # Demo applications and tests
│   ├── FitnessApp.java   # Basic demo application
│   ├── ComprehensiveTest.java # Complete test suite
│   └── IntegrationTest.java   # End-to-end integration test
└── Fitness_Booking_System.postman_collection.json # API collection
```

## Test Results

### ✅ All Tests Passing (19/19)
- **User Registration/Login**: Email validation, duplicate prevention, authentication
- **Class Creation**: Time validation, capacity validation, instructor assignment
- **Booking Edge Cases**: Capacity limits, double booking prevention, tier enforcement
- **Waitlist Management**: FIFO ordering, automatic promotion, tier-aware booking
- **Cancellation Scenarios**: Quota restoration, timing rules, backfill automation
- **Concurrency**: Thread-safe operations, race condition prevention

### ✅ Integration Test Results
- 4 users registered across different tiers
- 4 classes created with various capacities
- Multiple bookings with tier limit enforcement
- Waitlist functionality with automatic promotion
- Cancellation with automatic backfill
- Final system state verification

## Technical Highlights

1. **Object-Oriented Design**: Proper use of classes, interfaces, and inheritance
2. **Memory-based Storage**: Efficient in-memory data structures using concurrent collections
3. **Thread Safety**: Proper synchronization for concurrent access
4. **Error Handling**: Comprehensive exception handling with meaningful messages
5. **Business Logic**: Complex booking rules and tier management
6. **Scalability**: Designed to handle multiple concurrent users efficiently

## Performance & Scalability

- **Concurrent Operations**: Thread-safe booking system supporting simultaneous users
- **Efficient Data Structures**: O(1) lookups for users and classes
- **Memory Optimization**: Minimal object creation and efficient collection usage
- **Lock Granularity**: Fine-grained locking to minimize contention

The system successfully handles all requirements including user management, class scheduling, booking with waitlists, cancellations, and tier-based limits while maintaining data consistency and thread safety.

## Sample Usage

When you run the basic demo (`java com.fitness.demo.FitnessApp`), you'll see:

1. **User Registration**: Creates users with different tiers
2. **Class Creation**: Sets up various fitness classes
3. **Booking Process**: Demonstrates booking with capacity management
4. **Waitlist Management**: Shows automatic waitlist handling
5. **Cancellation**: Demonstrates booking cancellation and automatic promotion
6. **Tier Limits**: Shows how tier limits are enforced

The application is ready to use and demonstrates all the required functionality from the problem statement!