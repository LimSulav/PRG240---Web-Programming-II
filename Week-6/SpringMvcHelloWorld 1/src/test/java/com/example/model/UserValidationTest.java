package com.example.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the User model.
 *
 * Unlike Employee, the User class does not have Jakarta Bean Validation
 * annotations (@NotBlank, @Email, etc.), so these tests verify the model's
 * structure and basic field behaviour directly.
 *
 * These tests run offline — no server or database is needed.
 * Run with: mvn test
 */
@DisplayName("User Model Tests")
class UserValidationTest {

    // ==================== CONSTRUCTOR TESTS ====================

    @Test
    @DisplayName("Full constructor should set all fields correctly")
    void fullConstructor_shouldSetAllFields() {
        User user = new User("Abiral Khanal", "abiral@example.com", "9800000000", "secret123");

        assertEquals("Abiral Khanal",      user.getFullName());
        assertEquals("abiral@example.com", user.getEmail());
        assertEquals("9800000000",         user.getPhone());
        assertEquals("secret123",          user.getPassword());
        assertNull(user.getId(), "ID should be null before database assigns it");
    }

    @Test
    @DisplayName("No-arg constructor should create user with null fields")
    void noArgConstructor_shouldCreateUserWithNullFields() {
        User user = new User();

        assertNull(user.getId());
        assertNull(user.getFullName());
        assertNull(user.getEmail());
        assertNull(user.getPhone());
        assertNull(user.getPassword());
    }

    // ==================== SETTER / GETTER TESTS ====================

    @Test
    @DisplayName("setId and getId should work correctly")
    void setId_shouldUpdateId() {
        User user = new User();
        user.setId(42L);
        assertEquals(42L, user.getId());
    }

    @Test
    @DisplayName("setFullName and getFullName should work correctly")
    void setFullName_shouldUpdateFullName() {
        User user = new User();
        user.setFullName("Jane Smith");
        assertEquals("Jane Smith", user.getFullName());
    }

    @Test
    @DisplayName("setEmail and getEmail should work correctly")
    void setEmail_shouldUpdateEmail() {
        User user = new User();
        user.setEmail("jane@example.com");
        assertEquals("jane@example.com", user.getEmail());
    }

    @Test
    @DisplayName("setPhone and getPhone should work correctly")
    void setPhone_shouldUpdatePhone() {
        User user = new User();
        user.setPhone("9801234567");
        assertEquals("9801234567", user.getPhone());
    }

    @Test
    @DisplayName("setPassword and getPassword should work correctly")
    void setPassword_shouldUpdatePassword() {
        User user = new User();
        user.setPassword("newpassword");
        assertEquals("newpassword", user.getPassword());
    }

    // ==================== FIELD CONTENT TESTS ====================

    @Test
    @DisplayName("User email should not be empty string after being set")
    void userEmail_whenSetToNonEmpty_shouldNotBeBlank() {
        User user = new User();
        user.setEmail("test@example.com");
        assertFalse(user.getEmail().isBlank(), "Email should not be blank after assignment");
    }

    @Test
    @DisplayName("User fullName should not be empty string after being set")
    void userFullName_whenSetToNonEmpty_shouldNotBeBlank() {
        User user = new User();
        user.setFullName("Test User");
        assertFalse(user.getFullName().isBlank(), "Full name should not be blank after assignment");
    }

    @Test
    @DisplayName("Two users with same email should have equal email values")
    void twoUsers_withSameEmail_shouldHaveEqualEmailValues() {
        User user1 = new User("Alice", "alice@example.com", "1111111111", "pass1");
        User user2 = new User("Bob",   "alice@example.com", "2222222222", "pass2");

        assertEquals(user1.getEmail(), user2.getEmail(),
                "Users with the same email address should return equal email values");
    }

    @Test
    @DisplayName("User phone field should store value exactly as provided")
    void userPhone_shouldStoreExactValue() {
        User user = new User();
        user.setPhone("0000000000");
        assertEquals("0000000000", user.getPhone());
    }
}
