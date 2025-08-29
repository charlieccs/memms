package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.Barcode1d;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface Barcode1dRepository extends JpaRepository<Barcode1d, Integer> {
    boolean existsByHashCode(String candidateHashcode);

    Barcode1d findByHashCode(String candidateHashcode);

    void deleteByCreateDateTimeBefore(Date date);
}
