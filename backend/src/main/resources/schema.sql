-- 运输明细表
CREATE TABLE IF NOT EXISTS transport_detail (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    detail_date DATE NOT NULL,
    type VARCHAR(10) NOT NULL,
    origin VARCHAR(50),
    destination VARCHAR(50),
    quantity INT DEFAULT 1,
    unit VARCHAR(10) DEFAULT '车',
    unit_price DECIMAL(10,2),
    freight DECIMAL(10,2),
    driver_name VARCHAR(50),
    remark VARCHAR(100),
    license_plate VARCHAR(20),
    cost_unit_price DECIMAL(10,2),
    cost DECIMAL(10,2),
    gross_profit DECIMAL(10,2),
    remark2 VARCHAR(100),
    counterparty VARCHAR(50),
    amount DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 司机表
CREATE TABLE IF NOT EXISTS driver (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    address VARCHAR(200),
    status TINYINT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 车牌表
CREATE TABLE IF NOT EXISTS license_plate (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plate_number VARCHAR(20) NOT NULL,
    driver_name VARCHAR(50),
    status TINYINT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 站点/路线表
CREATE TABLE IF NOT EXISTS station (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    origin VARCHAR(50),
    destination VARCHAR(50),
    route_name VARCHAR(100),
    status TINYINT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 收付款记录表
CREATE TABLE IF NOT EXISTS payment_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    detail_id BIGINT,
    payment_date DATE,
    payment_type VARCHAR(20),
    amount DECIMAL(10,2),
    driver_name VARCHAR(50),
    license_plate VARCHAR(20),
    summary VARCHAR(100),
    category VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
