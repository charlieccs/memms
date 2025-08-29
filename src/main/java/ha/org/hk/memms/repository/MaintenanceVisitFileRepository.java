package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.ServiceEventFile;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaintenanceVisitFileRepository extends BaseRepository<ServiceEventFile, Integer> {

    @Query
    ServiceEventFile findAllById(int inputId);

    List<ServiceEventFile> findAllByVisitCode(String visitCode);

    void deleteByVisitCode(String visitCode);
}
