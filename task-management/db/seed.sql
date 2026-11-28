USE task_db;
INSERT INTO m_category (category_name)
VALUES ('新商品 A：開発プロジェクト'), ('既存商品 B：改良プロジェクト')
ON DUPLICATE KEY UPDATE category_id = category_id;

INSERT INTO m_status (status_code, status_name)
VALUES ('00', '未着手'), ('50', '着手'), ('99', '完了')
ON DUPLICATE KEY UPDATE status_code = status_code;
