package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.StatusCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StatusCodeRepository extends JpaRepository<StatusCode, Integer> {


    @Query("SELECT sc FROM StatusCode sc ORDER BY sc.groupCode, sc.sorting")
    List<StatusCode> getAllBy();
}
