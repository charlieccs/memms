package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.MaintStaff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface MaintStaffRepository extends JpaRepository<MaintStaff, Integer> {

    @Query
    MaintStaff findByStaffId(int staffId);

    @Query
    MaintStaff findByStaffNumIgnoreCase(String staffNum);

    @Query("SELECT m FROM MaintStaff m WHERE CONCAT(m.firstName, ' ', m.lastName) = :fullName")
    MaintStaff findByFullName(String fullName);

    @Query
    int deleteByStaffNum(String staffName);

    @Query
    MaintStaff findByEmailIgnoreCaseAndStaffNumIgnoreCase(String email, String staffNum);

    MaintStaff findByEmailIgnoreCase(String email);

    MaintStaff findByStaffNum(String corpId);
}