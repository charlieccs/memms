package ha.org.hk.memms.pojo.entity;

import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "error_log_erp")
@Data
public class ERPErrorLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;
    @Column(name = "batch_uuid")
    private String batchUUID;
    @Column(name = "error_message")
    private String errorMessage;
    @Column(name = "date_time")
    private Date dateTime;

}
