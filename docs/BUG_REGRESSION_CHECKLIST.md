# Danh sách Bug Đã Ghim — Bắt Buộc Test Hồi Quy Trước Khi Phát Hành (Regression Checklist)

> **Quy tắc bắt buộc:** Mọi lần nâng cấp `legendary-world-boss`, Datapack, Config hoặc gói bản vá PikaMC **PHẢI kiểm tra lại toàn bộ danh sách lỗi lịch sử dưới đây TRƯỚC KHI đóng gói gửi người dùng**. Không bao giờ để một lỗi cũ tái phát!

---

## 1. Nhóm Bug Sống Còn của Mod Custom `legendary-world-boss`

| Mã | Triệu chứng thực tế đã gặp | Nguyên nhân gốc (Root Cause) | Bài test bắt buộc trước khi xuất bản |
| :-: | :--- | :--- | :--- |
| **`BUG-01`** | **Pokémon bắt xong bị dính tên `"CHOÁNG"` hoặc `"[WORLD BOSS]"`** | `PokemonEntity.setCustomName()` (`method_5665`) trong Cobblemon `1.8.4` ghi đè thẳng vào `pokemon.setNickname(...)`. | **Cấm tuyệt đối** gọi `entity.method_5665()` ở cả 2 giai đoạn; luôn ép `pokemon.setNickname(null)` lúc tạo, lúc refresh cờ và trong `onPokemonCaptured`. Live log bắt buộc đạt **`DIRTY_NICK=0`**, **`nickname=null`**. |
| **`BUG-02`** | **Boss khổng lồ (`×5–×25`) không bấm `R` vào trận được từ phía dưới / trong thân** | Khi mắt người chơi nằm **bên trong AABB** phóng đại của Boss (đứng dưới bụng) hoặc Boss bay cao >16 block, `AABB.clip()` phía client trả về rỗng → client gửi `SendOutPokemonPacket` thay vì `BattleChallengePacket`. | Kiểm tra `SendOutPokemonHandlerMixin` nạp sạch (`MIXIN_ERR=0`), test logic `underAndInside` + raycast 72 block tới mặt ngoài AABB (`bb.distanceToSqr(eyePos)`), giữ `Shift + R` thả thú cưỡi bình thường, và ghim trần bay `<= spawnY + 8` (`onGround` mới cập nhật `spawnY`). |
| **`BUG-03`** | **Ném Poké Ball bay xuyên qua hitbox Boss (không ăn bóng)** | Vanilla `ProjectileUtil` / `AABB.clip()` bỏ qua projectile xuất phát từ bên trong AABB lớn của Boss. | Đảm bảo `checkInsideHitboxPokeBalls` chạy mỗi tick + thu gọn Boss Choáng về `catchPhaseScale: 1.4f` nằm sát mặt đất. |
| **`BUG-04`** | **Báo `"This Pokémon cannot be captured"` khi dùng `wb forcecatch` hoặc vừa đánh xong Boss** | (a) Đặt `UncatchableProperty.uncatchable()` lên thực thể Boss; hoặc (b) Gọi `overworld.addFreshEntity` trước khi gán `state.activeBoss` / `b.entityUuid` làm `ENTITY_LOAD` đánh dấu xóa thực thể Choáng vừa sinh. | Không dùng `UncatchableProperty.uncatchable()` (chặn bóng giai đoạn đánh qua `THROWN_POKEBALL_HIT` `Priority.HIGHEST`), luôn gán `state.activeBoss` & `entityUuid` **trước** `addFreshEntity`. Live log bắt buộc có **`isCatchable=true isAlive=true`**. |
| **`BUG-05`** | **Hết giờ Choáng nhưng Boss không biến mất, đứng chắn lối đi** | Boss cũ hoặc entity bị trôi/orphaned khỏi chunk gốc không bị quét hết khi hết giờ. | Kiểm tra `purgeAllLoadedBossEntities` quét cả vùng 96 block lẫn toàn bộ `overworld.getAllEntities()` theo `NBT_BOSS_ID` + giữ lệnh `/wb purge`. Live test `wb purge` phải xóa sạch **`>= 1`** entity đang tải. |
| **`BUG-06`** | **`ConcurrentModificationException` khi nạp chunk có Boss cũ (`ServerEntityManager`)** | Gọi `pe.discard()` đồng bộ ngay bên trong callback `ServerEntityEvents.ENTITY_LOAD` *(lưu ý: `server.execute()` chạy inline trên server thread nên cũng không tránh được!)*. | Luôn đẩy entity cần xóa vào `pendingDiscards` và xả ở đầu `END_SERVER_TICK`. Live log bắt buộc **`CME=0`**. |
| **`BUG-07`** | **Crash / lỗi Codec `"EVs cannot exceed a total of 510"` khi lưu/nạp chunk Boss full `252×6` EV** | `EVs.CODEC` của Cobblemon chặn `sum(EV) > 510` khi decode NBT chunk hoặc packet. | Chỉ nạp `252×6 = 1512 EV` ngay tại `BATTLE_STARTED_PRE` (trước `packTeam()` gửi sang Showdown — `sim/pokemon.js` nhận `0..255` mỗi chỉ số không chặn 510), và lập tức khôi phục `{HP: 252, còn lại: 0}` tại `BATTLE_STARTED_POST`. Live log bắt buộc **`battleEV=1512, savedEV=252`** và **`EV_CODEC_ERR=0`**. |
| **`BUG-08`** | **Người chơi phải xếp hàng chờ nhau đánh Boss / 1 người rút lui làm hỏng trận đồng đội** | `ChallengeHandler` mặc định từ chối khi `target.isBusy()` hoặc `battleId != null`; `BattlePokemon` mặc định có thể chạy post-battle ops lên entity gốc. | Kiểm tra `ChallengeHandlerMixin` (`MIXIN_ERR=0`), truyền `Collections.emptyList()` cho `postBattlePokemonOperations` & no-op cho `postBattleEntityOperations`, chia sẻ 1 pool HP sống `ShowdownBossBridge` (không xóa khi còn người đánh) và đồng bộ `BattleHealthChangePacket`. |
| **`BUG-09`** | **Ném nhanh nhiều bóng khi đang lắc làm va chạm mất bóng / bắt trùng 2 con** | Không khóa slot trong lúc bóng đang lắc (`captureInProgressBy`) hoặc chỉ chặn người khác mà không chặn chính mình spam click. | Kiểm tra `caughtPlayers.contains(uuid)` chặn ngay người đã bắt (tự nhả trả bóng), khóa `captureInProgressBy != null` cho cả bản thân lẫn đồng đội trong lúc bóng đang lắc, và reset khóa sạch sau breakout/capture. |
| **`BUG-10`** | **Bị lỗi trùng 2 file mod JAR trên PikaMC khi giải nén bản vá** | Đổi tên file `.jar` theo version (`-2.0.0.jar`, `-2.1.0.jar`) làm `Unarchive` trên PikaMC giữ lại cả file cũ lẫn mới → Fabric crash do trùng Mod ID `legendary_world_boss`. | **LUÔN GIỮ NGUYÊN tên file `mods/legendary-world-boss-1.0.0.jar`** trong `PIKAMC-PATCH-WorldBoss.zip` (chỉ tăng `"version"` bên trong `fabric.mod.json`) và đóng gói chuẩn dấu `/` POSIX. |
| **`BUG-15`** | **Boss quá to (`×15–×25`) sinh hạt hiệu ứng Aura gây tụt FPS / đứng hình trên máy yếu** | Hạt hiệu ứng (Dust/Flame/Spore/Lava) vẽ chồng lấp alpha-overdraw gây quá tải GPU khi phóng đại Boss `×5–×25`. | **Loại bỏ 100% hạt hiệu ứng (`0` particle)** — chỉ giữ duy nhất **viền phát sáng Đỏ/Đỏ huyết/Xanh** (`setGlowingTag` + Scoreboard Team, `0` hạt, `0` lag GPU) và ẩn `(×N)` sau máu khỏi mọi thông báo & Boss Bar (`MULT_SHOWN=0`). |
| **`BUG-16`** | **Crash toàn bộ server (`Non [a-z0-9/._-] character in path of location: cobblemon:tapu lele`) khi hạ World Boss có dấu cách/ký tự đặc biệt (`Tapu Lele`, `Tapu Koko`, `Ho-Oh`, `Chien-Pao`, `Type: Null`...) hoặc 3+ người đóng trận cùng lúc** | `WorldBossManager` lưu `species.getName().toLowerCase()` (`"tapu lele"`) và gọi `PokemonSpecies.getByName()` → ném `ResourceLocationException` không bắt trong `END_SERVER_TICK` làm sập server; ngoài ra gọi `battle.stop()` đồng bộ lồng nhau trong `BATTLE_ENDED`. | Lưu chuẩn `species.getResourceIdentifier().toString()` (`cobblemon:tapulele`), cấm gọi trực tiếp `PokemonSpecies.getByName()` trên cả 2 mod (dùng `resolveSpecies` an toàn + tự migrate file state cũ), tách `battle.stop()` sang tick kế tiếp (`pendingBattlesToStop`) và bọc `try/catch` vòng `onServerTick`. Live test `/wb selftest` bắt buộc đạt **`T1_ALL_SPECIES=true` (92/92), `T2_LEGACY_TAPU_LELE_STUN=true`, `T3_COOP_4PLAYERS_DEFEAT=true (joined=4,closed=4)`, `RESLOC_ERR=0`**. |

