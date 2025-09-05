package bkav.com.springboot.tenant;

import bkav.com.springboot.services.TenantService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class TenantFilter extends OncePerRequestFilter {

//    @Autowired
    private TenantService tenantService; // optional: to fetch tenant metadata

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // Trích xuất tenantId từ header
//      try {
//          String path = request.getRequestURI();
//          AntPathMatcher pathMatcher = new AntPathMatcher();
//          boolean isPublic = WebSecurityConfig.PUBLIC_URLS.stream()
//                  .anyMatch(publicUrl -> pathMatcher.match(publicUrl, path));
//          if (isPublic) {
//              filterChain.doFilter(request, response);
//              return;
//          }
//
//          String tenantId = request.getHeader("tenant");
//          if (tenantId != null && !tenantId.isEmpty()) {
//              TenantContextHolder.setTenantId(tenantId);
//          } else {
//              // Trả về lỗi nếu thiếu tenantId
//              response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
//              response.setContentType("application/json");
//              response.getWriter().write("{\"error\": \"Missing X-Tenant-Id header\"}");
//              return;
//          }
//      }catch (Exception e){
          filterChain.doFilter(request, response);
//          TenantContextHolder.clear();
//      }
//
//        try {
//            filterChain.doFilter(request, response);
//        } finally {
//            TenantContextHolder.clear(); // Xóa tenantId sau khi xử lý request
//        }
    }
}
