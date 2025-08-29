package ha.org.hk.memms.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import ha.org.hk.memms.constant.DocumentStatusEnum;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.entity.*;
import ha.org.hk.memms.pojo.vo.SearchCriteria;
import ha.org.hk.memms.pojo.vo.SearchResult;
import ha.org.hk.memms.repository.ERPErrorLogRepository;
import ha.org.hk.memms.repository.ItemRepository;
import ha.org.hk.memms.repository.MBMRepository;
import ha.org.hk.memms.utils.CommonUtil;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class MBMService {

    @Autowired
    private JPAQueryFactory queryFactory;

    @Autowired
    private MBMRepository mbmRepository;

    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private ERPErrorLogRepository erpErrorLogRepository;
    @PersistenceContext
    private EntityManager entityManager;

    @Value("${memms.svc.erp.url:}")
    private String url;
    @Value("${memms.svc.erp.username:}")
    private String eRPUserName;
    @Value("${memms.svc.erp.password:}")
    private String eRPPassWord;
    @Value("${memms.svc.erp.apiGatewayKey:}")
    private String eRPAPIGatewayKey;
    public SearchResult search(SearchCriteria searchCriteria) throws GenericException {

        //validation
//        if (searchCriteria.getRiskLevel().size() == 0) {
//            throw new GenericException("Risk Field is required");
//        }

        QMBM qmbm = QMBM.mBM;
        QItem qItem = QItem.item;
        QDocument qDocument = QDocument.document;
        BooleanBuilder predicate = new BooleanBuilder();
        SearchResult searchResults = new SearchResult();

        //paging
        int offsetIndex = Math.max(0, (searchCriteria.getPageNumber() - 1) * searchCriteria.getPageSize());
        int limit = searchCriteria.getPageSize();

        //sort
        //default ascending sort by mbm.model
        int sortByOrder = searchCriteria.getSortByOrder();

        OrderSpecifier orderSpecifier = new OrderSpecifier(sort(sortByOrder), qmbm.activeEquipment);

        if (CommonUtil.isNotEmpty(searchCriteria.getSortByField())) {
            switch (searchCriteria.getSortByField()) {
                case "description":
                    orderSpecifier = new OrderSpecifier(sort(sortByOrder), qItem.description);
                    break;
                case "manufacturer":
                    orderSpecifier = new OrderSpecifier(sort(sortByOrder), qmbm.manufacturer);
                    break;
                case "brand":
                    orderSpecifier = new OrderSpecifier(sort(sortByOrder), qmbm.brand);
                    break;
                case "model":
                    orderSpecifier = new OrderSpecifier(sort(sortByOrder), qmbm.model);
                    break;
                case "riskList":
                    orderSpecifier = new OrderSpecifier(sort(sortByOrder), qItem.riskLevel.length());
                    break;
                default:
                    break;
            }
        }


        //description
        if (CommonUtil.isNotEmpty(searchCriteria.getDescription())) {
            if (searchCriteria.getDescriptionExact()) {
                predicate.and(qItem.description.eq(searchCriteria.getDescription()));
            } else {
                predicate.and(qItem.description.containsIgnoreCase(searchCriteria.getDescription()));
            }
        }

        //manufacturer
        if (CommonUtil.isNotEmpty(searchCriteria.getManufacturer())) {
            if (searchCriteria.getManufacturerExact()) {
                predicate.and(qmbm.manufacturer.eq(searchCriteria.getManufacturer()));
            } else {
                predicate.and(qmbm.manufacturer.containsIgnoreCase(searchCriteria.getManufacturer()));
            }
        }

        //brand
        if (CommonUtil.isNotEmpty(searchCriteria.getBrand())) {
            if (searchCriteria.getBrandExact()) {
                predicate.and(qmbm.brand.eq(searchCriteria.getBrand()));
            } else {
                predicate.and(qmbm.brand.containsIgnoreCase(searchCriteria.getBrand()));
            }
        }
        // risk List
        if (searchCriteria.getRiskLevel().size() > 0) {
            BooleanExpression predicateRisk = null;
            for (String riskLevel : searchCriteria.getRiskLevel()) {
                if (predicateRisk == null) {
                    predicateRisk = qItem.riskLevel.containsIgnoreCase(riskLevel);
                } else {
                    predicateRisk = predicateRisk.or(qItem.riskLevel.containsIgnoreCase(riskLevel));
                }
            }
            predicate.and(predicateRisk);
        }


        //model
        if (CommonUtil.isNotEmpty(searchCriteria.getModel())) {
            if (searchCriteria.getModelExact()) {
                predicate.and(qmbm.model.eq(searchCriteria.getModel()));
            } else {
                predicate.and(qmbm.model.containsIgnoreCase(searchCriteria.getModel()));
            }
        }

        if (searchCriteria.isMedicalEquipment()) {
            predicate.and(qmbm.medicalEquipment.eq("Yes"));
        }
        if (searchCriteria.isActiveEquipment()) {
            predicate.and(qmbm.activeEquipment.gt(0));
        }

//        document status
//        predicate.and(qDocument.status.coalesce("").ne(DocumentStatusEnum.INACTIVE.getValue()));

        JPAQuery query = new JPAQuery<>(entityManager)
                .select(Projections.bean(SearchResult.Record.class,
                        qmbm.id,
                        qmbm.itemCode,
                        qItem.description,
                        qmbm.manufacturer,
                        qItem.riskLevel,
                        qmbm.brand,
                        qmbm.model,
                        qmbm.activeEquipment,
                        qmbm.medicalEquipment,
                        qDocument.id.count().as("fileCount")))
                .from(qmbm)
                .leftJoin(qItem).on(qmbm.itemCode.eq(qItem.itemCode))
                .leftJoin(qDocument).on(qmbm.id.eq(qDocument.mbmId).and(qDocument.status.coalesce("").ne(DocumentStatusEnum.INACTIVE.getValue())))
                .where(predicate)
                .groupBy(qmbm.id)
                .orderBy(orderSpecifier)
                .offset(offsetIndex)
                .limit(limit);


        List<SearchResult.Record> recordResults = query.fetch();
        long totalCount = query.fetchCount();

        searchResults.setRecords(recordResults);
        searchResults.setTotalCount(totalCount);
        searchResults.setCurrentPage(searchCriteria.getPageNumber());
        searchResults.setSortByField(searchCriteria.getSortByField());
        searchResults.setSortByOrder(searchCriteria.getSortByOrder());
        searchResults.setPageSize(searchCriteria.getPageSize());
        searchResults.setTotalPage((int) Math.ceil((double) totalCount / (double) limit));
        return searchResults;
    }

    private Order sort(int sortByOrder) {
        return sortByOrder == 0 ? Order.ASC : Order.DESC;
    }

    public List<Document> findRecordByMbmId(Integer mbmId) {
        QDocument qDocument = QDocument.document;
        List<Document> documentList = queryFactory.selectFrom(qDocument)
                .where(
                        qDocument.mbmId.eq(mbmId),
                        qDocument.status.eq(DocumentStatusEnum.ACTIVE.getValue())
                ).orderBy(qDocument.uploadDate.desc())
                .fetch();
        return documentList;
    }

    public List<MBM> getMbmListByCreateBy(String createdBy){
        QMBM qmbm = QMBM.mBM;
        List <MBM> record = queryFactory.selectFrom(qmbm).where(
                qmbm.createdBy.eq(createdBy)
        ).orderBy(
                qmbm.createdDTM.desc()
        ).fetch();
        return record;
    }

    public void deleteMbmByCreatedBy(String createdBy){
        QMBM qmbm = QMBM.mBM;
        queryFactory.delete(qmbm).where(
                qmbm.createdBy.eq(createdBy)
        );
    }

    public JSONArray getMBMRecordFromErp() throws GenericException, ParseException {
        HashMap<String, String > headerMap = new HashMap<>();
        String credential = Credentials.basic(eRPUserName, eRPPassWord);

        headerMap.put("Authorization", credential);
        headerMap.put("Content-Type", "application/json");
        headerMap.put("x-gateway-apikey", eRPAPIGatewayKey);

        JSONObject payload = new JSONObject();
        JSONObject xxeamItemMbmInfoInput = new JSONObject();
        JSONObject restHeader = new JSONObject();
        restHeader.put("@xmlns", "http://xmlns.oracle.com/apps/eam/rest/XXEAMmemms/header");
        restHeader.put("NLSLanguage", "AMERICAN");
        restHeader.put("RespApplication", "ICX");
        restHeader.put("Responsibility", "PREFERENCES");
        restHeader.put("SecurityGroup", "STANDARD");
        xxeamItemMbmInfoInput.put("RESTHeader",restHeader);
        xxeamItemMbmInfoInput.put("InputParameters",new HashMap<String, String>());
        xxeamItemMbmInfoInput.put("@xmlns", "http://xmlns.oracle.com/apps/eam/rest/XXEAMmemms/xxeam_item_mbm_info/");
        payload.put("XXEAM_ITEM_MBM_INFO_Input",xxeamItemMbmInfoInput);

        OkHttpClient client = new OkHttpClient().newBuilder()
                .connectTimeout(180, TimeUnit.SECONDS)
                .writeTimeout(180, TimeUnit.SECONDS)
                .readTimeout(180, TimeUnit.SECONDS)
                .build();


        okhttp3.MediaType JSON = okhttp3.MediaType.parse("application/json");
        okhttp3.RequestBody body = okhttp3.RequestBody.create(payload.toString(),JSON);

        try{
            Request request = new Request.Builder()
                    .url(url)
                    .post(body)
                    .headers(Headers.of(headerMap))
                    .build();

            Call call = client.newCall(request);
            Response response = call.execute();
            String jsonData = response.body().string();
            if (response.code() == 200){
                    try{
                        JSONObject responseJson = JSONObject.parseObject(jsonData);
                        JSONArray result = getMBMItemFromJson(responseJson);
                        return result;
                    }catch (Exception ex){
                       throw new GenericException(ex.getMessage());
                    }
            } else{
                throw new GenericException(response.message());
            }
        }catch (Exception e){
            SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
            String dateTime = dateFormat.format(new Date());


            UUID uuid = UUID.randomUUID() ;
            ERPErrorLog erpError = new ERPErrorLog();
            erpError.setErrorMessage(e.toString());
            erpError.setDateTime(dateFormat.parse(dateTime));
            erpError.setBatchUUID(uuid.toString());
            erpErrorLogRepository.save(erpError);
            throw new GenericException(e.getMessage());
        }
    }

    private JSONArray getMBMItemFromJson(JSONObject responseJson) {
        JSONObject OutputParameters = responseJson.getJSONObject("OutputParameters");
        JSONObject XXEAM_ITEM_MBM_INFO = OutputParameters.getJSONObject("XXEAM_ITEM_MBM_INFO");
        JSONArray XXEAM_ITEM_MBM_INFO_ITEM = XXEAM_ITEM_MBM_INFO.getJSONArray("XXEAM_ITEM_MBM_INFO_ITEM");
        return XXEAM_ITEM_MBM_INFO_ITEM;
    }

    public boolean refreshRecordFromErp() throws GenericException, ParseException {
        JSONArray erpDataSet = getMBMRecordFromErp();
        return insertErpData(erpDataSet);

    }

    @Transactional()
    public boolean insertErpData(JSONArray erpDataSet) throws GenericException {
        UUID uuid = UUID.randomUUID() ;
        QMBM qmbm = QMBM.mBM;
        HashMap <String, MBM> currentDbList  = new HashMap<String, MBM>();
        List<MBM> allRecord = queryFactory.selectFrom(qmbm).fetch();
        allRecord.forEach( dbItem ->{
                currentDbList.put(
                         dbItem.getItemCode().toString()
                        +dbItem.getModel()
                        +dbItem.getManufacturer()
                        +dbItem.getBrand(),
                        dbItem
                );
            }
        );

        QItem qitem = QItem.item;
        HashMap <Integer, Item> currentDbItemList = new HashMap<Integer, Item>();
        List<Item> allItem = queryFactory.selectFrom(qitem).fetch();
        allItem.forEach(dbItem -> {
            currentDbItemList.put(
                    dbItem.getItemCode(),
                    dbItem
            );
        });

        int recordSize = erpDataSet.size();
        List<String> updateLog = new ArrayList<>();
        int batchCount = 0;
        int count = 0;
        List<MBM> insertList = new ArrayList<>();
        List<Item> insertItemList = new ArrayList<>();
        try{
            for (Object data : erpDataSet) {
                count++;
                MBM newRecord = new MBM();

                try{
                    newRecord.setItemCode(Integer.valueOf(((JSONObject) data).getString("ITEM_CODE")));
                    newRecord.setManufacturer(((JSONObject) data).getString("ITEM_MANUFACTURER"));
                    newRecord.setBrand(((JSONObject) data).getString("ITEM_BRAND"));
                    newRecord.setModel(((JSONObject) data).getString("ITEM_MODEL"));
                    newRecord.setActiveEquipment(Integer.valueOf(((JSONObject) data).getString("EAM_ASSET_CNT")));
                    newRecord.setMedicalEquipment(convertMedFormat(((JSONObject) data).getString("MED_EQUIP_FLAG")));
                    newRecord.setCreatedBy("CRONJOB");
                    newRecord.setCreatedDTM(new Date());
                    newRecord.setModifiedBy("CRONJOB");
                    newRecord.setModifiedDTM(new Date());

                    MBM mbmDbRecord = currentDbList.getOrDefault(newRecord.getItemCode().toString()
                            + newRecord.getModel()
                            + newRecord.getManufacturer()
                            + newRecord.getBrand(), null);
                    batchCount++;

                    if (ObjectUtils.isEmpty(mbmDbRecord)) {
                        insertList.add(newRecord);
                        currentDbList.put( newRecord.getItemCode().toString()
                                +newRecord.getModel()
                                +newRecord.getManufacturer()
                                +newRecord.getBrand(),newRecord);
                        updateLog.add("Inserted MBM Record: " + newRecord);
                    }

                    Item existedItem = currentDbItemList.get(newRecord.getItemCode());
                    if (ObjectUtils.isEmpty(existedItem)){
                        Item insertItem = new Item();
                        insertItem.setItemCode(newRecord.getItemCode());
                        insertItem.setRiskLevel(((JSONObject) data).getString("RISK_LEVEL"));
                        insertItem.setDescription(((JSONObject) data).getString("ITEM_DESC"));
                        insertItem.setCreatedBy("CRONJOB");
                        insertItem.setCreatedDTM(new Date());
                        insertItem.setModifiedBy("CRONJOB");
                        insertItem.setModifiedDTM(new Date());
                        insertItemList.add(insertItem);
                        currentDbItemList.put(insertItem.getItemCode(),insertItem);
                    }


                    if ((batchCount % 1000 == 0) || count == recordSize){
                        mbmRepository.saveAll(insertList);
                        itemRepository.saveAll(insertItemList);
                            insertList.clear();
                        insertItemList.clear();
                    }
                }catch(Exception e){
                    e.printStackTrace();
                    SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
                    String dateTime = dateFormat.format(new Date());
                    ERPErrorLog erpError = new ERPErrorLog();
                    erpError.setErrorMessage(e.toString());
                    erpError.setDateTime(dateFormat.parse(dateTime));
                    erpError.setBatchUUID(uuid.toString());
                    erpErrorLogRepository.save(erpError);
                }
            }
            return true;
        }catch(Exception e){
            e.printStackTrace();
            throw new GenericException(e.getMessage());
        }
    }

    private String convertMedFormat(String item) {
        return item.substring(0,1).toUpperCase() + item.substring(1).toLowerCase();
    }
}
