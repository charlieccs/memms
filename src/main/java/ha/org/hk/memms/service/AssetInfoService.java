package ha.org.hk.memms.service;

import ha.org.hk.memms.enumdata.EquipmentStatus;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.dto.EquipmentList;
import ha.org.hk.memms.pojo.entity.MemmsEquipment;
import ha.org.hk.memms.pojo.entity.MemmsWorkOrder;
import ha.org.hk.memms.pojo.vo.request.AssetNumberRequest;
import ha.org.hk.memms.pojo.vo.request.WardSummaryRequest;
import ha.org.hk.memms.pojo.vo.response.EquipmentListResponse;
import ha.org.hk.memms.pojo.vo.response.WardSummaryResponse;
import ha.org.hk.memms.repository.MemmsEquipmentRepository;
import ha.org.hk.memms.repository.MemmsWorkOrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.io.FileInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static ha.org.hk.memms.enumdata.EquipmentStatus.Out_Of_Service;
import static ha.org.hk.memms.enumdata.EquipmentStatus.Pending_Functional_Check;

@Service
@Slf4j
public class AssetInfoService {

    @Autowired
    MemmsEquipmentRepository memmsEquipmentRepository;
    @Autowired
    private MemmsWorkOrderRepository memmsWorkOrderRepository;


    public ha.org.hk.memms.pojo.dto.EquipmentStatus getEquipmentInfo(AssetNumberRequest assetNumberRequest) throws GenericException {
        MemmsWorkOrder workOrder = memmsWorkOrderRepository.getFirstByAssetNumberOrderByLastUpdateDateTimeDesc(assetNumberRequest.getAssetNumber());
        MemmsEquipment memmsEquipment = memmsEquipmentRepository.findByAssetNumber(assetNumberRequest.getAssetNumber());
        if(memmsEquipment == null){
            throw new GenericException("Asset not found");
        }
        return getEquipmentStatus(workOrder, memmsEquipment);
    }

    public ha.org.hk.memms.pojo.dto.EquipmentStatus getEquipmentStatus(MemmsWorkOrder workOrder, MemmsEquipment equipment) {
        ha.org.hk.memms.pojo.dto.EquipmentStatus equipmentStatus = new ha.org.hk.memms.pojo.dto.EquipmentStatus();
        if (workOrder != null) {
            BeanUtils.copyProperties(workOrder, equipmentStatus);
        }
        assert equipment != null;
        BeanUtils.copyProperties(equipment, equipmentStatus);
        equipmentStatus.setEquipmentStatus(EquipmentStatus.getPositionByName(equipment.getEquipmentStatus()));
        return equipmentStatus;
    }

public WardSummaryResponse getWardSummary(WardSummaryRequest wardSummaryRequest) {
    WardSummaryResponse wardSummaryResponse = new WardSummaryResponse();

    List<MemmsEquipment> memmsEquipmentOutOfService = memmsEquipmentRepository.findAllByLocationCodeAndAndHospitalCodeAndAndEquipmentStatus(wardSummaryRequest.getLocation(), wardSummaryRequest.getHospital(), Out_Of_Service.getDisplayValue());
    List<MemmsEquipment> memmsEquipmentPending = memmsEquipmentRepository.findAllByLocationCodeAndAndHospitalCodeAndAndEquipmentStatus(wardSummaryRequest.getLocation(), wardSummaryRequest.getHospital(), Pending_Functional_Check.getDisplayValue());
    wardSummaryResponse.setOutOfServiceCount(memmsEquipmentOutOfService.size());
    wardSummaryResponse.setPendingCount(memmsEquipmentPending.size());
    wardSummaryResponse.getOutOfService().addAll((memmsEquipmentOutOfService.stream().map(MemmsEquipment::getAssetNumber).collect(Collectors.toList())));
    wardSummaryResponse.getPending().addAll((memmsEquipmentPending.stream().map(MemmsEquipment::getAssetNumber).collect(Collectors.toList())));
    //    List<MemmsWorkOrder> memmsWorkOrderList = memmsWorkOrderRepository.findByHospitalCodeAndLocationCode
//            (wardSummaryRequest.getHospital(), wardSummaryRequest.getLocation());
//
//    for (MemmsWorkOrder memmsWorkOrder : memmsWorkOrderList) {
//        WorkOrderAssetInfo workOrderAssetInfo = new WorkOrderAssetInfo();
//        workOrderAssetInfo.setWorkOrderNumber(memmsWorkOrder.getWorkOrderNumber());
//        workOrderAssetInfo.setWorkOrderType(memmsWorkOrder.getWorkOrderType());
//        workOrderAssetInfo.setWorkOrderStatus(WorkOrderStatus.getPositionByName(memmsWorkOrder.getWorkOrderStatus()));
//        workOrderAssetInfo.setAssetNo(memmsWorkOrder.getAssetNumber());
//        workOrderAssetInfo.getAssetDetails().setSerialNo(memmsWorkOrder.getSerialNumber());
//        workOrderAssetInfo.getAssetDetails().setHospital(memmsWorkOrder.getHospitalCode());
//        workOrderAssetInfo.getAssetDetails().setLocation(memmsWorkOrder.getLocationCode());
//        workOrderAssetInfo.getAssetDetails().setAssetDescription(memmsWorkOrder.getAssetDescription());
//        workOrderAssetInfo.getAssetDetails().setModel(memmsWorkOrder.getModel());
//        workOrderAssetInfo.getAssetDetails().setBrand(memmsWorkOrder.getBrand());
//
//        if (memmsWorkOrder.getWorkOrderStatus().contains("Pending")) {
//            wardSummaryResponse.getPending().add(workOrderAssetInfo);
//        } else {
//            wardSummaryResponse.getOutOfService().add(workOrderAssetInfo);
//        }
//    }

    return wardSummaryResponse;
}

