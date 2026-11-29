package com.jxufe.nzy.lease.common.constant;

public class RedisConstant {
    // 管理员登录前缀
    public static final String ADMIN_LOGIN_PREFIX = "admin:login:";

    // 管理员登录验证码TTL
    public static final Integer ADMIN_LOGIN_CAPTCHA_TTL_SEC = 60;

    // 客户端登录前缀
    public static final String APP_LOGIN_PREFIX = "app:login:";

    // 客户端刷新验证码时间间隔
    public static final Integer APP_LOGIN_CODE_RESEND_TIME_SEC = 60;

    // 客户端登录验证码 TTL
    public static final Integer APP_LOGIN_CODE_TTL_SEC = 60 * 10;

    // APP_ROOM 前缀
    public static final String APP_ROOM_PREFIX = "app:room:";

    // ADMIN_ROOM 前缀
    public static final String ADMIN_ROOM_PREFIX = "admin:room:";

    // 报修上下文的过期时间毫秒数
    public static final long REPAIR_CONTEXT_TTL_MILLIS = 10L * 60 * 1000;

    // （报修）上下文前缀
    public static final String APP_REPAIR_CONTEXT_KEY_PREFIX = "app:repair:ai:context:";

    // （报修）图片前缀
    public static final String APP_REPAIR_IMAGES_KEY_PREFIX = "app:repair:ai:images:";

    // （报修）类别前缀
    public static final String APP_REPAIR_AI_CATEGORIES_KEY = "app:repair:ai:categories";

    // -------------------- RepairCategory 缓存（JSON） --------------------
    /**
     * APP 端：启用的报修类别树缓存 key（JSON）。
     */
    public static final String APP_REPAIR_CATEGORY_TREE_KEY = "app:repair:category:tree";

    /**
     * 管理端：启用的报修类别树缓存 key（JSON）。
     */
    public static final String ADMIN_REPAIR_CATEGORY_TREE_KEY = "admin:repair:category:tree";

    /**
     * 管理端：报修类别管理树缓存 key（JSON，包含禁用项）。
     */
    public static final String ADMIN_REPAIR_CATEGORY_MANAGE_TREE_KEY = "admin:repair:category:tree:all";

}
