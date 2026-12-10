-- ============================================================
-- 医院挂号系统 · 演示数据初始化脚本（PostgreSQL）
--
-- 用途：在全新/可重置的开发库中一次性建好 8 张业务表，
--       并写入可直接演示的科室、职称、医生、排班、号源、患者、挂号单、账号。
--
-- 用法（在 hospital-registration-back 目录下执行）：
--   psql -h 192.168.26.132 -p 5432 -U postgres -d hrb -f sql/init.sql
--
-- 警告：脚本会先 DROP 再重建这 8 张表，只允许在开发/演示环境执行！
--       embedding_table（AI 知识库向量表）不在本脚本范围内，不会被删除。
--
-- 内置账号（密码均为 6 位以上，登录后可在右上角“修改密码”里改）：
--   admin    / admin123    管理员
--   doctor1  / doctor123   医生（绑定 张伟）
--   patient1 / patient123  患者（绑定 张小明）
-- ============================================================

BEGIN;

-- ---------- 1. 清空旧表（按依赖顺序） ----------
DROP TABLE IF EXISTS sys_registration;
DROP TABLE IF EXISTS sys_slot;
DROP TABLE IF EXISTS sys_schedule;
DROP TABLE IF EXISTS sys_patient;
DROP TABLE IF EXISTS sys_doctor;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_title;
DROP TABLE IF EXISTS sys_dept;

DROP SEQUENCE IF EXISTS sys_dept_id_seq;
DROP SEQUENCE IF EXISTS sys_title_id_seq;
DROP SEQUENCE IF EXISTS sys_doctor_id_seq;
DROP SEQUENCE IF EXISTS sys_patient_id_seq;
DROP SEQUENCE IF EXISTS sys_schedule_id_seq;
DROP SEQUENCE IF EXISTS sys_slot_id_seq;
DROP SEQUENCE IF EXISTS sys_registration_id_seq;
DROP SEQUENCE IF EXISTS sys_user_id_seq;

-- ---------- 2. 建表 ----------
CREATE TABLE sys_dept (
    id          bigint NOT NULL,
    dept_name   varchar(50) NOT NULL,
    dept_code   varchar(30) NOT NULL,
    location    varchar(100),
    enabled     boolean DEFAULT true NOT NULL,
    sort_no     integer DEFAULT 999 NOT NULL,
    create_time timestamp DEFAULT now() NOT NULL,
    update_time timestamp DEFAULT now() NOT NULL,
    deleted     integer DEFAULT 0 NOT NULL
);
CREATE SEQUENCE sys_dept_id_seq START WITH 1 INCREMENT BY 1;
ALTER SEQUENCE sys_dept_id_seq OWNED BY sys_dept.id;
ALTER TABLE sys_dept ALTER COLUMN id SET DEFAULT nextval('sys_dept_id_seq');
ALTER TABLE sys_dept ADD CONSTRAINT sys_dept_pkey PRIMARY KEY (id);
CREATE UNIQUE INDEX uk_dept_code ON sys_dept (dept_code) WHERE deleted = 0;

CREATE TABLE sys_title (
    id          bigint NOT NULL,
    title_name  varchar(30) NOT NULL,
    title_level integer NOT NULL,
    reg_fee     numeric(10,2) DEFAULT 0 NOT NULL,
    create_time timestamp(6) DEFAULT now() NOT NULL,
    update_time timestamp(6) DEFAULT now() NOT NULL,
    deleted     integer DEFAULT 0 NOT NULL
);
CREATE SEQUENCE sys_title_id_seq START WITH 1 INCREMENT BY 1;
ALTER SEQUENCE sys_title_id_seq OWNED BY sys_title.id;
ALTER TABLE sys_title ALTER COLUMN id SET DEFAULT nextval('sys_title_id_seq');
ALTER TABLE sys_title ADD CONSTRAINT sys_title_pkey PRIMARY KEY (id);
CREATE UNIQUE INDEX uk_title_name ON sys_title (title_name) WHERE deleted = 0;

CREATE TABLE sys_doctor (
    id          bigint NOT NULL,
    user_id     bigint,
    dept_id     bigint NOT NULL,
    title_id    bigint NOT NULL,
    doctor_name varchar(30) NOT NULL,
    gender      varchar(4),
    specialty   varchar(200),
    intro       text,
    enabled     boolean DEFAULT true NOT NULL,
    create_time timestamp(6) DEFAULT now() NOT NULL,
    update_time timestamp(6) DEFAULT now() NOT NULL,
    deleted     integer DEFAULT 0 NOT NULL
);
CREATE SEQUENCE sys_doctor_id_seq START WITH 1 INCREMENT BY 1;
ALTER SEQUENCE sys_doctor_id_seq OWNED BY sys_doctor.id;
ALTER TABLE sys_doctor ALTER COLUMN id SET DEFAULT nextval('sys_doctor_id_seq');
ALTER TABLE sys_doctor ADD CONSTRAINT sys_doctor_pkey PRIMARY KEY (id);
CREATE INDEX idx_doctor_dept ON sys_doctor (dept_id) WHERE deleted = 0;

