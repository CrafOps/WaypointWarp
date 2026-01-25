คุณคือผู้เชี่ยวชาญการเขียนมอด Minecraft Fabric 1.20.1 (Yarn mappings)  
โปรดเขียนมอดสำหรับเซิร์ฟเวอร์ที่มีประสิทธิภาพสูง เพื่อใช้แทน command block จำนวนมาก  
ไม่ต้องการใช้ schedule tick หรือ repeating command block เพราะทำให้ MSPT สูงและเซิร์ฟเวอร์แลค

ชื่อมอด: WaypointWarpOptimizer  
Minecraft: Fabric 1.20.1 + Yarn  
API: Fabric API

====================
ฟีเจอร์ของมอด
====================

1) เพิ่มคำสั่ง global หลาย waypoint:
   /waypoint set <name> <x1> <y1> <z1> <x2> <y2> <z2> [particle]

- <name> = ชื่อ waypoint (ไม่ซ้ำ) เช่น portal1, farmtp, hub
- เซ็ตจุดวาร์ปต้นทาง pos1 และปลายทาง pos2
- particle เป็น optional (ไม่ใส่ได้)

2) ตั้งค่าระยะวาร์ปของแต่ละ waypoint แบบแยกกัน:
   /waypoint distance <name> <radius>

3) ลบ waypoint:
   /waypoint remove <name>

4) ดูรายชื่อ waypoint ทั้งหมด:
   /waypoint list

5) มอดต้องบันทึกข้อมูลแบบ **global** (ไม่ใช่ per-player)
   ใช้ PersistentState เพื่อจัดเก็บ waypoint ทั้งหมดเป็น map ดังนี้:

{
"waypoints": {
"portal1": {...},
"farmtp": {...},
...
}
}

6) ระบบ Tick Event:
- ใช้ ServerTickEvents.END_SERVER_TICK
- Loop เฉพาะ waypoint ที่มีอยู่
- เช็คผู้เล่นทุกคนกับ pos1 ของแต่ละ waypoint
- ถ้าระยะ ≤ radius → วาร์ปไป pos2
- ถ้ามี particle → world.spawnParticles()

ระบบต้อง lightweight กว่า command block และไม่เพิ่ม MSPT

7) โปรดสร้างไฟล์ Java ให้ครบ:
- Main mod file
- WaypointPersistentState (global)
- Waypoint data model
- Waypoint manager
- Command registration
- Tick handler

8) โปรดเพิ่ม build.gradle ตัวอย่าง และอธิบายวิธี build

โค้ดทั้งหมดต้องสามารถ compile ได้จริงใน Fabric 1.20.1 + Yarn mappings
