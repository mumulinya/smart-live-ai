package com.smartLive.ai;

import com.smartLive.ai.entity.vo.VoucherVO;
import com.smartLive.ai.feign.ShopClient;
import com.smartLive.ai.feign.VoucherClient;
import com.smartLive.ai.utils.VectorDistanceUtils;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

import java.util.Arrays;
import java.util.List;

@SpringBootTest
class SmartLiveAiApplicationTests {

    @Autowired
    private OpenAiEmbeddingModel embeddingModel;

    @Autowired
    @Qualifier("shopVectorStore")
    private VectorStore shopVectorStore;

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private VoucherClient voucherClient;

    @Autowired
    @Qualifier("couponVectorStore")
    private VectorStore couponVectorStore;
    @Test
    public void testVectorStore(){
        Resource resource = new FileSystemResource("D:/智评生活/heima-ai/中二知识笔记.pdf");
        // 1.创建PDF的读取器
        PagePdfDocumentReader reader = new PagePdfDocumentReader(
                resource, // 文件源
                PdfDocumentReaderConfig.builder()
                        .withPageExtractedTextFormatter(ExtractedTextFormatter.defaults())
                        .withPagesPerDocument(1) // 每1页PDF作为一个Document
                        .build()
        );
        // 2.读取PDF文档，拆分为Document
        List<Document> documents = reader.read();
        // 3.写入向量库
        vectorStore.add(documents);
        // 4.搜索
        SearchRequest request = SearchRequest.builder()
                .query("论语中教育的目的是什么")
                .topK(1)
                .similarityThreshold(0.6)
                .filterExpression("file_name == '中二知识笔记.pdf'")
                .build();
        List<Document> docs = vectorStore.similaritySearch(request);
        if (docs == null) {
            System.out.println("没有搜索到任何内容");
            return;
        }
        for (Document doc : docs) {
            System.out.println(doc.getId());
            System.out.println(doc.getScore());
            System.out.println(doc.getText());
        }
    }

    @Test
    void contextLoads() {
        // 1.测试数据
        // 1.1.用来查询的文本，国际冲突
        String query = "global conflicts";

        // 1.2.用来做比较的文本
        String[] texts = new String[]{
                "哈马斯称加沙下阶段停火谈判仍在进行 以方尚未做出承诺",
                "土耳其、芬兰、瑞典与北约代表将继续就瑞典“入约”问题进行谈判",
                "日本航空基地水井中检测出有机氟化物超标",
                "国家游泳中心（水立方）：恢复游泳、嬉水乐园等水上项目运营",
                "我国首次在空间站开展舱外辐射生物学暴露实验",
        };
        // 2.向量化
        // 2.1.先将查询文本向量化
        float[] queryVector = embeddingModel.embed(query);

        // 2.2.再将比较文本向量化，放到一个数组
        List<float[]> textVectors = embeddingModel.embed(Arrays.asList(texts));

        // 3.比较欧氏距离
        // 3.1.把查询文本自己与自己比较，肯定是相似度最高的
        System.out.println(VectorDistanceUtils.euclideanDistance(queryVector, queryVector));
        // 3.2.把查询文本与其它文本比较
        for (float[] textVector : textVectors) {
            System.out.println(VectorDistanceUtils.euclideanDistance(queryVector, textVector));
        }
        System.out.println("------------------");

        // 4.比较余弦距离
        // 4.1.把查询文本自己与自己比较，肯定是相似度最高的
        System.out.println(VectorDistanceUtils.cosineDistance(queryVector, queryVector));
        // 4.2.把查询文本与其它文本比较
        for (float[] textVector : textVectors) {
            System.out.println(VectorDistanceUtils.cosineDistance(queryVector, textVector));
        }
    }
    @Test
    public void testEs() {
        try {
            // 测试向量库连接和基本操作
            System.out.println("VectorStore 类型: " + vectorStore.getClass().getName());
            System.out.println("VectorStore 初始化成功！");
        } catch (Exception e) {
            System.err.println("VectorStore 初始化失败: " + e.getMessage());
        }
    }

    @Autowired
    private ShopClient shopClient;
    @Test
    public void testM() {
        // 确保集合存在
        try {
//            List<Document> documents = List.of(
//                    new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
//                    new Document("The World is Big and Salvation Lurks Around the Corner"),
//                    new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));
//
//            // 添加文档会触发集合创建
//            vectorStore.add(documents);

//
//            //添加店铺数据
//            List<ShopVO> shopList = shopClient.searchShopsByCategory(new ShopQuery());
//            System.out.printf("搜索的数据为"+shopList);
//             shopList = shopList.subList(10, 14);
//            //把shopList转换为 DocumentList
//             List<Document> documents = shopList.stream().map(shop -> new Document(shop.toString())).toList();
//            shopVectorStore.add(documents);



            //添加优惠券数据
            List<VoucherVO> voucherVOList = voucherClient.listVoucher();
            System.out.printf("搜索的数据为"+voucherVOList);
            //把shopList转换为 DocumentList
            List<Document> documents = voucherVOList.stream().map(voucher -> new Document(voucher.toString())).toList();
            couponVectorStore.add(documents);

            List<Document> results = this.couponVectorStore.similaritySearch(
                    SearchRequest.builder().query("50代金券").topK(3).build());
            results.forEach(r -> System.out.println(r.getText()+r.getScore()+r.getMedia()));
        } catch (Exception e) {
            System.err.println("Milvus 操作失败: " + e.getMessage());
            // 可能需要检查 Milvus 服务状态或重新配置
        }


            //查询向量库
//            List<Document> results = this.vectorStore.similaritySearch(
//                    SearchRequest.builder().query("Spring").topK(2).build());
//            results.forEach(r -> System.out.println(r.getText()+r.getScore()+r.getMedia()));

            //查询店铺数据
//            List<Document> results = this.shopVectorStore.similaritySearch(
//                    SearchRequest.builder().query("老北京").topK(3).build());
//            results.forEach(r -> System.out.println(r.getText()+r.getScore()+r.getMedia()));
//        } catch (Exception e) {
//            System.err.println("Milvus 操作失败: " + e.getMessage());
//            // 可能需要检查 Milvus 服务状态或重新配置
//        }
    }


}
