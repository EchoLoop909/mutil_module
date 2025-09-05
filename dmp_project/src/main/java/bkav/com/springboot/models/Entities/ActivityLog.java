package bkav.com.springboot.models.Entities;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "activitylog")
@Getter
@Setter
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;

    @Column(name = "ActivityType")
    private int activityType;

    @Column(name = "Ip")
    private String ip;

    @Column(name = "UserId")
    private Long userId;

    @Column(name = "Username")
    private String username;

    @Column(name = "Content")
    private String content;

    @Column(name = "CreateTime")
    private Date createTime = new Date();

    @Column(name = "TypeActivity")
    private String type;

    public ActivityLog() {
    }

    public ActivityLog(int activityType, String ip, Long userId, String username, String content, Date createTime, String type) {
        this.activityType = activityType;
        this.ip = ip;
        this.userId = userId;
        this.username = username;
        this.content = content;
        this.createTime = createTime;
        this.type = type;
    }
}
