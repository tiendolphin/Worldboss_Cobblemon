# Worldboss & Activities Mods for Cobblemon (`1.21.1` Fabric)

Bộ **2 mod 100% Server-Side** tự phát triển cho máy chủ Minecraft **`1.21.1`** • **Fabric Loader `>= 0.16.0`** • **Java `21`** • **Cobblemon `1.8.4`** (COBBLEVERSE `1.8.1`).  
Người chơi **không cần cài thêm bất kỳ mod nào phía Client** — chỉ cần bỏ file `.jar` vào thư mục `mods/` của Server!

---

## 1. `legendary-world-boss` (`v2.2.9`)

Mod **World Raid Boss Huyền Thoại & Ảo Ảnh** đánh hội đồng toàn server:

- **Quỹ Boss:** 92 loài Legendary & Mythical (`PokemonSpecies.getImplemented()`, dùng `ResourceIdentifier` chuẩn cho mọi loài tên đặc biệt như `Tapu Lele`, `Tapu Koko`, `Ho-Oh`, `Chien-Pao`, `Type: Null`...).
- **Lịch xuất hiện:** Cố định mỗi **6 giờ** + **15%** cơ hội đột xuất mỗi **1 giờ** trong phạm vi `[-25000, +25000]` Overworld.
- **Đánh hội đồng đồng thời (Co-op Raid):** Nhiều người chơi cùng bấm `R` (hoặc `/wb fight`) vào đánh chung **1 thanh máu sống (`ShowdownBossBridge` GraalJS)** mà không phải xếp hàng chờ nhau; đóng trận đồng đội trễ an toàn (`pendingBattlesToStop`) chống xung đột Showdown.
- **Chỉ số & Độ khó:** Level `70–100`, Full `6×31 IV`, Full `252 EV` cả 6 chỉ số trong Showdown *(an toàn NBT chunk `252 HP EV`)*, máu `×20–×50`, kích cỡ thông minh (`×2.5–×5` cho loài vốn to, `×4–×10` cho loài nhỏ/vừa), viền phát sáng không sinh hạt (`0` lag GPU).
- **Giai đoạn Choáng (10 phút bắt):** Đánh xong Boss thu gọn về `×1.4` sát đất, mỗi người được bắt tối đa **1 con duy nhất** (Master Ball 100%), Pokémon nhận về giảm `-30 Lv`, random `1–6 IV` tối đa có trọng số, `0 EV`, không dính nickname bẩn (`nickname=null`).
- **Tự động xả chunk & dọn dẹp:** Tự động xả chunk ngay sau khi dò vị trí spawn và sau khi hạ/xóa Boss (+5s/+30s).

### Lệnh chính (`/wb` hoặc `/worldboss`)
- `/wb` hoặc `/wb status` — Xem trạng thái, tọa độ, máu và bảng top sát thương Boss.
- `/wb fight` — Vào trận đánh hội đồng Boss (không cần OP).
- `/wb spawn [species] [level] [hpMultiplier] [scale]` *(OP)* — Triệu hồi Boss ngẫu nhiên hoặc chỉ định (vd: `/wb spawn tapulele 85 25`).
- `/wb spawnhere [species] ...` *(OP)* — Triệu hồi ngay trước mặt.
- `/wb forcecatch` *(OP)* — Chuyển thẳng Boss sang giai đoạn Choáng để bắt.
- `/wb tp` / `/wb clear` / `/wb purge` / `/wb reload` / `/wb selftest` *(OP)*.

---

## 2. `cobbleverse-activities` (`v1.7.2`)

Mod **Hoạt động Server & Tối ưu RAM** với giao diện Chest GUI chống lấy trộm đồ, **cập nhật tại chỗ chuẩn Vanilla Delta-Sync không giật/khựng chuột** (`In-Place Refresh` + `ZeroHitchDeltaSync` — loại bỏ 4 gói full-sync thừa mỗi click, giữ nguyên vị trí chuột kể cả khi chuyển tab ở thanh menu dưới, chặn kéo chuột 1px `QUICK_CRAFT` & phím `SWAP`) và hiển thị mô hình Pokémon 3D thật:

- **Menu Trung Tâm (`/menu`, `/hub`, `/chucnang`):**
  - 100% lệnh thuần người chơi mở bảng tổng hợp toàn bộ tính năng server (`/nv`, `/bingo`, `/chotroi`, `/thinh`, `/wb status`/`/wb fight`, Hòm Thư Quà, hướng dẫn nhanh + hàng công cụ quản trị ẩn riêng cho OP), gắn thêm nút `🏠 MENU CHÍNH` ở thanh đáy mọi giao diện.
