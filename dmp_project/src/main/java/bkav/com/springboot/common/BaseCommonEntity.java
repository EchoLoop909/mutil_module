//package bkav.com.springboot.common;
//
//import com.fasterxml.jackson.annotation.JsonIgnore;
//import lombok.Data;
//import lombok.Getter;
//import lombok.Setter;
//import org.springframework.data.annotation.CreatedBy;
//import org.springframework.data.annotation.CreatedDate;
//import org.springframework.data.annotation.LastModifiedBy;
//import org.springframework.data.annotation.LastModifiedDate;
//import org.springframework.data.jpa.domain.support.AuditingEntityListener;
//
//import javax.persistence.*;
//import java.util.Date;
//
//@MappedSuperclass
//@Data
//@Setter
//@Getter
//@EntityListeners(AuditingEntityListener.class)
//public class BaseCommonEntity {
//
//
//    @JsonIgnore
//    @Column(name = "create_time", updatable = false)
//    @CreatedDate
//    private Date create_time;
//
//    @JsonIgnore
//    @Column(name = "modify_time")
//    @LastModifiedDate
//    private Date modify_time;
//
//    @JsonIgnore
//    @Column(name = "createBy", updatable = false)
//    @CreatedBy
//    private String createBy;
//
//    @JsonIgnore
//    @Column(name = "updateBy")
//    @LastModifiedBy
//    private String updateBy;
//}
