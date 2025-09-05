package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.WorkspaceManage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkspaceManageRespository extends JpaRepository<WorkspaceManage, Long> {
    List<WorkspaceManage> findAll();
}
