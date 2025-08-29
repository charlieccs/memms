package ha.org.hk.memms.pojo.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Getter
@Setter
@Entity
@Table(name = "maint_vendor")
public class MaintVendor {
    @Id
    @Column(name = "vendor_code", nullable = false)
    private String vendorCode;

    @Column(name = "vendor_name", nullable = false)
    private String vendorName;

    @Column(name = "vendor_gln")
    private String vendorGln;

    @Column(name = "ha_gln")
    private String haGln;

    @Column(name = "vendor_gs1")
    private String vendorGs1;

    @Column(name = "data_to_eam")
    private String dataToEam;

    @Column(name = "vendor_status")
    private String vendorStatus;

}