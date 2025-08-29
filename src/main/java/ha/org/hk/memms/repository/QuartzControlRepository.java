package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.QuartzControl;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuartzControlRepository extends JpaRepository<QuartzControl, Long> {
    public QuartzControl findByJobName(String name);
}
