-- Deletes EVERY row in every table, accounts included. Cannot be undone.
-- Back up first, and run the whole file in one session.

SELECT DATABASE(), @@hostname;

SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE `ai_conversation`;
TRUNCATE TABLE `ai_message`;
TRUNCATE TABLE `branch`;
TRUNCATE TABLE `branch_ingredient`;
TRUNCATE TABLE `branch_product`;
TRUNCATE TABLE `campaign`;
TRUNCATE TABLE `campaign_image`;
TRUNCATE TABLE `campaign_product`;
TRUNCATE TABLE `complaint`;
TRUNCATE TABLE `complaint_evident`;
TRUNCATE TABLE `complaint_item`;
TRUNCATE TABLE `complaint_result`;
TRUNCATE TABLE `ingredient`;
TRUNCATE TABLE `local_credential`;
TRUNCATE TABLE `oauth_credential`;
TRUNCATE TABLE `order_item`;
TRUNCATE TABLE `order_item_option`;
TRUNCATE TABLE `order_voucher`;
TRUNCATE TABLE `orders`;
TRUNCATE TABLE `otp`;
TRUNCATE TABLE `payment`;
TRUNCATE TABLE `product`;
TRUNCATE TABLE `product_image`;
TRUNCATE TABLE `product_ingredient`;
TRUNCATE TABLE `product_option`;
TRUNCATE TABLE `product_option_item`;
TRUNCATE TABLE `product_size`;
TRUNCATE TABLE `product_tag`;
TRUNCATE TABLE `refresh_token`;
TRUNCATE TABLE `reset_password`;
TRUNCATE TABLE `review`;
TRUNCATE TABLE `staff_branch`;
TRUNCATE TABLE `tag`;
TRUNCATE TABLE `upload`;
TRUNCATE TABLE `user`;
TRUNCATE TABLE `user_address`;
TRUNCATE TABLE `user_avatar`;
TRUNCATE TABLE `user_order_voucher`;

SET FOREIGN_KEY_CHECKS = 1;
