package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.WorkspaceManage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkspaceManageRepository extends JpaRepository<WorkspaceManage, Long> {
    boolean existsById(Long id);
}
