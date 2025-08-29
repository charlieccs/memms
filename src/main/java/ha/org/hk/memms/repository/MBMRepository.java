package ha.org.hk.memms.repository;

import ha.org.hk.memms.pojo.entity.MBM;

public interface MBMRepository extends BaseRepository<MBM, Integer> {
    MBM findFirstByItemCodeAndManufacturerAndBrandAndModelAndActiveEquipmentGreaterThan(Integer itemCode, String manufacturer, String brand, String model, int i);
}
