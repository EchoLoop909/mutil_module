package bkav.com.springboot.repository.Governance;

import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageDataFactory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkspaceManageDataFactoryRepository extends JpaRepository<WorkspaceManageDataFactory, Long> {
    Optional<WorkspaceManageDataFactory> findByWorkspaceManage_IdAndDataFactory_Id(Long wmId, String dataFactoryId);
    void deleteByWorkspaceManage_IdAndDataFactory_Id(Long wmId, String dataFactoryId);
}