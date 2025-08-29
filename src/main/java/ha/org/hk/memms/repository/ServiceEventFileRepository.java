package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.QServiceEventFile;
import ha.org.hk.memms.pojo.entity.ServiceEventFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ServiceEventFileRepository  extends JpaRepository<ServiceEventFile, Integer> {

    @Query("SELECT COUNT(sef) FROM ServiceEventFile sef WHERE sef.visitCode = :visitCode")
    int countByVisitCode(@Param("visitCode") String visitCode);

    @Query("SELECT sef FROM ServiceEventFile sef WHERE sef.visitCode = :visitCode")
    List<ServiceEventFile> getServiceEventFileByVisitCode(@Param("visitCode") String visitCode);
}
