package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.MemmsWorkOrderApprovalLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MemmsWorkOrderApprovalLogRepository extends JpaRepository<MemmsWorkOrderApprovalLog, Integer> {

    MemmsWorkOrderApprovalLog findTopByWorkOrderNumberOrderByIdDesc(Integer workOrderNumber);

    List<MemmsWorkOrderApprovalLog> findByWorkOrderNumberOrderByIdDesc(Integer workOrderNumber);
}
