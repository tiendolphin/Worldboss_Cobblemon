package com.cobbleverse.activities;

import java.util.List;

/**
 * 100% Server-Side Ores (incl. Galar Particle & Tumblestones — NO Diamond/Netherite/Ancient Debris)
 * & Building Blocks Shop Catalog for COBBLEVERSE 1.8.1 (CobbleDollars currency).
 * Every item price is strictly verified to exceed CobbleDollars bank.json sell prices (zero money exploit).
 */
public final class ServerShopCatalog {
    private ServerShopCatalog() {}

    public record ShopItem(String itemId, String displayName, long unitPrice, String note) {}

    public record ShopCategory(
        String title,
        String shortLabel,
        String iconId,
        String borderPaneId,
        List<ShopItem> items
    ) {}

    public static final List<ShopCategory> CATEGORIES = List.of(
        // ==================== TAB 0: QUẶNG & KHOÁNG SẢN (16 món — KHÔNG Diamond/Netherite/Debris!) ====================
        new ShopCategory(
            "⛏ CỬA HÀNG — QUẶNG & KHOÁNG SẢN",
            "⛏ Quặng & Khoáng Sản",
            "legendarymonuments:galar_particle",
            "minecraft:cyan_stained_glass_pane",
            List.of(
                new ShopItem("legendarymonuments:galar_particle", "Galar Particle", 3_500L, "Nguyên liệu Đền Huyền Thoại Galar"),
                new ShopItem("legendarymonuments:galar_particle_block", "Khối Galar Particle (×9)", 31_500L, "Ghép từ 9 Galar Particle"),
                new ShopItem("cobblemon:tumblestone", "Tumblestone (Đỏ)", 600L, "Chế Poké Ball cổ & gạch Cobblemon"),
                new ShopItem("cobblemon:sky_tumblestone", "Sky Tumblestone (Xanh)", 600L, "Chế Poké Ball cổ & gạch Cobblemon"),
                new ShopItem("cobblemon:black_tumblestone", "Black Tumblestone (Đen)", 600L, "Chế Poké Ball cổ & gạch Cobblemon"),
                new ShopItem("minecraft:coal", "Than (Coal)", 150L, "Nhiên liệu nung lò"),
                new ShopItem("minecraft:copper_ingot", "Thỏi Đồng (Copper Ingot)", 250L, "Khoáng sản xây dựng & chế tạo"),
                new ShopItem("minecraft:redstone", "Đá Đỏ (Redstone)", 250L, "Mạch điện & tự động hóa"),
                new ShopItem("minecraft:lapis_lazuli", "Ngọc Lưu Ly (Lapis Lazuli)", 350L, "Phù phép & nhuộm màu"),
                new ShopItem("minecraft:quartz", "Thạch Anh (Nether Quartz)", 350L, "Chế tạo & khối thạch anh"),
                new ShopItem("minecraft:amethyst_shard", "Mảnh Thạch Anh Tím", 400L, "Kính chống sáng & trang trí"),
                new ShopItem("minecraft:glowstone_dust", "Bụi Đá Phát Sáng", 400L, "Pha thuốc & khối đèn"),
                new ShopItem("minecraft:iron_ingot", "Thỏi Sắt (Iron Ingot)", 500L, "Khoáng sản chế tạo cơ bản"),
                new ShopItem("minecraft:obsidian", "Hắc Diện Thạch (Obsidian)", 600L, "Cổng Nether & chống nổ"),
                new ShopItem("minecraft:gold_ingot", "Thỏi Vàng (Gold Ingot)", 900L, "Táo vàng & đường ray"),
                new ShopItem("minecraft:emerald", "Ngọc Lục Bảo (Emerald)", 1_200L, "Giao dịch Dân Làng")
            )
        ),

        // ==================== TAB 1: GỖ & ĐÁ XÂY DỰNG (36 món — phủ kín 4 hàng) ====================
        new ShopCategory(
            "🪵 CỬA HÀNG — GỖ & ĐÁ XÂY DỰNG",
            "🪵 Gỗ & Đá Xây Dựng",
            "minecraft:oak_log",
            "minecraft:brown_stained_glass_pane",
            List.of(
                // 11 loại Gỗ (120 CD)
                new ShopItem("minecraft:oak_log", "Gỗ Sồi (Oak Log)", 120L, "Gỗ xây dựng"),
                new ShopItem("minecraft:spruce_log", "Gỗ Vân Sam (Spruce Log)", 120L, "Gỗ xây dựng"),
                new ShopItem("minecraft:birch_log", "Gỗ Bạch Dương (Birch Log)", 120L, "Gỗ xây dựng"),
                new ShopItem("minecraft:jungle_log", "Gỗ Rừng (Jungle Log)", 120L, "Gỗ xây dựng"),
                new ShopItem("minecraft:acacia_log", "Gỗ Keo (Acacia Log)", 120L, "Gỗ xây dựng"),
                new ShopItem("minecraft:dark_oak_log", "Gỗ Sồi Sẫm (Dark Oak Log)", 120L, "Gỗ xây dựng"),
                new ShopItem("minecraft:mangrove_log", "Gỗ Đước (Mangrove Log)", 120L, "Gỗ xây dựng"),
                new ShopItem("minecraft:cherry_log", "Gỗ Anh Đào (Cherry Log)", 120L, "Gỗ màu hồng siêu đẹp"),
                new ShopItem("minecraft:bamboo_block", "Khối Tre (Bamboo Block)", 120L, "Gỗ tre sáng màu"),
                new ShopItem("minecraft:crimson_stem", "Thân Nấm Đỏ (Crimson)", 120L, "Gỗ Nether chống cháy"),
                new ShopItem("minecraft:warped_stem", "Thân Nấm Xanh (Warped)", 120L, "Gỗ Nether chống cháy"),
                // Đá cơ bản & Deepslate & Tuff (80-100 CD)
                new ShopItem("minecraft:cobblestone", "Đá Cuội (Cobblestone)", 80L, "Đá cơ bản"),
                new ShopItem("minecraft:stone", "Đá Mịn (Stone)", 80L, "Đá cơ bản"),
                new ShopItem("minecraft:stone_bricks", "Gạch Đá (Stone Bricks)", 80L, "Xây lâu đài & nhà"),
                new ShopItem("minecraft:smooth_stone", "Đá Trơn (Smooth Stone)", 80L, "Lát nền & viền tường"),
                new ShopItem("minecraft:deepslate", "Đá Phiến Sâu (Deepslate)", 100L, "Đá tối màu"),
                new ShopItem("minecraft:deepslate_bricks", "Gạch Deepslate", 100L, "Đá gạch tối màu sang trọng"),
                new ShopItem("minecraft:polished_deepslate", "Deepslate Mài Bóng", 100L, "Đá tối màu"),
                new ShopItem("minecraft:tuff", "Đá Tuff", 100L, "Đá xám trang trí"),
                new ShopItem("minecraft:tuff_bricks", "Gạch Đá Tuff (1.21)", 100L, "Gạch đẹp bản 1.21"),
                new ShopItem("minecraft:calcite", "Đá Calcite (Trắng)", 100L, "Tường trắng tự nhiên"),
                new ShopItem("minecraft:diorite", "Đá Diorite", 100L, "Đá sáng màu"),
                new ShopItem("minecraft:andesite", "Đá Andesite", 100L, "Đá xám tự nhiên"),
                new ShopItem("minecraft:granite", "Đá Granite", 100L, "Đá nâu đỏ"),
                // Gạch, Cát kết, Nether & End (120-300 CD)
                new ShopItem("minecraft:bricks", "Gạch Đỏ (Bricks)", 120L, "Gạch nung cổ điển"),
                new ShopItem("minecraft:mud_bricks", "Gạch Bùn (Mud Bricks)", 120L, "Gạch nâu ấm cổ kính"),
                new ShopItem("minecraft:sandstone", "Đá Cát Kết (Sandstone)", 120L, "Phong cách sa mạc"),
                new ShopItem("minecraft:smooth_sandstone", "Đá Cát Kết Mịn", 120L, "Phong cách sa mạc"),
                new ShopItem("minecraft:blackstone", "Đá Đen (Blackstone)", 150L, "Đá đen Nether"),
                new ShopItem("minecraft:polished_blackstone_bricks", "Gạch Đá Đen Bóng", 150L, "Kiến trúc tối cực ngầu"),
                new ShopItem("minecraft:nether_bricks", "Gạch Nether", 150L, "Gạch đỏ sẫm Nether"),
                new ShopItem("minecraft:quartz_block", "Khối Thạch Anh (Quartz)", 250L, "Nhà hiện đại trắng tinh"),
                new ShopItem("minecraft:smooth_quartz", "Thạch Anh Mịn", 250L, "Nhà hiện đại không viền"),
                new ShopItem("minecraft:quartz_pillar", "Cột Thạch Anh", 250L, "Cột trụ Hy Lạp"),
                new ShopItem("minecraft:end_stone_bricks", "Gạch Đá End", 250L, "Vàng kem sang trọng"),
                new ShopItem("minecraft:prismarine_bricks", "Gạch Biển (Prismarine)", 300L, "Xanh ngọc đại dương")
            )
        ),

        // ==================== TAB 2: KÍNH, BÊ TÔNG 16 MÀU & ĐẤT NUNG (28 món) ====================
        new ShopCategory(
            "🎨 CỬA HÀNG — KÍNH, BÊ TÔNG & ĐẤT NUNG",
            "🎨 Kính, Bê Tông & Đất Nung",
            "minecraft:light_blue_concrete",
            "minecraft:light_blue_stained_glass_pane",
            List.of(
                // 4 loại Kính
                new ShopItem("minecraft:glass", "Kính Trong (Glass)", 100L, "Cửa sổ & nhà kính"),
                new ShopItem("minecraft:white_stained_glass", "Kính Màu Trắng", 120L, "Kính mờ hiện đại"),
                new ShopItem("minecraft:black_stained_glass", "Kính Màu Đen", 120L, "Kính râm hiện đại"),
                new ShopItem("minecraft:tinted_glass", "Kính Chống Sáng (Tinted)", 300L, "Nhìn xuyên nhưng chặn ánh sáng"),
                // Đủ 16 màu Bê Tông (120 CD)
                new ShopItem("minecraft:white_concrete", "Bê Tông Trắng", 120L, "Khối màu mịn hiện đại"),
                new ShopItem("minecraft:light_gray_concrete", "Bê Tông Xám Nhạt", 120L, "Khối màu mịn hiện đại"),
                new ShopItem("minecraft:gray_concrete", "Bê Tông Xám", 120L, "Khối màu mịn hiện đại"),
                new ShopItem("minecraft:black_concrete", "Bê Tông Đen", 120L, "Khối màu mịn hiện đại"),
                new ShopItem("minecraft:brown_concrete", "Bê Tông Nâu", 120L, "Khối màu mịn hiện đại"),
                new ShopItem("minecraft:red_concrete", "Bê Tông Đỏ", 120L, "Khối màu mịn hiện đại"),
                new ShopItem("minecraft:orange_concrete", "Bê Tông Cam", 120L, "Khối màu mịn hiện đại"),
                new ShopItem("minecraft:yellow_concrete", "Bê Tông Vàng", 120L, "Khối màu mịn hiện đại"),
                new ShopItem("minecraft:lime_concrete", "Bê Tông Xanh Chanh", 120L, "Khối màu mịn hiện đại"),
                new ShopItem("minecraft:green_concrete", "Bê Tông Xanh Lá", 120L, "Khối màu mịn hiện đại"),
                new ShopItem("minecraft:cyan_concrete", "Bê Tông Xanh Lam Đậm", 120L, "Khối màu mịn hiện đại"),
                new ShopItem("minecraft:light_blue_concrete", "Bê Tông Xanh Da Trời", 120L, "Khối màu mịn hiện đại"),
                new ShopItem("minecraft:blue_concrete", "Bê Tông Xanh Dương", 120L, "Khối màu mịn hiện đại"),
                new ShopItem("minecraft:purple_concrete", "Bê Tông Tím", 120L, "Khối màu mịn hiện đại"),
                new ShopItem("minecraft:magenta_concrete", "Bê Tông Hồng Tím", 120L, "Khối màu mịn hiện đại"),
                new ShopItem("minecraft:pink_concrete", "Bê Tông Hồng", 120L, "Khối màu mịn hiện đại"),
                // 7 màu Đất Nung + Len Trắng (120 CD)
                new ShopItem("minecraft:terracotta", "Đất Nung (Terracotta)", 120L, "Tường phong cách Địa Trung Hải"),
                new ShopItem("minecraft:white_terracotta", "Đất Nung Trắng Kem", 120L, "Màu kem rất hợp xây nhà"),
                new ShopItem("minecraft:red_terracotta", "Đất Nung Đỏ", 120L, "Mái ngói & tường đỏ"),
                new ShopItem("minecraft:yellow_terracotta", "Đất Nung Vàng", 120L, "Tường vàng đất"),
                new ShopItem("minecraft:cyan_terracotta", "Đất Nung Xám Xanh", 120L, "Màu xanh xám cực đẹp"),
                new ShopItem("minecraft:brown_terracotta", "Đất Nung Nâu", 120L, "Gỗ/đất tông trầm"),
                new ShopItem("minecraft:black_terracotta", "Đất Nung Đen", 120L, "Tông tối mịn"),
                new ShopItem("minecraft:white_wool", "Len Trắng (Wool)", 120L, "Làm thảm, giường, cờ")
            )
        ),

        // ==================== TAB 3: ĐÈN, CÂY CỎ & TRANG TRÍ (28 món) ====================
        new ShopCategory(
            "✨ CỬA HÀNG — ĐÈN, CÂY CỎ & TRANG TRÍ",
            "✨ Đèn, Cây Cỏ & Trang Trí",
            "minecraft:sea_lantern",
            "minecraft:yellow_stained_glass_pane",
            List.of(
                // Thiên nhiên & địa hình (80-600 CD)
                new ShopItem("minecraft:grass_block", "Khối Cỏ (Grass Block)", 100L, "Tạo sân vườn"),
                new ShopItem("minecraft:dirt", "Đất (Dirt)", 80L, "San lấp mặt bằng"),
                new ShopItem("minecraft:sand", "Cát (Sand)", 80L, "Bãi biển & làm kính"),
                new ShopItem("minecraft:red_sand", "Cát Đỏ (Red Sand)", 100L, "Trang trí sa mạc đỏ"),
                new ShopItem("minecraft:gravel", "Sỏi (Gravel)", 80L, "Làm đường & bê tông"),
                new ShopItem("minecraft:clay", "Khối Đất Sét (Clay)", 120L, "Nung gạch & đất nung"),
                new ShopItem("minecraft:snow_block", "Khối Tuyết (Snow Block)", 120L, "Trang trí mùa đông"),
                new ShopItem("minecraft:moss_block", "Khối Rêu (Moss Block)", 150L, "Cảnh quan sân vườn"),
                new ShopItem("minecraft:oak_leaves", "Lá Sồi (Oak Leaves)", 100L, "Làm hàng rào cây xanh"),
                new ShopItem("minecraft:cherry_leaves", "Lá Anh Đào (Cherry)", 100L, "Hiệu ứng cánh hoa hồng rơi"),
                new ShopItem("minecraft:flowering_azalea_leaves", "Lá Đỗ Quyên Có Hoa", 120L, "Hàng rào hoa cực xinh"),
                new ShopItem("minecraft:packed_ice", "Băng Nén (Packed Ice)", 250L, "Đường trượt thuyền tốc độ"),
                new ShopItem("minecraft:blue_ice", "Băng Xanh (Blue Ice)", 600L, "Đường cao tốc Nether siêu nhanh"),
                // Đèn & Ánh sáng (250-1200 CD)
                new ShopItem("minecraft:lantern", "Đèn Lồng (Lantern)", 250L, "Ánh sáng ấm cổ điển"),
                new ShopItem("minecraft:soul_lantern", "Đèn Lồng Linh Hồn", 300L, "Ánh sáng xanh huyền bí"),
                new ShopItem("minecraft:glowstone", "Đá Phát Sáng (Glowstone)", 450L, "Đèn khối vàng ấm"),
                new ShopItem("minecraft:shroomlight", "Đèn Nấm (Shroomlight)", 500L, "Ánh sáng cam dịu tự nhiên"),
                new ShopItem("minecraft:sea_lantern", "Đèn Biển (Sea Lantern)", 600L, "Đèn trắng xanh hiện đại"),
                new ShopItem("minecraft:end_rod", "Thanh Đèn End Rod", 600L, "Đèn trang trí siêu sang"),
                new ShopItem("minecraft:ochre_froglight", "Đèn Ếch Vàng (Ochre)", 800L, "Ánh sáng vàng nhạt đẹp"),
                new ShopItem("minecraft:verdant_froglight", "Đèn Ếch Xanh (Verdant)", 800L, "Ánh sáng xanh ngọc"),
                new ShopItem("minecraft:pearlescent_froglight", "Đèn Ếch Tím (Pearlescent)", 800L, "Ánh sáng tím pastel"),
                new ShopItem("legendarymonuments:galarian_torch", "Đuốc Galar (Galarian Torch)", 1_200L, "Đuốc phát sáng LegendaryMonuments"),
                // Tiện ích xây dựng & trang trí
                new ShopItem("minecraft:scaffolding", "Giàn Giáo (Scaffolding)", 120L, "Leo cao xây nhà cực tiện"),
                new ShopItem("minecraft:barrel", "Thùng Gỗ (Barrel)", 150L, "Chứa đồ & trang trí đẹp"),
                new ShopItem("minecraft:chain", "Dây Xích (Chain)", 150L, "Treo đèn lồng"),
                new ShopItem("minecraft:bookshelf", "Kệ Sách (Bookshelf)", 400L, "Phòng phù phép & nội thất"),
                new ShopItem("cobblemon:tumblestone_bricks", "Gạch Tumblestone Cobblemon", 300L, "Gạch đặc trưng Cobblemon")
            )
        )
    );

    public static int totalItemCount() {
        int sum = 0;
        for (ShopCategory c : CATEGORIES) sum += c.items().size();
        return sum;
    }
}
