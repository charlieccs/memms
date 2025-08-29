package ha.org.hk.memms.pojo.entity;

import lombok.Data;

import javax.persistence.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

@Entity
@Table(name = "quartz_control")
@Data
public class QuartzControl {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    Integer id;
    @Column
    String input;
    @Column
    Integer status;
    @Column(name = "last_update_time")
    Date lastUpdateTime;
    @Column(name = "job_name")
    String jobName;
    @Column
    String details;

}
