package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.ActivityLog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    Page<ActivityLog> findAllByCreateTimeBetweenAndContentContaining(Date startTime, Date endTime, String content, Pageable pageable);

    Page<ActivityLog> findAllByCreateTimeBetween(Date startTime, Date endTime, Pageable pageable);

    @Query(value = "SELECT * FROM activitylog WHERE (:Content is null or Content like %:Content%) AND CreateTime >= :startDate AND CreateTime <= :endDate ", nativeQuery = true)
    Page<ActivityLog> findActivityLog (Pageable pageable, @Param("Content") String Content, @Param("startDate") String startDate, @Param("endDate") String endDate);

    @Query(value = "SELECT * FROM activitylog WHERE (:Content is null or Content like %:Content%) AND CreateTime >= :startDate AND CreateTime <= :endDate and Content like LIKE '%dynamic contact%'", nativeQuery = true)
    Page<ActivityLog> findActivityLogDynamic (Pageable pageable, @Param("Content") String Content, @Param("startDate") String startDate, @Param("endDate") String endDate);

    @Query(value = "SELECT * FROM activitylog WHERE Content LIKE '%dynamic contact%'", nativeQuery = true)
    Page<ActivityLog> findAllLogDynamic(Pageable pageable);

}
