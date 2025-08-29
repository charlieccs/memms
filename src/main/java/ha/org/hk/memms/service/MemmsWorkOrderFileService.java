package ha.org.hk.memms.service;

import ha.org.hk.memms.pojo.dto.WorkOrderInfo;
import ha.org.hk.memms.pojo.vo.response.WorkOrderFilterResponse;
import ha.org.hk.memms.repository.MemmsWorkOrderFileRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MemmsWorkOrderFileService {

    @Autowired
    private MemmsWorkOrderFileRepository memmsWorkOrderFileRepository;

    public WorkOrderFilterResponse getWorkOrderNumbersWithRecords(WorkOrderFilterResponse workOrderFilterResponse) {
        // Extract work order numbers from the workOrderInfoList
        List<Integer> workOrderNumbers = workOrderFilterResponse.getWorkOrderInfoList().stream()
                .map(WorkOrderInfo::getWorkOrderNumber)
                .collect(Collectors.toList());

        // Find work order numbers with records
        List<Integer> workOrderNumbersWithRecords = memmsWorkOrderFileRepository.findWorkOrderNumbersWithRecords(workOrderNumbers);

        // Update the hasFile attribute for relevant WorkOrderInfo objects
        workOrderFilterResponse.getWorkOrderInfoList().forEach(workOrderInfo -> {
            workOrderInfo.setHasFile(workOrderNumbersWithRecords.contains(workOrderInfo.getWorkOrderNumber()));
        });

        return workOrderFilterResponse;
    }

}
