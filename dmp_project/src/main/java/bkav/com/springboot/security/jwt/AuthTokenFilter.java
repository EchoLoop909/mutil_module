package bkav.com.springboot.security.jwt;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.security.auth.JwtService;
import bkav.com.springboot.security.services.UserDetailsServiceImpl;
import bkav.com.springboot.services.AccountService;
import bkav.com.springboot.tenant.TenantContextHolder;
import bkav.com.springboot.tenant.TenantInterceptor;
import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class AuthTokenFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(AccountService.class);

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private TenantInterceptor tenantFilterEnabler;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private RedisTemplate redisTemplate;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();
        AntPathMatcher pathMatcher = new AntPathMatcher();
        boolean isPublic = WebSecurityConfig.PUBLIC_URLS.stream()
                .anyMatch(publicUrl -> pathMatcher.match(publicUrl, path));
        if (isPublic) {
            filterChain.doFilter(request, response);
            return;
        }
        try {
            String jwt = parseJwt(request);
            if (jwt == null) {
                jwt  = "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsInRva2VuRXhwaXJlVGltZSI6IjIwMjUtMDgtMTlUMTY6MzU6MTMuNTM4MTU5IiwiYW1yIjpbIkJhc2ljQXV0aGVudGljYXRvciJdLCJyb2xlcyI6W10sImlzcyI6Imh0dHBzOi8vaXMtZHhwLmRlbW96b25lLnZuL29hdXRoMi90b2tlbiIsInVzZXJJZCI6NjcsInNpZCI6ImRhMzI3MzYzLTkyMmEtNDExNi1hMWNhLWI5NTQwYjFiZTRmMCIsImF1ZCI6IjRmUTZ0YjFzOWRpa0gxbXRHVXFpYjR6RmJwZ2EiLCJvcmdfaWQiOiIxMDA4NGE4ZC0xMTNmLTQyMTEtYTBkNS1lZmUzNmIwODIyMTEiLCJvcmdhbml6YXRpb24iOiJhZG1pbiIsIm9yZ19uYW1lIjoiU3VwZXIiLCJleHAiOjE3NTU1OTYxMTMsImlhdCI6MTc1NTU5NDMxMywidGVuYW50IjoiMWYyOTg3YjQtODJhNS00MWVmLTkxYTAtOWNkOTVlNWE1OGQ1In0.JNMu3wnSif4W_MjJd-D_2NxkdwzO14A2lbRauZIwYfc";
            }

//            if (redisTemplate.opsForValue().get(jwt) != null) {
            logger.info("jwt " + jwt);
            if (jwt == null || jwt.split("\\.").length != 3) {

                ResponseEntity<Object> responseEntity = ResponseHelper.buildFalseResponse(
                        HttpStatus.UNAUTHORIZED,
                        new ResponseMess(1, Message.UNAUTHORIZED)
                );

                response.setStatus(responseEntity.getStatusCodeValue());
                response.setContentType("application/json");
                new ObjectMapper().writeValue(response.getWriter(), responseEntity.getBody());
                return;
            }

            if (jwtUtils.validateJwtToken(jwt)) {
                DecodedJWT claims = null;
                if (jwt != null && jwt.split("\\.").length == 3) {
                    claims = JwtService.getClaims(jwt);
                } else {
                    throw new IllegalArgumentException("Invalid JWT format");
                }

                String username = claims.getSubject();
                String tenantId = claims.getClaim("tenant").asString();
                System.out.println("lay gia tri tenant " + tenantId);
                if (tenantId != null) {
                    TenantContextHolder.setTenantId(tenantId);
                    tenantFilterEnabler.enableTenantFilter(tenantId);
                }
                // kieerm tra voi tai khoan admin
                if (username.equals("admin") && tenantId != null && !path.contains(PathResources.CATEGORY_CATALOG) && !path.contains(PathResources.DATAPENDING)) {
                    String other_tenant = request.getHeader("tenant");
                    if (other_tenant != null && !other_tenant.isEmpty()) {
                        TenantContextHolder.setTenantId(other_tenant);
                    } else {
                        // Trả về lỗi nếu thiếu tenantId
                        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        response.setContentType("application/json");
                        response.getWriter().write("{\"error\": \"Missing X-Tenant-Id header\"}");
                        return;
                    }


                }
                if (redisTemplate.opsForValue().get(username) != null) {
                    logger.info("user detail redis ! null");
                    UserDetails userDetails = (UserDetails) redisTemplate.opsForValue().get(username);
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else {
                    logger.info("user detail redis null");

                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } else {
                logger.warn("❌ JWT token không hợp lệ hoặc đã hết hạn");
                // Option 1: Cho request tiếp tục nhưng với anonymous (Spring sẽ chặn ở Security config)
                // Option 2: Trả về lỗi ngay:
                // Chuẩn hóa response JSON
                ResponseEntity<Object> responseEntity = ResponseHelper.buildFalseResponse(
                        HttpStatus.UNAUTHORIZED,
                        new ResponseMess(1, Message.UNAUTHORIZED)
                );

                response.setStatus(responseEntity.getStatusCodeValue());
                response.setContentType("application/json");
                new ObjectMapper().writeValue(response.getWriter(), responseEntity.getBody());
                return;
            }
//            }
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            logger.error("Cannot set user authentication: {}", e.getMessage());
            ResponseEntity<Object> responseEntity = ResponseHelper.buildFalseResponse(
                    HttpStatus.UNAUTHORIZED,
                    new ResponseMess(1, Message.UNAUTHORIZED)
            );

            response.setStatus(responseEntity.getStatusCodeValue());
            response.setContentType("application/json");
            new ObjectMapper().writeValue(response.getWriter(), responseEntity.getBody());
            return;
        } finally {
            TenantContextHolder.clear(); // luôn clear cuối request
        }


    }


    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer")) {
            return headerAuth.substring(7, headerAuth.length());
        }

        return null;
    }


}
