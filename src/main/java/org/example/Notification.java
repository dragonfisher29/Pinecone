package org.example;// Sam Lockie

public class Notification
{
    private String title;
    private String contents;
    private String time;
    private boolean isOpened;

    public Notification(String title, String contents, String time, boolean isOpened)
    {
        this.title = title;
        this.contents = contents;
        this.time = time;
        this.isOpened = isOpened;
    }

    public Notification()
    {
        this.isOpened = false;
    }

    public String getTitle() { return title; }
    public String getContents() { return contents; }
    public String getTime() { return time; }

    public boolean toggleIsOpened()
    {
        this.isOpened = true;
        return true;
    }

    public void setOpened(boolean isOpened) {
        this.isOpened = isOpened;
    }

    public boolean displayContents()
    {
        // Code to display contents of the notification to the user
        return true;
    }

    public boolean getOpenStatus()
    {
        return this.isOpened;
    }
}
