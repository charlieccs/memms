package ha.org.hk.memms.service;

import ha.org.hk.memms.pojo.entity.StatusCode;
import ha.org.hk.memms.pojo.vo.response.StatusCodeDTO;
import ha.org.hk.memms.repository.StatusCodeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class StatusCodeService {

    @Autowired
    private StatusCodeRepository statusCodeRepository;

    @Cacheable(value = "statusCodeCache", key = "'statusCodes'")
    public Map<String, List<StatusCodeDTO>> getAllStatusCodes() {
        try {
            List<StatusCode> statusCodes = statusCodeRepository.getAllBy();
            log.info("DB Accessed");
            return statusCodes.stream()
                    .collect(Collectors.groupingBy(
                            StatusCode::getGroupCode,
                            Collectors.mapping(
                                    sc -> new StatusCodeDTO(sc.getItemCode(), sc.getItemDescription()),
                                    Collectors.toList()
                            )
                    ));
        } catch (Exception e) {
            log.error("Failed to get status codes", e);
            throw e; // or handle the exception as needed
        }
    }
}