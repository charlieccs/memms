package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.MemmsWorkOrderApprovalLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
public interface WorkOrderApprovalLogRepository extends JpaRepository<MemmsWorkOrderApprovalLog, Integer> {
    @Query
    List<MemmsWorkOrderApprovalLog> findByWorkOrderNumberOrderByApprovalAtDesc(Integer workOrderNumber);
}
