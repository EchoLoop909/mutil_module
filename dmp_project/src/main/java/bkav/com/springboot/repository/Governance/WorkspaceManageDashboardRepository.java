package bkav.com.springboot.repository.Governance;

import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageDashboard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkspaceManageDashboardRepository extends JpaRepository<WorkspaceManageDashboard, String> {
    Optional<WorkspaceManageDashboard> findByWorkspaceManage_IdAndDashboard_Id(Long wmId, Long dashboardId);
    void deleteByWorkspaceManage_IdAndDashboard_Id(Long wmId, Long dashboardId);
}