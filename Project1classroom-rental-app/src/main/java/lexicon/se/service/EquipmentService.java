package lexicon.se.service;

import lexicon.se.dao.EquipmentDAO;
import lexicon.se.dao.impl.EquipmentDAOImpl;
import lexicon.se.model.Equipment;

import java.util.List;
import java.util.Optional;


public class EquipmentService {

    // DAO reference for database operations
    private final EquipmentDAO equipmentDAO;

    // Initialise the EquipmentDAO
    public EquipmentService() {
        this.equipmentDAO = new EquipmentDAOImpl();
    }

    /*
      Adds new equipment after validation.
     */
    public Equipment addEquipment(Equipment equipment) {

        // Validate equipment details
        validateEquipment(equipment);

        // Prevent duplicate equipment names
        if (equipmentDAO.findByName(
                equipment.getName()).isPresent()) {

            throw new IllegalArgumentException(
                    "Equipment name already exists."
            );
        }

        // Save equipment in the database
        return equipmentDAO.save(equipment);
    }

    /*
      Finds equipment using its ID.
     */
    public Optional<Equipment> findById(int equipmentId) {

        return equipmentDAO.findById(equipmentId);
    }

    /*
      Finds equipment using its name.
     */
    public Optional<Equipment> findByName(String name) {

        return equipmentDAO.findByName(name);
    }

    /*
      Retrieves all equipment from the database.
     */
    public List<Equipment> findAllEquipment() {

        return equipmentDAO.findAll();
    }

    /*
      Retrieves equipment assigned to a classroom.
     */
    public List<Equipment> findByClassroomId(int classroomId) {

        // Validate classroom ID
        if (classroomId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid classroom ID."
            );
        }

        // Retrieve classroom equipment
        return equipmentDAO.findByClassroomId(classroomId);
    }

    /*
     Updates existing equipment.
     */
    public boolean updateEquipment(Equipment equipment) {

        // Validate equipment details
        validateEquipment(equipment);

        // Check if the equipment exists
        if (equipmentDAO.findById(
                equipment.getEquipmentId()).isEmpty()) {

            throw new IllegalArgumentException(
                    "Equipment not found."
            );
        }

        // Check if another equipment has the same name
        Optional<Equipment> existingEquipment =
                equipmentDAO.findByName(equipment.getName());

        if (existingEquipment.isPresent() &&
                existingEquipment.get().getEquipmentId()
                        != equipment.getEquipmentId()) {

            throw new IllegalArgumentException(
                    "Equipment name already exists."
            );
        }

        // Update equipment in the database
        return equipmentDAO.update(equipment);
    }

    /*
      Deletes equipment using its ID.
     */
    public boolean deleteEquipment(int equipmentId) {

        // Check if the equipment exists
        if (equipmentDAO.findById(equipmentId).isEmpty()) {

            throw new IllegalArgumentException(
                    "Equipment not found."
            );
        }

        // Delete equipment from the database
        return equipmentDAO.delete(equipmentId);
    }

    /*
      Validates equipment before saving or updating.
     */
    private void validateEquipment(Equipment equipment) {

        // Check if the equipment object is null
        if (equipment == null) {

            throw new IllegalArgumentException(
                    "Equipment cannot be null."
            );
        }

        // Check if the equipment name is empty
        if (equipment.getName() == null ||
                equipment.getName().isBlank()) {

            throw new IllegalArgumentException(
                    "Equipment name is required."
            );
        }
    }
}