drop table if exists system_org;
create table system_org
(
    id               bigint unsigned auto_increment comment '主键ID'
        primary key,
    parent_id        bigint        default 0                 not null comment '父组织ID',
    org_code         bigint                                not null comment '编码',
    org_name         varchar(50) default ''                not null comment '名称',
    org_name_english varchar(50) default ''                not null comment '名称英文',
    org_abbreviation varchar(30) default ''                not null comment '简称',
    org_letter_code  varchar(30) default ''                not null comment '简称英文',
    sort_order       int         default 0                 not null comment '显示顺序',
    is_deleted       tinyint     default 0                 not null comment '是否删除',
    create_time      datetime    default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time      datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    index idx_system_org_parent_id (parent_id)
) comment '组织表';

drop table if exists system_user;
create table system_user
(
    id                      bigint unsigned auto_increment comment '主键ID'
        primary key,
    org_id                  bigint                                 default null comment '组织ID',
    username                varchar(50)                            not null comment '用户名',
    email                   varchar(100)                           default null comment '邮箱',
    mobile                  varchar(20)                            default null comment '手机号',
    gender                  varchar(10)                            default 'U' not null comment '用户性别 M=男, F=女, O=其他, U=未知',
    avatar                  varchar(255)                           default '' comment '头像',
    password                varchar(255)                           not null comment '密码',
    salt                    varchar(64)                            not null comment '密码盐值',
    is_internal             tinyint                                default 0 not null comment '是否系统内置用户',
    is_disabled             tinyint                                default 0 not null comment '是否禁用',
    last_password_update_time datetime                             default null comment '密码最后更新时间',
    is_deleted              tinyint                                default 0 not null comment '是否删除',
    create_time             datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time             datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint uk_system_user_username unique (username),
    index idx_system_user_org_id (org_id),
    index idx_system_user_email (email),
    index idx_system_user_mobile (mobile)
) comment '用户表';

drop table if exists system_role;
create table system_role
(
    id          bigint unsigned auto_increment comment '主键ID'
        primary key,
    role_code   varchar(50)                            not null comment '角色编码',
    role_name   varchar(50)                            not null comment '角色名称',
    data_scope  varchar(20)  default 'SELF'            not null comment '数据范围',
    remark      varchar(255) default ''                not null comment '备注',
    sort_order  int          default 0                 not null comment '显示顺序',
    is_deleted  tinyint      default 0                 not null comment '是否删除',
    create_time datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint uk_system_role_code unique (role_code)
) comment '角色表';

drop table if exists system_permission;
create table system_permission
(
    id              bigint unsigned auto_increment comment '主键ID'
        primary key,
    permission_code varchar(100)                       not null comment '权限标识',
    permission_name varchar(50)                        not null comment '权限名称',
    permission_type varchar(10)  default 'I'           not null comment '类型 M=菜单, B=按钮, I=接口',
    menu_id         bigint                             default null comment '关联菜单ID',
    http_method     varchar(10)                        default null comment 'HTTP方法',
    api_path        varchar(255)                       default null comment '接口路径',
    sort_order      int          default 0             not null comment '显示顺序',
    is_deleted      tinyint      default 0             not null comment '是否删除',
    create_time     datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time     datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint uk_system_permission_code unique (permission_code),
    index idx_system_permission_menu_id (menu_id)
) comment '权限表';

drop table if exists system_menu;
create table system_menu
(
    id          bigint unsigned auto_increment comment '主键ID'
        primary key,
    parent_id   bigint                             default 0   not null comment '父菜单ID',
    menu_name   varchar(50)                        not null comment '菜单名称',
    path        varchar(200)   default ''          not null comment '路由地址',
    is_visible  tinyint        default 1           not null comment '是否显示：1显示 0隐藏',
    is_frame    tinyint        default 1           not null comment '是否外链：1否 0是',
    is_cache    tinyint        default 1           not null comment '是否缓存：1缓存 0不缓存',
    remark      varchar(255)   default ''          not null comment '备注',
    sort_order  int            default 0           not null comment '显示顺序',
    is_deleted  tinyint        default 0           not null comment '是否删除',
    create_time datetime       default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time datetime       default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    index idx_system_menu_parent_id (parent_id)
) comment '菜单表';

drop table if exists system_user_role;
create table system_user_role
(
    id          bigint unsigned auto_increment comment '主键ID'
        primary key,
    user_id     bigint                             not null comment '用户ID',
    role_id     bigint                             not null comment '角色ID',
    create_time datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    constraint uk_system_user_role unique (user_id, role_id),
    index idx_system_user_role_role_id (role_id)
) comment '用户角色关联表';

drop table if exists system_role_menu;
create table system_role_menu
(
    id          bigint unsigned auto_increment comment '主键ID'
        primary key,
    role_id     bigint                             not null comment '角色ID',
    menu_id     bigint                             not null comment '菜单ID',
    create_time datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    constraint uk_system_role_menu unique (role_id, menu_id),
    index idx_system_role_menu_menu_id (menu_id)
) comment '角色菜单关联表';

