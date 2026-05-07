use wechat_shop;
set names utf8mb4;

insert into `user`(open_id, nickname, avatar_url, phone, role, status)
values
  ('mock_admin', '系统管理员', 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=160&h=160&fit=crop', '13800000000', 1, 1),
  ('mock_demo', '演示用户', 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=160&h=160&fit=crop', '13900000000', 0, 1);

insert into category(id, name, parent_id, sort_order, icon)
values
  (1, '数码电子', 0, 1, 'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?w=120&h=120&fit=crop'),
  (2, '服装鞋帽', 0, 2, 'https://images.unsplash.com/photo-1483985988355-763728e1935b?w=120&h=120&fit=crop'),
  (3, '居家生活', 0, 3, 'https://images.unsplash.com/photo-1513519245088-0e12902e5a38?w=120&h=120&fit=crop'),
  (4, '手机', 1, 1, null),
  (5, '笔记本电脑', 1, 2, null),
  (6, '运动鞋', 2, 1, null),
  (7, '收纳用品', 3, 1, null);

insert into product(id, category_id, name, price, original_price, stock, sales, main_image, description, status, is_recommend)
values
  (1, 4, 'Aurora X1 智能手机', 2999.00, 3499.00, 120, 432, 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=800&h=800&fit=crop', '高刷全面屏、5000mAh 电池、轻薄机身，适合日常学习和办公。', 1, 1),
  (2, 5, 'NexBook Air 14 轻薄本', 5299.00, 5999.00, 64, 188, 'https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=800&h=800&fit=crop', '14 英寸高色域屏，长续航，适合移动办公。', 1, 1),
  (3, 6, 'Stride Pro 缓震跑鞋', 399.00, 599.00, 220, 758, 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=800&h=800&fit=crop', '轻量鞋面与稳定缓震中底，适合日常慢跑。', 1, 1),
  (4, 7, '模块化桌面收纳盒', 89.00, 129.00, 300, 96, 'https://images.unsplash.com/photo-1518455027359-f3f8164ba6bd?w=800&h=800&fit=crop', '可叠放、可组合，保持桌面整洁。', 1, 0);

insert into product_image(product_id, image_url, sort_order)
values
  (1, 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=900&h=900&fit=crop', 1),
  (1, 'https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=900&h=900&fit=crop', 2),
  (2, 'https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=900&h=900&fit=crop', 1),
  (3, 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=900&h=900&fit=crop', 1),
  (4, 'https://images.unsplash.com/photo-1518455027359-f3f8164ba6bd?w=900&h=900&fit=crop', 1);

insert into product_sku(product_id, spec_name, spec_value, price, stock, image_url)
values
  (1, '颜色', '曜石黑 / 256G', 2999.00, 60, null),
  (1, '颜色', '云雾白 / 256G', 3099.00, 60, null),
  (3, '尺码', '42', 399.00, 80, null),
  (3, '尺码', '43', 399.00, 70, null);

insert into banner(title, image_url, link_type, link_id, sort_order, status)
values
  ('春季数码焕新', 'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?w=1200&h=520&fit=crop', 'category', 1, 1, 1),
  ('运动鞋限时优惠', 'https://images.unsplash.com/photo-1491553895911-0055eca6402d?w=1200&h=520&fit=crop', 'product', 3, 2, 1);

insert into coupon(name, type, value, min_amount, total_count, remain_count, per_limit, start_time, end_time, status)
values
  ('满 299 减 30', 1, 30.00, 299.00, 1000, 1000, 1, date_sub(now(), interval 1 day), date_add(now(), interval 60 day), 1),
  ('全场 95 折', 2, 0.95, 0.00, 500, 500, 1, date_sub(now(), interval 1 day), date_add(now(), interval 30 day), 1);
