-- 续约去重唯一索引
-- 同一房间、同一承租人、同一租期起始日期、同一来源类型只能存在一条未删除记录
-- 通过包含 is_deleted 兼容逻辑删除

ALTER TABLE lease_agreement
ADD UNIQUE INDEX uniq_room_idcard_start_source_del (room_id, identification_number, lease_start_date, source_type, is_deleted);

-- 注意事项：
-- 1. 该索引会防止并发场景下重复插入同周期续约记录
-- 2. 若需要允许同一用户在不同时间段重新续约（例如：之前的续约被取消后），需要调整业务逻辑
-- 3. 建议在业务低峰期执行此索引创建，避免锁表影响线上服务
