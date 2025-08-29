package ha.org.hk.memms.service;

import ha.org.hk.memms.pojo.entity.MaintVendor;
import ha.org.hk.memms.repository.MaintVendorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MaintVendorService {
    @Autowired
    MaintVendorRepository maintVendorRepository;

    public MaintVendor getMaintVendorInfoByName(String name){
        return maintVendorRepository.findByVendorName(name);
    }

    public List<MaintVendor> getAllVendors() {
        return maintVendorRepository.findAll();
    }
}
