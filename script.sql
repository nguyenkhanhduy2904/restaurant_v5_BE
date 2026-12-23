create table branch
(
    id         char(36)                            not null
        primary key,
    name       varchar(255)                        null,
    address    varchar(255)                        not null,
    longitude  decimal(10, 7)                      not null,
    latitude   decimal(10, 7)                      not null,
    created_at timestamp default CURRENT_TIMESTAMP not null,
    status     varchar(50)                         null
);

create table campaign
(
    id          char(36)     not null
        primary key,
    name        varchar(255) not null,
    start_at    timestamp    not null,
    end_at      timestamp    not null,
    created_at  timestamp    not null,
    description mediumtext   null,
    status      varchar(255) not null
);

create table campaign_image
(
    id            char(36)     not null
        primary key,
    url           varchar(255) not null,
    display_order int          not null,
    created_at    timestamp    not null,
    campaign_id   char(36)     not null,
    constraint campaign_image_ibfk_1
        foreign key (campaign_id) references campaign (id)
);

create index campaign_id
    on campaign_image (campaign_id);

create table ingredient
(
    id          char(36)     not null
        primary key,
    name        varchar(255) not null,
    description varchar(255) null,
    unit        varchar(50)  not null,
    created_at  timestamp    not null,
    status      varchar(50)  null
);

create table branch_ingredient
(
    id            char(36)    not null
        primary key,
    ingredient_id char(36)    not null,
    branch_id     char(36)    not null,
    quantity      decimal     not null,
    updated_at    timestamp   not null,
    status        varchar(50) null,
    constraint branch_ingredient_ibfk_1
        foreign key (ingredient_id) references ingredient (id),
    constraint branch_ingredient_ibfk_2
        foreign key (branch_id) references branch (id)
);

create index branch_id
    on branch_ingredient (branch_id);

create index ingredient_id
    on branch_ingredient (ingredient_id);

create table order_voucher
(
    id            char(36)                            not null
        primary key,
    name          varchar(255)                        not null,
    voucher_type  varchar(50)                         not null,
    code          varchar(255)                        null,
    created_at    timestamp default CURRENT_TIMESTAMP not null,
    start_at      timestamp                           not null,
    end_at        timestamp                           not null,
    max_claim     int unsigned                        not null,
    current_claim int unsigned                        not null,
    max_discount  decimal(12)                         null,
    status        varchar(50)                         not null,
    rules         json                                null,
    params        json                                null,
    description   text                                null,
    target        varchar(50)                         not null,
    constraint code
        unique (code)
);

create table product
(
    id          char(36)                            not null
        primary key,
    name        varchar(255)                        not null,
    unit_price  decimal(12)                         not null,
    description varchar(255)                        null,
    status      varchar(50)                         not null,
    created_at  timestamp default CURRENT_TIMESTAMP not null
);

create table branch_product
(
    id         char(36)                          not null
        primary key,
    product_id char(36)                          not null,
    branch_id  char(36)                          not null,
    status     varchar(50) default 'UNAVAILABLE' not null,
    constraint uq_branch_product_product_branch
        unique (product_id, branch_id),
    constraint branch_product_ibfk_1
        foreign key (branch_id) references branch (id),
    constraint branch_product_ibfk_2
        foreign key (product_id) references product (id)
);

create index fk_branch_product_branch
    on branch_product (branch_id);

create table campaign_product
(
    id                char(36)       not null
        primary key,
    campaign_id       char(36)       not null,
    product_id        char(36)       not null,
    price_reduct_type varchar(50)    not null,
    reduce_value      decimal(12, 2) not null,
    constraint campaign_product_ibfk_1
        foreign key (campaign_id) references campaign (id),
    constraint campaign_product_ibfk_2
        foreign key (product_id) references product (id)
);

create index campaign_id
    on campaign_product (campaign_id);

create index product_id
    on campaign_product (product_id);

create table product_image
(
    id            char(36)                            not null
        primary key,
    object_key    varchar(255)                        not null,
    display_order int unsigned                        not null,
    created_at    timestamp default CURRENT_TIMESTAMP not null,
    product_id    char(36)                            not null,
    constraint product_image_ibfk_1
        foreign key (product_id) references product (id)
);

