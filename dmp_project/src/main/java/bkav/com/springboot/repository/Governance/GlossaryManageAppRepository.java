//package bkav.com.springboot.repository.Governance;
//
//import bkav.com.springboot.models.Entities.FK.Governance.GlossaryManageApp;
//import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageApp;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Repository;
//
//import java.util.Optional;
//
//
//@Repository
//public interface GlossaryManageAppRepository extends JpaRepository<GlossaryManageApp, String> {
//    Optional<WorkspaceManageApp> findByWorkspaceManage_IdAndApp_Id(Long wmId, Long appId);
//    void deleteByWorkspaceManage_IdAndApp_Id(Long wmId, Long appId);
//}