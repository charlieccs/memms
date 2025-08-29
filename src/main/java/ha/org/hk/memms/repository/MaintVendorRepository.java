package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.MaintVendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MaintVendorRepository extends JpaRepository<MaintVendor, String> {

  @Query
  MaintVendor findByVendorName(String name);

  }