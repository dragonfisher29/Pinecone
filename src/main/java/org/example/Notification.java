package org.example;// Sam Lockie

public class Notification
{
    private String title;
    private String contents;
    private boolean isOpened;

    public Notification()
    {
        this.isOpened = false;
    }

    public boolean toggleIsOpened()
    {
        this.isOpened = !this.isOpened;
        return true;
    }

    public boolean displayContents()
    {
        // Code to display contents of the notification to the user
        return true;
    }

    public boolean getStatus()
    {
        return this.isOpened;
    }
}