drop table if exists system_role_permission;
create table system_role_permission
(
    id            bigint unsigned auto_increment comment '主键ID'
        primary key,
    role_id       bigint                             not null comment '角色ID',
    permission_id bigint                             not null comment '权限ID',
    create_time   datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    constraint uk_system_role_permission unique (role_id, permission_id),
    index idx_system_role_permission_permission_id (permission_id)
) comment '角色权限关联表';

drop table if exists file_info;
create table file_info
(
    id              bigint                                  not null comment '主键ID'
        primary key,
    file_name       varchar(255)                            not null comment '文件名称',
    file_size       bigint        default 0                 not null comment '文件大小（字节）',
    bucket_name     varchar(100)  default ''                not null comment '文件存储桶',
    file_path       varchar(500)  default ''                not null comment '文件存储路径',
    file_type       varchar(50)   default ''                not null comment '文件类型, 后缀',
    file_upload_type varchar(50)  default ''                not null comment '存储类型',
    biz_source      varchar(50)   default ''                not null comment '业务来源',
    is_public_read  tinyint       default 0                 not null comment '是否公开读',
    batch_id        varchar(64)   default ''                not null comment '批次 Id',
    is_deleted      tinyint       default 0                 not null comment '是否删除',
    create_time     datetime      default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time     datetime      default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    index idx_file_info_batch_id (batch_id)
) comment '文件信息表';

drop table if exists chat_config;
create table chat_config
(
    id                             bigint                                  not null comment '主键ID'
        primary key,
    connect_rule                   int         default 1                     not null comment '聊天接入规则',
    auto_invitation                tinyint     default 1                     not null comment '自动邀请',
    auto_invitation_waiting_time   int         default 30                    not null comment '自动邀请等待时长(秒)',
    is_comfort                     tinyint     default 1                     not null comment '是否启用客服超时未回复安抚语',
    comfort_timeout_second         int         default 30                    not null comment '安抚语超时规则(秒)',
    is_comfort_multiple            tinyint     default 1                     not null comment '是否允许多次安抚',
    is_comfort_random              tinyint     default 1                     not null comment '是否随机发送安抚语',
    is_timeout_close_and_prompt    tinyint     default 1                     not null comment '是否会话超时关闭和提示',
    close_second                   int         default 180                   not null comment '访客无消息自动关闭时间(秒)',
    prompt_second                  int         default 10                    not null comment '关闭前提示时间(秒)',
    is_leave_close                 tinyint     default 1                     not null comment '是否访客离开页面超时关闭',
    leave_second                   int         default 60                    not null comment '访客离开页面自动关闭时间(秒)',
    is_deleted                     tinyint     default 0                     not null comment '是否删除',
    create_time                    datetime    default CURRENT_TIMESTAMP     not null comment '创建时间',
    update_time                    datetime    default CURRENT_TIMESTAMP     not null on update CURRENT_TIMESTAMP comment '更新时间'
) comment '聊天配置表';

drop table if exists chat_record;
create table chat_record
(
    id          bigint unsigned auto_increment comment '主键ID'
        primary key,
    username    varchar(50)  default ''          not null comment '用户名',
    mobile      varchar(20)  default ''          not null comment '手机号',
    email       varchar(100) default ''          not null comment '邮箱',
    content     varchar(5000)                    not null comment '留言内容',
    is_deleted  tinyint      default 0           not null comment '是否删除',
    create_time datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间'
) comment '留言记录表';

drop table if exists chat_room;
create table chat_room
(
    id                     bigint unsigned auto_increment comment '主键ID'
        primary key,
    visitor_token          varchar(512) default ''                not null comment '游客的 Token',
    ip                     varchar(64)  default ''                not null comment '游客的 IP',
    position               varchar(255) default ''                not null comment '游客的位置',
    connection_time        datetime     default null              comment '人工客服接入时间',
    customer_service_id    bigint       default null              comment '当前客服 ID',
    customer_service_name  varchar(50)  default ''                not null comment '当前客服名称',
    ai_chat                tinyint      default 0                 not null comment '是否是 AI 会话',
    ai_chat_id             bigint       default null              comment 'AI 会话 ID',
    visitor_leave_time     datetime     default null              comment '游客离开时间',
    end_time               datetime     default null              comment '结束时间',
    un_read_message_count  int          default 0                 not null comment '客服端未读消息数量',
    is_deleted             tinyint      default 0                 not null comment '是否删除',
    create_time            datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time            datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    index idx_chat_room_visitor_token (visitor_token)
) comment '聊天房间表';

