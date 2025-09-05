package bkav.com.springboot.repository.Domain;

import bkav.com.springboot.models.Entities.FK.Domain.DomainManageDataFactory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DomainManageDataFactoryRepository extends JpaRepository<DomainManageDataFactory, Long> {
}
