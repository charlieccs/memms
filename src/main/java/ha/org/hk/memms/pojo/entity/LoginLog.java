package ha.org.hk.memms.pojo.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "login_log")
public class LoginLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "ip_location", length = 300)
    private String ipLocation;

    @Column(name = "login_device", length = 200)
    private String loginDevice;

    @Column(name = "type", length = 200)
    private String type;

    @Column(name = "user", length = 50)
    private String user;

    @Column(name = "timestamp")
    private Date timestamp;

}