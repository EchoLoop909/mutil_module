package bkav.com.springboot.security.jwt;

import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.security.services.UserDetailsServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.session.*;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.security.web.session.SessionInformationExpiredStrategy;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;



@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig extends WebSecurityConfigurerAdapter  implements WebMvcConfigurer {

    @Autowired
    UserDetailsServiceImpl userDetailsService;

    @Autowired
    private RedisTemplate redisTemplate;


    @Autowired
    private AuthEntryPointJwt unauthorizedHandler;


    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        return new AuthTokenFilter();
    }

    @Override
    public void configure(AuthenticationManagerBuilder authenticationManagerBuilder) throws Exception {
        authenticationManagerBuilder.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        //return new BCryptPasswordEncoder();
        return NoOpPasswordEncoder.getInstance();
    }
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.cors().and().csrf().disable()
                .exceptionHandling().authenticationEntryPoint(unauthorizedHandler).and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
                .authorizeRequests().antMatchers("/api/auth/sign-in", "/configuration/ui", "/v2/api-docs",
                        "/swagger-resources/**",
                        "/configuration/security",
                        "/swagger-ui.html","/api/position/test-push",
                        "/webjars/**","/api/page/get_page_by_current_user", "/get_list_user/get-list",
                        "/get_list_user/findByUserName","/checkLogin/**",
                        "/AuthorUrl",
                        "/login",
                        "/logoutSSO",
                        "/ws/**", "/topic/**",
                        "/file/**").permitAll()

                .antMatchers(PUBLIC_URLS.toArray(new String[0])).permitAll()
                .antMatchers(PRIVATE_URLS.toArray(new String[0])).permitAll()
                .anyRequest().authenticated();
        http
                .sessionManagement()
                .sessionAuthenticationStrategy(concurrentSession())
                .maximumSessions(-1)
                .expiredSessionStrategy(sessionInformationExpiredStrategy())
        ;
        http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);
    }


    @Bean
    public CompositeSessionAuthenticationStrategy concurrentSession() {
        ConcurrentSessionControlAuthenticationStrategy concurrentAuthenticationStrategy = new ConcurrentSessionControlAuthenticationStrategy(sessionRegistry());
        List<SessionAuthenticationStrategy> delegateStrategies = new ArrayList<SessionAuthenticationStrategy>();
        delegateStrategies.add(concurrentAuthenticationStrategy);
        delegateStrategies.add(new SessionFixationProtectionStrategy());
        delegateStrategies.add(new RegisterSessionAuthenticationStrategy(sessionRegistry()));
        return new CompositeSessionAuthenticationStrategy(delegateStrategies);
    }
    @Bean
    SessionInformationExpiredStrategy sessionInformationExpiredStrategy() {
        return new CustomSessionInformationExpiredStrategy("/api/auth/sign-in");
    }
    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }
    @Bean
    public ServletListenerRegistrationBean<HttpSessionEventPublisher> httpSessionEventPublisher() {
        return new ServletListenerRegistrationBean<HttpSessionEventPublisher>(new HttpSessionEventPublisher());
    }
    public SessionAuthenticationStrategy sessionAuthenticationStrategy() {
        List<SessionAuthenticationStrategy> stratList = new ArrayList<>();
        SessionFixationProtectionStrategy concStrat = new SessionFixationProtectionStrategy();
        stratList.add(concStrat);
        RegisterSessionAuthenticationStrategy regStrat = new RegisterSessionAuthenticationStrategy(sessionRegistry());
        stratList.add(regStrat);
        CompositeSessionAuthenticationStrategy compStrat = new CompositeSessionAuthenticationStrategy(stratList);
        return compStrat;
    }

    @Bean
    public HandlerInterceptor myInterceptor() {
        return new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object handler)
                    throws Exception {
                // Code to be executed before the controller is called.
                if (httpServletRequest.getRequestURI().equals("/swagger-ui.html")  || httpServletRequest.getRequestURI() =="/swagger-ui.html" || httpServletRequest.getRequestURI().contains("swagger")) {
                    return true;
                }
                return false;
            }
            @Override
            public void postHandle(HttpServletRequest httpServletRequest, HttpServletResponse response, Object handler,
                                   ModelAndView modelAndView) throws Exception {
                // Code to be executed after the controller is called but before the view is rendered.
                if (httpServletRequest.getRequestURI().equals("/swagger-ui.html")  || httpServletRequest.getRequestURI() =="/swagger-ui.html" || httpServletRequest.getRequestURI().contains("swagger")) {
                    return;
                }
            }
            @Override
            public void afterCompletion(HttpServletRequest httpServletRequest, HttpServletResponse response, Object handler,
                                        Exception ex) throws Exception {
                // Code to be executed after the view is rendered.
                if (httpServletRequest.getRequestURI().equals("/swagger-ui.html")  || httpServletRequest.getRequestURI() =="/swagger-ui.html" || httpServletRequest.getRequestURI().contains("swagger")) {

                    return;
                }
            }
        };
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(myInterceptor()).addPathPatterns("/**")
                .excludePathPatterns("/checkLogin")
                .excludePathPatterns("/AuthorUrl")
                .excludePathPatterns("/login")
