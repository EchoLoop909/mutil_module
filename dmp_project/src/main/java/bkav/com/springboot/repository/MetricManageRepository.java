package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Metric;
import bkav.com.springboot.models.Entities.MetricManage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MetricManageRepository extends JpaRepository<MetricManage, Long> {
    MetricManage findByMetric(Metric metric);
}
