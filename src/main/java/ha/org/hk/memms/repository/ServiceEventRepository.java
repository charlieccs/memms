package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.ServiceEvent;
import ha.org.hk.memms.pojo.vo.ServiceEventStat;
import ha.org.hk.memms.pojo.vo.response.ServiceEventCheckoutList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceEventRepository extends JpaRepository<ServiceEvent, Integer> {
    @Query
    List<ServiceEvent> findAllByWorkOrderNumber(int workOrderNumber);

    @Query
    List<ServiceEvent> findAllByWorkOrderNumberOrderByLastSavedDtmDesc(int workOrderNumber);

    @Query
    ServiceEvent findBySeNum(int seNum);

    @Query("SELECT new ha.org.hk.memms.pojo.vo.ServiceEventStat(" +
            "se.workOrderNumber, " +
            "SUM(CASE WHEN se.seType IN ('On Site', 'Workshop', 'Remote') THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN se.seType IN ('Supplementary', 'HA Info') THEN 1 ELSE 0 END)) " +
            "FROM ServiceEvent se " +
            "WHERE se.workOrderNumber IN :workOrderList " +
            "GROUP BY se.workOrderNumber")
    List<ServiceEventStat> getServiceEventStatByWorkOrderNumber(@Param("workOrderList") List<Integer> workOrderNumber);

    @Query(value = "select distinct se.workOrderNumber" +
            " from ServiceEvent se " +
            " where se.seStatus = :seStatus")
    List<Integer> getWorkOrderNumbersBySeStatus(@Param("seStatus") String seStatus);

    @Query("SELECT se " +
            "FROM ServiceEvent se " +
            "WHERE se.seNum IN :seNums " +
            "AND se.seStatus != :seStatus " +
            "AND se.serviceStatus is not NULL"
    )
    List<ServiceEvent> findMultipleCheckoutInformation(
            @Param("seNums") List<Integer> seNums, @Param("seStatus") String seStatus);

    @Query(value = "SELECT work_order_number as workOrderNumber, se_num as seNum FROM memms_work_order " +
            "LEFT JOIN service_event USING (work_order_number) " +
            "WHERE memms_work_order.maintenance_body = :maintenanceBody " +
            "AND service_event.se_status IN (:seStatuses) " +
            "AND service_event.service_status is not null " +
            "AND service_event.maint_staff_id = :maintStaffId ", nativeQuery = true)
    List<ServiceEventCheckoutList> checkOutList(
            @Param("maintenanceBody") String maintenanceBody,
            @Param("maintStaffId") int maintStaffId,
            @Param("seStatuses") List<String> seStatuses
    );

    @Query(value = "SELECT COUNT(se.work_order_number) " +
            "FROM service_event se " +
            "WHERE se.se_status IN (:seStatuses) " +
            "AND se.service_status IS NOT NULL " +
            "AND se.maint_staff_id = :maintStaffId", nativeQuery = true)
    Integer checkOutListCount(@Param("maintStaffId") int maintStaffId, @Param("seStatuses") List<String> seStatuses);

    List<ServiceEvent> findAllBySeNumIn(List<Integer> seNums);

    @Query("SELECT COUNT(se) FROM ServiceEvent se LEFT JOIN EamWorkOrder wo ON se.workOrderNumber = wo.workOrderNumber WHERE wo.assetNumber = :assetNumber AND se.seStatus = :seStatus")
    Integer countCheckedInServiceEventsByAssetNumber(@Param("assetNumber") Integer assetNumber, @Param("seStatus") String seStatus);

    @Query("SELECT COUNT(se) FROM ServiceEvent se WHERE se.workOrderNumber = :workOrderNumber AND se.seStatus = 'Checked In'")
    Integer countCheckedInServiceEventsByWorkOrderNumber(@Param("workOrderNumber") int workOrderNumber);

    @Query(value = "SELECT se.* " +
            "FROM service_event se " +
            "JOIN memms_work_order wo ON se.work_order_number = wo.work_order_number " +
            "WHERE wo.asset_number = :assetNumber " +
            "ORDER BY se.collection_time DESC", nativeQuery = true)
    List<ServiceEvent> findAllByAssetNumberOrderByCollectionTimeDesc(@Param("assetNumber") Integer assetNumber);


    int countByWorkOrderNumber(int workOrderNumber);

    @Query("SELECT se FROM ServiceEvent se " +
            "WHERE se.workOrderNumber IN :workOrderNumbers " +
            "AND se.seStatus IN :seStatuses " +
            "AND se.seType = :seType")
    List<ServiceEvent> findByWorkOrderNumbersAndSeStatusesAndSeType(
            @Param("workOrderNumbers") List<Integer> workOrderNumbers,
            @Param("seStatuses") List<String> seStatuses,
            @Param("seType") String seType);

    @Query(value = "SELECT DISTINCT se.work_order_number " +
            "FROM service_event se " +
            "JOIN memms_work_order wo ON se.work_order_number = wo.work_order_number " +
            "WHERE wo.maintenance_body = :maintenanceBody " +
            "AND se.se_status = :seStatus", nativeQuery = true)
    List<Integer> findWorkOrderNumbersByMaintenanceBodyAndSeStatus(
            @Param("maintenanceBody") String maintenanceBody,
            @Param("seStatus") String seStatus
    );

    @Query(value = "SELECT se.* " +
            "FROM service_event se " +
            "JOIN memms_work_order wo ON se.work_order_number = wo.work_order_number " +
            "WHERE wo.asset_number = :assetNumber " +
            "AND se.se_type = :displayValue " +
            "AND wo.maintenance_body = :maintenanceBody", nativeQuery = true)
    List<ServiceEvent> findAllByAssetNumberSeTypeAndMaintenanceBody(@Param("assetNumber") Integer assetNumber,
                                                                    @Param("displayValue") String displayValue,
                                                                    @Param("maintenanceBody") String maintenanceBody);

    @Query("SELECT se FROM ServiceEvent se " +
            "JOIN MemmsWorkOrder wo ON se.workOrderNumber = wo.workOrderNumber " +
            "JOIN MemmsEquipment eq ON wo.assetNumber = eq.assetNumber " +
            "WHERE eq.assetNumber = :assetNumber " +
            "AND wo.maintenanceBody = eq.equipmentCollectedBy " +
            "AND se.seStatus = :awaitCollectStatus")
    List<ServiceEvent> findAwaitCollectEventsByAssetNumber(@Param("assetNumber") Integer assetNumber,
                                                           @Param("awaitCollectStatus") String awaitCollectStatus);

    int countByWorkOrderNumberAndSeTypeNotIn(int workOrderNumber, List<String> list);

    boolean existsByWorkOrderNumberInAndSeTypeAndSeStatus(List<Integer> workOrderNumbers, String displayValue, String displayValue1);

    List<ServiceEvent> findAllByWorkOrderNumberIn(List<Integer> workOrderNumbers);

    List<ServiceEvent> findByWorkOrderNumberAndSeTypeNotInOrderByIdDesc(
            Integer workOrderNumber, List<String> excludedSeTypes);

    // In ServiceEventRepository.java
    @Query(value = "SELECT * FROM service_event WHERE work_order_number = :workOrderNumber AND se_type = 'Workshop' AND se_status = :seStatus", nativeQuery = true)
    List<ServiceEvent> findWorkshopServiceEventsByWorkOrderNumberAndSeStatus(@Param("workOrderNumber") Integer workOrderNumber, @Param("seStatus") String seStatus);

    @Query("SELECT se.workOrderNumber FROM ServiceEvent se WHERE se.seStatus IN :statuses AND se.seType NOT IN :types")
    List<Integer> getWorkOrderNumbersBySeStatusAndSeTypeNotIn(@Param("statuses") List<String> statuses, @Param("types") List<String> types);
}