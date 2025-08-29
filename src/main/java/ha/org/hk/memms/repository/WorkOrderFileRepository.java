package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.MemmsWorkOrderFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkOrderFileRepository extends JpaRepository<MemmsWorkOrderFile, Integer> {

    @Query
    MemmsWorkOrderFile findAllByIdAndFileName(Integer id, String file_name);

    @Query
    List<MemmsWorkOrderFile> findByWorkOrderNumber(int workOrderNumber);

    @Query
    List<MemmsWorkOrderFile> findMemmsWorkOrderFilesByWorkOrderNumberIn(List<Integer> workOrderNumbers);
}