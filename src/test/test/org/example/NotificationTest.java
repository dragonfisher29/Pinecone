package test.org.example;

import org.example.Notification;
import org.junit.Test;
import static org.junit.Assert.*;

public class NotificationTest {

    @Test
    public void testConstructorAndGetters() {
        Notification note = new Notification("Title", "Content", "Now", true);
        assertEquals("Title", note.getTitle());
        assertEquals("Content", note.getContents());
        assertEquals("Now", note.getTime());
        assertTrue(note.getOpenStatus());
    }

    @Test
    public void testDefaultConstructor() {
        Notification note = new Notification();
        assertFalse(note.getOpenStatus());
    }

    @Test
    public void testToggleIsOpened() {
        Notification note = new Notification("Title", "Content", "Now", false);
        assertFalse(note.getOpenStatus());
        
        note.toggleIsOpened();
        assertTrue(note.getOpenStatus());
        
        note.toggleIsOpened();
        assertFalse(note.getOpenStatus());
    }
    
    @Test
    public void testDisplayContents() {
        Notification note = new Notification();
        assertTrue(note.displayContents());
    }
}
