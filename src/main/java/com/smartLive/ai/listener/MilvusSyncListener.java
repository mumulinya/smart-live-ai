package com.smartLive.ai.listener;

import com.smartLive.ai.constants.MqConstants;
import com.smartLive.ai.entity.DOC.BlogDoc;
import com.smartLive.ai.entity.DOC.ShopDoc;
import com.smartLive.ai.entity.DOC.UserDoc;
import com.smartLive.ai.entity.DOC.VoucherDoc;
import com.smartLive.ai.entity.request.MilvusBatchInsertRequest;
import com.smartLive.ai.entity.request.MilvusInsertRequest;
import com.smartLive.ai.service.business.IShopMilvusService;
import com.smartLive.ai.service.business.IVoucherMilvusService;
import com.smartLive.ai.utils.EsTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class MilvusSyncListener {

    // 注入4个实体的 Milvus Service
     @Autowired
     private IVoucherMilvusService voucherMilvusService;
    // @Autowired
    // private UserMilvusService userMilvusService;
     @Autowired
     private IShopMilvusService shopMilvusService;
    // @Autowired
    // private BlogMilvusService blogMilvusService;

    // ==================== 单条插入 ====================
    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = MqConstants.MILVUS_INSERT_QUEUE, declare = "true"),
                    exchange = @Exchange(name = MqConstants.MILVUS_EXCHANGE),
                    key = MqConstants.MILVUS_ROUTING_VOUCHER_INSERT),
            @QueueBinding(value = @Queue(name = MqConstants.MILVUS_INSERT_QUEUE, declare = "true"),
                    exchange = @Exchange(name = MqConstants.MILVUS_EXCHANGE),
                    key = MqConstants.MILVUS_ROUTING_USER_INSERT),
            @QueueBinding(value = @Queue(name = MqConstants.MILVUS_INSERT_QUEUE, declare = "true"),
                    exchange = @Exchange(name = MqConstants.MILVUS_EXCHANGE),
                    key = MqConstants.MILVUS_ROUTING_SHOP_INSERT),
            @QueueBinding(value = @Queue(name = MqConstants.MILVUS_INSERT_QUEUE, declare = "true"),
                    exchange = @Exchange(name = MqConstants.MILVUS_EXCHANGE),
                    key = MqConstants.MILVUS_ROUTING_BLOG_INSERT)
    })
    public void handleSingleInsert(MilvusInsertRequest request) {
        log.info("Milvus接收单条插入请求: {}", request);
        try {
            // 1. 转换数据为实体类
            Object convertedData = convertData(request.getDataType(), (Map<String, Object>) request.getData());
            if (convertedData == null) {
                log.error("Milvus单条插入失败：未知dataType={}", request.getDataType());
                return;
            }

            // 2. 根据数据类型调用对应的 Milvus Service
            boolean success = false;
            switch (request.getDataType()) {
                case "voucher":
                     success = voucherMilvusService.insertOrUpdate(
                             request.getId().toString(),
                             (VoucherDoc) convertedData
                     );
                    log.info("Milvus凭证单条插入: index={}, id={}", request.getIndexName(), request.getId());
                    break;
                case "user":
                    // success = userMilvusService.insertOrUpdate(
                    //         request.getIndexName(),
                    //         request.getId().toString(),
                    //         (UserDoc) convertedData
                    // );
                    log.info("Milvus用户单条插入: index={}, id={}", request.getIndexName(), request.getId());
                    break;
                case "shop":
                     success = shopMilvusService.insertOrUpdate(
                             request.getId().toString(),
                             (ShopDoc) convertedData
                     );
                    log.info("Milvus商铺单条插入: index={}, id={}", request.getIndexName(), request.getId());
                    break;
                case "blog":
                    // success = blogMilvusService.insertOrUpdate(
                    //         request.getIndexName(),
                    //         request.getId().toString(),
                    //         (BlogDoc) convertedData
                    // );
                    log.info("Milvus博客单条插入: index={}, id={}", request.getIndexName(), request.getId());
                    break;
                default:
                    log.error("Milvus未知dataType：{}", request.getDataType());
                    success = false;
            }
            log.info("Milvus单条插入结果: {}", success);
        } catch (Exception e) {
            log.error("Milvus单条插入失败", e);
        }
    }

    // ==================== 批量插入 ====================
    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = MqConstants.MILVUS_BATCH_INSERT_QUEUE, declare = "true"),
                    exchange = @Exchange(name = MqConstants.MILVUS_EXCHANGE),
                    key = MqConstants.MILVUS_ROUTING_VOUCHER_BATCH_INSERT),
            @QueueBinding(value = @Queue(name = MqConstants.MILVUS_BATCH_INSERT_QUEUE, declare = "true"),
                    exchange = @Exchange(name = MqConstants.MILVUS_EXCHANGE),
                    key = MqConstants.MILVUS_ROUTING_USER_BATCH_INSERT),
            @QueueBinding(value = @Queue(name = MqConstants.MILVUS_BATCH_INSERT_QUEUE, declare = "true"),
                    exchange = @Exchange(name = MqConstants.MILVUS_EXCHANGE),
                    key = MqConstants.MILVUS_ROUTING_SHOP_BATCH_INSERT),
            @QueueBinding(value = @Queue(name = MqConstants.MILVUS_BATCH_INSERT_QUEUE, declare = "true"),
                    exchange = @Exchange(name = MqConstants.MILVUS_EXCHANGE),
                    key = MqConstants.MILVUS_ROUTING_BLOG_BATCH_INSERT)
    })
    public void handleBatchInsert(MilvusBatchInsertRequest request) {
        log.info("Milvus接收批量插入请求: {}", request);
        try {
            // 1. 转换数据列表为实体类列表
            List<?> convertedList = convertDataList(request.getDataType(), (List<Object>) request.getData());
            if (convertedList == null) {
                log.error("Milvus批量插入失败：未知dataType={}", request.getDataType());
                return;
            }

            // 2. 根据数据类型调用对应的 Milvus Service
            boolean success = false;
            switch (request.getDataType()) {
                case "voucher":
                     success = voucherMilvusService.batchInsert(
                             (List<VoucherDoc>) convertedList
                     );
                    log.info("Milvus凭证批量插入: index={}, count={}", request.getIndexName(), convertedList.size());
                    break;
                case "user":
                    // success = userMilvusService.batchInsert(
                    //         request.getIndexName(),
                    //         (List<UserDoc>) convertedList,
                    //         data -> data.getId().toString()
                    // );
                    log.info("Milvus用户批量插入: index={}, count={}", request.getIndexName(), convertedList.size());
                    break;
                case "shop":
                     success = shopMilvusService.batchInsert(
                             (List<ShopDoc>) convertedList
                     );
                    log.info("Milvus商铺批量插入: index={}, count={}", request.getIndexName(), convertedList.size());
                    break;
                case "blog":
                    // success = blogMilvusService.batchInsert(
                    //         request.getIndexName(),
                    //         (List<BlogDoc>) convertedList,
                    //         data -> data.getId().toString()
                    // );
                    log.info("Milvus博客批量插入: index={}, count={}", request.getIndexName(), convertedList.size());
                    break;
                default:
                    log.error("Milvus未知dataType：{}", request.getDataType());
                    success = false;
            }
            log.info("Milvus批量插入结果: {}", success);
        } catch (Exception e) {
            log.error("Milvus批量插入失败", e);
        }
    }

    // ==================== 删除 ====================
    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue(name = MqConstants.MILVUS_DELETE_QUEUE, declare = "true"),
                    exchange = @Exchange(name = MqConstants.MILVUS_EXCHANGE),
                    key = MqConstants.MILVUS_ROUTING_VOUCHER_DELETE),
            @QueueBinding(value = @Queue(name = MqConstants.MILVUS_DELETE_QUEUE, declare = "true"),
                    exchange = @Exchange(name = MqConstants.MILVUS_EXCHANGE),
                    key = MqConstants.MILVUS_ROUTING_USER_DELETE),
            @QueueBinding(value = @Queue(name = MqConstants.MILVUS_DELETE_QUEUE, declare = "true"),
                    exchange = @Exchange(name = MqConstants.MILVUS_EXCHANGE),
                    key = MqConstants.MILVUS_ROUTING_SHOP_DELETE),
            @QueueBinding(value = @Queue(name = MqConstants.MILVUS_DELETE_QUEUE, declare = "true"),
                    exchange = @Exchange(name = MqConstants.MILVUS_EXCHANGE),
                    key = MqConstants.MILVUS_ROUTING_BLOG_DELETE)
    })
    public void handleDelete(MilvusInsertRequest request) {
        log.info("Milvus接收删除请求: id={}", request.getId());
        try {
            boolean success = false;
            switch (request.getDataType()) {
                case "voucher":
                     success = voucherMilvusService.delete(request.getId().toString());
                    log.info("Milvus凭证删除: index={}, id={}", request.getIndexName(), request.getId());
                    break;
                case "user":
                    // success = userMilvusService.delete(request.getIndexName(), request.getId().toString());
                    log.info("Milvus用户删除: index={}, id={}", request.getIndexName(), request.getId());
                    break;
                case "shop":
                     success = shopMilvusService.delete(request.getId().toString());
                    log.info("Milvus商铺删除: index={}, id={}", request.getIndexName(), request.getId());
                    break;
                case "blog":
                    // success = blogMilvusService.delete(request.getIndexName(), request.getId().toString());
                    log.info("Milvus博客删除: index={}, id={}", request.getIndexName(), request.getId());
                    break;
                default:
                    log.error("Milvus未知dataType：{}", request.getDataType());
                    success = false;
            }
            log.info("Milvus删除结果: {}", success);
        } catch (Exception e) {
            log.error("Milvus删除失败", e);
        }
    }

    // ==================== 数据转换工具方法（复用ES的转换逻辑） ====================
    private Object convertData(String dataType, Map<String, Object> dataMap) {
        switch (dataType) {
            case "voucher": return EsTool.convertToObject(dataMap, VoucherDoc.class);
            case "user": return EsTool.convertToObject(dataMap, UserDoc.class);
            case "shop": return EsTool.convertToObject(dataMap, ShopDoc.class);
            case "blog": return EsTool.convertToObject(dataMap, BlogDoc.class);
            default: return null;
        }
    }

    private List<?> convertDataList(String dataType, List<Object> dataList) {
        switch (dataType) {
            case "voucher": return EsTool.convertList(dataList, VoucherDoc.class);
            case "user": return EsTool.convertList(dataList, UserDoc.class);
            case "shop": return EsTool.convertList(dataList, ShopDoc.class);
            case "blog": return EsTool.convertList(dataList, BlogDoc.class);
            default: return null;
        }
    }
}