- **Nhiệm Vụ Ngày & Tuần (`/nv`, `/nv tuan`, `/quest`):**
  - Kho **50 Nhiệm Vụ Ngày** & **75 Nhiệm Vụ Tuần** trải đều **7 phong cách chơi** (đã loại bỏ sạch nhiệm vụ quái Vanilla, Pokédex **và Bingo** — tự động thay thế tại chỗ chỉ ô Bingo sang nhiệm vụ khác mà không reset tiến độ hiện tại!).
  - Mỗi ngày mở **15 Task Ngày** & mỗi tuần mở **15 Task Tuần** (giao diện chia 2 tab + nút `✨ Nhận Nhanh Tất Cả`), **reset lúc `04:00` sáng giờ Việt Nam (`Asia/Ho_Chi_Minh`)**.
  - **3 Mốc Thưởng `5 / 10 / 15` nhân đôi quà mỗi bậc (`×1 → ×2 → ×4`)** cho cả Ngày lẫn Tuần (riêng **Mốc Ngày** cân bằng lại: **Mốc 5 bỏ Locator Chip & Master Ball**, **Mốc 10 = `1` mỗi loại**, **Mốc 15 = `1` mỗi loại**; mỗi task tuần vẫn tặng thêm `1 Locator Chip + 1 Master Ball`).
  - **Hòm Thư Quà An Toàn:** Tự động gom sạch toàn bộ task & mốc `5/10/15` hoàn thành nhưng quên nhận trước giờ reset & tự cất đồ dư khi túi đầy `36/36` ô.
- **Bảng Bingo Pokémon 5×5 (`/bingo`):**
  - **100% loài có thể spawn tự nhiên ngoài tự nhiên** (lọc trực tiếp từ `CobblemonSpawnPools.WORLD_SPAWN_POOL`, loại sạch loài không spawn / huyền thoại / hóa thạch / quá hiếm).
  - **Hiển thị trực quan:** Ô mình đã bắt = nền **Xanh lá**; ô chưa bắt luôn **giữ nguyên mô hình Pokémon 3D thật** (nếu người khác trong server đã bắt thì hiện tên vàng `★ [SV ĐÃ BẮT]` + tên người đã bắt trong trạng thái).
  - **Phần thưởng mới:** mỗi ô bắt trúng thưởng ngay **`8× Exp Candy XL + 8,000 CD`**, mỗi hàng **`2× Táo Vàng Phù Phép + 2× Master Ball + 43,000 CD`** *(First-Blood)* / **`+ 23,000 CD`** *(người nối sau)*, Full vòng 25/25 thưởng **`64× Exp Candy XL + 12× Táo Vàng Phù Phép + 200,000 CD`**.
- **Cửa Hàng Quặng & Xây Dựng v2.0 (`/shop`, `/cuahang` — phong cách EconomyShopGUI / ShopGUI+):**
  - 100% lệnh công khai thanh toán bằng **CobbleDollars** với **Sảnh Danh Mục đối xứng 6 mục (`218` vật phẩm)**, phân trang theo đúng nhóm màu/chất liệu (không bị cắt đôi bộ màu), viền kính phối màu riêng từng mục & cập nhật tại chỗ 0% giật chuột:
    1. **⛏ Quặng & Khoáng Sản (`16` món):** giữ nguyên bộ cũ có `Galar Particle` (`3,500 CD`), `Khối Galar Particle ×9`, 3 loại `Tumblestone` & khoáng sản cơ bản *(không bán Diamond / Netherite / Ancient Debris)*.
    2. **🪵 Gỗ & Sản Phẩm Gỗ (`41` món — 2 trang):** đủ 12 loại Log *(gồm Gỗ Apricorn Cobblemon)*, 12 loại Gỗ Bóc Vỏ (`Stripped`), 12 loại Ván (`Planks`), Tre Mosaic, Rễ Đước, Kệ Sách, Thang & Giàn Giáo.
    3. **🧱 Đá, Gạch & Kiến Trúc `1.21` (`56` món — 2 trang):** full Stone/Mossy/Cracked/Chiseled, Deepslate, Tuff `1.21`, Đồng Waxed `1.21` (4 cấp oxy hóa không rỉ), Blackstone/Gilded, Quartz, Prismarine, Mud Bricks & 7 loại Gạch/Đá mài Tumblestone Cobblemon.
    4. **🌈 Bê Tông & Đất Nung (`33` món — 2 trang):** Trang 1 full 16 màu Concrete • Trang 2 full 17 màu Terracotta.
    5. **🪟 Kính Màu, Len & Thuốc Nhuộm (`50` món — 3 trang):** Trang 1 Kính trong/Tinted & 16 màu Kính • Trang 2 full 16 màu Len • Trang 3 full 16 màu Thuốc Nhuộm.
    6. **💡 Đèn & Ánh Sáng (`22` món — 1 trang):** Đuốc, Đuốc Galar, Đèn Lồng, Xích, Glowstone, Sea Lantern, Shroomlight, End Rod, 3 màu Froglight, 4 màu Đèn Đồng `1.21` (Waxed), Nến & Lửa Trại.
  - Hỗ trợ **2 chế độ chuyển bằng 1 click**: **⚡ Mua Nhanh** (`Click Trái ×1` • `Shift+Trái ×16` • `Click Phải ×64` • `Phím Q / Nút Giữa` mở Chọn SLL) và **🧮 Bảng Chọn SLL** (`×1 / ×8 / ×16 / ×32 / ×64 / ×320 (5 stack) / ×576 (9 stack)`), túi đầy tự cất Hòm Thư an toàn.
