package learning._090_junit5_fundamentals.assignments;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * ASSIGNMENT 3 - @Nested tests and lifecycle
 * ------------------------------------------------------------
 * Class under test: ShoppingCart (already implemented).
 * Structure the tests by STATE:
 *   - "A new cart"           -> is empty, total 0, itemCount 0
 *   - "A cart with items"    -> outer @BeforeEach creates the cart; nested @BeforeEach adds:
 *                               "Book" 10.00 x 2   and   "Pen" 2.50 x 4        (total = 30.00, itemCount = 6)
 *        - total and item count
 *        - adding the same item again increases quantity
 *        - removing an item (true) / removing unknown item (false)
 *        - discount: applyDiscount(10) -> total 27.00; 0 and 100 are valid; -1 and 101 throw
 *   - "Invalid input" nested class: blank item, price <= 0, quantity < 1 -> IllegalArgumentException
 */
@DisplayName("ShoppingCart")
class Assignment03_ShoppingCartTest {

    ShoppingCart cart;

    @BeforeEach
    void createCart() {
        // TODO: cart = new ShoppingCart();
    }

    @Nested
    @DisplayName("A new cart")
    class NewCart {

        @Test
        void isEmptyWithZeroTotal() {
            // TODO
            fail("TODO");
        }
    }

    @Nested
    @DisplayName("A cart with items")
    class CartWithItems {

        @BeforeEach
        void addItems() {
            // TODO: add Book 10.00 x 2 and Pen 2.50 x 4
        }

        @Test
        void totalAndItemCount() {
            // TODO: assertAll(total 30.00, itemCount 6)
            fail("TODO");
        }

        @Test
        void addingSameItemIncreasesQuantity() {
            // TODO
            fail("TODO");
        }

        @Test
        void removingItems() {
            // TODO
            fail("TODO");
        }

        @Test
        void discountIsApplied() {
            // TODO: 10% -> 27.00
            fail("TODO");
        }

        @Test
        void invalidDiscountsAreRejected() {
            // TODO: assertThrows for -1 and 101
            fail("TODO");
        }
    }

    @Nested
    @DisplayName("Invalid input")
    class InvalidInput {

        @Test
        void rejectsBadArguments() {
            // TODO: use assertAll with several assertThrows
            fail("TODO");
        }
    }
}
