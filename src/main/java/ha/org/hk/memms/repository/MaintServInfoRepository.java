package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.MaintServInfo;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaintServInfoRepository extends BaseRepository<MaintServInfo, Integer> {

    MaintServInfo findFirstByItemCodeAndManufacturerAndBrandAndModel(@Param("itemCode") Integer itemCode, @Param("manufacturer") String manufacturer, @Param("brand") String brand, @Param("model") String model);


}
