// Sam Lockie

import java.sql.Time;
import java.util.Date;

public class Appointment
{
    private Date dateTime;
    private String title;
    private String location;
    private int id;
    private String type;

    public Appointment() {}

    public int getId() {return this.id;}

    public Date getDateTime() {return this. dateTime;}

    public String getLocation() {return this.location;}

    public String getType() {return this.type;}

    public String getTitle() {return this.title;}
}
