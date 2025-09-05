package bkav.com.springboot.security.services;

import bkav.com.springboot.models.Entities.Permission;
import bkav.com.springboot.models.Entities.RoleGroup;
import bkav.com.springboot.models.Entities.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@NoArgsConstructor
public class UserDetailsImpl implements UserDetails {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String username;

    private String email;

    @Getter
    private List<Long> roles = new ArrayList<>();

    @JsonIgnore
    private String password;

    private Collection<? extends GrantedAuthority> authorities;

    public UserDetailsImpl(Long id, String username, String email, String password,
                           Collection<? extends GrantedAuthority> authorities,
                           List<Long> roles
    ) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.authorities = authorities;
        this.roles = roles;
    }

//    public static UserDetailsImpl build(User user, List<Permission> permissionReq) {
//        if (permissionReq.size() > 0) {
//            List<String> rolePermission = new ArrayList<>();
//            permissionReq.stream().distinct().forEach(permission -> {
////                rolePermission.add(permission.getNameRole() + "_" + permission.getNamePermission());
//            });
//            System.out.println("user roles: " + user.getRoles());
//            List<Long> roles = user.getRoles()
//                    .stream()
//                    .map(RoleGroup::getId)
//                    .collect(Collectors.toList());
//            System.out.println("Mapped role IDs: " + roles);
//            List<GrantedAuthority> authorities = rolePermission.stream()
//                    .map(permission -> new SimpleGrantedAuthority(permission))
//                    .collect(Collectors.toList());
//
//            return new UserDetailsImpl(
//                    user.getId(),
//                    user.getUsername(),
//                    user.getEmail(),
//                    //anhvty
//                    user.getPassword(),
////                    user.getUsername(),
//                    authorities,
//                    roles
//            );
//        } else {
//            List<RoleGroup> roleGroups = user.getRoles().stream()
//                    .collect(Collectors.toList());
//
//            List<Permission> permissions = new ArrayList<>();
//
//            roleGroups.stream().forEach(roleGroup -> {
//                roleGroup.getPermissions().forEach(permission -> {
//                    permissions.add(permission);
//                });
//            });
//
//            List<Permission> permissionList = new ArrayList<>();
//
//            permissions.stream().distinct().forEach(permission -> {
//                        permissionList.add(permission);
//                    }
//            );
//
//            List<String> rolePermission = new ArrayList<>();
//            permissionList.stream().distinct().forEach(permission -> {
////                rolePermission.add(permission.getNameRole() + "_" + permission.getNamePermission());
//            });
//
//            List<Long> roles = user.getRoles()
//                    .stream()
//                    .map(RoleGroup::getId)
//                    .collect(Collectors.toList());
//
//            List<GrantedAuthority> authorities = rolePermission.stream()
//                    .map(permission -> new SimpleGrantedAuthority(permission))
//                    .collect(Collectors.toList());
//
//            UserDetailsImpl userDetails =  new UserDetailsImpl(
//                    user.getId(),
//                    user.getUsername(),
//                    user.getEmail(),
//                    //anhvty
//                    user.getPassword(),
    ////                    user.getUsername(),
//                    authorities,
//                    roles
//            );
//            return userDetails;
//        }
//    }

    public static UserDetailsImpl build(User user, List<RoleGroup> roleGroups) {
        // Lấy danh sách permission từ các RoleGroup
        List<Permission> permissions = roleGroups.stream()
                .flatMap(role -> role.getPermissions().stream())
                .distinct()
                .collect(Collectors.toList());

        // Tạo authorities từ danh sách permission nếu cần (tùy thuộc bạn muốn xài cái gì trong security)
        List<GrantedAuthority> authorities = new ArrayList<>();
        for (Permission permission : permissions) {
            // Nếu muốn có định danh theo roleId, có thể custom tên authority tại đây nếu cần
            // Ví dụ: "ROLE_1_READ", "ROLE_2_WRITE"
            // authorities.add(new SimpleGrantedAuthority("ROLE_" + permission.getNamePermission()));

            // Hoặc chỉ đơn giản bỏ qua nếu bạn không cần dùng permission ở đây
        }

        // Lấy danh sách roleId
        List<Long> roleIds = roleGroups.stream()
                .map(RoleGroup::getId)
                .collect(Collectors.toList());
        UserDetailsImpl userDetails =  new UserDetailsImpl(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPassword(),
                authorities,
                roleIds) ;
        System.out.println(userDetails);

        return userDetails;
    }


//    @Override
//    public Collection<? extends GrantedAuthority> getAuthorities() {
//        return authorities;
//    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        if (roles != null && !roles.isEmpty()) {
            return roles.stream()
                    .map(role -> new SimpleGrantedAuthority(role.toString()))
                    .collect(Collectors.toList());
        }

        if (authorities != null) {
            return authorities;
        }

        return new ArrayList<>();
    }


    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        UserDetailsImpl user = (UserDetailsImpl) o;
        return Objects.equals(id, user.id);
    }

}