//                .excludePathPatterns("/configuration/ui", "/v2/api-docs",
//                        "/swagger-resources/**","/swagger-ui.html")
                .excludePathPatterns("swagger-ui.html")
                .excludePathPatterns("/api/role/get-list")
//                .excludePathPatterns("/api/page/get-list")
                .excludePathPatterns("/error")
                .excludePathPatterns("/api/page/insert",
                        PathResources.JobTitle +"/**")
                .excludePathPatterns(PUBLIC_URLS.toArray(new String[0]))
                .excludePathPatterns(PRIVATE_URLS.toArray(new String[0]));
    }

    public static final List<String> PUBLIC_URLS = Arrays.asList(
            // Auth & Login
            "/api/auth/sign-in",
            "/login",
            "/logoutSSO",
            "/checkLogin/**",
            "/AuthorUrl",
            "/api/tenants/**",
            // Swagger & API Docs
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/v2/api-docs",
            "/v3/api-docs",
            "/swagger-resources",
            "/swagger-resources/**",
            "/configuration/ui",
            "/configuration/security",

            // Web resources
            "/webjars/**",
            "/favicon.ico",

            // Custom endpoints
            "/api/position/test-push",
            "/api/page/get_page_by_current_user",
            "/get_list_user/get-list",
            "/get_list_user/findByUserName",
            "/file/**",
            "/ws/**",
            "/topic/**",
            "/api/**",

            // External path constants
//            PathResources.AUTH + "/**",
            PathResources.ES+"/**",
//            PathResources.Patient + "/**",
//            PathResources.Prescription + "/**",
            PathResources.GET_LIST_BY_TENANT ,
            PathResources.TENANT +"/**" ,
            PathResources.Trino +"/**"




    );

    public static final List<String> PRIVATE_URLS = Arrays.asList(
            PathResources.AUTH + "/**",
            PathResources.Department + "/**",
            PathResources.ROLE + "/**",
            PathResources.PERMISSION + "/**",
            PathResources.PAGE + "/**",
            PathResources.SETTING + "/**",
            PathResources.CATEGORY + "/**",
            PathResources.DATA_TYPE + "/**",
            PathResources.ACTIVITY_LOG + "/**",
            PathResources.Test_Connect+"/**",
            PathResources.TAG+"/**",
            PathResources.Department +"/**",
            PathResources.ROLE +"/**",
            PathResources.EXPLORER +"/**",
            PathResources.APPS +"/**",
            PathResources.DATAFLOWS +"/**",
            PathResources.Dataiplelines +"/**",
            PathResources.Datawarehouse +"/**",
            PathResources.Dashbroards +"/**",
            PathResources.WorkspaceManage +"/**",
            PathResources.Workspace +"/**",
            PathResources.Storage +"/**",
            PathResources.TENANT ,
            PathResources.DATA_SOURCE_INTE,
            PathResources.Department +"/**",
            PathResources.Storage +"/**",
            PathResources.TENANT , PathResources.DATA_SOURCE_INTE,
//            PathResources.AUTH +"/**",



            "/api/**"







    );
    Logger logger = LoggerFactory.getLogger(WebSecurityConfig.class);
}