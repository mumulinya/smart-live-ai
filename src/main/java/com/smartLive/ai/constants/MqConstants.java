package com.smartLive.ai.constants;

public class MqConstants {
    // 订单交换机名称
    public static final String  ORDER_EXCHANGE_NAME = "order.direct";
    public static final String  ORDER_SECKILL_QUEUE = "order.seckill.queue";
    public static final String  ORDER_SECKILL_ROUTING = "order.seckill.voucher";
    public static final String  ORDER_BUY_QUEUE = "order.buy.queue";
    public static final String  ORDER_BUY_ROUTING = "order.buy.voucher";

    //博客交换机
    public static final String  BLOG_EXCHANGE_NAME = "blog.direct";
    public static final String  BLOG_FEED_QUEUE = "blog.feed.queue";
    public static final String  BLOG_FEED_ROUTING = "blog.feed.user";
    public static final String  BLOG_COMMENT_QUEUE = "blog.comment.queue";
    public static final String  BLOG_COMMENT_ROUTING = "blog.comment.add";
    //店铺交换机
    public static final String  SHOP_EXCHANGE_NAME = "shop.direct";
    public static final String  SHOP_COMMENT_QUEUE = "shop.comment.queue";
    public static final String  SHOP_COMMENT_ROUTING = "shop.comment.add";
    public static final String  SHOP_FOLLOW_QUEUE = "shop.follow.queue";
    public static final String  SHOP_FOLLOW_ROUTING = "shop.follow.add";
    //用户交换机
    public static final String  USER_EXCHANGE_NAME = "user.direct";
    public static final String  USER_FOLLOW_QUEUE = "user.follow.queue";
    public static final String  USER_FOLLOW_ROUTING = "user.follow.add";

    //ai交换机
    public static final String AI_EXCHANGE_NAME = "ai.direct";
    public static final String AI_COMMENT_QUEUE = "ai.comment.queue";
    public static final String AI_COMMENT_ROUTING = "ai.comment.create";

    // ==================== Milvus 交换机 ====================
    public static final String MILVUS_EXCHANGE = "milvus.sync.exchange";

    // ==================== Milvus 队列名称（按操作类型划分） ====================
    /** 单条插入队列（所有类型共用） */
    public static final String MILVUS_INSERT_QUEUE = "milvus.sync.insert.queue";
    /** 批量插入队列（所有类型共用） */
    public static final String MILVUS_BATCH_INSERT_QUEUE = "milvus.sync.batch.insert.queue";
    /** 删除队列（所有类型共用） */
    public static final String MILVUS_DELETE_QUEUE = "milvus.sync.delete.queue";

    // ==================== Milvus 路由键（按"类型+操作"划分） ====================
    // 单条插入路由键
    public static final String MILVUS_ROUTING_VOUCHER_INSERT = "milvus.voucher.insert";
    public static final String MILVUS_ROUTING_USER_INSERT = "milvus.user.insert";
    public static final String MILVUS_ROUTING_SHOP_INSERT = "milvus.shop.insert";
    public static final String MILVUS_ROUTING_BLOG_INSERT = "milvus.blog.insert";

    // 批量插入路由键
    public static final String MILVUS_ROUTING_VOUCHER_BATCH_INSERT = "milvus.voucher.batch.insert";
    public static final String MILVUS_ROUTING_USER_BATCH_INSERT = "milvus.user.batch.insert";
    public static final String MILVUS_ROUTING_SHOP_BATCH_INSERT = "milvus.shop.batch.insert";
    public static final String MILVUS_ROUTING_BLOG_BATCH_INSERT = "milvus.blog.batch.insert";

    // 删除路由键
    public static final String MILVUS_ROUTING_VOUCHER_DELETE = "milvus.voucher.delete";
    public static final String MILVUS_ROUTING_USER_DELETE = "milvus.user.delete";
    public static final String MILVUS_ROUTING_SHOP_DELETE = "milvus.shop.delete";
    public static final String MILVUS_ROUTING_BLOG_DELETE = "milvus.blog.delete";
}
