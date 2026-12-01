
package test;

import main.Customer;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class CustomerTest {

    @Test
    public void customerShouldBeAbleToLoginWithCorrectCredentials() {

        Customer customer = new Customer("john123", "password123");

        assertTrue(customer.login("john123", "password123"));
    }

    @Test
    public void customerShouldNotLoginWithIncorrectPassword() {

        Customer customer = new Customer("john123", "password123");

        assertFalse(customer.login("john123", "wrongpassword"));
    }

    @Test
    public void customerShouldNotLoginWithIncorrectUsername() {

        Customer customer = new Customer("john123", "password123");

        assertFalse(customer.login("wronguser", "password123"));
    }

    @Test
    public void customerShouldNotLoginWithEmptyCredentials() {

        Customer customer = new Customer("john123", "password123");

        assertFalse(customer.login("", ""));
    }

    @Test
    public void customerShouldNotLoginWithNullCredentials() {

        Customer customer = new Customer("john123", "password123");

        assertFalse(customer.login(null, null));
    }

    @Test
    public void customerShouldNotAllowEmptyStoredCredentials() {

        assertThrows(IllegalArgumentException.class, () -> {
            new Customer("", "");
        });
    }
}
