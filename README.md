# Cyber Fantasy (เฟส 1)

## วิธีรัน
1. ติดตั้ง JDK 21 และ IntelliJ IDEA
2. แตก zip แล้ว Open โฟลเดอร์ cyberfantasy
3. Settings > Build Tools > Gradle: ตั้ง Gradle JVM = 21 และ Distribution = Wrapper
4. รอ Gradle โหลดเสร็จ (ครั้งแรกใช้เวลานาน)
5. รัน Gradle task `fabric > runClient` หรือ `neoforge > runClient`
   สร้างไฟล์ .jar: task `build` (อยู่ใน fabric/build/libs และ neoforge/build/libs)

## ทดสอบในเกม (เปิด Creative หรือ cheats)
- ไอเทมอยู่ในแท็บ Cyber Fantasy
- ถือดาบ/ขวาน/พลั่ว/อีเต้อ/จอบ/Mace/ตรีศูล แล้วคลิกขวาที่ Upgrade Forge
- Survival: Tier N ใช้ผลึก N x 4 และ Tier 3 ขึ้นไปใช้ Boss Core 1 อัน
- Boss Core ยังไม่มีบอสดรอป ใช้ /give @s cyberfantasy:boss_core
