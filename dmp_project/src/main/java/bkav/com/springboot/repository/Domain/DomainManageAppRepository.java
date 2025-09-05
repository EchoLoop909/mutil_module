package bkav.com.springboot.repository.Domain;

import bkav.com.springboot.models.Entities.FK.Domain.DomainManageApp;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DomainManageAppRepository extends JpaRepository<DomainManageApp, Long> {
}