---

## 2. Nhóm Bug Hạ tầng Server / Modpack COBBLEVERSE (`1.21.1` Fabric)

| Mã | Triệu chứng thực tế đã gặp | Nguyên nhân gốc | Kiểm tra bắt buộc |
| :-: | :--- | :--- | :--- |
| **`BUG-11`** | **Giải nén `.zip` lên Linux PikaMC bị tạo file tên chứa dấu `\`, server không nhận mod/datapack** | `Compress-Archive` của PowerShell trên Windows ghi đường dẫn `\` thay vì `/` POSIX. | Mọi file `.zip` phát hành (`PIKAMC-PATCH-*.zip`, `PIKAMC-SERVER-UPLOAD-*.zip`, datapack `.zip`) **bắt buộc** nén bằng `System.IO.Compression.ZipFile` với entry POSIX `/` và verify lại danh sách entry sau khi nén. |
| **`BUG-12`** | **Phòng Gym / Tháp Necrozma dẫm tấm áp lực vàng không spawn NPC/Boss** | `enable-command-block=false` trong `server.properties` (các công trình COBBLEVERSE dùng Command Block ẩn). | Luôn giữ **`enable-command-block=true`** trong `server/server.properties` & gói upload PikaMC. |
| **`BUG-13`** | **Datapack tải ngoài (như VanillaTweaks MC `26.4` / `1.20`) bị MC `1.21.1` bỏ qua im lặng** | Sai `pack_format` (`!= 48`), dùng thư mục số nhiều (`recipes/`) hoặc khóa recipe kiểu chuỗi cũ/mới không hợp chuẩn `1.21.1`. | Luôn kiểm tra `pack_format: 48`, thư mục số ít (`recipe/`, `loot_table/`), và xác nhận datapack xuất hiện trong danh sách enabled khi boot test live. |
| **`BUG-14`** | **Treo PowerShell khi chạy boot test server tự động** | Bật `RedirectStandardOutput`/`Error` mà không đọc async gây đầy buffer 4KB deadlock; hoặc gửi nhiều lệnh stdin sát nhau khi server đang nạp chunk. | Harness boot test luôn giữ `RedirectStandardOutput=$false`, `RedirectStandardError=$false`, poll `logs/latest.log` bằng `FileShare.ReadWrite`, và dùng `Wait-LogPattern` giữa các lệnh. |

---

## 3. Quy trình Chạy Pre-Release Gate (Bắt buộc trước mọi bản vá mới)

1. Rà soát toàn bộ **`BUG-01` → `BUG-16`** đối chiếu với phần code vừa sửa.
2. Biên dịch bằng `javac --release 21 @build/javac.args` (0 lỗi, 0 thiếu file Mixin/JSON).
3. Chạy **live boot-test** trên `server/` kiểm tra tự động:
   - `EXIT_CODE=0`, `BOOT=True`
   - `CME=0`, `MIXIN_ERR=0`, `EV_CODEC_ERR=0`, `RESLOC_ERR=0`, `LWB_ERR=0`, `DIRTY_NICK=0`
   - `Showdown Co-op Boss HP hook status: OK`
   - `wb selftest`: `T1_ALL_SPECIES=true`, `T2_LEGACY_TAPU_LELE_STUN=true`, `T3_COOP_4PLAYERS_DEFEAT=true`, `ALL_PASS=true`
   - `battleEV=1512, savedEV=252`
   - `isCatchable=true isAlive=true nickname=null evTotal=0`
   - `wb purge` dọn sạch thực thể, `client-pack/mods/` giữ nguyên `146` jar nếu là mod Server-only.
4. Xóa file trạng thái tạm `server/config/legendary_world_boss_state.json`, nén lại bản vá với đường dẫn POSIX `/` và verify toàn bộ entry trong `.zip` trước khi giao cho người dùng.
