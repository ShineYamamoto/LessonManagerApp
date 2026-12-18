/* 目標レベルマスタ */
INSERT INTO goal_levels (
	id
  , level_code
  , display_order
  , enabled
) VALUES
	(1, 'N1', 1, TRUE)
  , (2, 'N2', 2, TRUE)
  , (3, 'N3', 3, TRUE)
  , (4, 'N4', 4, TRUE)
  , (5, 'N5', 5, TRUE)
 ;

/* ユーザーマスタ */
INSERT INTO users (
    e164_phone_number
  , user_name
  , password
  , goal_level_id
  , role
  , lesson_minutes
  , display_time_zone
) VALUES
    ('+817012345678', '先生', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 1, 'ROLE_ADMIN', 60, 'Asia/Tokyo')
  , ('+817000000001', '张三', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 1, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000002', '李四', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 2, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000003', '王五', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 3, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000004', '赵六', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 1, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000005', '刘伟', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 5, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000006', '陈静', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 1, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+8613800000000', '杨洋', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 2, 'ROLE_GENERAL', 60, 'Asia/Shanghai')
  , ('+817000000007', '黄丽', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 1, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000008', '周杰', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 3, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000009', '吴敏', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 2, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000010', '徐婷', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 5, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000011', '孙磊', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 5, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000012', '马超', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 5, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000013', '朱琳', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 2, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000014', '胡芳', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 2, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000015', '郭强', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 4, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000016', '何丽', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 3, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000017', '林峰', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 2, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000018', '高飞', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 5, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000019', '罗娜', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 4, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000020', '郑洁', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 1, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000021', '梁雪', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 4, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000022', '谢明', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 3, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000023', '宋佳', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 2, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000024', '唐宁', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 2, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000025', '许晨', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 3, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000026', '韩梅', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 2, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000027', '曹阳', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 3, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000028', '邓宇', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 4, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000029', '彭涛', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 5, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000030', '曾燕', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 4, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000031', '萧雨', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 3, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000032', '田甜', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 3, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000033', '董浩', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 2, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000034', '袁媛', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 1, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000035', '潘悦', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 5, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000036', '于洋', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 1, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000037', '蒋欣', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 3, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000038', '蔡文', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 5, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000039', '余倩', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 2, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000040', '杜娟', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 4, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000041', '叶青', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 4, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000042', '程晨', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 4, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000043', '苏敏', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 3, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000044', '魏佳', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 5, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000045', '吕晓', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 3, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000046', '丁宁', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 3, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000047', '沈悦', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 4, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000048', '任杰', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 3, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
  , ('+817000000049', '方婷', '$2a$10$q6ySu8gBO3huPa7WkcObyul4eCaQMPknaE3NnIewBU8blOYIMa/9C', 4, 'ROLE_GENERAL', 60, 'Asia/Tokyo')
;

/* 中国時間を使用するテストユーザー */
UPDATE users
SET display_time_zone = 'Asia/Shanghai'
WHERE e164_phone_number = '+8613800000000';

/* ユーザー1の予約 */
/* 電話番号でユーザーを特定し、自動採番されたIDを参照する */
INSERT INTO reservations (
    user_id
  , starts_at
  , ends_at
  , status
  , created_by
  , updated_by
)
SELECT
    u.user_id
  , r.starts_at
  , r.ends_at
  , 'CONFIRMED'
  , u.user_id
  , u.user_id
FROM (
    VALUES
      ('+817000000012', TIMESTAMP '2027-01-01 17:00:00', TIMESTAMP '2027-01-01 18:00:00')
    , ('+8613800000000', TIMESTAMP '2027-01-01 18:30:00', TIMESTAMP '2027-01-01 19:30:00')
    , ('+817000000028', TIMESTAMP '2027-01-02 09:00:00', TIMESTAMP '2027-01-02 10:00:00')
    , ('+817000000032', TIMESTAMP '2027-01-02 15:00:00', TIMESTAMP '2027-01-02 16:00:00')
    , ('+817000000003', TIMESTAMP '2027-01-02 17:00:00', TIMESTAMP '2027-01-02 18:00:00')
    , ('+817000000028', TIMESTAMP '2027-01-05 11:00:00', TIMESTAMP '2027-01-05 12:00:00')
    , ('+817000000028', TIMESTAMP '2027-01-05 15:30:00', TIMESTAMP '2027-01-05 16:30:00')
    , ('+817000000028', TIMESTAMP '2027-01-06 15:00:00', TIMESTAMP '2027-01-06 16:00:00')
    , ('+817000000033', TIMESTAMP '2027-01-06 18:00:00', TIMESTAMP '2027-01-06 19:00:00')
    , ('+817000000042', TIMESTAMP '2027-01-07 10:30:00', TIMESTAMP '2027-01-07 11:30:00')
) AS r (phone, starts_at, ends_at)
INNER JOIN users u ON u.e164_phone_number = r.phone
;
/* 受付可能時間の確認用データ */
INSERT INTO lesson_openings (
	starts_at
  , ends_at
) VALUES
    ('2027-01-01 9:00:00', '2027-01-01 13:00:00')
  , ('2027-01-01 17:00:00', '2027-01-01 20:00:00')
  , ('2027-01-02 9:00:00', '2027-01-02 13:00:00')
  , ('2027-01-02 15:00:00', '2027-01-02 20:00:00')
  , ('2027-01-04 9:00:00', '2027-01-04 13:00:00')
  , ('2027-01-05 10:00:00', '2027-01-05 13:00:00')
  , ('2027-01-05 15:00:00', '2027-01-05 22:00:00')
  , ('2027-01-06 15:00:00', '2027-01-06 20:00:00')
  , ('2027-01-07 10:00:00', '2027-01-07 13:00:00')
;

/* 予約ロック用の初期データ */
INSERT INTO reservation_lock (lock_id)
VALUES (1)
;

/* 予約の時間帯設定 */
INSERT INTO reservation_settings (
	settings_id
  , selectable_start_time
  , selectable_end_time
) VALUES (
	1
  , '09:00:00'
  , '22:00:00'
)