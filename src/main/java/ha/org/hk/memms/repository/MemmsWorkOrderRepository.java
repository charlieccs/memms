package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.dto.WorkOrderInfo;
import ha.org.hk.memms.pojo.entity.MemmsWorkOrder;
import ha.org.hk.memms.pojo.vo.request.ErpMemmsWoItem;
import ha.org.hk.memms.pojo.vo.response.AccessBadge;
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
public interface MemmsWorkOrderRepository extends JpaRepository<MemmsWorkOrder, Integer> {

    @Query
    MemmsWorkOrder findByWorkOrderNumber(int workOrderNumber);

    @Query("SELECT new ha.org.hk.memms.pojo.dto.WorkOrderInfo( w, eq, false)"+
            " FROM MemmsWorkOrder w " +
            "LEFT JOIN MemmsEquipment eq ON w.assetNumber = eq.assetNumber " +
            "WHERE " +
            "w.workOrderNumber = :workOrderNumber")
    WorkOrderInfo findWorkOrderInfoByWorkOrderNumber(@Param("workOrderNumber") int workOrderNumber);

    @Query("SELECT mWO FROM MemmsWorkOrder mWO " +
            "LEFT JOIN MemmsEquipment eq ON mWO.assetNumber = eq.assetNumber " +
            "LEFT JOIN MaintVendor mV ON mV.vendorName = mWO.maintenanceBody " +
            "WHERE ( mWO.needMemmsComplete = 'Y' OR ( mWO.workOrderStatus = 'Reviewed' AND mWO.eAMCompleted = 'Y' ) )" +
            "AND mV.dataToEam = 'YES' " +
            "AND mWO.syncedEAM = 'N' " +
            "AND mWO.workOrderStatus in :status "
            )
    List<MemmsWorkOrder> findAllWorkOrderToBeUploadToErp(@Param("status") List<String> workOrderStatus);

    @Query("SELECT mWO FROM MemmsWorkOrder mWO " +
            "LEFT JOIN MemmsEquipment eq ON mWO.assetNumber = eq.assetNumber " +
            "LEFT JOIN MaintVendor mV ON mV.vendorName = mWO.maintenanceBody " +
            "WHERE ( mWO.needMemmsComplete = 'Y' OR ( mWO.workOrderStatus = 'Reviewed' AND mWO.eAMCompleted = 'Y' ) )" +
            "AND mV.dataToEam = 'YES' " +
            "AND mWO.syncedEAMFile = 'N' " +
            "AND mWO.workOrderStatus = :status "
    )
    List<MemmsWorkOrder> findAllWorkOrderFileToBeUploadToErp(@Param("status") String workOrderStatus);

    @Query
    MemmsWorkOrder getFirstByAssetNumberOrderByLastUpdateDateTimeDesc(int assetNumber);

    @Query("SELECT new ha.org.hk.memms.pojo.dto.WorkOrderInfo( w, eq, false)"+
            " FROM MemmsWorkOrder w " +
            "LEFT JOIN MemmsEquipment eq ON w.assetNumber = eq.assetNumber " +
            "WHERE " +
            "w.maintenanceBody = :maintenanceBody")
    List<WorkOrderInfo> findByMaintenanceBody(@Param("maintenanceBody") String maintenanceBody);

    @Query("SELECT new ha.org.hk.memms.pojo.vo.response.AccessBadge(" +
            "ms.maintenanceBody, " +
            "CONCAT(ms.firstName, ' ', ms.lastName), " +
            "wo.workOrderNumber, " +
            "eq.locationCode, " +
            "eq.assetDescription, " +
            "eq.model, " +
            "eq.brand) " +
            "FROM MemmsWorkOrder wo " +
            "JOIN MaintStaff ms ON ms.staffId = :staffId " +
            "JOIN MemmsEquipment eq ON wo.assetNumber = eq.assetNumber " +
            "WHERE wo.workOrderNumber = :workOrderNo")
    AccessBadge findAccessBadgeByStaffIdAndWorkOrderNumber(@Param("staffId") int staffId, @Param("workOrderNo") int workOrderNo);

