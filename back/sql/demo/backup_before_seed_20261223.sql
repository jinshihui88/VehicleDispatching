-- MySQL dump 10.13  Distrib 8.0.45, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: fsd_core
-- ------------------------------------------------------
-- Server version	8.0.45

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Dumping data for table `t_order`
--

LOCK TABLES `t_order` WRITE;
/*!40000 ALTER TABLE `t_order` DISABLE KEYS */;
INSERT INTO `t_order` VALUES (1,'ORD20261221170313351gp0h','PARK-202612211703132103','PARK','DELIVERY',1,NULL,544,588,NULL,NULL,121.082851,31.960607,NULL,'OSM0018',NULL,0.06,'P1','COMPLETED',1,'样品文件一箱，轻拿轻放','system','2026-12-21 17:03:13','2026-12-21 17:03:13',0,NULL);
/*!40000 ALTER TABLE `t_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_dispatch_task`
--

LOCK TABLES `t_dispatch_task` WRITE;
/*!40000 ALTER TABLE `t_dispatch_task` DISABLE KEYS */;
INSERT INTO `t_dispatch_task` VALUES (1,'TSK20261221170313364gp0i',1,3,'AUTO','SUCCESS',NULL,NULL,'2026-12-21 17:03:14','2026-12-21 17:03:19','2026-12-21 17:03:43','NORMAL',0,0,'样品文件一箱，轻拿轻放','2026-12-21 17:03:13','2026-12-21 17:03:13',0);
/*!40000 ALTER TABLE `t_dispatch_task` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_dispatch_task_operate_log`
--

LOCK TABLES `t_dispatch_task_operate_log` WRITE;
/*!40000 ALTER TABLE `t_dispatch_task_operate_log` DISABLE KEYS */;
INSERT INTO `t_dispatch_task_operate_log` VALUES (1,1,'CREATE_TASK',NULL,'PENDING','SYSTEM','system','system','样品文件一箱，轻拿轻放','2026-12-21 17:03:13'),(2,1,'AUTO_ASSIGN','PENDING','ASSIGNING','SYSTEM','system','system','Auto assign started','2026-12-21 17:03:13'),(3,1,'AUTO_ASSIGN','ASSIGNING','ASSIGNED','SYSTEM','system','system','Selected ZJF-AV-01: distance=0.1, socPenalty=7.9, pluggedBonus=0.0, idleBonus=0.0, priorityFactor=1.00, total=8.0, mapf=on','2026-12-21 17:03:14'),(4,1,'START_EXECUTE','ASSIGNED','EXECUTING','VEHICLE','ZJF-AV-01','ZJF-AV-01','Arrived at pickup station','2026-12-21 17:03:19'),(5,1,'FINISH_SUCCESS','EXECUTING','SUCCESS','VEHICLE','ZJF-AV-01','ZJF-AV-01','Delivery completed','2026-12-21 17:03:43');
/*!40000 ALTER TABLE `t_dispatch_task_operate_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_dispatch_exception_record`
--

LOCK TABLES `t_dispatch_exception_record` WRITE;
/*!40000 ALTER TABLE `t_dispatch_exception_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `t_dispatch_exception_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_field_ops_ticket`
--

LOCK TABLES `t_field_ops_ticket` WRITE;
/*!40000 ALTER TABLE `t_field_ops_ticket` DISABLE KEYS */;
/*!40000 ALTER TABLE `t_field_ops_ticket` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_dispatch_strategy_change_log`
--

LOCK TABLES `t_dispatch_strategy_change_log` WRITE;
/*!40000 ALTER TABLE `t_dispatch_strategy_change_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `t_dispatch_strategy_change_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_dispatch_automation_rule_audit`
--

LOCK TABLES `t_dispatch_automation_rule_audit` WRITE;
/*!40000 ALTER TABLE `t_dispatch_automation_rule_audit` DISABLE KEYS */;
/*!40000 ALTER TABLE `t_dispatch_automation_rule_audit` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_energy_forecast`
--

LOCK TABLES `t_energy_forecast` WRITE;
/*!40000 ALTER TABLE `t_energy_forecast` DISABLE KEYS */;
/*!40000 ALTER TABLE `t_energy_forecast` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_battery_swap_session`
--

LOCK TABLES `t_battery_swap_session` WRITE;
/*!40000 ALTER TABLE `t_battery_swap_session` DISABLE KEYS */;
/*!40000 ALTER TABLE `t_battery_swap_session` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_vehicle_maintenance`
--

LOCK TABLES `t_vehicle_maintenance` WRITE;
/*!40000 ALTER TABLE `t_vehicle_maintenance` DISABLE KEYS */;
/*!40000 ALTER TABLE `t_vehicle_maintenance` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_webhook_subscription`
--

LOCK TABLES `t_webhook_subscription` WRITE;
/*!40000 ALTER TABLE `t_webhook_subscription` DISABLE KEYS */;
/*!40000 ALTER TABLE `t_webhook_subscription` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_webhook_delivery_log`
--

LOCK TABLES `t_webhook_delivery_log` WRITE;
/*!40000 ALTER TABLE `t_webhook_delivery_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `t_webhook_delivery_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_external_api_key`
--

LOCK TABLES `t_external_api_key` WRITE;
/*!40000 ALTER TABLE `t_external_api_key` DISABLE KEYS */;
INSERT INTO `t_external_api_key` VALUES (1,'找家纺移动下单（演示）','ZJF-MOBILE-DEMO-2026','ACTIVE',120,32294,56,NULL,'2026-12-19 17:13:04','2026-12-19 17:13:04',0);
/*!40000 ALTER TABLE `t_external_api_key` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_user_alert_setting`
--

LOCK TABLES `t_user_alert_setting` WRITE;
/*!40000 ALTER TABLE `t_user_alert_setting` DISABLE KEYS */;
/*!40000 ALTER TABLE `t_user_alert_setting` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_report_schedule`
--

LOCK TABLES `t_report_schedule` WRITE;
/*!40000 ALTER TABLE `t_report_schedule` DISABLE KEYS */;
INSERT INTO `t_report_schedule` VALUES (1,NULL,'0 0 8 * * MON-FRI','admin@example.com',0,NULL,'2026-12-19 16:43:07','2026-12-19 16:43:07');
/*!40000 ALTER TABLE `t_report_schedule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_report_history`
--

LOCK TABLES `t_report_history` WRITE;
/*!40000 ALTER TABLE `t_report_history` DISABLE KEYS */;
/*!40000 ALTER TABLE `t_report_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `t_traffic_pause_zone`
--

LOCK TABLES `t_traffic_pause_zone` WRITE;
/*!40000 ALTER TABLE `t_traffic_pause_zone` DISABLE KEYS */;
/*!40000 ALTER TABLE `t_traffic_pause_zone` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-23 18:50:56