create index product_id
    on product_image (product_id);

create table product_option
(
    id         char(36)    not null
        primary key,
    product_id char(36)    null,
    name       varchar(50) not null,
    is_require tinyint(1)  not null,
    constraint product_option_product_id_fk
        foreign key (product_id) references product (id)
);

create table product_option_item
(
    id        char(36)    not null
        primary key,
    name      varchar(50) not null,
    option_id char(36)    null,
    constraint product_option_item_product_option_id_fk
        foreign key (option_id) references product_option (id)
);

create table product_size
(
    id             char(36)    not null
        primary key,
    size_name      varchar(50) not null,
    addition_price decimal(12) not null,
    product_id     varchar(36) not null,
    constraint product_size_product_id_fk
        foreign key (product_id) references product (id)
);

create table product_ingredient
(
    id              char(36) not null
        primary key,
    ingredient_id   char(36) not null,
    product_size_id char(36) not null,
    quantity        decimal  not null,
    constraint product_ingredient_ibfk_1
        foreign key (ingredient_id) references ingredient (id),
    constraint product_ingredient_ibfk_2
        foreign key (product_size_id) references product_size (id)
);

create index ingredient_id
    on product_ingredient (ingredient_id);

create table tag
(
    id         char(36)                            not null
        primary key,
    name       varchar(50)                         not null,
    status     varchar(50)                         not null,
    created_at timestamp default CURRENT_TIMESTAMP not null
);

create table product_tag
(
    product_id char(36) not null,
    tag_id     char(36) not null,
    primary key (product_id, tag_id),
    constraint product_tag_ibfk_1
        foreign key (product_id) references product (id),
    constraint product_tag_ibfk_2
        foreign key (tag_id) references tag (id)
);

create index tag_id
    on product_tag (tag_id);

create table user
(
    id           char(36)                            not null
        primary key,
    display_name varchar(255)                        not null,
    role         varchar(50)                         not null,
    status       varchar(50)                         not null,
    created_at   timestamp default CURRENT_TIMESTAMP not null,
    phone        varchar(20)                         null,
    gender       varchar(50)                         null
);

create table ai_conversation
(
    id         char(36)     not null
        primary key,
    user_id    char(36)     not null,
    title      varchar(255) not null,
    created_at timestamp    not null,
    status     varchar(50)  not null,
    constraint ai_conversation_ibfk_1
        foreign key (user_id) references user (id)
);

create index user_id
    on ai_conversation (user_id);

create table ai_message
(
    id              char(36)     not null
        primary key,
    conversation_id char(36)     not null,
    sender_role     varchar(50)  not null,
    content         mediumtext   not null,
    intent          varchar(255) null,
    created_at      timestamp    not null,
    constraint ai_message_ibfk_1
        foreign key (conversation_id) references ai_conversation (id)
);

create index conversation_id
    on ai_message (conversation_id);

create table local_credential
(
    email           varchar(255)                         not null
        primary key,
    password_hashed varchar(255)                         not null,
    user_id         char(36)                             not null,
    created_at      timestamp  default CURRENT_TIMESTAMP not null,
    is_verify       tinyint(1) default 0                 not null,
    constraint email
        unique (email),
    constraint uk_local_credential_user
        unique (user_id),
    constraint local_credential_ibfk_1
        foreign key (user_id) references user (id)
);

create index user_id
    on local_credential (user_id);

create table oauth_credential
(
    provider         varchar(50)                         not null,
    provider_user_id varchar(255)                        not null,
    created_at       timestamp default CURRENT_TIMESTAMP not null,
    user_id          char(36)                            not null,
    primary key (provider, provider_user_id),
    constraint oauth_credential_ibfk_1
        foreign key (user_id) references user (id)
);

create index user_id
    on oauth_credential (user_id);

create table otp
(
    user_id    char(36)    not null,
    otp        varchar(50) not null,
    purpose    varchar(50) not null,
    expired_at timestamp   not null,
    id         char(36)    not null
        primary key,
    consumed   tinyint(1)  not null,
    constraint otp_user_id_fk
        foreign key (user_id) references user (id)
);