CREATE TABLE sys_patient (
    id          bigint NOT NULL,
    name        varchar(30) NOT NULL,
    id_card     varchar(18),
    phone       varchar(20),
    create_time timestamp DEFAULT now() NOT NULL,
    update_time timestamp DEFAULT now() NOT NULL
);
CREATE SEQUENCE sys_patient_id_seq START WITH 1 INCREMENT BY 1;
ALTER SEQUENCE sys_patient_id_seq OWNED BY sys_patient.id;
ALTER TABLE sys_patient ALTER COLUMN id SET DEFAULT nextval('sys_patient_id_seq');
ALTER TABLE sys_patient ADD CONSTRAINT sys_patient_pkey PRIMARY KEY (id);
CREATE UNIQUE INDEX uk_patient_id_card ON sys_patient (id_card) WHERE id_card IS NOT NULL;

CREATE TABLE sys_schedule (
    id          bigint NOT NULL,
    doctor_id   bigint NOT NULL,
    work_date   date NOT NULL,
    period      integer NOT NULL,
    total       integer NOT NULL,
    remain      integer NOT NULL,
    status      integer DEFAULT 1 NOT NULL,
    create_time timestamp DEFAULT now() NOT NULL,
    update_time timestamp DEFAULT now() NOT NULL,
    deleted     integer DEFAULT 0 NOT NULL
);
CREATE SEQUENCE sys_schedule_id_seq START WITH 1 INCREMENT BY 1;
ALTER SEQUENCE sys_schedule_id_seq OWNED BY sys_schedule.id;
ALTER TABLE sys_schedule ALTER COLUMN id SET DEFAULT nextval('sys_schedule_id_seq');
ALTER TABLE sys_schedule ADD CONSTRAINT sys_schedule_pkey PRIMARY KEY (id);
CREATE UNIQUE INDEX uk_schedule ON sys_schedule (doctor_id, work_date, period) WHERE deleted = 0;
CREATE INDEX idx_schedule_date ON sys_schedule (work_date) WHERE deleted = 0;

CREATE TABLE sys_slot (
    id          bigint NOT NULL,
    schedule_id bigint NOT NULL,
    seq_no      integer NOT NULL,
    status      integer DEFAULT 0 NOT NULL,
    lock_expire timestamp,
    create_time timestamp DEFAULT now() NOT NULL,
    update_time timestamp DEFAULT now() NOT NULL
);
CREATE SEQUENCE sys_slot_id_seq START WITH 1 INCREMENT BY 1;
ALTER SEQUENCE sys_slot_id_seq OWNED BY sys_slot.id;
ALTER TABLE sys_slot ALTER COLUMN id SET DEFAULT nextval('sys_slot_id_seq');
ALTER TABLE sys_slot ADD CONSTRAINT sys_slot_pkey PRIMARY KEY (id);
ALTER TABLE sys_slot ADD CONSTRAINT uk_slot UNIQUE (schedule_id, seq_no);
CREATE INDEX idx_slot_schedule ON sys_slot (schedule_id);

CREATE TABLE sys_registration (
    id          bigint NOT NULL,
    patient_id  bigint NOT NULL,
    schedule_id bigint NOT NULL,
    slot_id     bigint NOT NULL,
    doctor_id   bigint NOT NULL,
    dept_id     bigint NOT NULL,
    reg_fee     numeric(10,2) DEFAULT 0 NOT NULL,
    status      integer DEFAULT 0 NOT NULL,
    create_time timestamp DEFAULT now() NOT NULL,
    update_time timestamp DEFAULT now() NOT NULL
);
CREATE SEQUENCE sys_registration_id_seq START WITH 1 INCREMENT BY 1;
ALTER SEQUENCE sys_registration_id_seq OWNED BY sys_registration.id;
ALTER TABLE sys_registration ALTER COLUMN id SET DEFAULT nextval('sys_registration_id_seq');
ALTER TABLE sys_registration ADD CONSTRAINT sys_registration_pkey PRIMARY KEY (id);
-- 一个号源在同一时刻只能有一条“待确认/已挂号”的记录
CREATE UNIQUE INDEX uk_reg_slot ON sys_registration (slot_id) WHERE status IN (0, 1);
CREATE INDEX idx_reg_patient ON sys_registration (patient_id);
CREATE INDEX idx_reg_schedule ON sys_registration (schedule_id);

CREATE TABLE sys_user (
    id          bigint NOT NULL,
    username    varchar(50) NOT NULL,
    password    varchar(32) NOT NULL,
    real_name   varchar(50),
    role        varchar(20) NOT NULL,
    doctor_id   bigint,
    patient_id  bigint,
    enabled     boolean DEFAULT true NOT NULL,
    deleted     integer DEFAULT 0 NOT NULL,
    create_time timestamp DEFAULT now() NOT NULL,
    update_time timestamp DEFAULT now() NOT NULL,
    salt        varchar(32) NOT NULL
);
CREATE SEQUENCE sys_user_id_seq START WITH 1 INCREMENT BY 1;
ALTER SEQUENCE sys_user_id_seq OWNED BY sys_user.id;
ALTER TABLE sys_user ALTER COLUMN id SET DEFAULT nextval('sys_user_id_seq');
ALTER TABLE sys_user ADD CONSTRAINT sys_user_pkey PRIMARY KEY (id);
CREATE UNIQUE INDEX uk_user_username ON sys_user (username) WHERE deleted = 0;

