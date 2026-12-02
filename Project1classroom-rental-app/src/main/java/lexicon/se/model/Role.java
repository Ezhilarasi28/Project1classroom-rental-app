package lexicon.se.model;

import lexicon.se.enums.RoleType;  //USES THE ROLES DEFINE IN MY ENUM

public class Role {
    private  int roleId; //stores the uniq role Id
    private RoleType roleName; // stores the role of the user
    public Role() {// allows me to create an empty role object

    }
    public Role(RoleType roleName) { //creates a role without an Id
        this.roleName = roleName;
    }
    public Role(int roleId, RoleType roleName) { //creates a role with an existing ID
     this.roleId = roleId;
     this.roleName = roleName;
    }
    public int getRoleId() {//RETURNS THE ROLE ID
        return roleId;
    }
    public void setRoleId(int roleId) {//updates the role ID
        this.roleId = roleId;
    }
    public RoleType getRoleName() {//RETURNS THE ROLE NAME
        return roleName;
    }
    public void setRoleName(RoleType roleName) { //updates the tole name
        this.roleName = roleName;
    }


}
