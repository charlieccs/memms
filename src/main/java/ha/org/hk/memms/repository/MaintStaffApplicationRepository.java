package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.MaintStaffApplication;

import java.util.Optional;

public interface MaintStaffApplicationRepository extends BaseRepository<MaintStaffApplication, Integer> {
    Optional<MaintStaffApplication> findByApplicationRefId(Integer applicationRefId);

    // Add this method
    Optional<MaintStaffApplication> findByEmail(String email);
}
