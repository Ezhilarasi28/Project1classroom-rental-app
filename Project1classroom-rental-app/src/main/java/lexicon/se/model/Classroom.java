package lexicon.se.model;
import java.util.ArrayList;
import java.util.List;

public class Classroom {
    private int classroomId; // Stores the unique classroom ID
    private String name; // Stores the classroom name
    private int capacity; // Stores the maximum number of people
    private boolean accessible; // Checks if the room is accessible
    private List<Equipment> equipment = new ArrayList<>(); // Stores classroom equipment

    public Classroom() { // Creates an empty classroom object
    }
    //creates a new classroom before saving to the database
    public Classroom(String name, int capacity, boolean accessible) {
        this.name = name;
        this.capacity = capacity;
        this.accessible = accessible;
    }

    //creates an existing classroom from the database
    public Classroom(int classroomId, String name, int capacity, boolean accessible) {
        this.classroomId = classroomId;
        this.name = name;
        this.capacity = capacity;
        this.accessible = accessible;
    }
    public int getClassroomId() {
        return classroomId;
    }
    public void setClassroomId(int classroomId) {
        this.classroomId = classroomId;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public int getCapacity() {
        return capacity;
    }
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
    public boolean isAccessible() {
        return accessible;
    }
    public void setAccessible(boolean accessible) {
        this.accessible = accessible;
    }
    public List<Equipment> getEquipment() {
        return equipment;
    }
    public void setEquipment(List<Equipment> equipment) {
        this.equipment = equipment;
    }
    public void addEquipment(Equipment equipment){
        this.equipment.add(equipment);
    }
}
