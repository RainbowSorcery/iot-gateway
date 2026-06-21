create table if not exists sys_user (
    id bigint primary key auto_increment,
    username varchar(64) not null unique,
    password varchar(100) not null,
    nickname varchar(64) null,
    enabled tinyint not null default 1,
    created_at datetime not null default current_timestamp,
    updated_at datetime not null default current_timestamp on update current_timestamp
);

create table if not exists sys_role (
    id bigint primary key auto_increment,
    code varchar(64) not null unique,
    name varchar(64) not null,
    created_at datetime not null default current_timestamp,
    updated_at datetime not null default current_timestamp on update current_timestamp
);

create table if not exists sys_user_role (
    id bigint primary key auto_increment,
    user_id bigint not null,
    role_id bigint not null,
    unique key uk_user_role (user_id, role_id),
    constraint fk_user_role_user foreign key (user_id) references sys_user (id),
    constraint fk_user_role_role foreign key (role_id) references sys_role (id)
);

insert into sys_role (code, name)
values ('ADMIN', '管理员'), ('USER', '普通用户')
on duplicate key update name = values(name);

-- 默认密码：admin123
insert into sys_user (username, password, nickname, enabled)
values ('admin', '$2a$10$p13Q1jxtKmM5pVwIy/S5gOwPfQFq5PLZehFoYi3WcuFeGq8nQJFnC', '管理员', 1)
on duplicate key update nickname = values(nickname), enabled = values(enabled);

insert into sys_user_role (user_id, role_id)
select u.id, r.id
from sys_user u
inner join sys_role r on r.code = 'ADMIN'
where u.username = 'admin'
on duplicate key update user_id = values(user_id);



CREATE TABLE device_info (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',

                             device_id VARCHAR(64) NOT NULL UNIQUE COMMENT '设备编号，例如 LED-001',
                             device_name VARCHAR(128) NOT NULL COMMENT '设备名称，例如 入口LED屏',
                             device_type VARCHAR(32) NOT NULL COMMENT '设备类型：LED/RFID/SENSOR/GATE/CAMERA',
                             brand VARCHAR(64) COMMENT '设备品牌',
                             model VARCHAR(64) COMMENT '设备型号',
                             location VARCHAR(128) COMMENT '安装位置，例如 一号入口车道',
                             description VARCHAR(255) COMMENT '设备描述',

                             protocol_type VARCHAR(64) NOT NULL COMMENT '协议类型，例如 LED_SHENCHANG_V1',
                             transport_type VARCHAR(32) NOT NULL COMMENT '通信方式：TCP/SERIAL/HTTP/SDK',

                             host VARCHAR(64) COMMENT 'IP地址，TCP/HTTP设备使用',
                             port INT COMMENT '端口，TCP/HTTP设备使用',

                             serial_port VARCHAR(32) COMMENT '串口号，例如 COM3、/dev/ttyS1',
                             baud_rate INT COMMENT '波特率',
                             data_bits INT COMMENT '数据位',
                             stop_bits INT COMMENT '停止位',
                             parity VARCHAR(16) COMMENT '校验位：NONE/ODD/EVEN',

                             status VARCHAR(32) NOT NULL DEFAULT 'UNKNOWN' COMMENT '设备状态：ONLINE/OFFLINE/UNKNOWN/ERROR',
                             enabled TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：1启用，0禁用',

                             last_heartbeat_time DATETIME COMMENT '最后心跳时间',
                             last_online_time DATETIME COMMENT '最后上线时间',
                             last_offline_time DATETIME COMMENT '最后离线时间',
                             last_error_message VARCHAR(255) COMMENT '最后错误信息',

                             command_count BIGINT DEFAULT 0 COMMENT '累计指令数',
                             success_command_count BIGINT DEFAULT 0 COMMENT '成功指令数',
                             failed_command_count BIGINT DEFAULT 0 COMMENT '失败指令数',

                             create_time DATETIME NOT NULL COMMENT '创建时间',
                             update_time DATETIME NOT NULL COMMENT '更新时间',
                             deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除，1已删除'
) COMMENT='设备信息表';