    @Query("SELECT new ha.org.hk.memms.pojo.dto.WorkOrderInfo( w, eq, false)"+
            " FROM MemmsWorkOrder w " +
            "LEFT JOIN MemmsEquipment eq ON w.assetNumber = eq.assetNumber " +
            "WHERE " +
            "(:workOrderNumber IS NULL OR CAST(w.workOrderNumber AS string) LIKE CONCAT(CAST(:workOrderNumber AS string), '%')) AND " +
            "(:workOrderType IS NULL OR w.workOrderType = :workOrderType) AND " +
            "(:startDate IS NULL OR :endDate IS NULL OR w.lastUpdateDateTime BETWEEN :startDate AND :endDate) AND " +
            "(:hospital IS NULL OR eq.hospitalCode = :hospital) AND " +
            "(:workOrderStatusAll IS TRUE OR w.workOrderStatus IN :workOrderStatus) AND " +
            "(:maintenanceBody IS NULL OR w.maintenanceBody = :maintenanceBody)")
    Page<WorkOrderInfo> findByFilter(@Param("workOrderNumber") Integer workOrderNumber,
                                     @Param("workOrderType") String workOrderType,
                                     @Param("startDate") Date startDate,
                                     @Param("endDate") Date endDate,
                                     @Param("hospital") String hospital,
                                     @Param("workOrderStatusAll")Boolean workOrderStatusAll,
                                     @Param("workOrderStatus") List<String>  workOrderStatus,
                                     @Param("maintenanceBody") String maintenanceBody,
                                     Pageable pageable);


    List<MemmsWorkOrder> findAllByWorkOrderNumberIn(List<Integer> workOrderNumber);

    @Query(" SELECT new ha.org.hk.memms.pojo.vo.request.ErpMemmsWoItem(m, v) " +
            "FROM MemmsWorkOrder m " +
            "LEFT JOIN MaintVendor v ON m.maintenanceBody = v.vendorName " +
            "WHERE m.workOrderNumber IN :workOrderNumbers ")
    List<ErpMemmsWoItem> findAllErpPushItemsByWorkOrderNummberIn(@Param("workOrderNumbers") List<Integer> workOrderNumbers);
    @Query("SELECT w FROM MemmsWorkOrder w WHERE w.assetNumber = :assetNumber AND " +
            "(w.workOrderStatus = :releasedStatus OR w.workOrderStatus = :onHoldStatus OR w.workOrderStatus = :attendedStatus) AND " +
            "w.workOrderType = :workOrderType")
    Optional<MemmsWorkOrder> findFirstByAssetNumberAndStatusAndType(@Param("assetNumber") Integer assetNumber,
                                                                  @Param("releasedStatus") String releasedStatus,
                                                                  @Param("onHoldStatus") String onHoldStatus,
                                                                  @Param("attendedStatus") String attendedStatus,
                                                                  @Param("workOrderType") String workOrderType);

    @Query("SELECT mwo FROM MemmsWorkOrder mwo WHERE mwo.workOrderNumber IN :workOrderNumbers")
    List<MemmsWorkOrder> findWorkOrderNumbersIn(List<Integer> workOrderNumbers);

    @Query("SELECT w.workOrderNumber FROM MemmsWorkOrder w WHERE w.assetNumber = :assetNumber AND w.workOrderStatus NOT IN (:reviewed, :closed)")
    List<Integer> findActiveWorkOrderNumbersByAssetNumber(@Param("assetNumber") Integer assetNumber, @Param("reviewed") String reviewed, @Param("closed") String closed);


    List<MemmsWorkOrder> findByAssetNumber(int assetNumber);

    List<MemmsWorkOrder> findByAssetNumberAndMaintenanceBody(int assetNumber, String contractor);

    List<MemmsWorkOrder> findAllByAssetNumber(Integer assetNumber);

    // In MemmsWorkOrderRepository
    @Query("select w.workOrderNumber from MemmsWorkOrder w where w.assetNumber = :assetNumber and w.workOrderStatus = :status")
    List<Integer> findWorkOrderNumberByAssetNumberAndWorkOrderStatus(@Param("assetNumber") Integer assetNumber, @Param("status") String status);

    List<MemmsWorkOrder> findAllByWorkOrderNumber(int workOrderNumber);

    List<MemmsWorkOrder> findByAssetNumberAndMaintenanceBodyNot(Integer assetNumber, String contractor);
}

