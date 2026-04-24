package org.example;

import org.example.Notification;
import org.junit.Test;
import static org.junit.Assert.*;

public class NotificationTest {

    @Test
    public void testConstructorAndGetters() {
        Notification note = new Notification("Title", "Content", "Now");
        assertEquals("Title", note.getTitle());
        assertEquals("Content", note.getContents());
        assertEquals("Now", note.getTime());
        assertFalse(note.getOpenStatus());
    }

    @Test
    public void testDefaultConstructor() {
        Notification note = new Notification();
        assertFalse(note.getOpenStatus());
    }

    @Test
    public void testToggleIsOpened() {
        Notification note = new Notification("Title", "Content", "Now");
        assertFalse(note.getOpenStatus());
        
        note.toggleIsOpened();
        assertTrue(note.getOpenStatus());

    }
    
    @Test
    public void testDisplayContents() {
        Notification note = new Notification("Title", "Content", "Now");
        assertEquals("Content", note.displayContents(0));
        assertEquals("You have one new message from this app", note.displayContents(1));
        assertEquals("Set custom message in settings", note.displayContents(2));
    }
}
