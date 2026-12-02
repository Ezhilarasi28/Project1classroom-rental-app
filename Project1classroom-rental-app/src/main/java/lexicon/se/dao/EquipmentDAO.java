package lexicon.se.dao;

import lexicon.se.model.Equipment;

import java.util.List;
import java.util.Optional;

public interface EquipmentDAO {

    Equipment save(Equipment equipment); // Adds new equipment

    Optional<Equipment> findById(int equipmentId); // Finds equipment by ID

    Optional<Equipment> findByName(String name); // Finds equipment by name

    List<Equipment> findAll(); // Returns all equipment

    List<Equipment> findByClassroomId(int classroomId); // Finds classroom equipment

    boolean update(Equipment equipment); // Updates equipment

    boolean delete(int equipmentId); // Deletes equipment
}
