package ha.org.hk.memms.pojo.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "barcode_1d")
public class Barcode1d {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "checkout_info", length = 500)
    private String checkoutInfo;

    @Column(name = "hashcode", length = 10)
    private String hashCode;

    @Column(name = "create_dt")
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date createDateTime;

}
