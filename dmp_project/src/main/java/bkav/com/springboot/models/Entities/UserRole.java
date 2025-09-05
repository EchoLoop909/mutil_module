package bkav.com.springboot.models.Entities;

import bkav.com.springboot.models.Entities.FK.FKUserRole;
import lombok.Data;

import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.io.Serializable;

@Entity
@Table(name = "userrolegroup")
@Data
public class UserRole implements Serializable {

    private static final long serialVersionUID = 1L;

    @EmbeddedId
    private FKUserRole fkUserRole;

    public UserRole(FKUserRole fkUserRole) {
        this.fkUserRole = fkUserRole;
    }

    public UserRole() {

    }
}
