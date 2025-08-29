package ha.org.hk.memms.service;

import ha.org.hk.memms.pojo.entity.MaintStaffQualify;
import ha.org.hk.memms.pojo.vo.request.maintStaffQualifyCreateUpdateRequest;
import ha.org.hk.memms.repository.MaintStaffQualifyRepository;
import ha.org.hk.memms.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Service
@Slf4j
public class MaintStaffQualifyService {

    @Autowired
    private MaintStaffQualifyRepository maintStaffQualifyRepository;

    public MaintStaffQualify save(maintStaffQualifyCreateUpdateRequest qualify) {
        String corpId = (String) ((Map<String, Object>) ThreadLocalUtil.get()).get("corpId");
        Date now = new Date();

        MaintStaffQualify maintStaffQualify = new MaintStaffQualify();
        maintStaffQualify.setStaffId(qualify.getStaffId());
        maintStaffQualify.setStatus("Active");
        maintStaffQualify.setMaintContractNum(qualify.getMaintContractNum());
        maintStaffQualify.setItemCode(qualify.getItemCode());
        maintStaffQualify.setManufacturer(qualify.getManufacturer());
        maintStaffQualify.setBrand(qualify.getBrand());
        maintStaffQualify.setModel(qualify.getModel());
        maintStaffQualify.setItemDesc(qualify.getItemDesc());
        maintStaffQualify.setRemark(qualify.getRemark());
        maintStaffQualify.setCreatedBy(corpId);
        maintStaffQualify.setCreatedDtm(now);
        maintStaffQualify.setModifiedBy(corpId);
        maintStaffQualify.setModifiedDtm(now);

        return maintStaffQualifyRepository.save(maintStaffQualify);
    }

    public MaintStaffQualify update(maintStaffQualifyCreateUpdateRequest qualify, Integer id) {
        MaintStaffQualify existingQualify = maintStaffQualifyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Qualify not found"));

        if (qualify.getStaffId() != null) {
            existingQualify.setStaffId(qualify.getStaffId());
        }
        updateFieldIfNotNull(qualify.getMaintContractNum(), existingQualify::setMaintContractNum);
        updateFieldIfNotNull(qualify.getItemCode(), existingQualify::setItemCode);
        updateFieldIfNotNull(qualify.getManufacturer(), existingQualify::setManufacturer);
        updateFieldIfNotNull(qualify.getBrand(), existingQualify::setBrand);
        updateFieldIfNotNull(qualify.getModel(), existingQualify::setModel);
        updateFieldIfNotNull(qualify.getItemDesc(), existingQualify::setItemDesc);
        updateFieldIfNotNull(qualify.getRemark(), existingQualify::setRemark);

        String corpId = (String) ((Map<String, Object>) ThreadLocalUtil.get()).get("corpId");
        existingQualify.setModifiedBy(corpId);
        existingQualify.setModifiedDtm(new Date());

        return maintStaffQualifyRepository.save(existingQualify);
    }

    private void updateFieldIfNotNull(String newValue, Consumer<String> setter) {
        if (newValue != null && !newValue.isEmpty()) {
            setter.accept(newValue);
        }
    }

    public void delete(Integer id) {
        MaintStaffQualify existingQualify = maintStaffQualifyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Qualify not found"));
        maintStaffQualifyRepository.delete(existingQualify);
    }

    public List<MaintStaffQualify> findByStaffId(Integer staffId) {
        List<MaintStaffQualify> qualifies = maintStaffQualifyRepository.findByStaffId(staffId);
        if (qualifies.isEmpty()) {
            throw new RuntimeException("Qualify not found");
        }
        return qualifies;
    }
}