drop table if exists message_record;
create table message_record
(
    id           bigint unsigned auto_increment comment '主键ID'
        primary key,
    room_id      bigint       default null              comment '房间 ID',
    user_id      varchar(64)  default ''                not null comment '用户 ID',
    user_type    int          default 1                 not null comment '用户类型',
    message_type int          default 1                 not null comment '消息类型',
    content      text                                   comment '消息内容',
    is_deleted   tinyint      default 0                 not null comment '是否删除',
    create_time  datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time  datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    index idx_message_record_room_id (room_id)
) comment '消息记录表';

drop table if exists system_role_org;
create table system_role_org
(
    id          bigint unsigned auto_increment comment '主键ID'
        primary key,
    role_id     bigint                             not null comment '角色ID',
    org_id      bigint                             not null comment '组织ID',
    create_time datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    constraint uk_system_role_org unique (role_id, org_id),
    index idx_system_role_org_org_id (org_id)
) comment '角色自定义数据范围组织关联表';

drop table if exists oauth2_registered_client;
create table oauth2_registered_client
(
    id                            varchar(100)                       not null comment '主键',
    client_id                     varchar(100)                       not null comment '客户端ID',
    client_id_issued_at           timestamp   default CURRENT_TIMESTAMP not null comment '客户端创建时间',
    client_secret                 varchar(200)                       default null comment '客户端密钥（已编码）',
    client_secret_expires_at      timestamp   default null           comment '客户端密钥过期时间',
    client_name                   varchar(200)                       not null comment '客户端名称',
    client_authentication_methods varchar(1000)                      not null comment '客户端认证方式',
    authorization_grant_types     varchar(1000)                      not null comment '授权模式',
    redirect_uris                 varchar(1000)                      default null comment '回调地址',
    post_logout_redirect_uris     varchar(1000)                      default null comment '登出回调地址',
    scopes                        varchar(1000)                      not null comment '授权范围',
    client_settings               varchar(2000)                      not null comment '客户端配置',
    token_settings                varchar(2000)                      not null comment 'Token 配置',
    primary key (id),
    constraint uk_oauth2_registered_client_client_id unique (client_id)
) comment 'OAuth2 客户端表';

drop table if exists oauth2_authorization;
create table oauth2_authorization
(
    id                            varchar(100) not null comment '主键',
    registered_client_id          varchar(100) not null comment '客户端主键',
    principal_name                varchar(200) not null comment '授权主体名称',
    authorization_grant_type      varchar(100) not null comment '授权模式',
    authorized_scopes             varchar(1000) default null comment '已授权范围',
    attributes                    blob          default null comment '授权属性',
    state                         varchar(500)  default null comment '状态',
    authorization_code_value      blob          default null comment '授权码',
    authorization_code_issued_at  timestamp     default null comment '授权码签发时间',
    authorization_code_expires_at timestamp     default null comment '授权码过期时间',
    authorization_code_metadata  blob          default null comment '授权码元数据',
    access_token_value            blob          default null comment '访问令牌',
    access_token_issued_at        timestamp     default null comment '访问令牌签发时间',
    access_token_expires_at       timestamp     default null comment '访问令牌过期时间',
    access_token_metadata         blob          default null comment '访问令牌元数据',
    access_token_type             varchar(100)  default null comment '访问令牌类型',
    access_token_scopes           varchar(1000) default null comment '访问令牌范围',
    oidc_id_token_value           blob          default null comment 'ID Token',
    oidc_id_token_issued_at       timestamp     default null comment 'ID Token 签发时间',
    oidc_id_token_expires_at      timestamp     default null comment 'ID Token 过期时间',
    oidc_id_token_metadata        blob          default null comment 'ID Token 元数据',
    refresh_token_value           blob          default null comment '刷新令牌',
    refresh_token_issued_at       timestamp     default null comment '刷新令牌签发时间',
    refresh_token_expires_at      timestamp     default null comment '刷新令牌过期时间',
    refresh_token_metadata        blob          default null comment '刷新令牌元数据',
    user_code_value               blob          default null comment '用户码',
    user_code_issued_at           timestamp     default null comment '用户码签发时间',
    user_code_expires_at          timestamp     default null comment '用户码过期时间',
    user_code_metadata            blob          default null comment '用户码元数据',
    device_code_value             blob          default null comment '设备码',
    device_code_issued_at         timestamp     default null comment '设备码签发时间',
    device_code_expires_at        timestamp     default null comment '设备码过期时间',
    device_code_metadata          blob          default null comment '设备码元数据',
    primary key (id),
    index idx_oauth2_authorization_principal_name (principal_name)
) comment 'OAuth2 授权记录表';

drop table if exists oauth2_authorization_consent;
create table oauth2_authorization_consent
(
    registered_client_id varchar(100)  not null comment '客户端主键',
    principal_name       varchar(200)  not null comment '授权主体名称',
    authorities          varchar(1000) not null comment '已授权权限',
    primary key (registered_client_id, principal_name)
) comment 'OAuth2 授权确认表';