-- ---------- 3. 基础数据 ----------
INSERT INTO sys_dept (id, dept_name, dept_code, location, enabled, sort_no) VALUES
(1, '内科门诊', 'NK001', '门诊楼2层', true, 1),
(2, '外科门诊', 'WK001', '门诊楼3层', true, 2),
(3, '儿科门诊', 'EK001', '门诊楼1层', true, 3);

INSERT INTO sys_title (id, title_name, title_level, reg_fee) VALUES
(1, '主任医师', 1, 50.00),
(2, '副主任医师', 2, 30.00),
(3, '主治医师', 3, 20.00),
(4, '住院医师', 4, 10.00);

INSERT INTO sys_doctor (id, dept_id, title_id, doctor_name, gender, specialty, intro, enabled) VALUES
(1, 1, 1, '张伟', '男', '高血压、冠心病', '内科主任医师，从医二十年', true),
(2, 1, 2, '李娜', '女', '糖尿病、甲状腺疾病', '内分泌方向副主任医师', true),
(3, 2, 1, '王强', '男', '普外科、微创手术', '外科主任医师', true),
(4, 2, 3, '刘敏', '女', '骨折复位、关节疾病', '骨科主治医师', true),
(5, 3, 3, '陈晨', '女', '小儿呼吸、发热', '儿科主治医师', true),
(6, 3, 4, '赵磊', '男', '小儿消化不良', '儿科住院医师', true);

INSERT INTO sys_patient (id, name, id_card, phone) VALUES
(1, '张小明', '110101199001010011', '13800000001'),
(2, '李小红', '110101199202020022', '13800000002');

-- 排班日期使用“明天/后天”，保证任何时候导入都还有可挂的号
INSERT INTO sys_schedule (id, doctor_id, work_date, period, total, remain, status) VALUES
(1, 1, CURRENT_DATE + 1, 1, 20, 19, 1),
(2, 2, CURRENT_DATE + 1, 2, 20, 20, 1),
(3, 3, CURRENT_DATE + 2, 1, 20, 19, 1),
(4, 4, CURRENT_DATE + 2, 2, 15, 15, 1),
(5, 5, CURRENT_DATE + 1, 1, 20, 20, 1),
(6, 6, CURRENT_DATE + 2, 1, 15, 15, 1);

-- 按排班号源总数批量生成 1..total 的号源
INSERT INTO sys_slot (schedule_id, seq_no, status)
SELECT s.id, g, 0
FROM (VALUES (1, 20), (2, 20), (3, 20), (4, 15), (5, 20), (6, 15)) AS s(id, total)
CROSS JOIN LATERAL generate_series(1, s.total) AS g;

-- 已挂出的两个号标记为“已挂号”（status=2）
UPDATE sys_slot SET status = 2 WHERE schedule_id = 1 AND seq_no = 1;
UPDATE sys_slot SET status = 2 WHERE schedule_id = 3 AND seq_no = 1;

INSERT INTO sys_registration (id, patient_id, schedule_id, slot_id, doctor_id, dept_id, reg_fee, status) VALUES
(1, 1, 1, (SELECT id FROM sys_slot WHERE schedule_id = 1 AND seq_no = 1), 1, 1, 50.00, 1),
(2, 2, 3, (SELECT id FROM sys_slot WHERE schedule_id = 3 AND seq_no = 1), 3, 2, 50.00, 1);

-- ---------- 4. 登录账号 ----------
-- 密码算法：md5(盐 + 明文)，例如 admin123 -> md5('0759bbebaa884b9d' + 'admin123')
INSERT INTO sys_user (id, username, password, salt, real_name, role, doctor_id, patient_id, enabled, deleted) VALUES
(1, 'admin',    'e6063e84a92a1ffd131c1ebaca8b2459', '0759bbebaa884b9d', '系统管理员', 'ADMIN',   NULL, NULL, true, 0),
(2, 'doctor1',  '41fd2eb1dcbe92d94a186fd218b1dae6', 'd0c70a5e1b3f42a9', '张伟',       'DOCTOR',  1,    NULL, true, 0),
(3, 'patient1', '92444ab532827c9a338e3553ee6c5526', 'a1b2c3d4e5f60718', '张小明',     'PATIENT', NULL, 1,    true, 0);

-- ---------- 5. 修正自增序列 ----------
SELECT setval('sys_dept_id_seq', 3, true);
SELECT setval('sys_title_id_seq', 4, true);
SELECT setval('sys_doctor_id_seq', 6, true);
SELECT setval('sys_patient_id_seq', 2, true);
SELECT setval('sys_schedule_id_seq', 6, true);
SELECT setval('sys_slot_id_seq', 110, true);
SELECT setval('sys_registration_id_seq', 2, true);
SELECT setval('sys_user_id_seq', 3, true);

COMMIT;
