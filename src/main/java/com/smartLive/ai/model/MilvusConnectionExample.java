package com.smartLive.ai.model;

import io.milvus.client.MilvusClient;
import io.milvus.client.MilvusServiceClient;
import io.milvus.param.ConnectParam;
import io.milvus.param.R;
import io.milvus.param.collection.DropCollectionParam;
import io.milvus.param.collection.HasCollectionParam;

public class MilvusConnectionExample {
    public static void main(String[] args) {
        // 配置连接参数（单机版地址）
        ConnectParam connectParam = ConnectParam.newBuilder()
            .withHost("192.168.182.20")  // Milvus 服务 IP（本地为 localhost）
            .withPort(19530)       // 默认为 19530
            .build();

        // 创建客户端连接
        MilvusClient client = new MilvusServiceClient(connectParam);
//        createCollection(client, "vector_store");

        // 验证连接（打印版本信息）
        System.out.println("Milvus 版本: " + client.getVersion());

        // 关闭连接（建议在应用退出时调用）
        client.close();
    }
    public static void createCollection(MilvusClient client, String collectionName) {
        // 1. 检查集合是否已存在
        R<Boolean> hasCollection = client.hasCollection(
                HasCollectionParam.newBuilder()
                        .withCollectionName(collectionName)
                        .build()
        );

        if (hasCollection.getData()) {
            System.out.println("集合已存在，先删除...");
            client.dropCollection(
                    DropCollectionParam.newBuilder()
                            .withCollectionName(collectionName)
                            .build()
            );
        }

//        // 2. 定义字段
//        // 主键字段
//        FieldType idField = FieldType.newBuilder()
//                .withName("id")
//                .withDataType(DataType.Int64)
//                .withPrimaryKey(true)
//                .withAutoID(true)
//                .build();
//
//        // 向量字段
//        FieldType vectorField = FieldType.newBuilder()
//                .withName("vector")
//                .withDataType(DataType.FloatVector)
//                .withDimension(128)  // 向量维度
//                .build();
//
//        // 3. 创建集合
//        CreateCollectionParam createParam = CreateCollectionParam.newBuilder()
//                .withCollectionName(collectionName)
//                .withDescription("我的第一个向量集合")
//                .addFieldType(idField)
//                .addFieldType(vectorField)
//                .build();
//
//        R<RpcStatus> response = client.createCollection(createParam);
//
//        if (response.getStatus() == R.Status.Success.getCode()) {
//            System.out.println("✅ 集合创建成功: " + collectionName);
//        } else {
//            System.out.println("❌ 集合创建失败: " + response.getMessage());
//        }
    }
}