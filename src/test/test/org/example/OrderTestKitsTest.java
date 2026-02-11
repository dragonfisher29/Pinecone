package test.org.example;

import org.example.OrderTestKits;
import org.example.User;
import org.junit.Test;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.Assert.*;

public class OrderTestKitsTest {

    @Test
    public void testConstructorAndGetters() {
        LocalDateTime now = LocalDateTime.now();
        OrderTestKits order = new OrderTestKits(1, "Kit A", now, "Home Kit", "Processing", "123 St");

        assertEquals(1, order.getOrderId());
        assertEquals("Kit A", order.getKitName());
        assertEquals(now, order.getLocalDateTime());
        assertEquals("Home Kit", order.getType());
        assertEquals("Processing", order.getStatus());
        assertEquals("123 St", order.getAddress());
    }

    @Test
    public void testSetStatus() {
        OrderTestKits order = new OrderTestKits(1, "Kit A", LocalDateTime.now(), "Home Kit", "Processing", "123 St");
        order.setStatus("Shipped");
        assertEquals("Shipped", order.getStatus());
    }

    @Test
    public void testGetAvailableKits() {
        List<String> kits = OrderTestKits.getAvailableKits();
        assertNotNull(kits);
        assertFalse(kits.isEmpty());
        assertTrue(kits.contains("HIV Home Test Kit"));
    }

    @Test
    public void testValidateOrder() {
        assertTrue(OrderTestKits.validateOrder("Kit", "Address"));
        assertFalse(OrderTestKits.validateOrder(null, "Address"));
        assertFalse(OrderTestKits.validateOrder("Kit", null));
        assertFalse(OrderTestKits.validateOrder("Kit", ""));
        assertFalse(OrderTestKits.validateOrder("Kit", "   "));
    }

    @Test
    public void testCreateOrder() {
        User user = new User("John", "john", "john@example.com", "pass", 25, "M", "Straight");
        
        OrderTestKits order = OrderTestKits.createOrder(user, "Kit B", "456 Ave");
        assertNotNull(order);
        assertEquals("Kit B", order.getKitName());
        assertEquals("456 Ave", order.getAddress());
        assertEquals("Processing", order.getStatus());
    }
}
