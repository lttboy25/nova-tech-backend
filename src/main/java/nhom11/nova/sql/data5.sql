-- --------------------------------------------------------
-- Host:                         127.0.0.1
-- Server version:               8.0.46 - MySQL Community Server - GPL
-- Server OS:                    Win64
-- HeidiSQL Version:             12.14.0.7165
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

-- Dumping structure for table nova.audit_logs
CREATE TABLE IF NOT EXISTS `audit_logs` (
  `log_id` binary(16) NOT NULL,
  `action` enum('CREATE','DELETE','LOGIN','LOGOUT','UPDATE') DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `entity_name` varchar(255) DEFAULT NULL,
  `ip_address` varchar(255) DEFAULT NULL,
  `user_id` binary(16) DEFAULT NULL,
  PRIMARY KEY (`log_id`),
  KEY `FKjs4iimve3y0xssbtve5ysyef0` (`user_id`),
  CONSTRAINT `FKjs4iimve3y0xssbtve5ysyef0` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.audit_logs: ~0 rows (approximately)
INSERT INTO `audit_logs` (`log_id`, `action`, `created_at`, `description`, `entity_name`, `ip_address`, `user_id`) VALUES
	(_binary 0x026ec2d5b9cc4284b32c29821bb65b8b, 'CREATE', '2026-11-30 15:27:54.058779', 'createPayment executed', 'Payment', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x02b535b97c2c46d89808258bd2bffb4d, 'CREATE', '2026-11-30 15:29:42.316981', 'createPayment executed', 'Payment', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x05852b53285c4247bb4229b7bf96e975, 'CREATE', '2026-11-30 15:34:35.581668', 'createShipping executed', 'Shipping', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x07173efc002141769f27add25db5b7d6, 'UPDATE', '2026-11-30 14:06:09.800339', 'updateProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x0a8b1172c9d946d9a964e9b70affbeed, 'LOGIN', '2026-12-01 10:27:58.519243', 'User logged in', 'User', '14.186.181.42', _binary 0x9f268ae062f8474082397f547bcdaeb6),
	(_binary 0x0c37972e0f5a4c13a5bea459fc47843a, 'CREATE', '2026-11-30 20:05:31.555030', 'createShipping executed', 'Shipping', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x0fb08d9678534742b189d293957957df, 'CREATE', '2026-12-01 10:27:04.368374', 'createShipping executed', 'Shipping', '171.249.205.58', _binary 0x0dc4b6a24b1e4dbabdb9cba9e80990f2),
	(_binary 0x105631e3c6794b849660c7294d9bbcbe, 'UPDATE', '2026-11-30 15:11:34.175778', 'updateMyProfile executed', 'User', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x15068924296045009a917d9beccb53c6, 'UPDATE', '2026-11-30 20:05:31.573024', 'updateMyProfile executed', 'User', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x1868676c33754993b961b9b04904c1c3, 'UPDATE', '2026-11-30 15:11:51.370796', 'updateMyProfile executed', 'User', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x1a678ba6c88b4e43b54d71ae9b83d552, 'UPDATE', '2026-11-30 15:25:49.221167', 'updateQuantityForCart executed', 'Cart', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x2109b66e54ed4fe39eae846ec41da1a1, 'UPDATE', '2026-11-30 15:11:58.979195', 'updateMyProfile executed', 'User', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x24ac17529df0428694cc35409ffcaccb, 'UPDATE', '2026-12-01 10:20:45.071992', 'updateOrderStatus executed', 'Order', '116.100.243.3', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x2b6f073ea8df4579903ed2fb56f94303, 'LOGIN', '2026-12-01 10:56:27.742652', 'User logged in', 'User', '14.186.145.19', _binary 0x9f268ae062f8474082397f547bcdaeb6),
	(_binary 0x2e337df82afb401494932d62b59990f8, 'CREATE', '2026-12-01 10:27:04.137316', 'createOrderFromCart executed', 'Order', '14.186.195.14', _binary 0x0dc4b6a24b1e4dbabdb9cba9e80990f2),
	(_binary 0x2f7ada8ee6574a858bcc67f2a83dfdd0, 'UPDATE', '2026-11-30 14:05:48.853038', 'updateProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x3031f80228da45249fbc4f45c5bb7ec9, 'UPDATE', '2026-11-30 15:25:38.427238', 'updateQuantityForCart executed', 'Cart', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x333f4aea4849436a973cdc6de22aa1ec, 'UPDATE', '2026-11-30 15:13:30.457489', 'updateMyProfile executed', 'User', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x39702afa1712447baf697797c572255a, 'LOGIN', '2026-11-30 15:35:36.042442', 'User logged in', 'User', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x3d1af6c116a94e4ab8cfb944042ffec6, 'UPDATE', '2026-11-30 14:04:53.073636', 'updateProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x3ffd11bcaf5d4a68ab4d1ff620471810, 'CREATE', '2026-12-01 10:57:56.076680', 'createShipping executed', 'Shipping', '14.186.151.35', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x435503f014a04c1d904a7f06f911a55f, 'CREATE', '2026-11-30 20:05:31.515506', 'createOrderFromCart executed', 'Order', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x499de03a92cb45d88a1f96a1f1440264, 'LOGIN', '2026-11-30 21:23:50.420149', 'User logged in', 'User', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x4edd7ffa9a38497fa365d80593522e4d, 'CREATE', '2026-11-30 15:27:53.992677', 'createOrderFromCart executed', 'Order', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x549a20ba6cf0475da29bb82d2463d8b8, 'CREATE', '2026-12-01 10:57:56.178864', 'createPayment executed', 'Payment', '14.186.151.35', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x5a257f64ae81459b811699909242ebe1, 'DELETE', '2026-11-30 15:26:11.156078', 'deleteProductInCart executed', 'Cart', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x5f89591720bb491fa861d99630085d88, 'UPDATE', '2026-11-30 14:09:00.897994', 'updateProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x62ed1f81786d4292a74700c203353881, 'LOGIN', '2026-11-30 15:59:29.856093', 'User logged in', 'User', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x685503548fb44b67ba3f1067dbacac26, 'LOGIN', '2026-12-01 10:25:02.085784', 'User logged in', 'User', '14.186.145.19', _binary 0x0dc4b6a24b1e4dbabdb9cba9e80990f2),
	(_binary 0x6e2fc50340ca4faca45475d153ef3a04, 'UPDATE', '2026-11-30 14:05:22.367115', 'updateProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x704153634a3046769adc1f25d5409401, 'CREATE', '2026-11-30 20:05:31.597024', 'createPayment executed', 'Payment', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x7247a5eb9d48483dbb8931bbc812618d, 'UPDATE', '2026-12-01 10:27:38.719372', 'updateMyProfile executed', 'User', '14.186.195.14', _binary 0x0dc4b6a24b1e4dbabdb9cba9e80990f2),
	(_binary 0x75c37e8edcd64f91b5ab53b8b80e2478, 'UPDATE', '2026-11-30 13:58:20.021798', 'updateProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x7631c703057b454ca18ea2daec7ca51a, 'UPDATE', '2026-11-30 14:07:18.531847', 'updateProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x78f2f90f147545a8ae842c8c3f8d4045, 'LOGIN', '2026-11-30 17:08:13.189738', 'User logged in', 'User', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x79a14916e8694a61ad952549e2564af6, 'UPDATE', '2026-11-30 14:08:45.188510', 'updateProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x7ad535814e6f4a5a97261a3862155397, 'LOGIN', '2026-11-30 13:56:49.844459', 'User logged in', 'User', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x7f98b7dc09254d63b5fed79358d8527a, 'UPDATE', '2026-11-30 13:59:57.266609', 'updateProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x815e588240934b49b6dfd2515378c1f2, 'UPDATE', '2026-11-30 15:13:11.465041', 'updateMyProfile executed', 'User', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x816ca0d0efd64c16a9e86859a6b6fce0, 'UPDATE', '2026-12-01 10:20:47.888633', 'updateOrderStatus executed', 'Order', '171.249.205.58', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x8363e01324b9448b93583cde80eb21cf, 'LOGIN', '2026-12-01 11:01:50.668069', 'User logged in', 'User', '14.186.145.19', _binary 0x56ac3ba3e6a94a7a85d3ce0d25909932),
	(_binary 0x838ae6cf187a423b8070a9627c400b35, 'CREATE', '2026-11-30 15:29:42.277803', 'createOrderFromCart executed', 'Order', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x83e4668831d44c27a65771bde6179f5f, 'CREATE', '2026-11-30 15:29:42.301716', 'createShipping executed', 'Shipping', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x841a3e08dd66461981f145d355b97cc2, 'UPDATE', '2026-11-30 14:06:33.020386', 'updateProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x874c96b7555244f7b3892d1c56e62219, 'UPDATE', '2026-12-01 10:20:53.813920', 'updateOrderStatus executed', 'Order', '14.186.151.35', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x88b25c1f988a49d0893f25b28dfc276e, 'LOGIN', '2026-12-01 10:18:00.778552', 'User logged in', 'User', '14.186.181.42', _binary 0x9f268ae062f8474082397f547bcdaeb6),
	(_binary 0x89f8f4e810774f3ab8f7df2284c72357, 'LOGIN', '2026-12-01 10:02:30.444360', 'User logged in', 'User', '113.161.93.203', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x8cc39b383a5b4739972e08c1f0922a16, 'CREATE', '2026-11-30 15:27:54.033195', 'createShipping executed', 'Shipping', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x8d5d64564e14410abc1250c13cad35dc, 'UPDATE', '2026-11-30 14:01:09.155182', 'updateProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x90e56d08e6b047999eeb7fea18e6d6ff, 'LOGIN', '2026-12-01 10:51:55.569939', 'User logged in', 'User', '14.186.151.35', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x9162a7bb082d4d718714793301514b13, 'LOGIN', '2026-12-01 10:16:08.055822', 'User logged in', 'User', '14.186.181.42', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x94dbc4981a67486ba5c13af79954f3aa, 'LOGIN', '2026-12-01 10:22:40.260043', 'User logged in', 'User', '14.186.145.19', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0x9b6eb6ea81df416c8c2313f42ccaa4da, 'UPDATE', '2026-11-30 13:59:10.947423', 'updateProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x9e47c1c04b104aa496cc02e4a84d35c3, 'UPDATE', '2026-11-30 15:25:48.204975', 'updateQuantityForCart executed', 'Cart', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0xa1dc44112c554c65b197ba7fe7f8c69f, 'DELETE', '2026-11-30 15:36:37.302226', 'deleteProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0xa961f7ec08d4422fbb6287acca133d11, 'LOGIN', '2026-12-01 10:49:42.432981', 'User logged in', 'User', '14.186.195.14', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0xaf061b58b6844e23a03a288b5b7d1d12, 'UPDATE', '2026-11-30 14:01:43.958064', 'updateProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0xb1ce8c9498844e93b9a306193610272a, 'LOGIN', '2026-12-01 09:07:55.102570', 'User logged in', 'User', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0xb363ccc2fdef44d48df831e5ef0fe75b, 'LOGIN', '2026-12-01 09:58:53.470631', 'User logged in', 'User', '14.186.151.35', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0xb9f10cc1c9784a399827b3a334115a2a, 'LOGIN', '2026-11-30 14:55:21.854820', 'User logged in', 'User', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0xbad5519c72dc40a9a24987dc138a6ced, 'LOGIN', '2026-12-01 10:57:21.579746', 'User logged in', 'User', '14.186.151.35', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0xbed81dabbafe45f4961df27b4cde4cbd, 'UPDATE', '2026-11-30 15:25:40.505609', 'updateQuantityForCart executed', 'Cart', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0xc1ef801e6b1a415dac8f79484fc9667b, 'LOGIN', '2026-11-30 15:23:14.505852', 'User logged in', 'User', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0xc4d26609970c4ee39691bbbc1f02f11d, 'LOGIN', '2026-11-30 13:56:17.997665', 'User logged in', 'User', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0xc65ad9d5af664ebd8afda5071189afe3, 'LOGIN', '2026-12-01 10:11:23.022378', 'User logged in', 'User', '14.186.181.42', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0xca055c2b842b4434adc878b542b02bde, 'LOGIN', '2026-12-01 10:35:07.970435', 'User logged in', 'User', '116.100.243.3', _binary 0x9f268ae062f8474082397f547bcdaeb6),
	(_binary 0xcdbb71fe6ae546b4b20847b85d046468, 'LOGIN', '2026-12-01 10:58:24.992954', 'User logged in', 'User', '14.186.151.35', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0xcf954ddff4834e48b73f2c70d4b2dee1, 'UPDATE', '2026-11-30 15:13:35.229233', 'updateMyProfile executed', 'User', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0xd054e7b3a1084f1b9d5ace3ea1e59c39, 'CREATE', '2026-12-01 10:57:55.959905', 'createOrderFromCart executed', 'Order', '14.186.151.35', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0xd11a89887af94dc08a2816364fac0baa, 'CREATE', '2026-11-30 15:34:35.557867', 'createOrderFromCart executed', 'Order', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0xd35c00065dc24a01999a3d92229f6e5c, 'LOGIN', '2026-12-01 10:15:15.990679', 'User logged in', 'User', '14.186.181.84', _binary 0x0dc4b6a24b1e4dbabdb9cba9e80990f2),
	(_binary 0xda473a1e3874493eb0a1d0ad24036294, 'LOGIN', '2026-12-01 10:58:37.743578', 'User logged in', 'User', '14.186.151.35', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0xdb584a8e91764cfd8e014833979902fb, 'LOGIN', '2026-11-30 21:24:23.864863', 'User logged in', 'User', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0xdcaf7e43df19458faa08d207ef639958, 'UPDATE', '2026-11-30 14:03:50.042528', 'updateProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0xdf24ef21c97a4a988bbc584ace061974, 'DELETE', '2026-11-30 15:36:45.395765', 'deleteProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0xea2babf3fe694651836c07aab57c1c25, 'UPDATE', '2026-11-30 15:13:11.319217', 'updateMyProfile executed', 'User', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0xecb67055cf274ce2a5e232267cb7f02a, 'UPDATE', '2026-11-30 14:02:18.088539', 'updateProduct executed', 'Product', '0:0:0:0:0:0:0:1', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0xecd7b08db2ec40c0a8a803945a96186a, 'DELETE', '2026-11-30 20:05:03.988985', 'deleteProductInCart executed', 'Cart', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0xefb4ffcf880242529434756c546b61e6, 'LOGIN', '2026-11-30 20:04:51.744645', 'User logged in', 'User', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0xf02108505cfd4400821097912017a48c, 'LOGIN', '2026-12-01 10:01:42.269251', 'User logged in', 'User', '113.161.93.203', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0xf299647376874385afaad5f047e8fcea, 'UPDATE', '2026-11-30 15:13:42.346155', 'updateMyProfile executed', 'User', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0xf52fd6fe1cae4dea9bdf4e14a0656d6d, 'CREATE', '2026-11-30 15:34:35.597707', 'createPayment executed', 'Payment', '0:0:0:0:0:0:0:1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0xf7be07e86de94e6b85be483f813916ea, 'LOGIN', '2026-12-01 10:15:54.212383', 'User logged in', 'User', '14.186.151.35', _binary 0x0dc4b6a24b1e4dbabdb9cba9e80990f2),
	(_binary 0xf8e6bd35e24b4a89a59933cd2d3de82f, 'CREATE', '2026-12-01 10:27:04.599187', 'createPayment executed', 'Payment', '14.186.151.35', _binary 0x0dc4b6a24b1e4dbabdb9cba9e80990f2);

-- Dumping structure for table nova.brands
CREATE TABLE IF NOT EXISTS `brands` (
  `brand_id` binary(16) NOT NULL,
  `brand_name` varchar(255) NOT NULL,
  `brand_status` enum('ACTIVE','INACTIVE','PENDING') NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `logo` varchar(255) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`brand_id`),
  UNIQUE KEY `UKgds2u6k2vfeo1tkrtgwcyqj36` (`brand_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.brands: ~0 rows (approximately)
INSERT INTO `brands` (`brand_id`, `brand_name`, `brand_status`, `created_at`, `description`, `logo`, `updated_at`) VALUES
	(_binary 0x1262ebcd6df45a27ac5d7496dcec8ffe, 'Gigabyte', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu Gigabyte', NULL, '2026-11-30 13:53:01.000000'),
	(_binary 0x259d6367ffba5dc68f1e8b6faa1d7119, 'Razer', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu Razer', NULL, '2026-11-30 13:53:01.000000'),
	(_binary 0x2e5a7a26a2c95ce09eab06a88f595a51, 'ASUS', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu ASUS', NULL, '2026-11-30 15:38:00.149285'),
	(_binary 0x2f54834ee1d752cdad0f23ba49dd9213, 'Dell', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu Dell', NULL, '2026-11-30 15:37:59.587344'),
	(_binary 0x6f372e2c8ce95d5bb1ed3f74506e17e3, 'Logitech', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu Logitech', NULL, '2026-11-30 13:53:01.000000'),
	(_binary 0x77fd31a13ad5594890a4b44d6ab73860, 'MSI', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu MSI', NULL, '2026-11-30 13:53:01.000000'),
	(_binary 0x7aab88b504aa5438b9036013a8013f83, 'Keychron', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu Keychron', NULL, '2026-11-30 13:53:01.000000'),
	(_binary 0x7ab02fa6b6a95a7ca9bbf33919757238, 'Lenovo', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu Lenovo', NULL, '2026-11-30 13:53:01.000000'),
	(_binary 0x7f04736d1d6c51428ac67ed8fa702179, 'Samsung', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu Samsung', NULL, '2026-11-30 13:53:01.000000'),
	(_binary 0x8f8535448bf3533783335ab7ba990b7f, 'Intel', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu Intel', NULL, '2026-11-30 13:53:01.000000'),
	(_binary 0xa197f0d1710e5ddaa868c906ada5c710, 'AMD', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu AMD', NULL, '2026-11-30 13:53:01.000000'),
	(_binary 0xb00bd4bc813c54cb8c6d866799717bf9, 'Corsair', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu Corsair', NULL, '2026-11-30 13:53:01.000000'),
	(_binary 0xb5dd19d7917f589ca6f1f369f3c2e12d, 'HP', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu HP', NULL, '2026-11-30 13:53:01.000000'),
	(_binary 0xb7cbd4a77b4e5d1caf3d6104451ae9d4, 'Apple', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu Apple', NULL, '2026-11-30 13:53:01.000000'),
	(_binary 0xccc94da1749456c185cc592db7805de0, 'Kingston', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu Kingston', NULL, '2026-11-30 13:53:01.000000'),
	(_binary 0xe3efc59c3dc55f7f90307e574803bb48, 'LG', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu LG', NULL, '2026-11-30 13:53:01.000000'),
	(_binary 0xf65dd0eaa0cd55379c7ebccd1757106c, 'Acer', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu Acer', NULL, '2026-11-30 13:53:01.000000'),
	(_binary 0xff06622adffd58099fccd53bf6693a6a, 'TP-Link', 'ACTIVE', '2026-11-30 13:53:01.000000', 'Thương hiệu TP-Link', NULL, '2026-11-30 13:53:01.000000');

-- Dumping structure for table nova.cart_items
CREATE TABLE IF NOT EXISTS `cart_items` (
  `cart_item_id` binary(16) NOT NULL,
  `quantity` int DEFAULT NULL,
  `unit_price` decimal(38,2) DEFAULT NULL,
  `cart_id` binary(16) DEFAULT NULL,
  `product_id` binary(16) DEFAULT NULL,
  PRIMARY KEY (`cart_item_id`),
  KEY `FKpcttvuq4mxppo8sxggjtn5i2c` (`cart_id`),
  KEY `FK1re40cjegsfvw58xrkdp6bac6` (`product_id`),
  CONSTRAINT `FK1re40cjegsfvw58xrkdp6bac6` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`),
  CONSTRAINT `FKpcttvuq4mxppo8sxggjtn5i2c` FOREIGN KEY (`cart_id`) REFERENCES `carts` (`cart_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.cart_items: ~0 rows (approximately)
INSERT INTO `cart_items` (`cart_item_id`, `quantity`, `unit_price`, `cart_id`, `product_id`) VALUES
	(_binary 0x692fa12f70bf47baad59e9093aa95c7f, 1, 5490000.00, _binary 0x7fb86f75cb2f4645b88bd1b3c8cbacd1, _binary 0x40b93a13dbe95284b5729c70728abc6f),
	(_binary 0xbc8c79d555b247ce849b291887e5c0a7, 1, 1490000.00, _binary 0x7fb86f75cb2f4645b88bd1b3c8cbacd1, _binary 0xd3f0f1f8205f5c639932dbcdbc4b739d),
	(_binary 0xdfcb8f67dd594fa6ae7641f167a7eac7, 1, 2190000.00, _binary 0x7fb86f75cb2f4645b88bd1b3c8cbacd1, _binary 0x840d4a4ba4285b44b8b119b9482c6790),
	(_binary 0xfee273965c8b48c195ec0e31815a7ecd, 1, 4690000.00, _binary 0x7fb86f75cb2f4645b88bd1b3c8cbacd1, _binary 0x515c6fbd22bb530eb84af32d829598e6);

-- Dumping structure for table nova.carts
CREATE TABLE IF NOT EXISTS `carts` (
  `cart_id` binary(16) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `user_id` binary(16) DEFAULT NULL,
  PRIMARY KEY (`cart_id`),
  UNIQUE KEY `UK64t7ox312pqal3p7fg9o503c2` (`user_id`),
  CONSTRAINT `FKb5o626f86h46m4s7ms6ginnop` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.carts: ~0 rows (approximately)
INSERT INTO `carts` (`cart_id`, `created_at`, `updated_at`, `user_id`) VALUES
	(_binary 0x01b3f4b5b7ed4deebefbefe62d35fe73, '2026-11-30 13:56:17.875378', '2026-11-30 13:56:17.875378', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(_binary 0x0538d79a5cc94a09bfddeb767a705c4b, '2026-12-01 11:03:17.813077', '2026-12-01 11:03:17.813077', _binary 0xcd3de098067f45369478007dc0847364),
	(_binary 0x7081ef643a454c08a1a4e6af4475f086, '2026-12-01 10:15:15.698014', '2026-12-01 10:15:15.698014', _binary 0x0dc4b6a24b1e4dbabdb9cba9e80990f2),
	(_binary 0x7fb86f75cb2f4645b88bd1b3c8cbacd1, '2026-11-30 14:55:21.619098', '2026-11-30 14:55:21.619098', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(_binary 0xb9da53606751404daf29f205457a7473, '2026-12-01 10:17:24.599104', '2026-12-01 10:17:24.599104', _binary 0x9f268ae062f8474082397f547bcdaeb6),
	(_binary 0xbdfacaa858ae4ed399b9a8a43b58543c, '2026-12-01 11:01:55.508963', '2026-12-01 11:01:55.508963', _binary 0xa7468a8539ff4630b86340ff118ed55b),
	(_binary 0xcce6b1232f3f42ffa9320dbd007e99dd, '2026-12-01 11:00:35.239356', '2026-12-01 11:00:35.239356', _binary 0x56ac3ba3e6a94a7a85d3ce0d25909932);

-- Dumping structure for table nova.categories
CREATE TABLE IF NOT EXISTS `categories` (
  `category_id` binary(16) NOT NULL,
  `category_name` varchar(255) DEFAULT NULL,
  `create_at` date DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE') DEFAULT NULL,
  `update_at` date DEFAULT NULL,
  PRIMARY KEY (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.categories: ~0 rows (approximately)
INSERT INTO `categories` (`category_id`, `category_name`, `create_at`, `description`, `status`, `update_at`) VALUES
	(_binary 0x111db980ecb35b4e8590d379d6d3a9c4, 'Chuột', '2026-11-30', 'Chuột có dây, không dây, gaming', 'ACTIVE', '2026-11-30'),
	(_binary 0x19a60af0fd875791badc0d4a8e923d1c, 'Tai nghe', '2026-11-30', 'Tai nghe gaming và giải trí', 'ACTIVE', '2026-11-30'),
	(_binary 0x3eca08f6d05157ec88a95ffdf61c7dce, 'Vỏ case', '2026-11-30', 'Vỏ case máy tính', 'ACTIVE', '2026-11-30'),
	(_binary 0x4fe4f052653455c8b6a0396c714b5f27, 'RAM', '2026-11-30', 'Bộ nhớ RAM DDR4, DDR5', 'ACTIVE', '2026-11-30'),
	(_binary 0x63980bb4383e5f26ba449aa22ce3dec8, 'CPU', '2026-11-30', 'Bộ vi xử lý Intel, AMD', 'ACTIVE', '2026-11-30'),
	(_binary 0x82bc427468585d3fa1fa0a2afcf5e26e, 'PC', '2026-11-30', 'Máy tính để bàn, PC lắp sẵn, Mini PC', 'ACTIVE', '2026-11-30'),
	(_binary 0x882c3b287ffb55a19080cd8ed09b8458, 'Card đồ họa', '2026-11-30', 'Card màn hình (VGA) NVIDIA, AMD', 'ACTIVE', '2026-11-30'),
	(_binary 0x8c8f6c5a6c365b0b80a5d0872bf47004, 'Màn hình', '2026-11-30', 'Màn hình máy tính văn phòng, gaming, đồ họa', 'ACTIVE', '2026-11-30'),
	(_binary 0xaae8233ddfc05899a22ddbeae5d3e67c, 'Bàn phím', '2026-11-30', 'Bàn phím cơ và bàn phím văn phòng', 'ACTIVE', '2026-11-30'),
	(_binary 0xbbd7068a03ff5518a545bf51c2063b40, 'Laptop', '2026-11-30', 'Laptop văn phòng, gaming, đồ họa, mỏng nhẹ', 'ACTIVE', '2026-11-30'),
	(_binary 0xbe206541f5bb50ba87aebac0e96f7397, 'Nguồn', '2026-11-30', 'Nguồn máy tính (PSU)', 'ACTIVE', '2026-11-30'),
	(_binary 0xf608379004245153b57bd378c0b3f7b9, 'Thiết bị mạng', '2026-11-30', 'Router, thiết bị mạng WiFi', 'ACTIVE', '2026-11-30'),
	(_binary 0xf65a6d7bdab25c58bf48182776f1c57a, 'SSD', '2026-11-30', 'Ổ cứng SSD SATA, NVMe', 'ACTIVE', '2026-11-30'),
	(_binary 0xf84f5f1364725c5797584541319ddf4d, 'Mainboard', '2026-11-30', 'Bo mạch chủ', 'ACTIVE', '2026-11-30');

-- Dumping structure for table nova.order_details
CREATE TABLE IF NOT EXISTS `order_details` (
  `order_detail_id` binary(16) NOT NULL,
  `quantity` int DEFAULT NULL,
  `subtotal` decimal(38,2) DEFAULT NULL,
  `unit_price` decimal(38,2) DEFAULT NULL,
  `order_id` varchar(255) DEFAULT NULL,
  `product_id` binary(16) DEFAULT NULL,
  PRIMARY KEY (`order_detail_id`),
  KEY `FKjyu2qbqt8gnvno9oe9j2s2ldk` (`order_id`),
  KEY `FK4q98utpd73imf4yhttm3w0eax` (`product_id`),
  CONSTRAINT `FK4q98utpd73imf4yhttm3w0eax` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`),
  CONSTRAINT `FKjyu2qbqt8gnvno9oe9j2s2ldk` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.order_details: ~0 rows (approximately)
INSERT INTO `order_details` (`order_detail_id`, `quantity`, `subtotal`, `unit_price`, `order_id`, `product_id`) VALUES
	(_binary 0x02c6b0acd6f34f4ab05f394f66c62244, 1, 399000.00, 399000.00, 'ORD-01122026-00001', _binary 0x7573a07df7415c959ade3397d8b260f7),
	(_binary 0x0d1406c0c6325b2ebd38c98c4129da25, 1, 27990000.00, 27990000.00, 'NTO15', _binary 0x12dec48efb5b5ea3852959459002dccd),
	(_binary 0x1f1879733cce596b8863000b10dd13a0, 1, 14990000.00, 14990000.00, 'NTO16', _binary 0x32c2a5a65c985b74b0716f15ab54ee1d),
	(_binary 0x244cd90101be49ae8f6764846b09a0b7, 2, 33980000.00, 16990000.00, 'ORD-30112026-00001', _binary 0x37f2ae7338e5551c9896920bf713fe40),
	(_binary 0x2c3a4b2738f35f50b6ed18ebda898b91, 1, 20990000.00, 20990000.00, 'NTO3', _binary 0xe99ee7ca904154a9826ff56e13f28fe4),
	(_binary 0x2ec0ee80b9795dc8a35b05a389b72fef, 1, 38990000.00, 38990000.00, 'NTO14', _binary 0x83d2b61e847b5f13a43dcf655c134635),
	(_binary 0x3194b023ac9251e7b9118a096ba5f560, 2, 4580000.00, 2290000.00, 'NTO4', _binary 0x02396ffede9e546c8388fd9b451e76c7),
	(_binary 0x31e190b8645959cd90cd32ec5723ba59, 1, 24990000.00, 24990000.00, 'NTO2', _binary 0x3a0178cd5b595540a520a72c1b173683),
	(_binary 0x35284995800d5dd1bcc621f87db2f6c9, 1, 5190000.00, 5190000.00, 'NTO8', _binary 0x4f650f074c9257ec9d2e123a5854f557),
	(_binary 0x37a3cfaef4b25d34a45ccff21da8f09d, 1, 31990000.00, 31990000.00, 'NTO6', _binary 0x72fa5bc147ae5f688fb108e6cb116d86),
	(_binary 0x3e23f23d6d5f4971b48a379b22fd2531, 1, 2190000.00, 2190000.00, 'ORD-30112026-00001', _binary 0x840d4a4ba4285b44b8b119b9482c6790),
	(_binary 0x40e7af1c625550a68fb0c95aeef23c8b, 1, 27990000.00, 27990000.00, 'NTO1', _binary 0x12dec48efb5b5ea3852959459002dccd),
	(_binary 0x43b024c282f25d17a70a144bd2d884ca, 1, 8490000.00, 8490000.00, 'NTO8', _binary 0x8785ddb1c0b75728aad91fd481d939d9),
	(_binary 0x4406ba1b6b44572b9caac9164ed995dd, 1, 6490000.00, 6490000.00, 'NTO7', _binary 0x3fa8cbce96155bbba28cb524736ae7dc),
	(_binary 0x45e53e785a745a72ae4a6b1e14df9c0b, 2, 1980000.00, 990000.00, 'NTO8', _binary 0x901bb5686dab555db8332fbd1cc0c9d4),
	(_binary 0x461cdedd259c5baa9e592792c45777ae, 2, 798000.00, 399000.00, 'NTO1', _binary 0x7573a07df7415c959ade3397d8b260f7),
	(_binary 0x4e80081c499253439b0f3415f03205ff, 1, 1590000.00, 1590000.00, 'NTO10', _binary 0x067af4b1772e505a86b56cd067226cb7),
	(_binary 0x51be1e1eb66c5e00b8452cb8130572ba, 1, 10490000.00, 10490000.00, 'NTO5', _binary 0x65375eecd0e65c8daec16c6e3a71ed78),
	(_binary 0x5e597e115cea58fbb85d664b59d5957b, 1, 15990000.00, 15990000.00, 'NTO11', _binary 0x61aac843af895811b6b5f05c7e389d31),
	(_binary 0x68b3fb83c2c8449a98e28a964a56e702, 1, 3290000.00, 3290000.00, 'ORD-01122026-00002', _binary 0x051bed9c44a154449e59474b276c3b05),
	(_binary 0x6e6f20151bff55a0b4b774b979ef03fc, 2, 2980000.00, 1490000.00, 'NTO3', _binary 0xf097b6467b215f0989a6a359a6d2103f),
	(_binary 0x6f58643f31424cbe857dc7c2c82e58ed, 2, 3580000.00, 1790000.00, 'ORD-30112026-00004', _binary 0xc66ab15066aa5bd3851a33127753e278),
	(_binary 0x7bcf9f69fd035809a2127775c6548a3d, 1, 1790000.00, 1790000.00, 'NTO10', _binary 0xb77eebf5b8b35df8bb0c6579e26078db),
	(_binary 0x80ba6223343d5c15bfe716d88e027c3c, 1, 3490000.00, 3490000.00, 'NTO12', _binary 0x77e7246672f853fc9fd2b28823259ca8),
	(_binary 0x881b2b13831c5adebf36a6a4fe7ca4cf, 1, 2490000.00, 2490000.00, 'NTO7', _binary 0x57df53cf16d654d8bea3fa0d1891fe92),
	(_binary 0x8ce5bed058ad557eb50d9d4948819262, 1, 1790000.00, 1790000.00, 'NTO8', _binary 0xc66ab15066aa5bd3851a33127753e278),
	(_binary 0xa22368b39a36414abbdc31b857f668ee, 2, 6580000.00, 3290000.00, 'ORD-30112026-00001', _binary 0x051bed9c44a154449e59474b276c3b05),
	(_binary 0xc888aadb49dc5e0fbc85bb01abcda46f, 1, 3290000.00, 3290000.00, 'NTO8', _binary 0x051bed9c44a154449e59474b276c3b05),
	(_binary 0xd29daf3dde3b5f4ba7f556f8d46ddb47, 1, 2190000.00, 2190000.00, 'NTO8', _binary 0x840d4a4ba4285b44b8b119b9482c6790),
	(_binary 0xd83a158b94e757a9b3419049fa83fbbc, 2, 27980000.00, 13990000.00, 'NTO9', _binary 0x5cfe15dbf65a57bfbb00b5a1d5cacd78),
	(_binary 0xdac5e0caf71953b7aff48b8cbcefb1e5, 2, 24980000.00, 12490000.00, 'NTO13', _binary 0x1b25adf177535bcba238ff579cac4eb6),
	(_binary 0xe3b9bf4b2a655a6eb1f9276ac1755e0f, 1, 13990000.00, 13990000.00, 'NTO12', _binary 0xc2044f0dee855b7ea63fe70936f44860),
	(_binary 0xed507b052af0432bb1d1afc538539113, 1, 1790000.00, 1790000.00, 'ORD-30112026-00003', _binary 0xb77eebf5b8b35df8bb0c6579e26078db),
	(_binary 0xed861f2ac88141feb6bde6a7b00c1e0f, 1, 2490000.00, 2490000.00, 'ORD-30112026-00002', _binary 0x57df53cf16d654d8bea3fa0d1891fe92),
	(_binary 0xf25eb663a6c35be8ac294161d689eca5, 1, 1390000.00, 1390000.00, 'NTO8', _binary 0x7b21cd66b5585172b8363b42d54cff3e),
	(_binary 0xfbbebbf32cc25751996d9fc5c8b0ea53, 1, 2290000.00, 2290000.00, 'NTO16', _binary 0x02396ffede9e546c8388fd9b451e76c7),
	(_binary 0xfbe4f4cd7d285b15bae44e04a8cb6302, 1, 2190000.00, 2190000.00, 'NTO7', _binary 0x7223d555582b506f9ba5183b1aac7b54);

-- Dumping structure for table nova.orders
CREATE TABLE IF NOT EXISTS `orders` (
  `order_id` varchar(255) NOT NULL,
  `order_date` datetime(6) DEFAULT NULL,
  `status` enum('CANCELLED','CONFIRMED','DELIVERED','PENDING','SHIPPING') DEFAULT NULL,
  `total_amount` decimal(38,2) DEFAULT NULL,
  `user_id` binary(16) DEFAULT NULL,
  PRIMARY KEY (`order_id`),
  KEY `FK32ql8ubntj5uh44ph9659tiih` (`user_id`),
  CONSTRAINT `FK32ql8ubntj5uh44ph9659tiih` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.orders: ~0 rows (approximately)
INSERT INTO `orders` (`order_id`, `order_date`, `status`, `total_amount`, `user_id`) VALUES
	('NTO1', '2026-11-25 11:53:01.000000', 'DELIVERED', 28788000.00, _binary 0xb4cf77b1c37d5881b08076f817f41fd0),
	('NTO10', '2026-11-02 11:53:01.000000', 'DELIVERED', 3380000.00, _binary 0x7e1b6219841a5768b0360e5e7f3e6b1d),
	('NTO11', '2026-10-26 11:53:01.000000', 'DELIVERED', 15990000.00, _binary 0xb4cf77b1c37d5881b08076f817f41fd0),
	('NTO12', '2026-10-21 11:53:01.000000', 'DELIVERED', 17480000.00, _binary 0xa98a0775341e5ab58e5bb7b5f4fa0081),
	('NTO13', '2026-10-11 11:53:01.000000', 'DELIVERED', 24980000.00, _binary 0x0f799f3b8ef35dd5b259762df96c4346),
	('NTO14', '2026-08-22 11:53:01.000000', 'DELIVERED', 38990000.00, _binary 0x6d9adb7213025836b343e267a85e78e8),
	('NTO15', '2026-05-14 11:53:01.000000', 'DELIVERED', 27990000.00, _binary 0x7e1b6219841a5768b0360e5e7f3e6b1d),
	('NTO16', '2026-01-14 11:53:01.000000', 'DELIVERED', 17280000.00, _binary 0xb4cf77b1c37d5881b08076f817f41fd0),
	('NTO2', '2026-11-23 11:53:01.000000', 'DELIVERED', 24990000.00, _binary 0xa98a0775341e5ab58e5bb7b5f4fa0081),
	('NTO3', '2026-11-27 11:53:01.000000', 'SHIPPING', 23970000.00, _binary 0x0f799f3b8ef35dd5b259762df96c4346),
	('NTO4', '2026-11-28 11:53:01.000000', 'CONFIRMED', 4580000.00, _binary 0xb4cf77b1c37d5881b08076f817f41fd0),
	('NTO5', '2026-11-29 11:53:01.000000', 'PENDING', 10490000.00, _binary 0x6d9adb7213025836b343e267a85e78e8),
	('NTO6', '2026-11-18 11:53:01.000000', 'CANCELLED', 31990000.00, _binary 0x7e1b6219841a5768b0360e5e7f3e6b1d),
	('NTO7', '2026-11-15 11:53:01.000000', 'DELIVERED', 11170000.00, _binary 0xa98a0775341e5ab58e5bb7b5f4fa0081),
	('NTO8', '2026-11-10 11:53:01.000000', 'DELIVERED', 24320000.00, _binary 0x0f799f3b8ef35dd5b259762df96c4346),
	('NTO9', '2026-11-05 11:53:01.000000', 'DELIVERED', 27980000.00, _binary 0x6d9adb7213025836b343e267a85e78e8),
	('ORD-01122026-00001', '2026-12-01 10:27:04.135316', 'PENDING', 414000.00, _binary 0x0dc4b6a24b1e4dbabdb9cba9e80990f2),
	('ORD-01122026-00002', '2026-12-01 10:57:55.951398', 'PENDING', 3305000.00, _binary 0x7e80843770ec479da197696b6a4c8ab4),
	('ORD-30112026-00001', '2026-11-30 15:27:53.989679', 'DELIVERED', 42765000.00, _binary 0x7e80843770ec479da197696b6a4c8ab4),
	('ORD-30112026-00002', '2026-11-30 15:29:42.276811', 'CANCELLED', 2505000.00, _binary 0x7e80843770ec479da197696b6a4c8ab4),
	('ORD-30112026-00003', '2026-11-30 15:34:35.556867', 'PENDING', 1825000.00, _binary 0x7e80843770ec479da197696b6a4c8ab4),
	('ORD-30112026-00004', '2026-11-30 20:05:31.508507', 'PENDING', 3595000.00, _binary 0x7e80843770ec479da197696b6a4c8ab4);

-- Dumping structure for table nova.password_reset_otp
CREATE TABLE IF NOT EXISTS `password_reset_otp` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `attempts` int NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `email` varchar(255) NOT NULL,
  `expiry_time` datetime(6) NOT NULL,
  `otp_hash` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK2kd25jegdre7iapu1ukngyvqb` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.password_reset_otp: ~0 rows (approximately)

-- Dumping structure for table nova.payments
CREATE TABLE IF NOT EXISTS `payments` (
  `payment_id` binary(16) NOT NULL,
  `amount` decimal(38,2) DEFAULT NULL,
  `payment_date` datetime(6) DEFAULT NULL,
  `payment_method` enum('CASH','CREDIT_CARD') DEFAULT NULL,
  `status` enum('PAYMENT_SUCCESS','UNPAID') DEFAULT NULL,
  `order_id` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`payment_id`),
  UNIQUE KEY `UK8vo36cen604as7etdfwmyjsxt` (`order_id`),
  CONSTRAINT `FK81gagumt0r8y3rmudcgpbk42l` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.payments: ~0 rows (approximately)
INSERT INTO `payments` (`payment_id`, `amount`, `payment_date`, `payment_method`, `status`, `order_id`) VALUES
	(_binary 0x0538cf99b9d550aba6a24ab56dda86a0, 24335000.00, '2026-11-10 12:53:01.000000', 'CASH', 'PAYMENT_SUCCESS', 'NTO8'),
	(_binary 0x0c8edb5ad54157c788c4776f7f731403, 17495000.00, '2026-10-21 12:53:01.000000', 'CASH', 'PAYMENT_SUCCESS', 'NTO12'),
	(_binary 0x18796c578be94bb787703b6c920e244d, 42765000.00, NULL, 'CASH', 'UNPAID', 'ORD-30112026-00001'),
	(_binary 0x1e84425fe0ae5b8ea6a235edfec9fc5a, 4595000.00, NULL, 'CASH', 'UNPAID', 'NTO4'),
	(_binary 0x3501d30bc38755789e7c7e7822c370fc, 32005000.00, NULL, 'CASH', 'UNPAID', 'NTO6'),
	(_binary 0x457066b9228d58f18112506fcaead249, 16005000.00, '2026-10-26 12:53:01.000000', 'CREDIT_CARD', 'PAYMENT_SUCCESS', 'NTO11'),
	(_binary 0x46d25645e5eb52018cfee77386f77102, 28803000.00, '2026-11-25 12:53:01.000000', 'CASH', 'PAYMENT_SUCCESS', 'NTO1'),
	(_binary 0x5397fd587854547d85b39b244242d891, 25015000.00, '2026-10-11 12:53:01.000000', 'CREDIT_CARD', 'PAYMENT_SUCCESS', 'NTO13'),
	(_binary 0x74770efc90885379baf24e7bda58f554, 23985000.00, '2026-11-27 12:53:01.000000', 'CREDIT_CARD', 'PAYMENT_SUCCESS', 'NTO3'),
	(_binary 0x844982b9ffd84cadbf27e31804a46955, 3595000.00, NULL, 'CASH', 'UNPAID', 'ORD-30112026-00004'),
	(_binary 0x8d2ecd698eb7546f8af036aa51793218, 10515000.00, NULL, 'CASH', 'UNPAID', 'NTO5'),
	(_binary 0xa53516453fbd5e5aa110c530c25c1bc9, 25025000.00, '2026-11-23 12:53:01.000000', 'CREDIT_CARD', 'PAYMENT_SUCCESS', 'NTO2'),
	(_binary 0xb2911e3d7caf57b19227b5909c0ef38e, 28005000.00, '2026-05-14 12:53:01.000000', 'CREDIT_CARD', 'PAYMENT_SUCCESS', 'NTO15'),
	(_binary 0xbbbe9b023b1448d58cb7c06277cb2021, 1825000.00, NULL, 'CASH', 'UNPAID', 'ORD-30112026-00003'),
	(_binary 0xd103c08ef04352d88c4efbf69c438911, 39015000.00, '2026-08-22 12:53:01.000000', 'CASH', 'PAYMENT_SUCCESS', 'NTO14'),
	(_binary 0xd8c30dd687b44702bbb030bcc40df1d7, 2505000.00, '2026-11-30 15:29:42.328041', 'CREDIT_CARD', 'PAYMENT_SUCCESS', 'ORD-30112026-00002'),
	(_binary 0xdd3bbc982a5943c18d59fa16ff0aa21a, 3305000.00, NULL, 'CASH', 'UNPAID', 'ORD-01122026-00002'),
	(_binary 0xe24beec6592247d195de5ff3f1a66d36, 414000.00, NULL, 'CASH', 'UNPAID', 'ORD-01122026-00001'),
	(_binary 0xe4c2c3643d1754e39af59126d014295b, 17295000.00, '2026-01-14 12:53:01.000000', 'CASH', 'PAYMENT_SUCCESS', 'NTO16'),
	(_binary 0xef70a2aeda7758efb613cf017ba5c9f6, 28005000.00, '2026-11-05 12:53:01.000000', 'CREDIT_CARD', 'PAYMENT_SUCCESS', 'NTO9'),
	(_binary 0xf0074101bee3533e9a3a5c142d4de66a, 3395000.00, '2026-11-02 12:53:01.000000', 'CASH', 'PAYMENT_SUCCESS', 'NTO10'),
	(_binary 0xf164d1d6247856e4a8b775820f300df4, 11185000.00, '2026-11-15 12:53:01.000000', 'CREDIT_CARD', 'PAYMENT_SUCCESS', 'NTO7');

-- Dumping structure for table nova.product_images
CREATE TABLE IF NOT EXISTS `product_images` (
  `image_id` binary(16) NOT NULL,
  `image_url` varchar(255) DEFAULT NULL,
  `is_primary` bit(1) DEFAULT NULL,
  `public_id` varchar(255) DEFAULT NULL,
  `product_id` binary(16) DEFAULT NULL,
  PRIMARY KEY (`image_id`),
  KEY `FKqnq71xsohugpqwf3c9gxmsuy` (`product_id`),
  CONSTRAINT `FKqnq71xsohugpqwf3c9gxmsuy` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.product_images: ~0 rows (approximately)
INSERT INTO `product_images` (`image_id`, `image_url`, `is_primary`, `public_id`, `product_id`) VALUES
	(_binary 0x05985ced13684a12812307b5269e759a, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022786/nova/products/x5xnsqc1cczvygvxs9mf.webp', b'1', 'nova/products/x5xnsqc1cczvygvxs9mf', _binary 0x5cfe15dbf65a57bfbb00b5a1d5cacd78),
	(_binary 0x0d7711bb42024269832e2f83b3fc52f2, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796021932/nova/products/xilp1bmn31su3u5mtxft.jpg', b'1', 'nova/products/xilp1bmn31su3u5mtxft', _binary 0x83d2b61e847b5f13a43dcf655c134635),
	(_binary 0x1040596557354a4188f9680ce92a79cb, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022543/nova/products/xvc93ctgwixkevs3hlvj.jpg', b'1', 'nova/products/xvc93ctgwixkevs3hlvj', _binary 0x93da332f42b55a64a6729b96f8d144ec),
	(_binary 0x1df99c8cb03c49e19ded765293128070, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022675/nova/products/u9duwtnxnfln3uhptyow.webp', b'1', 'nova/products/u9duwtnxnfln3uhptyow', _binary 0x7573a07df7415c959ade3397d8b260f7),
	(_binary 0x285f8bc0a3bc4fbba8aa8c69f4774f34, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022514/nova/products/czbcgn2drquowtd20cch.jpg', b'1', 'nova/products/czbcgn2drquowtd20cch', _binary 0x7223d555582b506f9ba5183b1aac7b54),
	(_binary 0x2988eb6690cf4311a6540326be843ab5, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022726/nova/products/g63dovqkl8n6qexi7ssv.jpg', b'1', 'nova/products/g63dovqkl8n6qexi7ssv', _binary 0x4f650f074c9257ec9d2e123a5854f557),
	(_binary 0x2cea34e52e2d4ff9aa7f5236badf49de, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022667/nova/products/ip6s61q7kzntcuewljug.webp', b'1', 'nova/products/ip6s61q7kzntcuewljug', _binary 0x60473e3c440d55fd9610888ba8a27d4f),
	(_binary 0x311d136ce2c84c00920cb5c0b9ae52e9, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796023252/nova/products/pbpihemoy7wkccbbxfpx.png', b'1', 'nova/products/pbpihemoy7wkccbbxfpx', _binary 0xf097b6467b215f0989a6a359a6d2103f),
	(_binary 0x347292ef637244ec981aa02cb27a272a, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022659/nova/products/eocluszvqhswiyaag1uj.webp', b'1', 'nova/products/eocluszvqhswiyaag1uj', _binary 0x57df53cf16d654d8bea3fa0d1891fe92),
	(_binary 0x34b3d3856380443bbe4ee32465d7fafa, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796023804/nova/products/tsacnhhpdkraantyljcx.webp', b'1', 'nova/products/tsacnhhpdkraantyljcx', _binary 0x840d4a4ba4285b44b8b119b9482c6790),
	(_binary 0x3754c5c1e7ca4146a77da589fca60e49, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022373/nova/products/eugx0xzjkx8dnkyvxyts.jpg', b'1', 'nova/products/eugx0xzjkx8dnkyvxyts', _binary 0x37f2ae7338e5551c9896920bf713fe40),
	(_binary 0x3eebcfe382914effb7dc74019e4bee96, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796023030/nova/products/lgt4x49tbku9nvdzltpu.jpg', b'1', 'nova/products/lgt4x49tbku9nvdzltpu', _binary 0xd792e8267cdd5fe9adbf9fb067bfcd75),
	(_binary 0x4146202030e04c3ba1dd966157f108dd, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022565/nova/products/q8mvc8ainlo28apc29ny.jpg', b'1', 'nova/products/q8mvc8ainlo28apc29ny', _binary 0x8785ddb1c0b75728aad91fd481d939d9),
	(_binary 0x417d4116c4c74f2285bd54a3a323148a, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022983/nova/products/ccs8hpuoung3uh1ibfrm.jpg', b'1', 'nova/products/ccs8hpuoung3uh1ibfrm', _binary 0xc2044f0dee855b7ea63fe70936f44860),
	(_binary 0x5c2f6deceb754776989d4fd7f8bb9418, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022800/nova/products/fwvq9g69hdknjtiqmmtr.webp', b'1', 'nova/products/fwvq9g69hdknjtiqmmtr', _binary 0x61aac843af895811b6b5f05c7e389d31),
	(_binary 0x5e992ce29ee943f68a2efd6a3c7ad11d, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796021886/nova/products/dwxvoqfm34uz7f0vq8nk.jpg', b'1', 'nova/products/dwxvoqfm34uz7f0vq8nk', _binary 0x035f1f2240e95653a1aad8dab8efc705),
	(_binary 0x61840ff1213641d598f7b2e3e83cd803, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796023892/nova/products/z6xbeb3ndwzzxagkg7ps.webp', b'1', 'nova/products/z6xbeb3ndwzzxagkg7ps', _binary 0xe99ee7ca904154a9826ff56e13f28fe4),
	(_binary 0x645e06c086bf4d1cb9cbd46fa81a6eb6, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796023438/nova/products/cwujuold4ayx1rwqaho4.jpg', b'1', 'nova/products/cwujuold4ayx1rwqaho4', _binary 0xe985770287c55069a95f268460436b2c),
	(_binary 0x68251574efb94889bca6cf5fbf41a381, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022709/nova/products/zy14pc1rmreavevmirj4.jpg', b'1', 'nova/products/zy14pc1rmreavevmirj4', _binary 0x44c2348ae41552e48f4db61654f9c31d),
	(_binary 0x69cdcf38dad445bab6ede103edca7a85, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022328/nova/products/kifvm7onwlgjutuiuhzh.jpg', b'1', 'nova/products/kifvm7onwlgjutuiuhzh', _binary 0x33e2fb33a534552788d88524e711dbf9),
	(_binary 0x6d979e8068bc4dc28a5bd7492671dff3, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022747/nova/products/xbzncj6dq4avpwbfv5m2.jpg', b'1', 'nova/products/xbzncj6dq4avpwbfv5m2', _binary 0xbb5b593e6a345be88fe0183ae00963f0),
	(_binary 0x727cbf134b264a3b9fe636ac39f8972e, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022815/nova/products/wjzgmykb43nuxu3zmw7t.webp', b'1', 'nova/products/wjzgmykb43nuxu3zmw7t', _binary 0x65375eecd0e65c8daec16c6e3a71ed78),
	(_binary 0x786ed42166704446948396deb3ba8cd1, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022073/nova/products/czbeu17wooq0aiviiwv0.jpg', b'1', 'nova/products/czbeu17wooq0aiviiwv0', _binary 0x12dec48efb5b5ea3852959459002dccd),
	(_binary 0x7b0ff61b38874762b461d955612f68f1, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022004/nova/products/iyrbkwan29khazfohyjf.webp', b'1', 'nova/products/iyrbkwan29khazfohyjf', _binary 0x7900264dec1b5e338697437a8260dfa5),
	(_binary 0x827ac7106aef4575935ad101bbaf12a7, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022993/nova/products/ydpjo55ztrp8ak0wvtvl.jpg', b'1', 'nova/products/ydpjo55ztrp8ak0wvtvl', _binary 0xc2f490931be254b2855e7fd948811d9f),
	(_binary 0x93233f53433446b980b608a828271e0f, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796023552/nova/products/defkn73dslazomsvwelu.jpg', b'1', 'nova/products/defkn73dslazomsvwelu', _binary 0x82f607d6bb7a5a87b2198bbc6b5dc544),
	(_binary 0x95dcd8ab74614dc3ae4adbe3cfad4082, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796023096/nova/products/garw16nhwbzo46k6rgq6.jpg', b'1', 'nova/products/garw16nhwbzo46k6rgq6', _binary 0x7b21cd66b5585172b8363b42d54cff3e),
	(_binary 0x9b15b03ae5c941a093df21e62ea9d3d0, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022476/nova/products/yxppt2musiyktd5hwerb.webp', b'1', 'nova/products/yxppt2musiyktd5hwerb', _binary 0x707d062e5ecb57fca14654cbed678f89),
	(_binary 0xa3bcedae33134bdf82c0777112f298a7, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022039/nova/products/owra0b7jqsixjwfypvlh.jpg', b'1', 'nova/products/owra0b7jqsixjwfypvlh', _binary 0x72fa5bc147ae5f688fb108e6cb116d86),
	(_binary 0xa5587c4350434a0e9a61d7b78e738ab4, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022531/nova/products/tt05btlem9kiepa8vlsl.jpg', b'1', 'nova/products/tt05btlem9kiepa8vlsl', _binary 0x77e7246672f853fc9fd2b28823259ca8),
	(_binary 0xa8f52420f02d46b688fae7ab66051e9e, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796023579/nova/products/obdlcjhuas0zxykqiwrh.webp', b'1', 'nova/products/obdlcjhuas0zxykqiwrh', _binary 0xc66ab15066aa5bd3851a33127753e278),
	(_binary 0xa908ebaebb4e43fc829f3a5903b38613, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022842/nova/products/e3srvcdpirvb60ujozse.jpg', b'1', 'nova/products/e3srvcdpirvb60ujozse', _binary 0x051bed9c44a154449e59474b276c3b05),
	(_binary 0xb162fe72accb40ec978d0b43cfb20ff6, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796023114/nova/products/hkhjpp4krdbcx5tb4rei.jpg', b'1', 'nova/products/hkhjpp4krdbcx5tb4rei', _binary 0xc7f9a3d3dceb5039ae7960d91ea1f194),
	(_binary 0xb7f58b71d8aa42eab1d3d2d51b7fd251, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022682/nova/products/zeoicegx5weocxp4cufw.webp', b'1', 'nova/products/zeoicegx5weocxp4cufw', _binary 0x7c05402f84c35e3bb8af7c1c90f779fc),
	(_binary 0xbdb0807dde7b4caeb301ad2155e4f4a8, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796023244/nova/products/phnyrdlmolxcqfhrzl7u.png', b'1', 'nova/products/phnyrdlmolxcqfhrzl7u', _binary 0xb40c0eaf5ee35aafb6c1d52657057057),
	(_binary 0xbebc0b84fdc347499e72d50c9432daa5, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796023412/nova/products/qwamsq1yk9mbwehd6vha.jpg', b'1', 'nova/products/qwamsq1yk9mbwehd6vha', _binary 0xb77eebf5b8b35df8bb0c6579e26078db),
	(_binary 0xcd23e8b4a008471f9749bff100c4d14b, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022926/nova/products/if1hsst1z2vutfopvgmo.jpg', b'1', 'nova/products/if1hsst1z2vutfopvgmo', _binary 0x3fa8cbce96155bbba28cb524736ae7dc),
	(_binary 0xd17cce55384641b990a5acf27aa941f4, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022165/nova/products/qioxkaifygjprgddfs7x.jpg', b'1', 'nova/products/qioxkaifygjprgddfs7x', _binary 0x067af4b1772e505a86b56cd067226cb7),
	(_binary 0xd41e4ba1af834487a47e8cc46380b056, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796023855/nova/products/lgxdkpayjdnqbkwyvuyn.jpg', b'1', 'nova/products/lgxdkpayjdnqbkwyvuyn', _binary 0xd3f0f1f8205f5c639932dbcdbc4b739d),
	(_binary 0xd885a139dd894cb8babb81f43663aae5, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022549/nova/products/ajtrstn6hruvzqiuza9n.jpg', b'1', 'nova/products/ajtrstn6hruvzqiuza9n', _binary 0xfd435be26b5756c09de507cbf6da0aa3),
	(_binary 0xd9ef39d8bb63452ba4b70740b6eabffe, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022858/nova/products/b9g31b1vk2tsumez6tf9.jpg', b'1', 'nova/products/b9g31b1vk2tsumez6tf9', _binary 0x515c6fbd22bb530eb84af32d829598e6),
	(_binary 0xdbb9219c5a824aa98f2a6f030b7d9f15, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796023511/nova/products/hljdawpmsgq50c6ykkiw.jpg', b'1', 'nova/products/hljdawpmsgq50c6ykkiw', _binary 0x40b93a13dbe95284b5729c70728abc6f),
	(_binary 0xe9f720ee615d45f0bef99726b79f2553, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022460/nova/products/mibpqlrxvxvf4cm9lhvw.webp', b'1', 'nova/products/mibpqlrxvxvf4cm9lhvw', _binary 0x3a0178cd5b595540a520a72c1b173683),
	(_binary 0xeaa30eb01d6c4941bb1f3c4736c2c965, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022228/nova/products/e0wyo3jyt9om4qj1qivy.webp', b'1', 'nova/products/e0wyo3jyt9om4qj1qivy', _binary 0x1454dc99c7e359d4b4f1a345a60c254f),
	(_binary 0xf051f567e7a04a2e8c2f5c56e37f29b9, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796021835/nova/products/lo5p54g8xzpysf6oy9gy.jpg', b'1', 'nova/products/lo5p54g8xzpysf6oy9gy', _binary 0x02396ffede9e546c8388fd9b451e76c7),
	(_binary 0xf0b38b14712848d6bb90f934bf0689e1, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022283/nova/products/aptzydhfenzyflrslfs7.jpg', b'1', 'nova/products/aptzydhfenzyflrslfs7', _binary 0x1f46cff9a89c56e8b1157eb6791009b3),
	(_binary 0xf37e7d7f8d384d6ea70e971bc32abb8e, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796023222/nova/products/t4ghspq88qh69hpulrqj.png', b'1', 'nova/products/t4ghspq88qh69hpulrqj', _binary 0x901bb5686dab555db8332fbd1cc0c9d4),
	(_binary 0xf761c1d677f54edbb76cc7cf7dad4a52, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022257/nova/products/ibvykdl3n6ypaxxdy0g9.jpg', b'1', 'nova/products/ibvykdl3n6ypaxxdy0g9', _binary 0x1b25adf177535bcba238ff579cac4eb6),
	(_binary 0xf9897df202f241988864d228636a4281, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796023147/nova/products/xekekrdrvc6lotlusyx1.jpg', b'1', 'nova/products/xekekrdrvc6lotlusyx1', _binary 0xd7d5b5af6dc65a68bcc57952864e75b4),
	(_binary 0xffacfb47c2d34fb9b74a61ee781be057, 'https://res.cloudinary.com/zybbgsda/image/upload/v1796022305/nova/products/e6fpmsmovadxdy1vu84p.jpg', b'1', 'nova/products/e6fpmsmovadxdy1vu84p', _binary 0x32c2a5a65c985b74b0716f15ab54ee1d);

-- Dumping structure for table nova.products
CREATE TABLE IF NOT EXISTS `products` (
  `product_id` binary(16) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `price` decimal(38,2) DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE','OUT_OF_STOCK') DEFAULT NULL,
  `stock` int DEFAULT NULL,
  `brand_id` binary(16) DEFAULT NULL,
  `category_id` binary(16) DEFAULT NULL,
  PRIMARY KEY (`product_id`),
  KEY `FKa3a4mpsfdf4d2y6r8ra3sc8mv` (`brand_id`),
  KEY `FKog2rp4qthbtt2lfyhfo32lsw9` (`category_id`),
  CONSTRAINT `FKa3a4mpsfdf4d2y6r8ra3sc8mv` FOREIGN KEY (`brand_id`) REFERENCES `brands` (`brand_id`),
  CONSTRAINT `FKog2rp4qthbtt2lfyhfo32lsw9` FOREIGN KEY (`category_id`) REFERENCES `categories` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.products: ~0 rows (approximately)
INSERT INTO `products` (`product_id`, `created_at`, `description`, `name`, `price`, `status`, `stock`, `brand_id`, `category_id`) VALUES
	(_binary 0x02396ffede9e546c8388fd9b451e76c7, '2026-02-03 13:53:01.000000', 'Màn hình văn phòng 24 inch FHD IPS, 100Hz, AMD FreeSync, viền mỏng. Giá rẻ, dùng văn phòng và học tập.', 'LG 24MR400-B 24 inch IPS 100Hz', 2290000.00, 'INACTIVE', 40, _binary 0xe3efc59c3dc55f7f90307e574803bb48, _binary 0x8c8f6c5a6c365b0b80a5d0872bf47004),
	(_binary 0x035f1f2240e95653a1aad8dab8efc705, '2026-02-03 13:53:01.000000', 'Màn hình gaming 24 inch FHD IPS 165Hz. (Ngừng kinh doanh - dùng để test sản phẩm INACTIVE).', 'Acer Nitro VG240Y 24 inch 165Hz', 3290000.00, 'INACTIVE', 0, _binary 0xf65dd0eaa0cd55379c7ebccd1757106c, _binary 0x8c8f6c5a6c365b0b80a5d0872bf47004),
	(_binary 0x051bed9c44a154449e59474b276c3b05, '2026-02-03 13:53:01.000000', 'Mainboard micro-ATX socket LGA1700, chipset B760, hỗ trợ RAM DDR4, WiFi 6, khe M.2 NVMe. Hợp với Intel Gen 12/13/14.', 'ASUS PRIME B760M-A WIFI D4', 3290000.00, 'ACTIVE', 9, _binary 0x2e5a7a26a2c95ce09eab06a88f595a51, _binary 0xf84f5f1364725c5797584541319ddf4d),
	(_binary 0x067af4b1772e505a86b56cd067226cb7, '2026-02-03 13:53:01.000000', 'Tai nghe gaming không dây nhẹ 165g, Lightspeed + Bluetooth, mic tích hợp. Dùng được cho game, học online, nghe nhạc.', 'Logitech G435 Lightspeed Wireless', 1590000.00, 'INACTIVE', 19, _binary 0x6f372e2c8ce95d5bb1ed3f74506e17e3, _binary 0x19a60af0fd875791badc0d4a8e923d1c),
	(_binary 0x12dec48efb5b5ea3852959459002dccd, '2026-02-03 13:53:01.000000', 'Laptop gaming hiệu năng cao. Intel Core i7-12700H, RAM 16GB, SSD 512GB, NVIDIA RTX 4060 8GB, màn 15.6 inch FHD 144Hz, độ bền chuẩn quân đội. Chơi game AAA, dựng video, render 3D.', 'ASUS TUF Gaming F15 FX507ZV4', 27990000.00, 'ACTIVE', 6, _binary 0x2e5a7a26a2c95ce09eab06a88f595a51, _binary 0xbbd7068a03ff5518a545bf51c2063b40),
	(_binary 0x1454dc99c7e359d4b4f1a345a60c254f, '2026-02-03 13:53:01.000000', 'Laptop văn phòng mỏng nhẹ. Intel Core i5-1335U, RAM 16GB, SSD 512GB, màn 15.6 inch FHD, nặng 1.8kg. Làm việc Office, duyệt web, học online.', 'Acer Aspire 5 A515-58P', 14490000.00, 'ACTIVE', 30, _binary 0xf65dd0eaa0cd55379c7ebccd1757106c, _binary 0xbbd7068a03ff5518a545bf51c2063b40),
	(_binary 0x1b25adf177535bcba238ff579cac4eb6, '2026-02-03 13:53:01.000000', 'Laptop văn phòng tầm trung. AMD Ryzen 5 7520U, RAM 8GB, SSD 512GB, màn 15.6 inch FHD. Pin tốt, giá hợp lý.', 'Lenovo IdeaPad Slim 3 15AMN8', 12490000.00, 'ACTIVE', 20, _binary 0x7ab02fa6b6a95a7ca9bbf33919757238, _binary 0xbbd7068a03ff5518a545bf51c2063b40),
	(_binary 0x1f46cff9a89c56e8b1157eb6791009b3, '2026-02-03 13:53:01.000000', 'Card đồ họa AMD Radeon RX 7600 8GB GDDR6. Chơi game 1080p, giá tốt hơn RTX 4060. Khuyến nghị nguồn 550W.', 'ASUS Dual Radeon RX 7600 8GB', 6490000.00, 'ACTIVE', 8, _binary 0x2e5a7a26a2c95ce09eab06a88f595a51, _binary 0x882c3b287ffb55a19080cd8ed09b8458),
	(_binary 0x32c2a5a65c985b74b0716f15ab54ee1d, '2026-02-03 13:53:01.000000', 'Mini PC nhỏ gọn chip Apple M2, RAM 8GB, SSD 256GB. Tiết kiệm điện, phù hợp văn phòng, lập trình, học tập.', 'Apple Mac mini M2 8GB/256GB', 14990000.00, 'ACTIVE', 7, _binary 0xb7cbd4a77b4e5d1caf3d6104451ae9d4, _binary 0x82bc427468585d3fa1fa0a2afcf5e26e),
	(_binary 0x33e2fb33a534552788d88524e711dbf9, '2026-02-03 13:53:01.000000', 'Tai nghe gaming không dây cao cấp, Dolby Atmos, mic broadcast, pin 20 giờ.', 'Corsair HS80 RGB Wireless', 3290000.00, 'ACTIVE', 7, _binary 0xb00bd4bc813c54cb8c6d866799717bf9, _binary 0x19a60af0fd875791badc0d4a8e923d1c),
	(_binary 0x37f2ae7338e5551c9896920bf713fe40, '2026-02-03 13:53:01.000000', 'Card đồ họa NVIDIA RTX 4070 SUPER 12GB GDDR6X, DLSS 3. Chơi game 2K/4K, render. Khuyến nghị nguồn 650W.', 'Gigabyte RTX 4070 SUPER WINDFORCE OC 12GB', 16990000.00, 'ACTIVE', 0, _binary 0x1262ebcd6df45a27ac5d7496dcec8ffe, _binary 0x882c3b287ffb55a19080cd8ed09b8458),
	(_binary 0x3a0178cd5b595540a520a72c1b173683, '2026-02-03 13:53:01.000000', 'Laptop mỏng nhẹ 1.24kg, chip Apple M2, RAM 8GB, SSD 256GB, màn Liquid Retina 13.6 inch, pin tới 18 giờ. Phù hợp văn phòng, sáng tạo nội dung nhẹ, di chuyển nhiều.', 'Apple MacBook Air 13 M2 8GB/256GB', 24990000.00, 'ACTIVE', 10, _binary 0xb7cbd4a77b4e5d1caf3d6104451ae9d4, _binary 0xbbd7068a03ff5518a545bf51c2063b40),
	(_binary 0x3fa8cbce96155bbba28cb524736ae7dc, '2026-02-03 13:53:01.000000', 'Màn hình gaming 27 inch 2K (QHD) VA cong 1000R, 144Hz, 1ms, FreeSync Premium. Phù hợp game FPS và giải trí.', 'Samsung Odyssey G5 27 inch QHD 144Hz', 6490000.00, 'ACTIVE', 14, _binary 0x7f04736d1d6c51428ac67ed8fa702179, _binary 0x8c8f6c5a6c365b0b80a5d0872bf47004),
	(_binary 0x40b93a13dbe95284b5729c70728abc6f, '2026-02-03 13:53:01.000000', 'SSD M.2 NVMe 2TB, đọc 7450MB/s, ghi 6900MB/s. Cao cấp cho dựng phim, workstation.', 'Samsung 990 PRO 2TB NVMe PCIe 4.0', 5490000.00, 'ACTIVE', 4, _binary 0x7f04736d1d6c51428ac67ed8fa702179, _binary 0xf65a6d7bdab25c58bf48182776f1c57a),
	(_binary 0x44c2348ae41552e48f4db61654f9c31d, '2026-02-03 13:53:01.000000', 'CPU 20 nhân 28 luồng, xung nhịp tối đa 5.6GHz, socket LGA1700, mở khóa ép xung. Dành cho gaming cao cấp, dựng phim, render.', 'Intel Core i7-14700K', 10990000.00, 'ACTIVE', 6, _binary 0x8f8535448bf3533783335ab7ba990b7f, _binary 0x63980bb4383e5f26ba449aa22ce3dec8),
	(_binary 0x4f650f074c9257ec9d2e123a5854f557, '2026-02-03 13:53:01.000000', 'CPU 10 nhân 16 luồng, xung nhịp tối đa 4.7GHz, socket LGA1700, không có iGPU (cần card rời). Phù hợp PC gaming tầm trung.', 'Intel Core i5-14400F', 5190000.00, 'ACTIVE', 20, _binary 0x8f8535448bf3533783335ab7ba990b7f, _binary 0x63980bb4383e5f26ba449aa22ce3dec8),
	(_binary 0x515c6fbd22bb530eb84af32d829598e6, '2026-02-03 13:53:01.000000', 'Mainboard micro-ATX socket AM5, chipset B650, RAM DDR5, WiFi 6E, PCIe 4.0 M.2. Hợp với AMD Ryzen 7000.', 'Gigabyte B650M AORUS ELITE AX', 4690000.00, 'ACTIVE', 9, _binary 0x1262ebcd6df45a27ac5d7496dcec8ffe, _binary 0xf84f5f1364725c5797584541319ddf4d),
	(_binary 0x57df53cf16d654d8bea3fa0d1891fe92, '2026-02-03 13:53:01.000000', 'Chuột không dây cao cấp cho công việc, 8000 DPI, con lăn MagSpeed, click yên tĩnh, kết nối 3 thiết bị. Phù hợp designer và dân văn phòng.', 'Logitech MX Master 3S', 2490000.00, 'ACTIVE', 13, _binary 0x6f372e2c8ce95d5bb1ed3f74506e17e3, _binary 0x111db980ecb35b4e8590d379d6d3a9c4),
	(_binary 0x5cfe15dbf65a57bfbb00b5a1d5cacd78, '2026-02-03 13:53:01.000000', 'Laptop văn phòng, học tập. CPU Intel Core i5-1235U, RAM 16GB, SSD 512GB, màn 15.6 inch FHD IPS, nặng 1.7kg, pin 42Wh. Phù hợp sinh viên, nhân viên văn phòng.', 'ASUS Vivobook 15 X1504ZA', 13990000.00, 'ACTIVE', 25, _binary 0x2e5a7a26a2c95ce09eab06a88f595a51, _binary 0xbbd7068a03ff5518a545bf51c2063b40),
	(_binary 0x60473e3c440d55fd9610888ba8a27d4f, '2026-02-03 13:53:01.000000', 'Chuột gaming không dây siêu nhẹ 82g, cảm biến 30K DPI, pin 280 giờ. Dành cho game FPS.', 'Razer Viper V3 HyperSpeed', 1690000.00, 'OUT_OF_STOCK', 0, _binary 0x259d6367ffba5dc68f1e8b6faa1d7119, _binary 0x111db980ecb35b4e8590d379d6d3a9c4),
	(_binary 0x61aac843af895811b6b5f05c7e389d31, '2026-02-03 13:53:01.000000', 'Laptop 14 inch nhỏ gọn. AMD Ryzen 5 7530U, RAM 16GB, SSD 512GB, màn FHD IPS, nặng 1.4kg. Phù hợp di chuyển nhiều.', 'HP Pavilion 14-eh1000', 15990000.00, 'ACTIVE', 12, _binary 0xb5dd19d7917f589ca6f1f369f3c2e12d, _binary 0xbbd7068a03ff5518a545bf51c2063b40),
	(_binary 0x65375eecd0e65c8daec16c6e3a71ed78, '2026-02-03 13:53:01.000000', 'Laptop giá rẻ cho sinh viên. Intel Core i3-1215U, RAM 8GB, SSD 256GB, màn 15.6 inch FHD 120Hz. Tác vụ cơ bản, học tập.', 'Dell Inspiron 15 3520', 10490000.00, 'ACTIVE', 18, _binary 0x2f54834ee1d752cdad0f23ba49dd9213, _binary 0xbbd7068a03ff5518a545bf51c2063b40),
	(_binary 0x707d062e5ecb57fca14654cbed678f89, '2026-02-03 13:53:01.000000', 'Laptop chuyên đồ họa, dựng video. Chip Apple M3 Pro, RAM 18GB, SSD 512GB, màn Liquid Retina XDR 14.2 inch. Hiệu năng cao cho designer, editor.', 'Apple MacBook Pro 14 M3 Pro 18GB/512GB', 49990000.00, 'OUT_OF_STOCK', 0, _binary 0xb7cbd4a77b4e5d1caf3d6104451ae9d4, _binary 0xbbd7068a03ff5518a545bf51c2063b40),
	(_binary 0x7223d555582b506f9ba5183b1aac7b54, '2026-02-03 13:53:01.000000', 'Bàn phím cơ 75% không dây Bluetooth, hot-swap, switch Gateron, tương thích Windows/macOS. Gọn gàng, dùng văn phòng và lập trình.', 'Keychron K2 V2 Bluetooth RGB', 2190000.00, 'ACTIVE', 22, _binary 0x7aab88b504aa5438b9036013a8013f83, _binary 0xaae8233ddfc05899a22ddbeae5d3e67c),
	(_binary 0x72fa5bc147ae5f688fb108e6cb116d86, '2026-02-03 13:53:01.000000', 'Laptop gaming cao cấp. Intel Core i7-13620H, RAM 16GB, SSD 1TB, NVIDIA RTX 4060 8GB, màn 15.6 inch FHD 144Hz. Chơi game nặng, đồ họa, lập trình.', 'MSI Katana 15 B13VFK', 31990000.00, 'ACTIVE', 4, _binary 0x77fd31a13ad5594890a4b44d6ab73860, _binary 0xbbd7068a03ff5518a545bf51c2063b40),
	(_binary 0x7573a07df7415c959ade3397d8b260f7, '2026-02-03 13:53:01.000000', 'Chuột gaming có dây giá rẻ, 8000 DPI, RGB, 6 nút. Phù hợp học sinh, sinh viên, chơi game cơ bản.', 'Logitech G102 Lightsync', 399000.00, 'ACTIVE', 59, _binary 0x6f372e2c8ce95d5bb1ed3f74506e17e3, _binary 0x111db980ecb35b4e8590d379d6d3a9c4),
	(_binary 0x77e7246672f853fc9fd2b28823259ca8, '2026-02-03 13:53:01.000000', 'Bàn phím cơ gaming full-size, switch Cherry MX Red, khung nhôm, RGB, polling 8000Hz.', 'Corsair K70 RGB PRO', 3490000.00, 'ACTIVE', 11, _binary 0xb00bd4bc813c54cb8c6d866799717bf9, _binary 0xaae8233ddfc05899a22ddbeae5d3e67c),
	(_binary 0x7900264dec1b5e338697437a8260dfa5, '2026-02-03 13:53:01.000000', 'PC gaming lắp sẵn. Intel Core i5-14400F, RAM 16GB DDR5, SSD 512GB NVMe, NVIDIA RTX 4060 8GB. Chơi game 1080p cài đặt cao.', 'MSI MAG Codex R2 Gaming PC', 24990000.00, 'ACTIVE', 5, _binary 0x77fd31a13ad5594890a4b44d6ab73860, _binary 0x82bc427468585d3fa1fa0a2afcf5e26e),
	(_binary 0x7b21cd66b5585172b8363b42d54cff3e, '2026-02-03 13:53:01.000000', 'Nguồn 650W chuẩn 80 Plus Bronze, đủ cho PC dùng RTX 4060 / RX 7600.', 'Corsair CX650 650W 80 Plus Bronze', 1390000.00, 'ACTIVE', 17, _binary 0xb00bd4bc813c54cb8c6d866799717bf9, _binary 0xbe206541f5bb50ba87aebac0e96f7397),
	(_binary 0x7c05402f84c35e3bb8af7c1c90f779fc, '2026-02-03 13:53:01.000000', 'Chuột không dây click êm, pin 24 tháng, dùng văn phòng.', 'Logitech M331 Silent Plus', 329000.00, 'ACTIVE', 45, _binary 0x6f372e2c8ce95d5bb1ed3f74506e17e3, _binary 0x111db980ecb35b4e8590d379d6d3a9c4),
	(_binary 0x82f607d6bb7a5a87b2198bbc6b5dc544, '2026-02-03 13:53:01.000000', 'SSD SATA III 2.5 inch dung lượng 500GB, đọc 560MB/s. Nâng cấp laptop/PC cũ.', 'Samsung 870 EVO 500GB SATA', 1390000.00, 'ACTIVE', 25, _binary 0x7f04736d1d6c51428ac67ed8fa702179, _binary 0xf65a6d7bdab25c58bf48182776f1c57a),
	(_binary 0x83d2b61e847b5f13a43dcf655c134635, '2026-02-03 13:53:01.000000', 'Laptop cao cấp siêu nhẹ 1.2kg. Intel Core Ultra 7 155H, RAM 16GB, SSD 512GB, màn 13.4 inch FHD+ viền mỏng. Dành cho doanh nhân, người dùng cần sang trọng và di động.', 'Dell XPS 13 9340', 38990000.00, 'ACTIVE', 3, _binary 0x2f54834ee1d752cdad0f23ba49dd9213, _binary 0xbbd7068a03ff5518a545bf51c2063b40),
	(_binary 0x840d4a4ba4285b44b8b119b9482c6790, '2026-02-03 13:53:01.000000', 'Vỏ case ATX mặt lưới thoáng khí, hỗ trợ tản nhiệt nước 360mm, đi kèm 2 quạt 120mm.', 'Corsair 4000D Airflow Mid-Tower', 2190000.00, 'ACTIVE', 12, _binary 0xb00bd4bc813c54cb8c6d866799717bf9, _binary 0x3eca08f6d05157ec88a95ffdf61c7dce),
	(_binary 0x8785ddb1c0b75728aad91fd481d939d9, '2026-02-03 13:53:01.000000', 'Card đồ họa NVIDIA RTX 4060 8GB GDDR6, hỗ trợ DLSS 3. Chơi game 1080p max setting. Khuyến nghị nguồn 550W.', 'MSI GeForce RTX 4060 VENTUS 2X 8GB', 8490000.00, 'ACTIVE', 10, _binary 0x77fd31a13ad5594890a4b44d6ab73860, _binary 0x882c3b287ffb55a19080cd8ed09b8458),
	(_binary 0x901bb5686dab555db8332fbd1cc0c9d4, '2026-02-03 13:53:01.000000', 'RAM DDR4 16GB (1x16GB), bus 3200MHz. Hợp mainboard DDR4 như B760M DDR4.', 'Kingston Fury Beast 16GB DDR4 3200MHz', 990000.00, 'ACTIVE', 28, _binary 0xccc94da1749456c185cc592db7805de0, _binary 0x4fe4f052653455c8b6a0396c714b5f27),
	(_binary 0x93da332f42b55a64a6729b96f8d144ec, '2026-02-03 13:53:01.000000', 'Bàn phím cơ gaming full-size, switch Razer Green, RGB Chroma, 6 phím macro. Dành cho game thủ.', 'Razer BlackWidow V4 X', 3990000.00, 'ACTIVE', 8, _binary 0x259d6367ffba5dc68f1e8b6faa1d7119, _binary 0xaae8233ddfc05899a22ddbeae5d3e67c),
	(_binary 0xb40c0eaf5ee35aafb6c1d52657057057, '2026-02-03 13:53:01.000000', 'Bộ RAM DDR5 32GB kit 2x16GB, bus 6000MHz, tản nhiệt nhôm. Dành cho gaming, đồ họa, đa nhiệm nặng.', 'Corsair Vengeance 32GB (2x16GB) DDR5 6000MHz', 3290000.00, 'ACTIVE', 10, _binary 0xb00bd4bc813c54cb8c6d866799717bf9, _binary 0x4fe4f052653455c8b6a0396c714b5f27),
	(_binary 0xb77eebf5b8b35df8bb0c6579e26078db, '2026-02-03 13:53:01.000000', 'Router WiFi 6 băng tần kép, tốc độ AX3000, cổng Gigabit. Phù hợp gia đình, văn phòng nhỏ.', 'TP-Link Archer AX55 WiFi 6 AX3000', 1790000.00, 'ACTIVE', 20, _binary 0xff06622adffd58099fccd53bf6693a6a, _binary 0xf608379004245153b57bd378c0b3f7b9),
	(_binary 0xbb5b593e6a345be88fe0183ae00963f0, '2026-02-03 13:53:01.000000', 'CPU 6 nhân 12 luồng, tối đa 5.1GHz, socket AM5, hỗ trợ DDR5, có iGPU. Gaming và đa nhiệm tầm trung.', 'AMD Ryzen 5 7600', 5290000.00, 'ACTIVE', 14, _binary 0xa197f0d1710e5ddaa868c906ada5c710, _binary 0x63980bb4383e5f26ba449aa22ce3dec8),
	(_binary 0xc2044f0dee855b7ea63fe70936f44860, '2026-02-03 13:53:01.000000', 'Màn hình đồ họa 27 inch 4K IPS Black, phủ 100% sRGB, 98% DCI-P3, USB-C 90W. Dành cho designer, nhiếp ảnh, dựng video.', 'Dell UltraSharp U2723QE 27 inch 4K', 13990000.00, 'ACTIVE', 5, _binary 0x2f54834ee1d752cdad0f23ba49dd9213, _binary 0x8c8f6c5a6c365b0b80a5d0872bf47004),
	(_binary 0xc2f490931be254b2855e7fd948811d9f, '2026-02-03 13:53:01.000000', 'Màn hình gaming 27 inch 2K IPS, 165Hz, 1ms, G-Sync Compatible, HDR10. Màu đẹp, tần số quét cao.', 'ASUS TUF Gaming VG27AQ 27 inch QHD 165Hz', 7490000.00, 'ACTIVE', 10, _binary 0x2e5a7a26a2c95ce09eab06a88f595a51, _binary 0x8c8f6c5a6c365b0b80a5d0872bf47004),
	(_binary 0xc66ab15066aa5bd3851a33127753e278, '2026-02-03 13:53:01.000000', 'SSD M.2 NVMe 1TB, đọc tối đa 3500MB/s. Giá tốt, phù hợp phổ thông, gaming.', 'Kingston NV2 1TB NVMe PCIe 4.0', 1790000.00, 'ACTIVE', 28, _binary 0xccc94da1749456c185cc592db7805de0, _binary 0xf65a6d7bdab25c58bf48182776f1c57a),
	(_binary 0xc7f9a3d3dceb5039ae7960d91ea1f194, '2026-02-03 13:53:01.000000', 'Nguồn 750W 80 Plus Gold full modular, hỗ trợ PCIe 5.0, hợp card RTX 4070 SUPER trở lên.', 'MSI MAG A750GL PCIE5 750W 80 Plus Gold', 2290000.00, 'ACTIVE', 9, _binary 0x77fd31a13ad5594890a4b44d6ab73860, _binary 0xbe206541f5bb50ba87aebac0e96f7397),
	(_binary 0xd3f0f1f8205f5c639932dbcdbc4b739d, '2026-02-03 13:53:01.000000', 'Tai nghe gaming có dây, driver 50mm, âm thanh 7.1 surround, mic cardioid. Đeo thoải mái, chơi game FPS.', 'Razer BlackShark V2 X', 1490000.00, 'ACTIVE', 16, _binary 0x259d6367ffba5dc68f1e8b6faa1d7119, _binary 0x19a60af0fd875791badc0d4a8e923d1c),
	(_binary 0xd792e8267cdd5fe9adbf9fb067bfcd75, '2026-02-03 13:53:01.000000', 'Màn hình 27 inch 4K IPS, HDR400, USB-C 96W, phủ 95% DCI-P3. Phù hợp đồ họa, làm việc đa nhiệm.', 'LG 27UP850N 27 inch 4K IPS', 9990000.00, 'ACTIVE', 6, _binary 0xe3efc59c3dc55f7f90307e574803bb48, _binary 0x8c8f6c5a6c365b0b80a5d0872bf47004),
	(_binary 0xd7d5b5af6dc65a68bcc57952864e75b4, '2026-02-03 13:53:01.000000', 'PC văn phòng. Intel Core i5-12400, RAM 8GB, SSD 256GB, Windows 11. Dùng cho văn phòng, kế toán, cửa hàng.', 'Dell Vostro 3710 Tower', 13490000.00, 'ACTIVE', 9, _binary 0x2f54834ee1d752cdad0f23ba49dd9213, _binary 0x82bc427468585d3fa1fa0a2afcf5e26e),
	(_binary 0xe985770287c55069a95f268460436b2c, '2026-02-03 13:53:01.000000', 'Router WiFi băng tần kép AC1200, 4 anten, cổng Gigabit. Giá rẻ.', 'TP-Link Archer C6 AC1200', 890000.00, 'ACTIVE', 33, _binary 0xff06622adffd58099fccd53bf6693a6a, _binary 0xf608379004245153b57bd378c0b3f7b9),
	(_binary 0xe99ee7ca904154a9826ff56e13f28fe4, '2026-02-03 13:53:01.000000', 'Laptop gaming tầm trung. Intel Core i5-12450H, RAM 16GB, SSD 512GB, NVIDIA RTX 3050 6GB, màn 15.6 inch FHD 144Hz. Chơi game eSports, học đồ họa cơ bản.', 'Lenovo LOQ 15IAX9', 20990000.00, 'ACTIVE', 8, _binary 0x7ab02fa6b6a95a7ca9bbf33919757238, _binary 0xbbd7068a03ff5518a545bf51c2063b40),
	(_binary 0xf097b6467b215f0989a6a359a6d2103f, '2026-02-03 13:53:01.000000', 'RAM DDR5 dung lượng 16GB (1x16GB), bus 5600MHz, dùng cho PC. Phù hợp mainboard hỗ trợ DDR5.', 'Kingston Fury Beast 16GB DDR5 5600MHz', 1490000.00, 'ACTIVE', 35, _binary 0xccc94da1749456c185cc592db7805de0, _binary 0x4fe4f052653455c8b6a0396c714b5f27),
	(_binary 0xfd435be26b5756c09de507cbf6da0aa3, '2026-02-03 13:53:01.000000', 'Bàn phím văn phòng không dây cao cấp, phím phẳng yên tĩnh, đèn nền thông minh, kết nối 3 thiết bị. Dành cho dân văn phòng, lập trình viên.', 'Logitech MX Keys S', 2790000.00, 'ACTIVE', 15, _binary 0x6f372e2c8ce95d5bb1ed3f74506e17e3, _binary 0xaae8233ddfc05899a22ddbeae5d3e67c);

-- Dumping structure for table nova.receipts
CREATE TABLE IF NOT EXISTS `receipts` (
  `receipt_id` binary(16) NOT NULL,
  `amount` decimal(38,2) DEFAULT NULL,
  `note` varchar(255) DEFAULT NULL,
  `payment_id` binary(16) DEFAULT NULL,
  PRIMARY KEY (`receipt_id`),
  UNIQUE KEY `UKs30efaw8xbp2u5rsvod3csf16` (`payment_id`),
  CONSTRAINT `FKecr3sh9ed2cda7v8n3gyy7530` FOREIGN KEY (`payment_id`) REFERENCES `payments` (`payment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.receipts: ~0 rows (approximately)
INSERT INTO `receipts` (`receipt_id`, `amount`, `note`, `payment_id`) VALUES
	(_binary 0x43436707140e5a0795edaceb2079347c, 39015000.00, 'Thanh toán qua CASH', _binary 0xd103c08ef04352d88c4efbf69c438911),
	(_binary 0x4f7ff84c4b525e84be68d8f282832f68, 17495000.00, 'Thanh toán qua CASH', _binary 0x0c8edb5ad54157c788c4776f7f731403),
	(_binary 0x51dbe09e3a84559cb40bc4f90269bbd1, 17295000.00, 'Thanh toán qua CASH', _binary 0xe4c2c3643d1754e39af59126d014295b),
	(_binary 0x54672f64322452b5897aab0554edfd91, 28005000.00, 'Thanh toán qua CREDIT_CARD', _binary 0xef70a2aeda7758efb613cf017ba5c9f6),
	(_binary 0x5c99a8b137a9511898f38285a81a2d4b, 28005000.00, 'Thanh toán qua CREDIT_CARD', _binary 0xb2911e3d7caf57b19227b5909c0ef38e),
	(_binary 0x6a39e6bf933f5a6d919a556f389c6182, 3395000.00, 'Thanh toán qua CASH', _binary 0xf0074101bee3533e9a3a5c142d4de66a),
	(_binary 0x71a8a4b8a97c51d2ad10b23ad70ccd75, 25015000.00, 'Thanh toán qua CREDIT_CARD', _binary 0x5397fd587854547d85b39b244242d891),
	(_binary 0x7472eebe03bf59fc97f36145dbd20b7f, 24335000.00, 'Thanh toán qua CASH', _binary 0x0538cf99b9d550aba6a24ab56dda86a0),
	(_binary 0x960c3bc1ad735a41ad1d85e6fadb287e, 23985000.00, 'Thanh toán qua CREDIT_CARD', _binary 0x74770efc90885379baf24e7bda58f554),
	(_binary 0xc38751c6423e5480b33cf92825040127, 25025000.00, 'Thanh toán qua CREDIT_CARD', _binary 0xa53516453fbd5e5aa110c530c25c1bc9),
	(_binary 0xd00a33a397a04ac5970ba7cef3764e5e, 2505000.00, 'Thanh toán qua CREDIT_CARD', _binary 0xd8c30dd687b44702bbb030bcc40df1d7),
	(_binary 0xd655a8cff9a755a5805951bea041d6dd, 16005000.00, 'Thanh toán qua CREDIT_CARD', _binary 0x457066b9228d58f18112506fcaead249),
	(_binary 0xde10bbd73af655f9998ce7509eac74b4, 11185000.00, 'Thanh toán qua CREDIT_CARD', _binary 0xf164d1d6247856e4a8b775820f300df4),
	(_binary 0xec0e3d14a0f95b3c81073497f4962e2d, 28803000.00, 'Thanh toán qua CASH', _binary 0x46d25645e5eb52018cfee77386f77102);

-- Dumping structure for table nova.refresh_token
CREATE TABLE IF NOT EXISTS `refresh_token` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `expiry_time` datetime(6) NOT NULL,
  `revoked` bit(1) NOT NULL,
  `token_id` varchar(255) NOT NULL,
  `user_id` binary(16) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKep06s0x3kup0ymju5ha8oqj87` (`token_id`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.refresh_token: ~0 rows (approximately)
INSERT INTO `refresh_token` (`id`, `expiry_time`, `revoked`, `token_id`, `user_id`) VALUES
	(1, '2026-12-30 13:56:17.970414', b'1', '3e2e2999-afd0-4f7c-90cd-8779f8f09faf', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(2, '2026-12-30 13:56:49.835376', b'1', '36caef5d-59f1-4bff-952d-74b309da3ca9', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(3, '2026-12-30 14:55:21.820814', b'1', '47999b5b-ce7a-46ca-95ff-8213a6036736', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(4, '2026-12-30 15:23:14.496036', b'1', '5e15a2ac-8823-43c2-8299-c67d1bd0696e', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(5, '2026-12-30 15:35:36.035486', b'0', 'bcbdcbf6-016a-4638-b974-1e343e748d0c', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(6, '2026-12-30 15:59:29.848093', b'0', 'f521b199-9dce-4a7d-8e53-b79649f8712f', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(7, '2026-12-30 17:08:13.109454', b'0', '5f0cf1fc-1248-4adc-9d19-f48795e59b8c', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(8, '2026-12-30 20:04:51.694279', b'1', '2dd7f9d3-1c4f-4510-aaef-6dda7a9f9e53', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(9, '2026-12-30 21:23:50.391654', b'1', '94886a36-cfce-470e-a399-74f2049768a9', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(10, '2026-12-30 21:24:23.856085', b'0', '635656ff-c6e4-46a5-a7c8-1bdbf30648cc', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(11, '2026-12-31 09:07:55.025154', b'1', '40db7cad-a4a6-48e8-9e68-19134db374ba', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(12, '2026-12-31 09:58:53.399081', b'0', '6b5bd9db-cedd-4179-a7dd-604a60c6313a', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(13, '2026-12-31 10:01:42.258029', b'1', '4a72993e-8085-4b97-9f5c-7623160f5a31', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(14, '2026-12-31 10:02:30.431053', b'1', 'f313add9-5221-4bd4-ab14-b79ebf23159f', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(15, '2026-12-31 10:11:23.012460', b'1', '979e3670-6406-4f20-9545-e3a2d4c7abcc', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(16, '2026-12-31 10:15:15.980105', b'1', '687aabe0-57d8-4efc-9496-3401fa70e0bc', _binary 0x0dc4b6a24b1e4dbabdb9cba9e80990f2),
	(17, '2026-12-31 10:15:54.203345', b'1', '514b8b55-66e8-4290-9dab-27604441d11e', _binary 0x0dc4b6a24b1e4dbabdb9cba9e80990f2),
	(18, '2026-12-31 10:16:08.047271', b'0', '27e1b4c1-84a5-4248-bba3-e90db0f88562', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(19, '2026-12-31 10:18:00.768526', b'1', 'e4170953-ed28-450d-a1bb-fb6b03694436', _binary 0x9f268ae062f8474082397f547bcdaeb6),
	(20, '2026-12-31 10:22:40.248027', b'0', '30dce09a-f51a-4f04-9b3d-b192e117197a', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(21, '2026-12-31 10:25:02.078505', b'1', 'f566e2e2-490a-44ae-bb2e-83b91c25920c', _binary 0x0dc4b6a24b1e4dbabdb9cba9e80990f2),
	(22, '2026-12-31 10:27:58.509849', b'0', 'fb0d586f-eded-46f7-9ab7-da878e7243b3', _binary 0x9f268ae062f8474082397f547bcdaeb6),
	(23, '2026-12-31 10:35:07.918350', b'0', 'ba2a4d26-ad4a-4307-acf1-54d5815a6d78', _binary 0x9f268ae062f8474082397f547bcdaeb6),
	(24, '2026-12-31 10:49:42.419182', b'1', '3c82f68c-1044-4186-859d-1a76b20bee5d', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(25, '2026-12-31 10:51:55.557459', b'0', 'fdc54c08-237b-4849-bce9-3f772c8e8796', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(26, '2026-12-31 10:56:27.734072', b'1', '0ca72200-381a-4c71-bfa9-b7409914268b', _binary 0x9f268ae062f8474082397f547bcdaeb6),
	(27, '2026-12-31 10:57:21.569145', b'1', '8b0ec62c-a65d-44e3-83bd-d8fa2a8e0ce1', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(28, '2026-12-31 10:58:24.983539', b'1', '620975a2-5f47-4dc7-ba05-eced641dfa5c', _binary 0x7e80843770ec479da197696b6a4c8ab4),
	(29, '2026-12-31 10:58:37.734705', b'0', 'b29cf449-a641-4f1a-bf41-9fd77e64f399', _binary 0x7db2a4cc85d041858a32d9a7d1fce5ab),
	(30, '2026-12-31 11:01:50.659467', b'0', 'c9b50315-9abb-40b4-8011-adf685e83c58', _binary 0x56ac3ba3e6a94a7a85d3ce0d25909932);

-- Dumping structure for table nova.registration_otp
CREATE TABLE IF NOT EXISTS `registration_otp` (
  `id` binary(16) NOT NULL,
  `address` varchar(255) DEFAULT NULL,
  `attempts` int NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `email` varchar(255) NOT NULL,
  `expiry_time` datetime(6) DEFAULT NULL,
  `full_name` varchar(255) DEFAULT NULL,
  `otp_hash` varchar(255) DEFAULT NULL,
  `password_hash` varchar(255) DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `role` enum('CUSTOMER','MANAGER') DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK5e38umc4db1w9nwbac049jr4h` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.registration_otp: ~0 rows (approximately)

-- Dumping structure for table nova.shippings
CREATE TABLE IF NOT EXISTS `shippings` (
  `shipping_id` binary(16) NOT NULL,
  `actual_delivery_date` datetime(6) DEFAULT NULL,
  `estimated_delivery_date` datetime(6) DEFAULT NULL,
  `recipient_name` varchar(255) DEFAULT NULL,
  `recipient_phone` varchar(255) DEFAULT NULL,
  `shipping_address` varchar(255) DEFAULT NULL,
  `shipping_fee` decimal(38,2) DEFAULT NULL,
  `shipping_method` varchar(255) DEFAULT NULL,
  `status` enum('CANCELLED','DELIVERED','PENDING','SHIPPING') DEFAULT NULL,
  `tracking_number` varchar(255) DEFAULT NULL,
  `order_id` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`shipping_id`),
  UNIQUE KEY `UKtu4d98vdobypyhhq3d7am3qo` (`order_id`),
  CONSTRAINT `FK8bxet17ivvhhma7tid6k0gr8o` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.shippings: ~0 rows (approximately)
INSERT INTO `shippings` (`shipping_id`, `actual_delivery_date`, `estimated_delivery_date`, `recipient_name`, `recipient_phone`, `shipping_address`, `shipping_fee`, `shipping_method`, `status`, `tracking_number`, `order_id`) VALUES
	(_binary 0x1647d9be88195eaebee7169d731a9896, '2026-11-17 13:53:01.000000', '2026-11-20 13:53:01.000000', 'Lê Thị Hạnh', '0901000002', '45 Láng Hạ, Đống Đa, Hà Nội', 15000.00, 'STANDARD', 'DELIVERED', 'NT1700000000007', 'NTO7'),
	(_binary 0x16c2d859f35656ffb4977fbd7ff1d226, '2026-11-12 13:53:01.000000', '2026-11-15 13:53:01.000000', 'Phạm Quốc Bảo', '0901000003', '88 Trần Phú, Hải Châu, Đà Nẵng', 15000.00, 'STANDARD', 'DELIVERED', 'NT1700000000008', 'NTO8'),
	(_binary 0x16d77aaf170f58e5a03f70676b2b548a, '2026-10-13 13:53:01.000000', '2026-10-16 13:53:01.000000', 'Phạm Quốc Bảo', '0901000003', '88 Trần Phú, Hải Châu, Đà Nẵng', 35000.00, 'EXPRESS', 'DELIVERED', 'NT1700000000013', 'NTO13'),
	(_binary 0x1d15a062727c5ebda08aa1865b386fde, NULL, '2026-11-23 13:53:01.000000', 'Võ Hoàng Long', '0901000005', '5 Lê Lợi, TP Thủ Đức, TP Hồ Chí Minh', 15000.00, 'STANDARD', 'CANCELLED', 'NT1700000000006', 'NTO6'),
	(_binary 0x2afb974c90c757a6bb0732f3b3a8c290, '2026-11-04 13:53:01.000000', '2026-11-07 13:53:01.000000', 'Võ Hoàng Long', '0901000005', '5 Lê Lợi, TP Thủ Đức, TP Hồ Chí Minh', 15000.00, 'STANDARD', 'DELIVERED', 'NT1700000000010', 'NTO10'),
	(_binary 0x45cc746ed36e514c8ae55f337abdbeca, '2026-11-27 13:53:01.000000', '2026-11-30 13:53:01.000000', 'Trần Minh Khoa', '0901000001', '12 Nguyễn Huệ, Quận 1, TP Hồ Chí Minh', 15000.00, 'STANDARD', 'DELIVERED', 'NT1700000000001', 'NTO1'),
	(_binary 0x66c096412189471b8129e871168a74ae, NULL, '2026-12-02 15:34:35.574393', 'Tùng Cust', '0336219777', 'búa lua xua, Thạnh Lộc, TP. Hồ Chí Minh', 35000.00, 'EXPRESS', 'PENDING', 'NT1796027675574', 'ORD-30112026-00003'),
	(_binary 0x6d65058d42c05fddae204d427edb0836, '2026-11-25 13:53:01.000000', '2026-11-28 13:53:01.000000', 'Lê Thị Hạnh', '0901000002', '45 Láng Hạ, Đống Đa, Hà Nội', 35000.00, 'EXPRESS', 'DELIVERED', 'NT1700000000002', 'NTO2'),
	(_binary 0x733cc0e129a156f4a105f2aadbd1299f, '2026-08-24 13:53:01.000000', '2026-08-27 13:53:01.000000', 'Nguyễn Thu Trang', '0901000004', '20 Hòa Bình, Ninh Kiều, Cần Thơ', 25000.00, 'STANDARD', 'DELIVERED', 'NT1700000000014', 'NTO14'),
	(_binary 0x7e3dfecab9ec5ddeac203c801b8ca90c, '2026-05-16 13:53:01.000000', '2026-05-19 13:53:01.000000', 'Võ Hoàng Long', '0901000005', '5 Lê Lợi, TP Thủ Đức, TP Hồ Chí Minh', 15000.00, 'STANDARD', 'DELIVERED', 'NT1700000000015', 'NTO15'),
	(_binary 0x7fbe6e8ef9dd5511b532afd36ae26253, '2026-11-07 13:53:01.000000', '2026-11-10 13:53:01.000000', 'Nguyễn Thu Trang', '0901000004', '20 Hòa Bình, Ninh Kiều, Cần Thơ', 25000.00, 'STANDARD', 'DELIVERED', 'NT1700000000009', 'NTO9'),
	(_binary 0x8ba999237ff341e088a1bd245da30f48, NULL, '2026-12-06 10:27:04.358353', 'Thiệu đầu hói', '0901874569', 'IUH, TP. Hồ Chí Minh', 15000.00, 'STANDARD', 'PENDING', 'NT1796095624358', 'ORD-01122026-00001'),
	(_binary 0x969984eaf8e85506998b8237a6ab0776, '2026-01-16 13:53:01.000000', '2026-01-19 13:53:01.000000', 'Trần Minh Khoa', '0901000001', '12 Nguyễn Huệ, Quận 1, TP Hồ Chí Minh', 15000.00, 'STANDARD', 'DELIVERED', 'NT1700000000016', 'NTO16'),
	(_binary 0x9c3096abd91746bfa7fe6131e5faf6aa, NULL, '2026-12-05 15:27:54.024684', 'Tùng Cust', '0336219777', 'TL19 Thạnh Lộc Quận 12, An Nhơn, TP. Hồ Chí Minh', 15000.00, 'STANDARD', 'PENDING', 'NT1796027274023', 'ORD-30112026-00001'),
	(_binary 0x9f841a3717f243e486d1193a52b7552c, NULL, '2026-12-05 15:29:42.294141', 'Tùng Cust', '0336219777', 'TL19 Thạnh Lộc Quận 12, An Nhơn, TP. Hồ Chí Minh', 15000.00, 'STANDARD', 'PENDING', 'NT1796027382294', 'ORD-30112026-00002'),
	(_binary 0xb0753a263b4946e588c5b79a526b2800, NULL, '2026-12-06 10:57:56.067441', 'Tùng Cust', '0336219777', '357/9 TL19, Thạnh Lộc, 12, TP. Hồ Chí Minh', 15000.00, 'STANDARD', 'PENDING', 'NT1796097476067', 'ORD-01122026-00002'),
	(_binary 0xb2ecbb6e4fc8580da69153817687d476, NULL, '2026-11-30 13:53:01.000000', 'Nguyễn Thu Trang', '0901000004', '20 Hòa Bình, Ninh Kiều, Cần Thơ', 25000.00, 'STANDARD', 'PENDING', 'NT1700000000005', 'NTO5'),
	(_binary 0xc2aa1fd6ed9b5d42a19680cf46a8cd82, '2026-10-23 13:53:01.000000', '2026-10-26 13:53:01.000000', 'Lê Thị Hạnh', '0901000002', '45 Láng Hạ, Đống Đa, Hà Nội', 15000.00, 'STANDARD', 'DELIVERED', 'NT1700000000012', 'NTO12'),
	(_binary 0xcc71cb017d8e5954a007ed26cbf3c94b, NULL, '2026-11-30 13:53:01.000000', 'Trần Minh Khoa', '0901000001', '12 Nguyễn Huệ, Quận 1, TP Hồ Chí Minh', 15000.00, 'STANDARD', 'PENDING', 'NT1700000000004', 'NTO4'),
	(_binary 0xd0d4f1774e925174938596466b928503, '2026-10-28 13:53:01.000000', '2026-10-31 13:53:01.000000', 'Trần Minh Khoa', '0901000001', '12 Nguyễn Huệ, Quận 1, TP Hồ Chí Minh', 15000.00, 'STANDARD', 'DELIVERED', 'NT1700000000011', 'NTO11'),
	(_binary 0xf3ce8abb0aec5d41b3c8a4601741eae0, NULL, '2026-11-30 13:53:01.000000', 'Phạm Quốc Bảo', '0901000003', '88 Trần Phú, Hải Châu, Đà Nẵng', 15000.00, 'STANDARD', 'SHIPPING', 'NT1700000000003', 'NTO3'),
	(_binary 0xf7d2569a351d437c8ae8feb240a623a5, NULL, '2026-12-05 20:05:31.544018', 'Tùng Cust', '0336219777', '357/9 TL19, Thạnh Lộc, 12, TP. Hồ Chí Minh', 15000.00, 'STANDARD', 'PENDING', 'NT1796043931544', 'ORD-30112026-00004');

-- Dumping structure for table nova.users
CREATE TABLE IF NOT EXISTS `users` (
  `user_id` binary(16) NOT NULL,
  `address` varchar(255) DEFAULT NULL,
  `avatar` varchar(500) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `email` varchar(255) NOT NULL,
  `full_name` varchar(255) DEFAULT NULL,
  `last_login` datetime(6) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `public_id` varchar(255) DEFAULT NULL,
  `role` enum('CUSTOMER','MANAGER') DEFAULT NULL,
  `status` varchar(20) DEFAULT 'ACTIVE',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`),
  UNIQUE KEY `UKdu5v5sr43g5bfnji4vb8hg5s3` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table nova.users: ~0 rows (approximately)
INSERT INTO `users` (`user_id`, `address`, `avatar`, `created_at`, `email`, `full_name`, `last_login`, `password`, `phone`, `public_id`, `role`, `status`) VALUES
	(_binary 0x0dc4b6a24b1e4dbabdb9cba9e80990f2, 'IUH', NULL, '2026-12-01 10:15:15.697089', 'vienthieu195@gmail.com', 'Thiệu khách', '2026-12-01 10:25:02.081501', '$2a$10$Esu52LaspTwxw1Bw6g1A0Op08/a27slZOEVMRzG8JvdxPZAHwJ7x6', '0901874569', NULL, 'CUSTOMER', 'ACTIVE'),
	(_binary 0x0f799f3b8ef35dd5b259762df96c4346, '88 Trần Phú, Hải Châu, Đà Nẵng', NULL, '2025-10-26 13:53:01.000000', 'bao.pham@test.com', 'Phạm Quốc Bảo', NULL, '$2a$10$ULQ/RqOMD1/ldfw46u6U0.XlWPvGoKQEmsWQhO5GTe7GAlXRr2/K.', '0901000003', NULL, 'CUSTOMER', 'ACTIVE'),
	(_binary 0x56ac3ba3e6a94a7a85d3ce0d25909932, '', NULL, '2026-12-01 11:00:35.238387', 'ntphoang205@gmail.com', 'Hoàng Cust', '2026-12-01 11:01:50.664475', '$2a$10$3kLMgBAnRLzuyIlupIiP9OLeVar0tmWW/YkxpqmaFjuitcm8GjR0S', '0336879452', NULL, 'CUSTOMER', 'ACTIVE'),
	(_binary 0x6d9adb7213025836b343e267a85e78e8, '20 Hòa Bình, Ninh Kiều, Cần Thơ', NULL, '2025-10-26 13:53:01.000000', 'trang.nguyen@test.com', 'Nguyễn Thu Trang', NULL, '$2a$10$ULQ/RqOMD1/ldfw46u6U0.XlWPvGoKQEmsWQhO5GTe7GAlXRr2/K.', '0901000004', NULL, 'CUSTOMER', 'ACTIVE'),
	(_binary 0x7db2a4cc85d041858a32d9a7d1fce5ab, 'TL19 Thạnh Lộc Quận 12', NULL, '2026-11-30 13:56:17.873372', 'tungthanh8937@gmail.com', 'Tùng Admin', '2026-12-01 10:58:37.740581', '$2a$10$W5bAHujYUKk5xZMDt9lAle0WnICyAGenmezliVMCo4g6Skv39YORm', '0336219144', NULL, 'MANAGER', 'ACTIVE'),
	(_binary 0x7e1b6219841a5768b0360e5e7f3e6b1d, '5 Lê Lợi, TP Thủ Đức, TP Hồ Chí Minh', NULL, '2025-10-26 13:53:01.000000', 'long.vo@test.com', 'Võ Hoàng Long', NULL, '$2a$10$ULQ/RqOMD1/ldfw46u6U0.XlWPvGoKQEmsWQhO5GTe7GAlXRr2/K.', '0901000005', NULL, 'CUSTOMER', 'ACTIVE'),
	(_binary 0x7e80843770ec479da197696b6a4c8ab4, '357/9 TL19, Thạnh Lộc, 12, TP. Hồ Chí Minh', 'https://res.cloudinary.com/zybbgsda/image/upload/v1796026245/avatars/wdoxnvqyglmswbhlybj5.jpg', '2026-11-30 14:55:21.616162', 'tungthanh2817@gmail.com', 'Tùng Cust', '2026-12-01 10:58:24.988954', '$2a$10$xOR9J67zY38UNwk3OYpoUuy60LVxxjXP7QtGF9vjQXxIljnGdT54S', '0336219777', 'avatars/wdoxnvqyglmswbhlybj5', 'CUSTOMER', 'ACTIVE'),
	(_binary 0x9f268ae062f8474082397f547bcdaeb6, '', NULL, '2026-12-01 10:17:24.599104', 'vienthieu692005@gmail.com', 'Thiệu Quản Trị', '2026-12-01 10:56:27.739653', '$2a$10$Q8fFGlLiaaRB9O2Z9NXYeOG9kbLoM17oKYQSDCEjUDXXIRLl9FYq2', '0338795214', NULL, 'MANAGER', 'ACTIVE'),
	(_binary 0xa7468a8539ff4630b86340ff118ed55b, '', NULL, '2026-12-01 11:01:55.508963', 'nguyentranphihoang2005@gmail.com', 'Hoang Admin', NULL, '$2a$10$3p37EvrvZWiGceH.kYH1cO1cq5dzJdKM2.UlGMu5AWF1sQyy1qohO', '0336219778', NULL, 'MANAGER', 'ACTIVE'),
	(_binary 0xa98a0775341e5ab58e5bb7b5f4fa0081, '45 Láng Hạ, Đống Đa, Hà Nội', NULL, '2025-10-26 13:53:01.000000', 'hanh.le@test.com', 'Lê Thị Hạnh', NULL, '$2a$10$ULQ/RqOMD1/ldfw46u6U0.XlWPvGoKQEmsWQhO5GTe7GAlXRr2/K.', '0901000002', NULL, 'CUSTOMER', 'ACTIVE'),
	(_binary 0xb4cf77b1c37d5881b08076f817f41fd0, '12 Nguyễn Huệ, Quận 1, TP Hồ Chí Minh', NULL, '2025-10-26 13:53:01.000000', 'khoa.tran@test.com', 'Trần Minh Khoa', NULL, '$2a$10$ULQ/RqOMD1/ldfw46u6U0.XlWPvGoKQEmsWQhO5GTe7GAlXRr2/K.', '0901000001', NULL, 'CUSTOMER', 'ACTIVE'),
	(_binary 0xcd3de098067f45369478007dc0847364, '', NULL, '2026-12-01 11:03:17.813077', 'thuannguyenduc790@gmail.com', 'Thuan Ad', NULL, '$2a$10$sqVWMVfJyQGO4w7aNjeQOuLhB4s7LbmO0DvcNEr68nNe00G2ClUvu', '0336219789', NULL, 'MANAGER', 'ACTIVE');

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
