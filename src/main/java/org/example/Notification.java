package org.example;// Sam Lockie

public class Notification
{
    private String title;
    private String contents;
    private String time;
    private boolean isOpened;
    private String neutralTitle;
    private String neutralContents;
    private String customTitle;
    private String customContents;

    public Notification(String title, String contents, String time)
    {
        this.title = title;
        this.contents = contents;
        this.time = time;
        this.isOpened = false;
        this.neutralTitle = "New message";
        this.neutralContents = "You have one new message from this app";
        this.customTitle = "New message";
        this.customContents = "Set custom message in settings";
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

    public String displayTitle(int notifStyle){
        switch(notifStyle){
            case 0:
                return title;
            case 1:
                return neutralTitle;
            case 2:
                return customTitle;
            default:
                return "New notification";
        }
    }

    public String displayContents(int notifStyle)
    {
        switch(notifStyle){
            case 0:
                return contents;
            case 1:
                return neutralContents;
            case 2:
                return customContents;
            default:
                return "Failed to fetch notification";
        }
    }

    public boolean getOpenStatus()
    {
        return this.isOpened;
    }
}
