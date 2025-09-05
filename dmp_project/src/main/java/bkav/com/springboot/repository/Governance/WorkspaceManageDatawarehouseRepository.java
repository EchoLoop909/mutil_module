package bkav.com.springboot.repository.Governance;

import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageDatawarehouse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkspaceManageDatawarehouseRepository extends JpaRepository<WorkspaceManageDatawarehouse, Long> {
    Optional<WorkspaceManageDatawarehouse> findByWorkspaceManage_IdAndDatawarehouse_Id(Long wmId, Long dwId);
    void deleteByWorkspaceManage_IdAndDatawarehouse_Id(Long wmId, Long dwId);
}