create table refresh_token
(
    id         char(36)                            not null
        primary key,
    user_id    char(36)                            not null,
    token_hash varchar(255)                        not null,
    expires_at timestamp                           not null,
    revoked_at timestamp                           null,
    created_at timestamp default CURRENT_TIMESTAMP not null,
    constraint token_hash
        unique (token_hash),
    constraint refresh_token_ibfk_1
        foreign key (user_id) references user (id)
            on delete cascade
);

create index fk_refresh_token_user
    on refresh_token (user_id);

create index idx_refresh_token_expires_at
    on refresh_token (expires_at);

create table reset_password
(
    id         char(36)                            not null
        primary key,
    code       varchar(8)                          not null,
    created_at timestamp default CURRENT_TIMESTAMP not null,
    expired_at timestamp                           not null,
    status     varchar(50)                         not null,
    email      varchar(255)                        not null,
    constraint reset_password_ibfk_1
        foreign key (email) references local_credential (email)
);

create index email
    on reset_password (email);

create table staff_branch
(
    id        char(36)    not null
        primary key,
    staff_id  char(36)    not null,
    branch_id char(36)    not null,
    status    varchar(50) not null,
    constraint staff_branch_pk_2
        unique (staff_id, branch_id),
    constraint staff_branch_branch_id_fk
        foreign key (branch_id) references branch (id),
    constraint staff_branch_user_id_fk
        foreign key (staff_id) references user (id)
);

create table upload
(
    id           char(36)                            not null
        primary key,
    object_key   varchar(512)                        not null,
    content_type varchar(50)                         not null,
    filesize     bigint                              not null,
    status       varchar(50)                         not null,
    expires_at   timestamp                           not null,
    user_id      char(36)                            not null,
    created_at   timestamp default CURRENT_TIMESTAMP not null,
    constraint object_key
        unique (object_key),
    constraint upload_user_id_fk
        foreign key (user_id) references user (id)
);

create table user_address
(
    id        char(36)       not null
        primary key,
    name      varchar(255)   not null,
    address   varchar(255)   null,
    longitude decimal(10, 7) not null,
    latitude  decimal(10, 7) not null,
    user_id   char(36)       not null,
    is_main   tinyint(1)     not null,
    constraint user_address_ibfk_1
        foreign key (user_id) references user (id)
);

create index user_id
    on user_address (user_id);

create table user_avatar
(
    id         char(36)                            not null
        primary key,
    url        varchar(255)                        not null,
    updated_at timestamp default CURRENT_TIMESTAMP not null,
    constraint user_avatar_ibfk_1
        foreign key (id) references user (id)
);

create table user_order_voucher
(
    id         char(36)                            not null
        primary key,
    voucher_id char(36)                            not null,
    user_id    char(36)                            not null,
    status     varchar(50)                         not null,
    claimed_at timestamp default CURRENT_TIMESTAMP not null,
    constraint voucher_id
        unique (voucher_id, user_id),
    constraint user_order_voucher_ibfk_1
        foreign key (voucher_id) references order_voucher (id),
    constraint user_order_voucher_ibfk_2
        foreign key (user_id) references user (id)
);

create table orders
(
    id                       char(36)                            not null
        primary key,
    price_before_discount    decimal(12)                         not null,
    total_item               int                                 not null,
    status                   varchar(50)                         not null,
    address                  varchar(255)                        null,
    longitude                decimal(10, 7)                      not null,
    latitude                 decimal(10, 7)                      not null,
    created_at               timestamp default CURRENT_TIMESTAMP not null,
    contact_phone            varchar(20)                         not null,
    contact_name             varchar(50)                         not null,
    user_id                  char(36)                            not null,
    branch_id                char(36)                            not null,
    delivery_fee             decimal(12)                         not null,
    delivery_distance        decimal(10, 2)                      not null,
    order_discounted         decimal(12)                         not null,
    delivery_discount        decimal(12)                         not null,
    user_order_voucher_id    char(36)                            null,
    user_delivery_voucher_id char(36)                            null,
    final_price              decimal(12)                         not null,
    constraint orders_ibfk_1
        foreign key (user_id) references user (id),
    constraint orders_ibfk_2
        foreign key (branch_id) references branch (id),
    constraint orders_ibfk_3
        foreign key (user_order_voucher_id) references user_order_voucher (id),
    constraint orders_user_order_voucher_id_fk
        foreign key (user_delivery_voucher_id) references user_order_voucher (id)
);

