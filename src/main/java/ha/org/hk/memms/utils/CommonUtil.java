package ha.org.hk.memms.utils;


import ha.org.hk.memms.enumdata.EamWorkOrderStatus;
import ha.org.hk.memms.enumdata.EquipmentStatus;
import ha.org.hk.memms.enumdata.WorkOrderStatus;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.dto.WorkOrderInfo;
import ha.org.hk.memms.pojo.vo.WorkOrderFilter;
import ha.org.hk.memms.pojo.vo.response.WorkOrderFilterResponse;
import ha.org.hk.memms.repository.ServiceEventRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static ha.org.hk.memms.enumdata.SeStatus.*;
import static ha.org.hk.memms.enumdata.SeType.HA_Info;
import static ha.org.hk.memms.enumdata.SeType.Supplementary;

public class CommonUtil {

    public static Boolean isEmpty(String str) {
        return str == null || str.trim().length() == 0;
    }

    public static Boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

    public static void copyStream(InputStream input, OutputStream output) throws IOException {

        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = input.read(buffer)) != -1) {
            output.write(buffer, 0, bytesRead);
        }
    }

    public static byte[] readStream(InputStream input) throws IOException {

        byte[] buffer = new byte[1024];
        int bytesRead;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        while ((bytesRead = input.read(buffer)) != -1) {
            output.write(buffer, 0, bytesRead);
        }
        output.close();
        return output.toByteArray();
    }

    public static Pageable getWorkOrderPageable(WorkOrderFilter filter) throws GenericException {
        Pageable pageable = PageRequest.of(0, Integer.MAX_VALUE); // Default to no paging

        if (filter.getPageNumber() != null && filter.getPageSize() != null) {
            pageable = PageRequest.of(filter.getPageNumber(), filter.getPageSize());
        }else if (filter.getPageNumber() != null || filter.getPageSize() != null) {

            throw new GenericException("Lack of page number or page size");
        }

        Sort sort = Sort.unsorted();
        Sort.Direction direction = (filter.getOrderType() == null || filter.getOrderType() == 0) ? Sort.Direction.ASC : Sort.Direction.DESC;
        if (filter.getOrderBy() != null) {
            switch (filter.getOrderBy()) {
                case 1:
                    sort = Sort.by(direction, "workOrderType");
                    break;
                case 2:
                    sort = Sort.by(direction, "workOrderStatus");
                    break;
                case 3:
                    sort = Sort.by(direction,"workOrderType");
                    break;
                case 4:
                    sort = Sort.by(direction,"assetNumber", "memmsEquipment.serialNumber");
                    break;
                case 5:
                    sort = Sort.by(direction,"memmsEquipment.hospitalCode", "memmsEquipment.locationCode");
                    break;
                case 6:
                    sort = Sort.by(direction,"memmsEquipment.brand","memmsEquipment.model","memmsEquipment.assetDescription");
                    break;
                default:
                    sort = Sort.by(direction, "workOrderNumber"); // Default filter order
            }
        }else if(filter.getOrderType() != null) {
            throw new GenericException("Lack of order by");
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }

    public static WorkOrderFilterResponse findByFilter(ServiceEventRepository serviceEventRepository, EntityManager entityManager, WorkOrderFilter filter, boolean isEam) throws GenericException {
        int pageSize = ObjectUtils.isEmpty(filter.getPageSize())? 10 : filter.getPageSize();
        int pagePosition = (ObjectUtils.isEmpty(filter.getPageNumber()) || filter.getPageNumber()==0)? 0 : (filter.getPageNumber())*pageSize;
        int param = 0;
        String joinOtherWorkOrder = "";
        String joinTableSymbol = "";
        String table = "";

        if (!isEam){
            table = "MemmsWorkOrder";
            joinTableSymbol = "eam, ";
            joinOtherWorkOrder = "LEFT JOIN EamWorkOrder eam ON eam.workOrderNumber = e.workOrderNumber ";
        }else{
            table = "EamWorkOrder";
            joinTableSymbol = "wo, ";
            joinOtherWorkOrder = "LEFT JOIN MemmsWorkOrder wo ON wo.workOrderNumber = e.workOrderNumber ";
        }


        StringBuilder sql = new StringBuilder("SELECT new ha.org.hk.memms.pojo.dto.WorkOrderInfo( e, eq, se, " + joinTableSymbol + isEam + ") " +
                "FROM "+table+" e " +
                joinOtherWorkOrder +
                "LEFT JOIN MemmsEquipment eq ON e.assetNumber = eq.assetNumber " +
                "LEFT JOIN ServiceEvent se ON se.workOrderNumber = e.workOrderNumber " +
                "LEFT JOIN ServiceEvent se2 ON ( se.workOrderNumber = se2.workOrderNumber and se.modifiedDtm < se2.modifiedDtm ) " +
                "WHERE se2.seNum IS NULL ");

        StringBuilder sqlCount = new StringBuilder("SELECT count(1) FROM "+table+" e "
                + joinOtherWorkOrder
                +"LEFT JOIN MemmsEquipment eq ON e.assetNumber = eq.assetNumber "
                +"LEFT JOIN ServiceEvent se ON se.workOrderNumber = e.workOrderNumber "
                +"LEFT JOIN ServiceEvent se2 ON ( se.workOrderNumber = se2.workOrderNumber and se.modifiedDtm < se2.modifiedDtm ) "
                + "WHERE se2.seNum IS NULL ");
        List<Object> parameters = new ArrayList<>();

        if( (filter.getActiveSE() == 1) && ( isEam || !(StringUtils.hasLength(filter.getWorkOrderNo()) && !"all".equals(filter.getWorkOrderNo())))){
            int para1= ++param;
            List<Integer> workOrderNumbers = serviceEventRepository.getWorkOrderNumbersBySeStatusAndSeTypeNotIn(
                    Arrays.asList(Checked_In.getDisplayValue(), Pending_Checkout.getDisplayValue(), Await_Collect.getDisplayValue(),
                            Collected.getDisplayValue(), In_Progress.getDisplayValue(), Await_Return.getDisplayValue()),
                    Arrays.asList(Supplementary.getDisplayValue(), HA_Info.getDisplayValue())
            );
            sql.append(" AND e.workOrderNumber in (?" + para1 + ")");
            sqlCount.append(" AND e.workOrderNumber in (?" + para1 + ")");
            parameters.add(workOrderNumbers);
        }

        if (StringUtils.hasLength(filter.getWorkOrderNo()) && !"all".equals(filter.getWorkOrderNo())) {
            int para1= ++param;
            sql.append(" AND CAST(e.workOrderNumber AS string) like ?" + para1);
            sqlCount.append(" AND CAST(e.workOrderNumber AS string) like ?" + para1);
            parameters.add("%"+filter.getWorkOrderNo()+"%");
        }

        if (StringUtils.hasLength(filter.getMaintenanceBody()) && !"all".equals(filter.getMaintenanceBody())){
            int para1= ++param;
            sql.append(" AND e.maintenanceBody IN (?"+ para1 +")");
            sqlCount.append(" AND e.maintenanceBody IN (?" + para1 + ")");
            parameters.add(Arrays.stream(filter.getMaintenanceBody().split(",")).collect(Collectors.toList()));
        }else if (StringUtils.hasLength(filter.getMaintenanceContractor()) && !"all".equals(filter.getMaintenanceContractor())){
            int para1= ++param;
            sql.append(" AND LOWER(e.maintenanceBody) like ?"+ para1);
            sqlCount.append(" AND LOWER(e.maintenanceBody) like ?" + para1);
            parameters.add("%"+filter.getMaintenanceContractor().toLowerCase()+"%");
        }

        if (StringUtils.hasLength(filter.getLastAttendedBy()) && !"all".equals(filter.getLastAttendedBy())) {
            int para1= ++param;
            sql.append(" AND e.lastAttendedByStaffNum IN (?" + para1 + ")");
            sqlCount.append(" AND e.lastAttendedByStaffNum IN (?" + para1 + ")");
            parameters.add(filter.getLastAttendedBy());
        }

        if (StringUtils.hasLength(filter.getWorkOrderType()) && !"all".equals(filter.getWorkOrderType())) {
            int para1= ++param;
            sql.append(" AND e.workOrderType In (?" + para1 + ")");
            sqlCount.append(" AND e.workOrderType In (?" + para1 + ")");
            parameters.add(Arrays.stream(filter.getWorkOrderType().split(",")).collect(Collectors.toList()));
        }

        if(isEam || !(StringUtils.hasLength(filter.getWorkOrderNo()) && !"all".equals(filter.getWorkOrderNo())) ){
            if (StringUtils.hasLength(filter.getWorkOrderStatus()) && !"all".equals(filter.getWorkOrderStatus())){
                int para1= ++param;
                sql.append(" AND e.workOrderStatus In (?"+ para1 + ")");
                sqlCount.append(" AND e.workOrderStatus In (?" + para1 + ")");
//                sqlCount.append(" AND e.workOrderStatus In (?" + para1 + ", 'Unattended', 'Attended', 'On Hold', 'Pending Submit', 'Pending Review', 'Pending Resubmit', 'Reviewed')");
                if(isEam){
                    parameters.add(EamWorkOrderStatus.getArrayByPosition(Arrays.stream(filter.getWorkOrderStatus().split(",")).map(Integer::valueOf).collect(Collectors.toList())));
                }
                else{
                    parameters.add(WorkOrderStatus.getArrayByPosition(Arrays.stream(filter.getWorkOrderStatus().split(",")).map(Integer::valueOf).collect(Collectors.toList())));
                }
            }
//            else if(!isEam){
//                // Support CM/PM page no work order status return 0 work order
//                sql.append(" AND e.workOrderStatus In ('FORCE_RETURN_0_WORKORDER')");
//                sqlCount.append(" AND e.workOrderStatus In ('Unattended', 'Attended', 'On Hold', 'Pending Submit', 'Pending Review', 'Pending Resubmit', 'Reviewed')");
//            }

            if (StringUtils.hasLength(filter.getHospitalCode()) && !"all".equals(filter.getHospitalCode())){
                int para1= ++param;
                sql.append(" AND eq.hospitalCode In (?"+ para1 + ")");
                sqlCount.append(" AND eq.hospitalCode In (?" + para1 + ")");
                parameters.add(Arrays.stream(filter.getHospitalCode().split(",")).collect(Collectors.toList()));
            }

            if((!StringUtils.hasLength(filter.getScheduledDateTimeStart()) || "all".equals(filter.getScheduledDateTimeStart())) && ( StringUtils.hasLength(filter.getScheduledDateTimeEnd()) && !"all".equals(filter.getScheduledDateTimeEnd()) ) ){
                throw new GenericException("Scheduled date time start must not be empty");
            }

            if (StringUtils.hasLength(filter.getScheduledDateTimeStart()) && !"all".equals(filter.getScheduledDateTimeStart())){
                if(isEam){
                    if(StringUtils.hasLength(filter.getScheduledDateTimeEnd()) && !"all".equals(filter.getScheduledDateTimeEnd())){
                        int para1= ++param;
                        int para2= ++param;
                        sql.append(" AND ( ( e.workOrderType = 'Preventive' AND e.pmScheduledDateTime BETWEEN ?"+ para1 + " and ?" + para2 + " ) " +
                                "OR (  e.workOrderType = 'Corrective' AND e.cmBreakdownDateTime BETWEEN ?"+ para1 + " and ?" + para2  +" ) )");
                        sqlCount.append(" AND ( ( e.workOrderType = 'Preventive' AND e.pmScheduledDateTime BETWEEN ?"+ para1 + " and ?" + para2 + " ) " +
                                "OR (  e.workOrderType = 'Corrective' AND e.cmBreakdownDateTime BETWEEN ?"+ para1 + " and ?" + para2  +" ) )");
                        parameters.add(parseDate(filter.getScheduledDateTimeStart()));
                        parameters.add(Date.from(parseDate(filter.getScheduledDateTimeEnd()).toInstant().plusSeconds(86399)));
                    }else{
                        int para1= ++param;
                        sql.append(" AND ( ( e.workOrderType = 'Preventive' AND e.pmScheduledDateTime > ?"+ para1 + " ) " +
                                "OR (  e.workOrderType = 'Corrective' AND e.cmBreakdownDateTime > ?"+ para1 +" ) )");
                        sqlCount.append(" AND ( ( e.workOrderType = 'Preventive' AND e.pmScheduledDateTime > ?"+ para1 + " ) " +
                                "OR (  e.workOrderType = 'Corrective' AND e.cmBreakdownDateTime > ?"+ para1 +" ) )");
                        parameters.add(parseDate(filter.getScheduledDateTimeStart()));

                    }
                }else {
                    if (StringUtils.hasLength(filter.getScheduledDateTimeEnd()) && !"all".equals(filter.getScheduledDateTimeEnd())) {
                        int para1 = ++param;
                        int para2 = ++param;
                        String sqlStr = " AND ( " +
                        "( \n" +
                                "         e.workOrderType = 'Corrective' AND \n" +
                                "\t\t\t( \n" +
                                "\t\t\t\t( \n" +
                                "\t\t\t\t\t(e.cmBreakdownDateTime > e.workOrderCreationDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.cmBreakdownDateTime BETWEEN ?" + para1 + " and ?" + para2 + ") \n" +
                                "                )\n" +
                                "                OR\n" +
                                "                ( \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime > e.cmBreakdownDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime BETWEEN ?" + para1 + " and ?" + para2 + ") \n" +
                                "                )\n" +
                                "            )\n" +
                                "         )\n" +
                                "         OR\n" +
                                "\t\t( \n" +
                                "         e.workOrderType = 'Preventive' AND \n" +
                                "\t\t\t( \n" +
                                "\t\t\t\t( \n" +
                                "\t\t\t\t\t(e.pmScheduledDateTime > e.workOrderCreationDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.pmScheduledDateTime BETWEEN ?" + para1 + " and ?" + para2 + ") \n" +
                                "                )\n" +
                                "                OR\n" +
                                "                ( \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime > e.pmScheduledDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime BETWEEN ?" + para1 + " and ?" + para2 + ") \n" +
                                "                )\n" +
                                "            )\n" +
                                "         ) )";
                        sql.append(sqlStr);
                        sqlCount.append(sqlStr);

                        parameters.add(parseDate(filter.getScheduledDateTimeStart()));
                        parameters.add(Date.from(parseDate(filter.getScheduledDateTimeEnd()).toInstant().plusSeconds(86399)));
                    } else {
                        int para1 = ++param;
                        String sqlStr = " AND (" +
                        "( \n" +
                                "         e.workOrderType = 'Corrective' AND \n" +
                                "\t\t\t( \n" +
                                "\t\t\t\t( \n" +
                                "\t\t\t\t\t(e.cmBreakdownDateTime > e.workOrderCreationDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.cmBreakdownDateTime > ?" + para1 + ") \n" +
                                "                )\n" +
                                "                OR\n" +
                                "                ( \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime > e.cmBreakdownDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime > ?" + para1 + ") \n" +
                                "                )\n" +
                                "            )\n" +
                                "         )\n" +
                                "         OR\n" +
                                "\t\t( \n" +
                                "         e.workOrderType = 'Preventive' AND \n" +
                                "\t\t\t( \n" +
                                "\t\t\t\t( \n" +
                                "\t\t\t\t\t(e.pmScheduledDateTime > e.workOrderCreationDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.pmScheduledDateTime > ?" + para1 + ") \n" +
                                "                )\n" +
                                "                OR\n" +
                                "                ( \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime > e.pmScheduledDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime > ?" + para1 + ") \n" +
                                "                )\n" +
                                "            )\n" +
                                "         ) )";

                        sql.append(sqlStr);
                        sqlCount.append(sqlStr);
                        parameters.add(parseDate(filter.getScheduledDateTimeStart()));

                    }
                }
            }

            if (StringUtils.hasLength(filter.getLocationCode()) && !"all".equals(filter.getLocationCode())){
                int para1= ++param;
                sql.append(" AND eq.locationCode IN ( ?"+ para1 + " )");
                sqlCount.append(" AND eq.locationCode IN ( ?" + para1 + " )");
                parameters.add(Arrays.stream(filter.getLocationCode().split(",")).collect(Collectors.toList()));
            }

            if (StringUtils.hasLength(filter.getMaintenanceContractNumber()) && !"all".equals(filter.getMaintenanceContractNumber())){
                int para1= ++param;
                sql.append(" AND LOWER( e.maintenanceContractNumber ) like ?"+ para1);
                sqlCount.append(" AND LOWER( e.maintenanceContractNumber ) like ?"+ para1);
                parameters.add("%"+filter.getMaintenanceContractNumber().toLowerCase()+"%");
            }

            if (StringUtils.hasLength(filter.getAssetDescription()) && !"all".equals(filter.getAssetDescription())){
                int para1= ++param;
                sql.append(" AND LOWER( eq.assetDescription ) like ?"+ para1);
                sqlCount.append(" AND LOWER( eq.assetDescription ) like ?"+ para1);
                parameters.add("%"+filter.getAssetDescription().toLowerCase()+"%");
            }

            if (StringUtils.hasLength(filter.getAssetOwner()) && !"all".equals(filter.getAssetOwner())){
                int para1= ++param;
                sql.append(" AND eq.assetOwner IN ( ?"+ para1 + " )");
                sqlCount.append(" AND eq.assetOwner IN ( ?"+ para1 + " )");
                parameters.add(Arrays.stream(filter.getAssetOwner().split(",")).collect(Collectors.toList()));
            }



            if (StringUtils.hasLength(filter.getCluster()) && !"all".equals(filter.getCluster())) {
                int para1 = ++param;
                String[] clusters = filter.getCluster().split(",");
                sql.append(" AND eq.clusterCode IN (");
                sqlCount.append(" AND eq.clusterCode IN (");
                for (int i = 0; i < clusters.length; i++) {
                    if (i > 0) {
                        sql.append(", ");
                        sqlCount.append(", ");
                    }
                    sql.append("?" + (para1 + i));
                    sqlCount.append("?" + (para1 + i));
                    parameters.add(clusters[i]);
                }
                sql.append(")");
                sqlCount.append(")");
                param += clusters.length - 1; // Adjust the param index
            }

            if(StringUtils.hasLength(filter.getSerialNo()) && !"all".equals(filter.getSerialNo())){
                int para1= ++param;
                sql.append(" AND LOWER( eq.serialNumber ) like ?"+ para1);
                sqlCount.append(" AND LOWER( eq.serialNumber ) like ?"+ para1);
                parameters.add("%"+filter.getSerialNo().toLowerCase()+"%");
            }

            if (StringUtils.hasLength(filter.getAssetNumber()) && !"all".equals(filter.getAssetNumber())) {
                int para1= ++param;
                sql.append(" AND CAST( eq.assetNumber AS string ) like ?"+ para1);
                sqlCount.append(" AND CAST( eq.assetNumber AS string ) like ?" + para1);
                parameters.add("%"+filter.getAssetNumber()+"%");
            }

            if (StringUtils.hasLength(filter.getEquipmentStatus()) && !"all".equals(filter.getEquipmentStatus())){
                int para1= ++param;
                sql.append(" AND eq.equipmentStatus in ?"+ para1);
                sqlCount.append(" AND eq.equipmentStatus in ?" + para1);
                parameters.add(EquipmentStatus.getByPositions(Arrays.stream(filter.getEquipmentStatus().split(",")).map(Integer::valueOf).collect(Collectors.toList())));
            }

            if(StringUtils.hasLength(filter.getMBM()) && !"all".equals(filter.getMBM())){
                String mBMItems = filter.getMBM();
                int para1= ++param;
                sql.append(" AND LOWER( CONCAT(eq.manufacturer, ' ', eq.brand, ' ', eq.model )) like ?"+ para1);
                sqlCount.append(" AND LOWER( CONCAT(eq.manufacturer, ' ', eq.brand, ' ', eq.model )) like ?" + para1);
                parameters.add("%"+mBMItems.toLowerCase().replaceAll(" ","%")+"%");

            }


            if(StringUtils.hasLength(filter.getNextFollowUpTimeStart()) && !"all".equals(filter.getNextFollowUpTimeStart())){
                if ( StringUtils.hasLength(filter.getNextFollowUpTimeEnd()) && !"all".equals(filter.getNextFollowUpTimeEnd())){
                    int para1= ++param;
                    int para2= ++param;
                    sql.append(" AND se.nextServiceExpectedCompleteDtm BETWEEN ?"+ para1 + " and ?" + para2);
                    sqlCount.append(" AND se.nextServiceExpectedCompleteDtm BETWEEN ?"+ para1 + " and ?" + para2);
                    parameters.add(parseDate(filter.getNextFollowUpTimeStart()));
                    parameters.add(Date.from(parseDate(filter.getNextFollowUpTimeEnd()).toInstant().plusSeconds(86399)));
                }else if(!StringUtils.hasLength(filter.getScheduledDateTimeEnd()) || "all".equals(filter.getNextFollowUpTimeEnd())){
                    int para1= ++param;
                    sql.append(" AND se.nextServiceExpectedCompleteDtm > ?"+ para1);
                    sqlCount.append(" AND se.nextServiceExpectedCompleteDtm > ?"+para1);
                    parameters.add(parseDate(filter.getNextFollowUpTimeStart()));
                }
            }


            if(isEam && filter.getWoInMemms() !=null && filter.getWoInMemms().split(",").length<2){
                String isNull = "IS NOT NULL";
                if (filter.getWoInMemms().equals("-1")){
                    isNull = "IS NULL";
                }
                sql.append(" AND wo.workOrderNumber "+isNull);
                sqlCount.append(" AND wo.workOrderNumber "+isNull);
            }

            if(!isEam && StringUtils.hasLength(filter.getEamWOStatus()) && !"all".equals(filter.getEamWOStatus())){
                int para1= ++param;
                sql.append(" AND eam.workOrderStatus In (?"+ para1 + ")");
                sqlCount.append(" AND eam.workOrderStatus In (?" + para1 + ")");
                parameters.add(EamWorkOrderStatus.getArrayByPosition(Arrays.stream(filter.getEamWOStatus().split(",")).map(Integer::valueOf).collect(Collectors.toList())));
            }
        }

        String sort = null;
        if (filter.getOrderBy() != null) {
            sort = getSortingString(filter, isEam);
            if(sort != null){
                System.out.println(" order by "+ sort);
                sql.append(" order by "+ sort);
            }
        }

        Query query = entityManager.createQuery(sql.toString(), WorkOrderInfo.class);
        Query queryCount = entityManager.createQuery(sqlCount.toString(), Long.class);



        for (int i = 0; i < parameters.size(); i++) {
            query.setParameter(i + 1, parameters.get(i));
            queryCount.setParameter(i + 1, parameters.get(i));
        }

        query.setMaxResults(pageSize);
        query.setFirstResult(pagePosition);

        WorkOrderFilterResponse workOrderFilterResponse = new WorkOrderFilterResponse();
        if(!isEam){
            Map<String, Long> statusCountMap = new HashMap<>();
            for (WorkOrderStatus status : WorkOrderStatus.values()) {
                statusCountMap.put(String.valueOf(status.ordinal()), 0L);
            }
        }else{
            Map<String, Long> statusCountMap = new HashMap<>();
            for (EamWorkOrderStatus status : EamWorkOrderStatus.values()) {
                statusCountMap.put(String.valueOf(status.ordinal()), 0L);
            }
        }

        workOrderFilterResponse.setTotalPages(Math.toIntExact(((Long) queryCount.getSingleResult()) / pageSize + 1));
        workOrderFilterResponse.setWorkOrderInfoList(query.getResultList());
        workOrderFilterResponse.setTotalRecords(Math.toIntExact((Long) queryCount.getSingleResult()));
        return workOrderFilterResponse;
    }

    public static Map<String, Long> findByFilterCount(ServiceEventRepository serviceEventRepository, EntityManager entityManager, WorkOrderFilter filter, boolean isEam) throws GenericException {
        int param = 0;
        String joinOtherWorkOrder = "";
        String table = "";

        if (!isEam){
            table = "MemmsWorkOrder";
            joinOtherWorkOrder = "LEFT JOIN EamWorkOrder eam ON eam.workOrderNumber = e.workOrderNumber ";
        }else{
            table = "EamWorkOrder";
            joinOtherWorkOrder = "LEFT JOIN MemmsWorkOrder wo ON wo.workOrderNumber = e.workOrderNumber ";
        }


        StringBuilder sqlCount = new StringBuilder("SELECT count(1) FROM "+table+" e "
                + joinOtherWorkOrder
                +"LEFT JOIN MemmsEquipment eq ON e.assetNumber = eq.assetNumber "
                +"LEFT JOIN ServiceEvent se ON se.workOrderNumber = e.workOrderNumber "
                +"LEFT JOIN ServiceEvent se2 ON ( se.workOrderNumber = se2.workOrderNumber and se.modifiedDtm < se2.modifiedDtm ) "
                + "WHERE se2.seNum IS NULL ");
        List<Object> parameters = new ArrayList<>();

        if( (filter.getActiveSE() == 1) && ( isEam || !(StringUtils.hasLength(filter.getWorkOrderNo()) && !"all".equals(filter.getWorkOrderNo())))){
            int para1= ++param;
            List<Integer> workOrderNumbers = serviceEventRepository.getWorkOrderNumbersBySeStatusAndSeTypeNotIn(
                    Arrays.asList(Checked_In.getDisplayValue(), Pending_Checkout.getDisplayValue(), Await_Collect.getDisplayValue(),
                            Collected.getDisplayValue(), In_Progress.getDisplayValue(), Await_Return.getDisplayValue()),
                    Arrays.asList(Supplementary.getDisplayValue(), HA_Info.getDisplayValue())
            );
            sqlCount.append(" AND e.workOrderNumber in (?" + para1 + ")");
            parameters.add(workOrderNumbers);
        }

        if (StringUtils.hasLength(filter.getWorkOrderNo()) && !"all".equals(filter.getWorkOrderNo())) {
            int para1= ++param;
            sqlCount.append(" AND CAST(e.workOrderNumber AS string) like ?" + para1);
            parameters.add("%"+filter.getWorkOrderNo()+"%");
        }

        if (StringUtils.hasLength(filter.getLastAttendedBy()) && !"all".equals(filter.getLastAttendedBy())) {
            int para1= ++param;
            sqlCount.append(" AND e.lastAttendedByStaffNum IN (?" + para1 + ")");
            parameters.add(filter.getLastAttendedBy());
        }

        if (StringUtils.hasLength(filter.getWorkOrderType()) && !"all".equals(filter.getWorkOrderType())) {
            int para1= ++param;
            sqlCount.append(" AND e.workOrderType In (?" + para1 + ")");
            parameters.add(Arrays.stream(filter.getWorkOrderType().split(",")).collect(Collectors.toList()));
        }

        if (StringUtils.hasLength(filter.getMaintenanceBody()) && !"all".equals(filter.getMaintenanceBody())){
            int para1= ++param;
            sqlCount.append(" AND e.maintenanceBody IN (?" + para1 + ")");
            parameters.add(Arrays.stream(filter.getMaintenanceBody().split(",")).collect(Collectors.toList()));
        }else if (StringUtils.hasLength(filter.getMaintenanceContractor()) && !"all".equals(filter.getMaintenanceContractor())){
            int para1= ++param;
            sqlCount.append(" AND LOWER(e.maintenanceBody) like ?" + para1);
            parameters.add("%"+filter.getMaintenanceContractor().toLowerCase()+"%");
        }

        if(isEam || !(StringUtils.hasLength(filter.getWorkOrderNo()) && !"all".equals(filter.getWorkOrderNo())) ){
            if (StringUtils.hasLength(filter.getWorkOrderStatus()) && !"all".equals(filter.getWorkOrderStatus())){
                int para1= ++param;
                sqlCount.append(" AND e.workOrderStatus In (?" + para1 + ", 'Unattended', 'Attended', 'On Hold', 'Pending Submit', 'Pending Review', 'Pending Resubmit', 'Reviewed')");
                if(isEam){
                    parameters.add(EamWorkOrderStatus.getArrayByPosition(Arrays.stream(filter.getWorkOrderStatus().split(",")).map(Integer::valueOf).collect(Collectors.toList())));
                }
                else{
                    parameters.add(WorkOrderStatus.getArrayByPosition(Arrays.stream(filter.getWorkOrderStatus().split(",")).map(Integer::valueOf).collect(Collectors.toList())));
                }
            }else if(!isEam){
                // Support CM/PM page no work order status return 0 work order
                sqlCount.append(" AND e.workOrderStatus In ('Unattended', 'Attended', 'On Hold', 'Pending Submit', 'Pending Review', 'Pending Resubmit', 'Reviewed')");
            }

            if (StringUtils.hasLength(filter.getHospitalCode()) && !"all".equals(filter.getHospitalCode())){
                int para1= ++param;
                sqlCount.append(" AND eq.hospitalCode In (?" + para1 + ")");
                parameters.add(Arrays.stream(filter.getHospitalCode().split(",")).collect(Collectors.toList()));
            }

            if((!StringUtils.hasLength(filter.getScheduledDateTimeStart()) || "all".equals(filter.getScheduledDateTimeStart())) && ( StringUtils.hasLength(filter.getScheduledDateTimeEnd()) && !"all".equals(filter.getScheduledDateTimeEnd()) ) ){
                throw new GenericException("Scheduled date time start must not be empty");
            }

            if (StringUtils.hasLength(filter.getScheduledDateTimeStart()) && !"all".equals(filter.getScheduledDateTimeStart())){
                if(isEam){
                    if(StringUtils.hasLength(filter.getScheduledDateTimeEnd()) && !"all".equals(filter.getScheduledDateTimeEnd())){
                        int para1= ++param;
                        int para2= ++param;
                        sqlCount.append(" AND ( ( e.workOrderType = 'Preventive' AND e.pmScheduledDateTime BETWEEN ?"+ para1 + " and ?" + para2 + " ) " +
                                "OR (  e.workOrderType = 'Corrective' AND e.cmBreakdownDateTime BETWEEN ?"+ para1 + " and ?" + para2  +" ) )");
                        parameters.add(parseDate(filter.getScheduledDateTimeStart()));
                        parameters.add(Date.from(parseDate(filter.getScheduledDateTimeEnd()).toInstant().plusSeconds(86399)));
                    }else{
                        int para1= ++param;
                        sqlCount.append(" AND ( ( e.workOrderType = 'Preventive' AND e.pmScheduledDateTime > ?"+ para1 + " ) " +
                                "OR (  e.workOrderType = 'Corrective' AND e.cmBreakdownDateTime > ?"+ para1 +" ) )");
                        parameters.add(parseDate(filter.getScheduledDateTimeStart()));

                    }
                }else {
                    if (StringUtils.hasLength(filter.getScheduledDateTimeEnd()) && !"all".equals(filter.getScheduledDateTimeEnd())) {
                        int para1 = ++param;
                        int para2 = ++param;
                        String sqlStr = " AND ( " +
                                "( \n" +
                                "         e.workOrderType = 'Corrective' AND \n" +
                                "\t\t\t( \n" +
                                "\t\t\t\t( \n" +
                                "\t\t\t\t\t(e.cmBreakdownDateTime > e.workOrderCreationDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.cmBreakdownDateTime BETWEEN ?" + para1 + " and ?" + para2 + ") \n" +
                                "                )\n" +
                                "                OR\n" +
                                "                ( \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime > e.cmBreakdownDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime BETWEEN ?" + para1 + " and ?" + para2 + ") \n" +
                                "                )\n" +
                                "            )\n" +
                                "         )\n" +
                                "         OR\n" +
                                "\t\t( \n" +
                                "         e.workOrderType = 'Preventive' AND \n" +
                                "\t\t\t( \n" +
                                "\t\t\t\t( \n" +
                                "\t\t\t\t\t(e.pmScheduledDateTime > e.workOrderCreationDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.pmScheduledDateTime BETWEEN ?" + para1 + " and ?" + para2 + ") \n" +
                                "                )\n" +
                                "                OR\n" +
                                "                ( \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime > e.pmScheduledDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime BETWEEN ?" + para1 + " and ?" + para2 + ") \n" +
                                "                )\n" +
                                "            )\n" +
                                "         ) )";
                        sqlCount.append(sqlStr);

                        parameters.add(parseDate(filter.getScheduledDateTimeStart()));
                        parameters.add(Date.from(parseDate(filter.getScheduledDateTimeEnd()).toInstant().plusSeconds(86399)));
                    } else {
                        int para1 = ++param;
                        String sqlStr = " AND (" +
                                "( \n" +
                                "         e.workOrderType = 'Corrective' AND \n" +
                                "\t\t\t( \n" +
                                "\t\t\t\t( \n" +
                                "\t\t\t\t\t(e.cmBreakdownDateTime > e.workOrderCreationDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.cmBreakdownDateTime > ?" + para1 + ") \n" +
                                "                )\n" +
                                "                OR\n" +
                                "                ( \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime > e.cmBreakdownDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime > ?" + para1 + ") \n" +
                                "                )\n" +
                                "            )\n" +
                                "         )\n" +
                                "         OR\n" +
                                "\t\t( \n" +
                                "         e.workOrderType = 'Preventive' AND \n" +
                                "\t\t\t( \n" +
                                "\t\t\t\t( \n" +
                                "\t\t\t\t\t(e.pmScheduledDateTime > e.workOrderCreationDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.pmScheduledDateTime > ?" + para1 + ") \n" +
                                "                )\n" +
                                "                OR\n" +
                                "                ( \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime > e.pmScheduledDateTime ) \n" +
                                "\t\t\t\t\t\tAND \n" +
                                "\t\t\t\t\t(e.workOrderCreationDateTime > ?" + para1 + ") \n" +
                                "                )\n" +
                                "            )\n" +
                                "         ) )";

                        sqlCount.append(sqlStr);
                        parameters.add(parseDate(filter.getScheduledDateTimeStart()));

                    }
                }
            }

            if (StringUtils.hasLength(filter.getLocationCode()) && !"all".equals(filter.getLocationCode())){
                int para1= ++param;
                sqlCount.append(" AND eq.locationCode IN ( ?" + para1 + " )");
                parameters.add(Arrays.stream(filter.getLocationCode().split(",")).collect(Collectors.toList()));
            }

            if (StringUtils.hasLength(filter.getMaintenanceContractNumber()) && !"all".equals(filter.getMaintenanceContractNumber())){
                int para1= ++param;
                sqlCount.append(" AND LOWER( e.maintenanceContractNumber ) like ?"+ para1);
                parameters.add("%"+filter.getMaintenanceContractNumber().toLowerCase()+"%");
            }

            if (StringUtils.hasLength(filter.getAssetDescription()) && !"all".equals(filter.getAssetDescription())){
                int para1= ++param;
                sqlCount.append(" AND LOWER( eq.assetDescription ) like ?"+ para1);
                parameters.add("%"+filter.getAssetDescription().toLowerCase()+"%");
            }

            if (StringUtils.hasLength(filter.getAssetOwner()) && !"all".equals(filter.getAssetOwner())){
                int para1= ++param;
                sqlCount.append(" AND eq.assetOwner IN ( ?"+ para1 + " )");
                parameters.add(Arrays.stream(filter.getAssetOwner().split(",")).collect(Collectors.toList()));
            }



            if (StringUtils.hasLength(filter.getCluster()) && !"all".equals(filter.getCluster())) {
                int para1 = ++param;
                String[] clusters = filter.getCluster().split(",");
                sqlCount.append(" AND eq.clusterCode IN (");
                for (int i = 0; i < clusters.length; i++) {
                    if (i > 0) {
                        sqlCount.append(", ");
                    }
                    sqlCount.append("?" + (para1 + i));
                    parameters.add(clusters[i]);
                }
                sqlCount.append(")");
                param += clusters.length - 1; // Adjust the param index
            }

            if(StringUtils.hasLength(filter.getSerialNo()) && !"all".equals(filter.getSerialNo())){
                int para1= ++param;
                sqlCount.append(" AND LOWER( eq.serialNumber ) like ?"+ para1);
                parameters.add("%"+filter.getSerialNo().toLowerCase()+"%");
            }

            if (StringUtils.hasLength(filter.getAssetNumber()) && !"all".equals(filter.getAssetNumber())) {
                int para1= ++param;
                sqlCount.append(" AND CAST( eq.assetNumber AS string ) like ?" + para1);
                parameters.add("%"+filter.getAssetNumber()+"%");
            }

            if (StringUtils.hasLength(filter.getEquipmentStatus()) && !"all".equals(filter.getEquipmentStatus())){
                int para1= ++param;
                sqlCount.append(" AND eq.equipmentStatus in ?" + para1);
                parameters.add(EquipmentStatus.getByPositions(Arrays.stream(filter.getEquipmentStatus().split(",")).map(Integer::valueOf).collect(Collectors.toList())));
            }

            if(StringUtils.hasLength(filter.getMBM()) && !"all".equals(filter.getMBM())){
                String mBMItems = filter.getMBM();
                int para1= ++param;
                sqlCount.append(" AND LOWER( CONCAT(eq.manufacturer, ' ', eq.brand, ' ', eq.model )) like ?" + para1);
                parameters.add("%"+mBMItems.toLowerCase().replaceAll(" ","%")+"%");

            }


            if(StringUtils.hasLength(filter.getNextFollowUpTimeStart()) && !"all".equals(filter.getNextFollowUpTimeStart())){
                if ( StringUtils.hasLength(filter.getNextFollowUpTimeEnd()) && !"all".equals(filter.getNextFollowUpTimeEnd())){
                    int para1= ++param;
                    int para2= ++param;
                    sqlCount.append(" AND se.nextServiceExpectedCompleteDtm BETWEEN ?"+ para1 + " and ?" + para2);
                    parameters.add(parseDate(filter.getNextFollowUpTimeStart()));
                    parameters.add(Date.from(parseDate(filter.getNextFollowUpTimeEnd()).toInstant().plusSeconds(86399)));
                }else if(!StringUtils.hasLength(filter.getScheduledDateTimeEnd()) || "all".equals(filter.getNextFollowUpTimeEnd())){
                    int para1= ++param;
                    sqlCount.append(" AND se.nextServiceExpectedCompleteDtm > ?"+para1);
                    parameters.add(parseDate(filter.getNextFollowUpTimeStart()));
                }
            }


            if(isEam && filter.getWoInMemms() !=null && filter.getWoInMemms().split(",").length<2){
                String isNull = "IS NOT NULL";
                if (filter.getWoInMemms().equals("-1")){
                    isNull = "IS NULL";
                }
                sqlCount.append(" AND wo.workOrderNumber "+isNull);
            }

            if(!isEam && StringUtils.hasLength(filter.getEamWOStatus()) && !"all".equals(filter.getEamWOStatus())){
                int para1= ++param;
                sqlCount.append(" AND eam.workOrderStatus In (?" + para1 + ")");
                parameters.add(EamWorkOrderStatus.getArrayByPosition(Arrays.stream(filter.getEamWOStatus().split(",")).map(Integer::valueOf).collect(Collectors.toList())));
            }
        }

        String sort = null;
        if (filter.getOrderBy() != null) {
            sort = getSortingString(filter, isEam);
            if(sort != null){
                System.out.println(" order by "+ sort);
            }
        }

        Query workOrderStatusCount = entityManager.createQuery(sqlCount.toString().replace("SELECT count(1) ", "SELECT e.workOrderStatus, count(1) ").concat(" GROUP BY e.workOrderStatus"), Object[].class);


        for (int i = 0; i < parameters.size(); i++) {
            workOrderStatusCount.setParameter(i + 1, parameters.get(i));
        }


        Map<String, Long> response = new HashMap<>();
        List<Object[]> statusCount = workOrderStatusCount.getResultList();
        if(!isEam){
            Map<String, Long> statusCountMap = new HashMap<>();
            for (WorkOrderStatus status : WorkOrderStatus.values()) {
                statusCountMap.put(String.valueOf(status.ordinal()), 0L);
            }
            for (Object[] status : statusCount) {
                statusCountMap.put(WorkOrderStatus.getPositionByName((String) status[0]), (Long) status[1]);
            }
            response = statusCountMap;
        }else{
            Map<String, Long> statusCountMap = new HashMap<>();
            for (EamWorkOrderStatus status : EamWorkOrderStatus.values()) {
                statusCountMap.put(String.valueOf(status.ordinal()), 0L);
            }
            for (Object[] status : statusCount) {
                statusCountMap.put(EamWorkOrderStatus.getPositionByName((String) status[0]), (Long) status[1]);
            }
            response = statusCountMap;
        }

        return response;
    }

    private static String getSortingString(WorkOrderFilter filter, Boolean isEam){
        String direction = (filter.getOrderType() == null || filter.getOrderType() == 0) ? "asc" : "desc";
        if(isEam){
            return getEamWorkOrderSorting(filter, direction);
        }else{
            return getMemmsWorkOrderSorting(filter, direction);
        }
    }

    private static String getEamWorkOrderSorting(WorkOrderFilter filter, String direction){
        String sort = "";
        if (filter.getOrderBy() != null) {
            switch (filter.getOrderBy()) {
                case 1:
                    sort = "e.workOrderNumber " + direction;
                    break;
                case 2:
                    sort = "case " +
                            "when e.workOrderType = 'Corrective' then " +
                            "GREATEST(COALESCE(e.workOrderCreationDateTime, '1970-01-01'), COALESCE(e.cmBreakdownDateTime, '1970-01-01')) " +
                            "when e.workOrderType = 'Preventive' then " +
                            "GREATEST(COALESCE(e.workOrderCreationDateTime, '1970-01-01'), COALESCE(e.pmScheduledDateTime, '1970-01-01')) " +
                            "end " + direction;
                    break;
                case 3:
                    sort = "case when e.workOrderType = 'Corrective' then e.cmBreakdownDateTime else e.pmScheduledDateTime end " + direction;
                    break;
                case 4:
                    sort = "eq.assetNumber " + direction + ", eq.serialNumber " + direction;
                    break;
                case 5:
                    sort = "eq.hospitalCode " + direction + ", eq.locationCode " + direction;
                    break;
                case 6:
                    sort = "eq.brand " + direction + ",eq.model " + direction + ",eq.assetDescription " + direction;
                    break;
                case 7:
                    sort = "case when e.workOrderType = 'Corrective' then " +
                            "(case when e.cmBreakdownDateTime > e.workOrderCreationDateTime then e.cmBreakdownDateTime else e.workOrderCreationDateTime end) " +
                            "else " +
                            "(case when e.pmScheduledDateTime > e.workOrderCreationDateTime then e.pmScheduledDateTime else e.workOrderCreationDateTime end)" +
                            "end " + direction;
                    break;
                default:
                    sort = "case when e.workOrderType = 'Corrective' then e.cmBreakdownDateTime else e.pmScheduledDateTime end desc"; // Default filter order
            }
        }
            return sort;
    }

    private static String getMemmsWorkOrderSorting(WorkOrderFilter filter, String direction){
        String sort = "";
        if (filter.getOrderBy() != null) {
            switch (filter.getOrderBy()) {
                case 1:
                    sort = "e.workOrderNumber " + direction;
                    break;
                case 2:
                    sort = "case " +
                            "when e.workOrderType = 'Corrective' then " +
                            "GREATEST(COALESCE(e.workOrderCreationDateTime, '1970-01-01'), COALESCE(e.cmBreakdownDateTime, '1970-01-01')) " +
                            "when e.workOrderType = 'Preventive' then " +
                            "GREATEST(COALESCE(e.workOrderCreationDateTime, '1970-01-01'), COALESCE(e.pmScheduledDateTime, '1970-01-01')) " +
                            "end " + direction;
                    break;
                case 3:
                    sort = "eq.assetNumber " + direction + ", eq.hospitalCode " + direction;
                    break;
                case 4:
                    sort = "eq.assetOwner " + direction + ", eq.locationCode " + direction;
                    break;
                case 5:
                    sort = "eq.brand " + direction + ",eq.model " + direction + ",eq.assetDescription " + direction ;
                    break;
                case 6:
                    sort = "e.maintenanceBody " + direction + ",e.maintenanceContractNumber " + direction ;
                    break;

                case 7:
                    sort = "case when e.workOrderType = 'Corrective' then " +
                            "(case when e.cmBreakdownDateTime > e.workOrderCreationDateTime then e.cmBreakdownDateTime else e.workOrderCreationDateTime end) " +
                            "else " +
                            "(case when e.pmScheduledDateTime > e.workOrderCreationDateTime then e.pmScheduledDateTime else e.workOrderCreationDateTime end)" +
                            "end " + direction;
                    break;

                default:
                    sort = "case when e.workOrderType = 'Corrective' then " +
                            "(case when e.cmBreakdownDateTime > e.workOrderCreationDateTime then e.cmBreakdownDateTime else e.workOrderCreationDateTime end) " +
                            "else " +
                            "(case when e.pmScheduledDateTime > e.workOrderCreationDateTime then e.pmScheduledDateTime else e.workOrderCreationDateTime end)" +
                            "end " + direction; // Default filter order
                    break;
            }
        }
        return sort;
    }

    private static Date parseDate(String dateStr) throws GenericException {
        if ("all".equals(dateStr)) return null;
        try {
            return new SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH).parse(dateStr);
        } catch (ParseException e) {
            throw new GenericException("Error parsing receipt date: " + dateStr);
        }
    }
}
