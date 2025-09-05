//package bkav.com.springboot.aop;
//
//import bkav.com.springboot.tenant.TenantContextHolder;
//import org.aspectj.lang.annotation.Aspect;
//import org.aspectj.lang.annotation.Before;
//import org.hibernate.Session;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import javax.persistence.EntityManager;
//
//@Aspect
//@Component
//public class TenantFilterAspect {
//
//    @Autowired
//    private EntityManager entityManager;
//
////    @Before("@annotation(bkav.com.springboot.config.EnableTenantFilter)")
////    public void enableFilter() {
////        String tenantId = TenantContextHolder.getTenantId();
////        if (tenantId != null) {
////            Session session = entityManager.unwrap(Session.class);
////            session.enableFilter("tenantFilter").setParameter("tenantId", tenantId); // dùng String!
////            System.out.println("🔄 Tenant filter enabled in AOP with tenantId = " + tenantId);
////        }
////    }
//
//
//    @Before("execution(* bkav.com.springboot.services..*(..)) || execution(* bkav.com.springboot.repository..*(..)) || @annotation(bkav.com.springboot.config.EnableTenantFilter)")
//    public void enableTenantFilter() {
//        String tenantId = TenantContextHolder.getTenantId();
//        if (tenantId != null) {
//            try {
//                Session session = entityManager.unwrap(Session.class);
//                session.enableFilter("tenantFilter").setParameter("tenantId", tenantId);
//                System.out.println("🔄 Tenant filter auto-enabled for method with tenantId = " + tenantId);
//            } catch (Exception e) {
//                System.out.println("⚠️ Failed to enable tenant filter: " + e.getMessage());
//            }
//        }
//    }
//}