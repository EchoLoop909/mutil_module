package bkav.com.springboot.repository.Governance;

import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageApp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkspaceManageAppRepository extends JpaRepository<WorkspaceManageApp, String> {
    Optional<WorkspaceManageApp> findByWorkspaceManage_IdAndApp_Id(Long wmId, Long appId);
    void deleteByWorkspaceManage_IdAndApp_Id(Long wmId, Long appId);
}