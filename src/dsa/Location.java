package dsa;
public class Location {
    String name;
    char type; // 'H' for Hospital, 'N' for Normal
    int index;
    boolean active;

    public Location(String name, char type, int index) {
        this.name = name;
        this.type = Character.toUpperCase(type);
        this.index = index;
        this.active = true;
    }

    public String getTypeLabel() {
        return type == 'H' ? "Hospital" : "Normal";
    }
}