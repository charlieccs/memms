package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.MemmsEquipment;;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MemmsEquipmentRepository extends JpaRepository<MemmsEquipment, Integer> {

    @Query
    MemmsEquipment findByAssetNumber(int equipmentId);

    @Query("SELECT eq.assetNumber from MemmsEquipment eq ")
    List<Integer> getAllAssetNumber();

    List<MemmsEquipment> findAllByAssetNumberIn(List<Integer> assetNumbers);

    List<MemmsEquipment> findAllByLocationCodeAndAndHospitalCodeAndAndEquipmentStatus(String LocationCode, String HospitalCode, String EquipmentStatus);

    List<MemmsEquipment> findByAssetNumberIn(List<Integer> assetNumbers);

    @Query("SELECT COUNT(mwo) + " +
            "(SELECT COUNT(eam) FROM EamWorkOrder eam WHERE eam.assetNumber = :assetNumber AND eam.workOrderStatus = 'Released' " +
            "AND eam.workOrderType = 'Corrective' AND eam.workOrderNumber <> :workOrderNumber AND eam.workOrderNumber NOT IN " +
            "(SELECT mwo.workOrderNumber FROM MemmsWorkOrder mwo WHERE mwo.assetNumber = :assetNumber AND mwo.workOrderStatus <> 'Reviewed' AND mwo.workOrderType = 'Corrective' AND mwo.workOrderNumber <> :workOrderNumber)) " +
            "FROM MemmsWorkOrder mwo WHERE mwo.assetNumber = :assetNumber AND mwo.workOrderStatus <> 'Reviewed' AND mwo.workOrderType = 'Corrective' AND mwo.workOrderNumber <> :workOrderNumber")
    int countOngoingWorkOrders(@Param("assetNumber") Integer assetNumber, @Param("workOrderNumber") Integer workOrderNumber);
}