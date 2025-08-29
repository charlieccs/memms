package ha.org.hk.memms.pojo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "service_event_file")
@Data
public class ServiceEventFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "visit_code")
    private String visitCode;

    @Column(name = "file_name")
    @JsonProperty("fileName")
    private String file_name;

    @Column(name = "file_path", nullable = false)
    @JsonProperty("filePath")
    private String file_path;

    @JsonIgnore
    @Column(name = "created_by")
    private String created_by;

    @JsonIgnore
    @Column(name = "created_dtm")
    private Date created_dtm;

    @JsonIgnore
    @Column(name = "modified_by")
    private String modified_by;

    @JsonIgnore
    @Column(name = "modified_dtm")
    private Date modified_dtm;
}
