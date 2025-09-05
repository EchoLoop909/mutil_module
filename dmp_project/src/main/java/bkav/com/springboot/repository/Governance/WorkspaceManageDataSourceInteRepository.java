package bkav.com.springboot.repository.Governance;

import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageDataSourceInte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkspaceManageDataSourceInteRepository extends JpaRepository<WorkspaceManageDataSourceInte, Long> {
    Optional<WorkspaceManageDataSourceInte> findByWorkspaceManage_IdAndDataSourceInte_Id(Long wmId, Long dsiId);
    void deleteByWorkspaceManage_IdAndDataSourceInte_Id(Long wmId, Long dsiId);
}