    public EquipmentListResponse getEquipmentPage(int pageNo, int pageSize ) {
        Pageable pageable = PageRequest.of(pageNo , pageSize);

        Page<EquipmentList> memmsEquipmentPage = memmsEquipmentRepository.findAll(pageable).map(
                new Function<MemmsEquipment, EquipmentList>() {
                    @Override
                    public EquipmentList apply(MemmsEquipment memmsEquipment) {
                        EquipmentList equipmentList = new EquipmentList();
                        if (memmsEquipment != null) {
                            BeanUtils.copyProperties(memmsEquipment, equipmentList);
                        }
                        return equipmentList;
                    }

        });
        return new EquipmentListResponse(memmsEquipmentPage.getTotalPages(), memmsEquipmentPage.getTotalElements(), memmsEquipmentPage.getContent());
    }

    @Transactional
    public void processExcelFile(String filePath) throws IOException {
        List<MemmsEquipment> equipmentList = new ArrayList<>();
        List<Integer> assetNumbers = new ArrayList<>();
        List<Integer> errorRows = new ArrayList<>();

        try (FileInputStream fileInputStream = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fileInputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Skip header row

                try {
                    MemmsEquipment equipment = new MemmsEquipment();
                    equipment.setAssetNumber((int) row.getCell(0).getNumericCellValue());
                    equipment.setAssetDescription(getCellValueAsString(row.getCell(1)));
                    equipment.setEquipmentStatus(getCellValueAsString(row.getCell(2)));
                    equipment.setSerialNumber(getCellValueAsString(row.getCell(3)));
                    equipment.setAssetRemark(getCellValueAsString(row.getCell(4)));
                    equipment.setItemCode((int) row.getCell(5).getNumericCellValue());
                    equipment.setManufacturer(getCellValueAsString(row.getCell(6)));
                    equipment.setBrand(getCellValueAsString(row.getCell(7)));
                    equipment.setModel(getCellValueAsString(row.getCell(8)));
                    equipment.setMedEquipFlag(getCellValueAsString(row.getCell(9)));
                    equipment.setAssetInstlMethod(getCellValueAsString(row.getCell(10)));
                    equipment.setAssetSpecRisk(getCellValueAsString(row.getCell(11)));
                    equipment.setRiskLevel(getCellValueAsString(row.getCell(12)));
                    equipment.setHospitalCode(getCellValueAsString(row.getCell(13)));
                    equipment.setLocationCode(getCellValueAsString(row.getCell(14)));

                    assetNumbers.add(equipment.getAssetNumber());
                    equipmentList.add(equipment);
                } catch (Exception e) {
                    errorRows.add(row.getRowNum() + 1);
                }
            }
        }

        if (!errorRows.isEmpty()) {
            throw new RuntimeException("Errors found in rows: " + errorRows);
        }

        Map<Integer, MemmsEquipment> existingEquipmentMap = memmsEquipmentRepository.findByAssetNumberIn(assetNumbers).stream()
                .collect(Collectors.toMap(MemmsEquipment::getAssetNumber, Function.identity()));

        List<MemmsEquipment> finalEquipmentList = equipmentList.stream()
                .map(equipment -> {
                    MemmsEquipment existingEquipment = existingEquipmentMap.get(equipment.getAssetNumber());
                    if (existingEquipment != null) {
                        BeanUtils.copyProperties(equipment, existingEquipment, "id");
                        return existingEquipment;
                    } else {
                        return equipment;
                    }
                }).collect(Collectors.toList());

        memmsEquipmentRepository.saveAll(finalEquipmentList);
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case Cell.CELL_TYPE_STRING:
                return cell.getStringCellValue();
            case Cell.CELL_TYPE_NUMERIC:
                return String.valueOf((int) cell.getNumericCellValue());
            default:
                return "";
        }
    }


    public static String encodeFilePath(String filePath) throws UnsupportedEncodingException {
        return URLEncoder.encode(filePath, "UTF-8");
    }
}