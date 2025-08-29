package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.EquipmentStatusLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentStatusLogRepository extends JpaRepository<EquipmentStatusLog, Integer> {

    EquipmentStatusLog findTopBySeNumOrderByIdAsc(Integer seNum);

    void deleteBySeNum(@Param("seNum") Integer seNum);

    List<EquipmentStatusLog> findAllByWorkOrderNumberOrderByIdDesc(Integer workOrderNumber);
}
