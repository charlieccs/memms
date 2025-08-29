package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.MaintStaffQualify;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MaintStaffQualifyRepository extends JpaRepository<MaintStaffQualify, Integer> {

    @Query
    List<MaintStaffQualify> findByStaffIdAndStatus(int staffId, String status);

    @Query(value = "SELECT COUNT(*) FROM maint_staff_qualify WHERE staff_id = :staffId AND status = 'Active' AND " +
            "(:maintContractNum IS NULL OR LOWER(maint_contract_num) = 'all' OR maint_contract_num = :maintContractNum) AND " +
            "(:itemCode IS NULL OR LOWER(item_code) = 'all' OR item_code = :itemCode) AND " +
            "(:manufacturer IS NULL OR LOWER(manufacturer) = 'all' OR manufacturer = :manufacturer) AND " +
            "(:brand IS NULL OR LOWER(brand) = 'all' OR brand = :brand) AND " +
            "(:model IS NULL OR LOWER(model) = 'all' OR model = :model)", nativeQuery = true)
    long countQualifyingRecords(@Param("staffId") Integer staffId,
                                @Param("maintContractNum") String maintContractNum,
                                @Param("itemCode") Integer itemCode,
                                @Param("manufacturer") String manufacturer,
                                @Param("brand") String brand,
                                @Param("model") String model);


    List<MaintStaffQualify> findByStaffId(Integer staffId);
}