create table complaint
(
    id                    char(36)    not null
        primary key,
    order_id              char(36)    not null,
    complaint_description text        null,
    user_id               char(36)    not null,
    status                varchar(50) not null,
    created_at            timestamp   not null,
    updated_at            timestamp   null,
    constraint complaint_pk_2
        unique (order_id),
    constraint complaint_orders_id_fk
        foreign key (order_id) references orders (id),
    constraint complaint_user_id_fk
        foreign key (user_id) references user (id)
);

create table complaint_evident
(
    id           char(36) not null
        primary key,
    complaint_id char(36) not null,
    object_key   text     not null,
    constraint complaint_evident_complaint_id_fk
        foreign key (complaint_id) references complaint (id)
);

create table complaint_result
(
    id           char(36)    not null
        primary key,
    complaint_id char(36)    not null,
    note         text        null,
    solution     varchar(50) not null,
    amount       decimal     null,
    created_at   timestamp   not null,
    issued_by    char(36)    not null,
    constraint uq_complaint_result_complaint_id
        unique (complaint_id),
    constraint complaint_result_complaint_id_fk
        foreign key (complaint_id) references complaint (id),
    constraint complaint_result_user_id_fk
        foreign key (issued_by) references user (id)
);

create table order_item
(
    id                  char(36)     not null
        primary key,
    name                varchar(255) not null,
    quantity            int          not null,
    subtotal            decimal(12)  not null,
    discounted          decimal(12)  not null,
    unit_price          decimal(12)  not null,
    order_id            char(36)     not null,
    product_id          char(36)     not null,
    note                varchar(255) null,
    size                varchar(50)  not null,
    size_addition_price decimal(12)  not null,
    size_id             char(36)     null,
    constraint order_item_ibfk_1
        foreign key (order_id) references orders (id),
    constraint order_item_ibfk_2
        foreign key (product_id) references product (id)
);

create table complaint_item
(
    id            char(36) not null
        primary key,
    order_item_id char(36) not null,
    complaint_id  char(36) not null,
    constraint complaint_item_complaint_id_fk
        foreign key (complaint_id) references complaint (id),
    constraint complaint_item_order_item_id_fk
        foreign key (order_item_id) references order_item (id)
);

create index order_id
    on order_item (order_id);

create index product_id
    on order_item (product_id);

create table order_item_option
(
    option_name   varchar(50) not null,
    order_item_id char(36)    not null,
    primary key (order_item_id, option_name),
    constraint order_item_option_order_item_id_fk
        foreign key (order_item_id) references order_item (id)
);

create index branch_id
    on orders (branch_id);

create index user_delivery_voucher_id
    on orders (user_delivery_voucher_id);

create index user_id
    on orders (user_id);

create index user_order_voucher_id
    on orders (user_order_voucher_id);

create table payment
(
    id              char(36)                            not null
        primary key,
    payment_method  varchar(50)                         not null,
    payment_status  varchar(50)                         not null,
    order_id        char(36)                            not null,
    amount          decimal(12)                         not null,
    created_at      timestamp default CURRENT_TIMESTAMP not null,
    updated_at      timestamp default CURRENT_TIMESTAMP null,
    transaction_ref varchar(255)                        null,
    refund_status   varchar(50)                         null,
    constraint uk_payment_order
        unique (order_id),
    constraint fk_payment_order
        foreign key (order_id) references orders (id)
);

create table review
(
    id            char(36)                            not null
        primary key,
    user_id       char(36)                            not null,
    order_item_id char(36)                            not null,
    rating        int unsigned                        not null,
    comment       varchar(255)                        null,
    created_at    timestamp default CURRENT_TIMESTAMP not null,
    updated_at    timestamp default CURRENT_TIMESTAMP not null,
    constraint review_ibfk_1
        foreign key (user_id) references user (id),
    constraint review_ibfk_2
        foreign key (order_item_id) references order_item (id)
);

create index order_item_id
    on review (order_item_id);

create index user_id
    on review (user_id);

create index user_id
    on user_order_voucher (user_id);


