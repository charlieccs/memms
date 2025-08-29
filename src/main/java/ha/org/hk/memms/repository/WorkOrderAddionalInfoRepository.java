package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.MemmsWorkOrderAdditionalInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkOrderAddionalInfoRepository extends JpaRepository<MemmsWorkOrderAdditionalInfo, Integer> {

    @Query
    MemmsWorkOrderAdditionalInfo findByWorkOrderNumber(int workOrderNumber);

    List<MemmsWorkOrderAdditionalInfo> findAllByWorkOrderNumber(int workOrderNumber);
}