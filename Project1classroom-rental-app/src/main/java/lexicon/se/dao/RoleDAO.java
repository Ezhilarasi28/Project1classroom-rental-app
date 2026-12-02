package lexicon.se.dao;
import lexicon.se.enums.RoleType;
import lexicon.se.model.Role;

import java.util.List;
import java.util.Optional;


public interface RoleDAO {
    Optional<Role> findById(int roleId); // Finds a role by ID

    Optional<Role> findByName(RoleType roleName); // Finds a role by name

    List<Role> findAll(); // Returns all roles
}

