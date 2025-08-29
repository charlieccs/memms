package ha.org.hk.memms.pojo.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "activity_log")
public class ActivityLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "action", length = 100)
    private String action;

    @Column(name = "input", length = 500)
    private String input;

    @Column(name = "result", length = 2000)
    private String result;

    @Column(name = "operated_by", length = 50)
    private String operatedBy;

    @Column(name = "timestamp")
    private Date timestamp;

}