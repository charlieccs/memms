package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.MemmsWorkOrderFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MemmsWorkOrderFileRepository extends JpaRepository<MemmsWorkOrderFile, Integer> {

    @Query("SELECT DISTINCT m.workOrderNumber FROM MemmsWorkOrderFile m WHERE m.workOrderNumber IN :workOrderNumbers")
    List<Integer> findWorkOrderNumbersWithRecords(@Param("workOrderNumbers") List<Integer> workOrderNumbers);

}
