package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.dto.WorkOrderInfo;
import ha.org.hk.memms.pojo.entity.EamWorkOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface EamWorkOrderRepository extends JpaRepository<EamWorkOrder, Integer> {

    @Query
    EamWorkOrder findByWorkOrderNumber(int workOrderNumber);

    @Query("SELECT new ha.org.hk.memms.pojo.dto.WorkOrderInfo( e, eq, true )"+
            " FROM EamWorkOrder e " +
            "LEFT JOIN MemmsEquipment eq ON e.assetNumber = eq.assetNumber " +
            "WHERE " +
            "e.workOrderNumber = :workOrderNumber")
    WorkOrderInfo findWorkOrderInfoByWorkOrderNumber(@Param("workOrderNumber") int workOrderNumber);


    @Query
    List<EamWorkOrder> findEamWorkOrdersByWorkOrderNumberIn(List<Integer> workOrderNumbers);

    @Query("SELECT new ha.org.hk.memms.pojo.dto.WorkOrderInfo( e, eq, true) "+
            "FROM EamWorkOrder e " +
            "LEFT JOIN MemmsEquipment eq ON e.assetNumber = eq.assetNumber " +
            "WHERE " +
            "(:workOrderNumber IS NULL OR CAST(e.workOrderNumber AS string) LIKE CONCAT(CAST(:workOrderNumber AS string), '%')) AND " +
            "(:workOrderType IS NULL OR e.workOrderType = :workOrderType) AND " +
            "((:startDate IS NULL OR :endDate IS NULL) OR e.lastUpdateDateTime BETWEEN :startDate AND :endDate) AND " +
            "(:hospital IS NULL OR e.hospitalCode = :hospital) AND " +
            "(:workOrderStatusAll = TRUE OR e.workOrderStatus in :workOrderStatus) AND " +
            "(:maintenanceBody IS NULL OR e.maintenanceBody = :maintenanceBody)")
    Page<WorkOrderInfo> filterEamWorkOrder(@Param("workOrderNumber") Integer workOrderNumber,
                                           @Param("workOrderType") String workOrderType,
                                           @Param("startDate") Date startDate,
                                           @Param("endDate") Date endDate,
                                           @Param("hospital") String hospital,
                                           @Param("workOrderStatusAll")Boolean workOrderStatusAll,
                                           @Param("workOrderStatus") List<String> workOrderStatus,
                                           @Param("maintenanceBody") String maintenanceBody,
                                           Pageable pageable);

    @Query("SELECT w FROM EamWorkOrder w WHERE w.assetNumber = :assetNumber AND " +
            "(w.workOrderStatus = :releasedStatus OR w.workOrderStatus = :onHoldStatus OR w.workOrderStatus = :attendedStatus) AND " +
            "w.workOrderType = :workOrderType")
    Optional<EamWorkOrder> findFirstByAssetNumberAndStatusAndType(@Param("assetNumber") Integer assetNumber,
                                                                @Param("releasedStatus") String releasedStatus,
                                                                @Param("onHoldStatus") String onHoldStatus,
                                                                @Param("attendedStatus") String attendedStatus,
                                                                @Param("workOrderType") String workOrderType);
}