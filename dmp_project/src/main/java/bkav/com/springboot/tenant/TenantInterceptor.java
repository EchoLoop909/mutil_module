package bkav.com.springboot.tenant;

import org.aspectj.lang.annotation.Aspect;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;


@Component
@Aspect
public class TenantInterceptor {

    @PersistenceContext
    private EntityManager entityManager;

    private static final Logger logger = LoggerFactory.getLogger(TenantInterceptor.class);

    public void enableTenantFilter(String tenantId) {
        try {
            Session session = entityManager.unwrap(Session.class);

            if (session == null) {
                logger.warn("❌ Hibernate Session is NULL — can't enable tenant filter");
                return;
            }

            if (tenantId == null) {
                logger.warn("❌ Tenant ID is NULL — filter will not be enabled");
                return;
            }

            logger.info("✅ Enabling tenant filter with tenantId: {}", tenantId);
            session.enableFilter("tenantFilter")
                    .setParameter("tenantId", tenantId);
            logger.info("✅ Tenant filter enabled successfully");

        } catch (Exception e) {
            logger.error("❌ Failed to enable tenant filter", e);
        }
    }
}