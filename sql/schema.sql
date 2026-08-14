-- 智能电力市场预测管理系统 数据库DDL
-- MySQL 8.0+

CREATE DATABASE IF NOT EXISTS power_market DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE power_market;

-- 系统用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(200) NOT NULL,
    real_name VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    role VARCHAR(20) DEFAULT 'USER' COMMENT 'ADMIN/USER',
    status INT DEFAULT 1 COMMENT '0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 电力负荷数据表
DROP TABLE IF EXISTS power_load_data;
CREATE TABLE power_load_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    record_time DATETIME NOT NULL,
    load_value DECIMAL(12,2) COMMENT '负荷值(MW)',
    temperature DECIMAL(6,2) COMMENT '温度(℃)',
    humidity DECIMAL(6,2) COMMENT '湿度(%)',
    wind_speed DECIMAL(6,2) COMMENT '风速(m/s)',
    day_of_week INT COMMENT '星期几(1-7)',
    is_holiday INT DEFAULT 0 COMMENT '是否节假日',
    region VARCHAR(50) COMMENT '区域',
    data_source VARCHAR(50) COMMENT '数据来源',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_record_time (record_time),
    INDEX idx_region (region)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电力负荷数据表';

-- 电价数据表
DROP TABLE IF EXISTS electricity_price;
CREATE TABLE electricity_price (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    price_time DATETIME NOT NULL,
    price DECIMAL(10,2) COMMENT '电价(元/MWh)',
    demand_value DECIMAL(12,2) COMMENT '需求量(MW)',
    supply_value DECIMAL(12,2) COMMENT '供应量(MW)',
    market_type VARCHAR(20) COMMENT 'DAY_AHEAD/REAL_TIME',
    region VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_price_time (price_time),
    INDEX idx_region (region)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电价数据表';

-- 预测结果表
DROP TABLE IF EXISTS prediction_result;
CREATE TABLE prediction_result (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    model_type VARCHAR(30) COMMENT 'RANDOM_FOREST/LSTM/CNN',
    prediction_type VARCHAR(20) COMMENT 'LOAD/PRICE/DEMAND',
    prediction_time DATETIME,
    target_time DATETIME,
    predicted_value DECIMAL(12,2),
    actual_value DECIMAL(12,2),
    error_rate DECIMAL(8,4) COMMENT '误差率(%)',
    mae DECIMAL(12,2) COMMENT '平均绝对误差',
    rmse DECIMAL(12,2) COMMENT '均方根误差',
    region VARCHAR(50),
    status INT DEFAULT 0 COMMENT '0-待验证 1-已验证',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_model_type (model_type),
    INDEX idx_prediction_time (prediction_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预测结果表';

-- 异常记录表
DROP TABLE IF EXISTS anomaly_record;
CREATE TABLE anomaly_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    anomaly_type VARCHAR(30) COMMENT 'LOAD_SPIKE/PRICE_SURGE/DEMAND_DROP',
    anomaly_time DATETIME,
    anomaly_value DECIMAL(12,2),
    normal_range DECIMAL(12,2),
    deviation DECIMAL(12,2),
    severity VARCHAR(20) COMMENT 'LOW/MEDIUM/HIGH/CRITICAL',
    region VARCHAR(50),
    description TEXT,
    is_handled INT DEFAULT 0 COMMENT '0-未处理 1-已处理',
    handled_by VARCHAR(50),
    handled_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_severity (severity),
    INDEX idx_is_handled (is_handled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='异常记录表';

-- 市场概览表
DROP TABLE IF EXISTS market_overview;
CREATE TABLE market_overview (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    statistic_date DATETIME,
    total_load DECIMAL(12,2) COMMENT '总负荷(MW)',
    avg_price DECIMAL(10,2) COMMENT '平均电价',
    peak_load DECIMAL(12,2) COMMENT '峰值负荷',
    valley_load DECIMAL(12,2) COMMENT '谷值负荷',
    total_trade DECIMAL(14,2) COMMENT '总交易量(MWh)',
    renewable_ratio DECIMAL(6,2) COMMENT '新能源占比(%)',
    region VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_statistic_date (statistic_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='市场概览表';

-- 初始管理员账号 (密码: admin123)
INSERT INTO sys_user (username, password, real_name, email, role, status) VALUES
('admin', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm1z0gM.VpYGnEIyqXu2', '系统管理员', 'admin@power.com', 'ADMIN', 1),
('user1', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm1z0gM.VpYGnEIyqXu2', '张三', 'user1@power.com', 'USER', 1);
