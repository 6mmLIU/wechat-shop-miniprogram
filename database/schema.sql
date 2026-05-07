create database if not exists wechat_shop default character set utf8mb4 collate utf8mb4_unicode_ci;
use wechat_shop;
set names utf8mb4;

drop table if exists admin_log;
drop table if exists user_coupon;
drop table if exists coupon;
drop table if exists favorite;
drop table if exists review;
drop table if exists order_item;
drop table if exists orders;
drop table if exists address;
drop table if exists cart;
drop table if exists product_sku;
drop table if exists product_image;
drop table if exists product;
drop table if exists category;
drop table if exists banner;
drop table if exists `user`;

create table `user` (
  id bigint primary key auto_increment,
  open_id varchar(64) not null unique,
  nickname varchar(50),
  avatar_url varchar(255),
  phone varchar(20),
  role tinyint default 0 comment '0普通用户 1管理员',
  status tinyint default 1 comment '0禁用 1正常',
  created_at datetime default current_timestamp,
  updated_at datetime default current_timestamp on update current_timestamp
) engine=InnoDB default charset=utf8mb4;

create table banner (
  id bigint primary key auto_increment,
  title varchar(100) not null,
  image_url varchar(255) not null,
  link_type varchar(30) default 'product',
  link_id bigint,
  sort_order int default 0,
  status tinyint default 1,
  created_at datetime default current_timestamp,
  updated_at datetime default current_timestamp on update current_timestamp,
  index idx_banner_status_sort(status, sort_order)
) engine=InnoDB default charset=utf8mb4;

create table category (
  id bigint primary key auto_increment,
  name varchar(50) not null,
  parent_id bigint default 0,
  sort_order int default 0,
  icon varchar(255),
  created_at datetime default current_timestamp,
  index idx_category_parent(parent_id, sort_order)
) engine=InnoDB default charset=utf8mb4;

create table product (
  id bigint primary key auto_increment,
  category_id bigint not null,
  name varchar(200) not null,
  price decimal(10,2) not null,
  original_price decimal(10,2),
  stock int not null default 0,
  sales int default 0,
  main_image varchar(255),
  description text,
  status tinyint default 1,
  is_recommend tinyint default 0,
  created_at datetime default current_timestamp,
  updated_at datetime default current_timestamp on update current_timestamp,
  constraint fk_product_category foreign key (category_id) references category(id),
  index idx_product_category_status(category_id, status),
  index idx_product_status_recommend(status, is_recommend),
  index idx_product_name(name)
) engine=InnoDB default charset=utf8mb4;

create table product_image (
  id bigint primary key auto_increment,
  product_id bigint not null,
  image_url varchar(255) not null,
  sort_order int default 0,
  constraint fk_product_image_product foreign key (product_id) references product(id) on delete cascade,
  index idx_product_image_product(product_id, sort_order)
) engine=InnoDB default charset=utf8mb4;

create table product_sku (
  id bigint primary key auto_increment,
  product_id bigint not null,
  spec_name varchar(50) not null,
  spec_value varchar(80) not null,
  price decimal(10,2),
  stock int not null default 0,
  image_url varchar(255),
  constraint fk_product_sku_product foreign key (product_id) references product(id) on delete cascade,
  index idx_product_sku_product(product_id)
) engine=InnoDB default charset=utf8mb4;

create table cart (
  id bigint primary key auto_increment,
  user_id bigint not null,
  product_id bigint not null,
  sku_id bigint not null default 0,
  quantity int not null default 1,
  checked tinyint default 1,
  created_at datetime default current_timestamp,
  updated_at datetime default current_timestamp on update current_timestamp,
  constraint fk_cart_user foreign key (user_id) references `user`(id),
  constraint fk_cart_product foreign key (product_id) references product(id),
  unique key uk_cart_user_product_sku(user_id, product_id, sku_id)
) engine=InnoDB default charset=utf8mb4;

create table address (
  id bigint primary key auto_increment,
  user_id bigint not null,
  receiver_name varchar(50) not null,
  receiver_phone varchar(20) not null,
  province varchar(30),
  city varchar(30),
  district varchar(30),
  detail_address varchar(200) not null,
  is_default tinyint default 0,
  created_at datetime default current_timestamp,
  updated_at datetime default current_timestamp on update current_timestamp,
  constraint fk_address_user foreign key (user_id) references `user`(id),
  index idx_address_user_default(user_id, is_default)
) engine=InnoDB default charset=utf8mb4;