- **Chợ Trời Pokémon (`/chotroi`, `/market`, `/ct`, `/cho`):**
  - 100% lệnh thuần người chơi không cần OP, **30 slot đối xứng `5×6` trên 1 màn hình** (chống trùng loài) reset mỗi 1 giờ, xác nhận 2 bước & giao dịch nguyên tử (tự hoàn 100% tiền nếu đầy Party + PC).
  - Giá Thường `8k–24k` CD, Hiếm `22k–45k` CD, Shiny `1.2M–2.5M` CD, Huyền Thoại `3.5M–6.0M` CD.
- **Hòm Thính (`/thinh`, `/airdrop`):**
  - Rơi mỗi 2–3 giờ quanh người chơi online (Rương Ender trên **cột tia Beacon Đỏ cao chọc trời `Y=320`** xuyên thẳng tâm rương + cột bụi đỏ + biển chữ nổi Hologram + Boss Bar 20 phút), tự thu hồi hoàn trả nguyên vẹn 12 block gốc & xả chunk sau khi tất cả người chơi online đã nhặt.
- **Đổi Tên Vật Phẩm Có Màu (`AnvilColorMixin` & `/doiten`, `/rename`):**
  - **Trong Đe Vanilla (Anvil):** Gõ trực tiếp mã màu `&0–&f`, định dạng `&l`/`&o`/`&n`/`&m`/`&k`/`&r`, màu Hex 16 triệu màu `&#RRGGBB` hoặc chuyển sắc `<#FF0000:#00FFFF>Tên` (tự động bỏ in nghiêng mặc định, giữ nguyên chi phí XP gốc, 0 cần cài mod phía Client).
  - **Lệnh nhanh 100% công khai (`/doiten <tên>`, `/rename <tên>`, `/doiten reset`):** Đổi tên món đồ đang cầm trên tay chính hỗ trợ đầy đủ `&`, `&#RRGGBB` và gradient nhiều mốc `<#RRGGBB:#RRGGBB:#RRGGBB>Chữ</g>`.
- **Vá lỗi Crash Máy Hóa Thạch Cobblemon `1.8.4` (`FossilNbtCrashFixMixin`):**
  - Chặn tuyệt đối chèn `ItemStack` rỗng/`air` vào `FossilMultiblockStructure` và tự động lọc sạch `fossilInventory` + bọc an toàn `tankConnectorDirection` trước khi `writeToNbt` chạy — triệt tiêu hoàn toàn lỗi sập server `IllegalStateException: Value must be within range [1;99]: 0; Item must not be minecraft:air`.
- **Soi & Xả RAM (`/ram`, `/xaram`, `/clearram`):**
  - Báo cáo Heap/Off-Heap, số chunk từng Dimension, Top Entity, tải theo từng người chơi và xả chunk không dùng trên toàn bộ Dimension.

### Lệnh quản trị (`OP`)
- `/nv resetdaily` • `/nv resetweekly` • `/bingo reset` • `/activities refresh` • `/activities reload` • `/activities selftest`
- `/thinh spawn` • `/thinh spawnhere` • `/thinh tp` • `/thinh clear`
- `/ram` • `/xaram` • `/xaram force`

---

## 3. Cấu trúc kho mã nguồn

```text
├── legendary-world-boss/src/       # Mã nguồn Java + Mixin + fabric.mod.json (v2.2.9)
├── cobbleverse-activities/src/     # Mã nguồn Java + Mixin + fabric.mod.json (v1.7.2)
├── configs/                        # File config JSON mặc định cho server
├── datapacks/                      # Datapack Gacha (Master 10%, Cherish 0.8%, bật Hopper)
├── releases/                       # 2 file .jar đã biên dịch sẵn (chỉ cần copy vào server/mods/)
└── docs/BUG_REGRESSION_CHECKLIST.md
```

## 4. Cài đặt nhanh lên Server
1. Copy 2 file trong thư mục `releases/` (`legendary-world-boss-1.0.0.jar`, `cobbleverse-activities-1.0.0.jar`) vào thư mục `mods/` của máy chủ Fabric `1.21.1` (đã cài sẵn `Fabric API`, `Cobblemon 1.8.4`, `CobbleDollars`).
2. *(Tùy chọn)* Copy 2 file trong `configs/` vào `config/` của máy chủ nếu muốn tùy chỉnh trước khi khởi động.
3. Khởi động lại server — người chơi không cần cài đặt gì thêm phía Client!
