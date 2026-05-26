CREATE TABLE mp_users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  openid VARCHAR(96) NOT NULL UNIQUE,
  nickname VARCHAR(80),
  avatar_url VARCHAR(500),
  first_login_at DATETIME NOT NULL,
  last_login_at DATETIME NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE admin_users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(120) NOT NULL,
  display_name VARCHAR(80) NOT NULL,
  enabled BIT NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE roles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(64) NOT NULL UNIQUE,
  name VARCHAR(80) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE permissions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(100) NOT NULL UNIQUE,
  name VARCHAR(100) NOT NULL,
  type VARCHAR(20) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE admin_user_roles (
  admin_user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (admin_user_id, role_id),
  CONSTRAINT fk_admin_user_roles_user FOREIGN KEY (admin_user_id) REFERENCES admin_users(id),
  CONSTRAINT fk_admin_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE role_permissions (
  role_id BIGINT NOT NULL,
  permission_id BIGINT NOT NULL,
  PRIMARY KEY (role_id, permission_id),
  CONSTRAINT fk_role_permissions_role FOREIGN KEY (role_id) REFERENCES roles(id),
  CONSTRAINT fk_role_permissions_permission FOREIGN KEY (permission_id) REFERENCES permissions(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE service_packages (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL,
  description VARCHAR(500) NOT NULL,
  display_price_cent INT NOT NULL,
  deposit_cent INT NOT NULL,
  duration_minutes INT NOT NULL,
  sort_order INT NOT NULL,
  enabled BIT NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE bookings (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  mp_user_id BIGINT NOT NULL,
  service_package_id BIGINT NOT NULL,
  owner_name VARCHAR(80) NOT NULL,
  phone VARCHAR(32) NOT NULL,
  pet_type VARCHAR(40) NOT NULL,
  booking_date DATE NOT NULL,
  time_slot VARCHAR(40) NOT NULL,
  note VARCHAR(500),
  internal_remark VARCHAR(500),
  status VARCHAR(32) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  CONSTRAINT fk_bookings_mp_user FOREIGN KEY (mp_user_id) REFERENCES mp_users(id),
  CONSTRAINT fk_bookings_service_package FOREIGN KEY (service_package_id) REFERENCES service_packages(id),
  INDEX idx_bookings_date_status (booking_date, status),
  INDEX idx_bookings_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE payment_orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  booking_id BIGINT NOT NULL,
  out_trade_no VARCHAR(64) NOT NULL UNIQUE,
  transaction_id VARCHAR(80),
  amount_cent INT NOT NULL,
  status VARCHAR(32) NOT NULL,
  prepay_id VARCHAR(128),
  paid_at DATETIME,
  callback_at DATETIME,
  raw_notify TEXT,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  CONSTRAINT fk_payment_orders_booking FOREIGN KEY (booking_id) REFERENCES bookings(id),
  INDEX idx_payment_orders_booking (booking_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE refund_orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  payment_order_id BIGINT NOT NULL,
  out_refund_no VARCHAR(64) NOT NULL UNIQUE,
  refund_id VARCHAR(80),
  refund_amount_cent INT NOT NULL,
  reason VARCHAR(200) NOT NULL,
  status VARCHAR(32) NOT NULL,
  callback_at DATETIME,
  raw_notify TEXT,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  CONSTRAINT fk_refund_orders_payment FOREIGN KEY (payment_order_id) REFERENCES payment_orders(id),
  INDEX idx_refund_orders_payment (payment_order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE login_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL,
  ip VARCHAR(64),
  user_agent VARCHAR(500),
  success BIT NOT NULL,
  message VARCHAR(200),
  created_at DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO roles (code, name, created_at, updated_at)
VALUES ('SUPER_ADMIN', '超级管理员', NOW(), NOW()),
       ('STORE_MANAGER', '店长', NOW(), NOW()),
       ('STAFF', '员工', NOW(), NOW());

INSERT INTO permissions (code, name, type, created_at, updated_at)
VALUES ('booking:view', '查看预约', 'BUTTON', NOW(), NOW()),
       ('booking:update', '处理预约', 'BUTTON', NOW(), NOW()),
       ('booking:refund', '发起退款', 'BUTTON', NOW(), NOW()),
       ('package:manage', '管理套餐', 'MENU', NOW(), NOW()),
       ('user:manage', '管理账号', 'MENU', NOW(), NOW()),
       ('role:manage', '管理角色', 'MENU', NOW(), NOW());

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p WHERE r.code = 'SUPER_ADMIN';

INSERT INTO service_packages (name, description, display_price_cent, deposit_cent, duration_minutes, sort_order, enabled, created_at, updated_at)
VALUES ('基础净洗', '温和沐浴、吹干梳理、耳道清洁、指甲修剪。', 8800, 3000, 60, 10, 1, NOW(), NOW()),
       ('造型美容', '犬种造型或日常清爽剪，包含毛结评估和分区修剪。', 16800, 5000, 90, 20, 1, NOW(), NOW()),
       ('皮毛养护', '敏感肌低刺激清洁、深层护毛、掉毛季护理建议。', 12800, 4000, 75, 30, 1, NOW(), NOW());