create table orders (
  id bigint primary key auto_increment,
  order_no varchar(32) unique not null,
  user_id bigint not null,
  total_amount decimal(10,2) not null,
  discount_amount decimal(10,2) default 0,
  freight_amount decimal(10,2) default 0,
  pay_amount decimal(10,2) not null,
  status tinyint not null comment '0待付款 1待发货 2待收货 3已完成 4已取消 5已退款',
  receiver_name varchar(50),
  receiver_phone varchar(20),
  receiver_address varchar(300),
  coupon_id bigint,
  user_coupon_id bigint,
  tracking_number varchar(50),
  logistics_company varchar(50),
  logistics_trace varchar(1000),
  pay_time datetime,
  ship_time datetime,
  receive_time datetime,
  cancel_time datetime,
  remark varchar(200),
  created_at datetime default current_timestamp,
  updated_at datetime default current_timestamp on update current_timestamp,
  constraint fk_orders_user foreign key (user_id) references `user`(id),
  index idx_orders_user_status(user_id, status),
  index idx_orders_status_created(status, created_at)
) engine=InnoDB default charset=utf8mb4;

create table order_item (
  id bigint primary key auto_increment,
  order_id bigint not null,
  product_id bigint not null,
  sku_id bigint default 0,
  product_name varchar(200) not null,
  product_image varchar(255),
  spec_name varchar(50),
  spec_value varchar(80),
  product_price decimal(10,2) not null,
  quantity int not null,
  subtotal decimal(10,2) not null,
  is_reviewed tinyint default 0,
  constraint fk_order_item_order foreign key (order_id) references orders(id) on delete cascade,
  index idx_order_item_product(product_id),
  index idx_order_item_order(order_id)
) engine=InnoDB default charset=utf8mb4;

create table review (
  id bigint primary key auto_increment,
  user_id bigint not null,
  product_id bigint not null,
  order_item_id bigint not null unique,
  rating tinyint not null,
  content varchar(500),
  images varchar(1000),
  created_at datetime default current_timestamp,
  constraint fk_review_user foreign key (user_id) references `user`(id),
  constraint fk_review_order_item foreign key (order_item_id) references order_item(id),
  index idx_review_product_created(product_id, created_at)
) engine=InnoDB default charset=utf8mb4;

create table favorite (
  id bigint primary key auto_increment,
  user_id bigint not null,
  product_id bigint not null,
  created_at datetime default current_timestamp,
  constraint fk_favorite_user foreign key (user_id) references `user`(id),
  constraint fk_favorite_product foreign key (product_id) references product(id),
  unique key uk_favorite_user_product(user_id, product_id)
) engine=InnoDB default charset=utf8mb4;

create table coupon (
  id bigint primary key auto_increment,
  name varchar(100) not null,
  type tinyint not null comment '1满减券 2折扣券',
  value decimal(10,2) not null,
  min_amount decimal(10,2) default 0,
  total_count int not null,
  remain_count int not null,
  per_limit int default 1,
  start_time datetime not null,
  end_time datetime not null,
  status tinyint default 1,
  created_at datetime default current_timestamp,
  index idx_coupon_status_time(status, start_time, end_time)
) engine=InnoDB default charset=utf8mb4;

create table user_coupon (
  id bigint primary key auto_increment,
  user_id bigint not null,
  coupon_id bigint not null,
  status tinyint default 0 comment '0未使用 1已使用 2已过期',
  order_id bigint,
  used_time datetime,
  created_at datetime default current_timestamp,
  constraint fk_user_coupon_user foreign key (user_id) references `user`(id),
  constraint fk_user_coupon_coupon foreign key (coupon_id) references coupon(id),
  index idx_user_coupon_user_status(user_id, status)
) engine=InnoDB default charset=utf8mb4;

create table admin_log (
  id bigint primary key auto_increment,
  admin_id bigint not null,
  action varchar(50) not null,
  target_type varchar(30),
  target_id bigint,
  detail varchar(500),
  ip varchar(50),
  created_at datetime default current_timestamp,
  index idx_admin_log_admin_created(admin_id, created_at)
) engine=InnoDB default charset=utf8mb4;
