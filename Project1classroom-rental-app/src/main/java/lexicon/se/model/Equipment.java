package lexicon.se.model;

public class Equipment {

    private int  equipmentId; //stores in unique equipment ID
    private String name; // STORES THE EQUIPMENT NAME
    public Equipment() {// create an empty equipment object
    }
    //create new equipment before saving to the database
    public Equipment(String Name) {
        this.name = Name;
    }
    //creates equipment with an existing database ID
    public Equipment(int equipmentId, String Name) {
        this.equipmentId = equipmentId;
        this.name = Name;
    }
    public int getEquipmentId() {
        return equipmentId;
    }
    public void setEquipmentId(int equipmentId) {
        this.equipmentId = equipmentId;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
}
