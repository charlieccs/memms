package ha.org.hk.memms.pojo.entity;

import lombok.Data;

import javax.persistence.*;

@Entity
@Table(name = "error_log")
@Data
public class ErrorLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;
    @Column(name = "batch_uuid")
    private String batchUUID;
    @Column(name = "error_message")
    private String errorMessage;
    @Column(name = "old_file_path")
    private String oldFilePath;
    @Column(name = "row_no")
    private String rowNo;
    @Column(name = "date_time")
    private String dateTime;
    @Column(name = "transfer_info")
    private String transferInfo;
}
