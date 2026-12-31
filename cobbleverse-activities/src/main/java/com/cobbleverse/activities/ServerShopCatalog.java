package com.cobbleverse.activities;

import java.util.List;

/**
 * EconomyShopGUI / ShopGUI+ style 100% Server-Side Shop Catalog (v2.0) for COBBLEVERSE 1.8.1.
 * Currency: CobbleDollars (CD).
 * 6 curated categories (218 verified items) organized into clean thematic pages so color & material families
 * are NEVER cut in half:
 *   1. Quặng & Khoáng Sản (16 items — exact original set incl. Galar Particle & Tumblestones, NO Diamond/Netherite/Debris)
 *   2. Gỗ & Sản Phẩm Gỗ (41 items — 2 pages: Logs + Stripped Logs + Planks + Apricorn Wood + Scaffolding/Ladder)
 *   3. Đá, Gạch & Kiến Trúc 1.21 (56 items — 2 pages: Stone, Deepslate, Tuff 1.21, Waxed Copper 1.21, Blackstone, Quartz, Prismarine, Cobblemon Tumblestone)
 *   4. Bê Tông & Đất Nung (33 items — 2 pages: 16 Concrete + 17 Terracotta)
 *   5. Kính Màu, Len & Thuốc Nhuộm (50 items — 3 pages: 18 Glass + 16 Wool + 16 Dye)
 *   6. Đèn & Ánh Sáng (22 items — 1 page: all Vanilla + 1.21 Copper Bulbs + Galarian Torch)
 * Every price is strictly greater than CobbleDollars bank.json sell prices (zero money exploit).
 */
public final class ServerShopCatalog {
    private ServerShopCatalog() {}

    public record ShopItem(String itemId, String displayName, long unitPrice, String note) {}

    public record ShopPage(String pageTitle, List<ShopItem> items) {}

    public record ShopCategory(
        String id,
        String displayName,
        String iconId,
        String borderPaneId,
        String priceRangeLabel,
        List<String> summaryLines,
        boolean glowingIcon,
        List<ShopPage> pages
    ) {
        public int itemCount() {
            int sum = 0;
            for (ShopPage p : pages) sum += p.items().size();
            return sum;
        }
    }

    public static final List<ShopCategory> CATEGORIES = List.of(
        // ==================== 1. QUẶNG & KHOÁNG SẢN (16 món — GIỮ NGUYÊN SHOP CŨ!) ====================
        new ShopCategory(
            "ores",
            "⛏ QUẶNG & KHOÁNG SẢN",
            "legendarymonuments:galar_particle",
            "minecraft:cyan_stained_glass_pane",
            "150 – 31,500 CD",
            List.of(
                "Galar Particle, Khối Galar Particle ×9",
                "3 loại Tumblestone (Cobblemon)",
                "Than, Đồng, Sắt, Vàng, Redstone, Lapis, Quartz, Emerald"
            ),
            true,
            List.of(
                new ShopPage("Quặng & Khoáng Sản (16 món)", List.of(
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
                ))
            )
        ),

        // ==================== 2. GỖ & SẢN PHẨM GỖ (41 món — 2 trang siêu gọn!) ====================
        new ShopCategory(
            "wood",
            "🪵 GỖ & SẢN PHẨM GỖ",
            "minecraft:cherry_log",
            "minecraft:brown_stained_glass_pane",
            "35 – 140 CD",
            List.of(
                "Đủ 12 loại Gỗ Log (gồm Gỗ Apricorn Cobblemon)",
                "Đủ 12 loại Gỗ Bóc Vỏ (Stripped Log)",
                "Đủ 12 loại Ván Gỗ (Planks), Tre Mosaic & Giàn Giáo"
            ),
            false,
            List.of(
                new ShopPage("Trang 1/2 — Gỗ Nguyên Cây & Gỗ Bóc Vỏ", List.of(
                    // 12 Logs (120 CD)
                    new ShopItem("minecraft:oak_log", "Gỗ Sồi (Oak Log)", 120L, "Gỗ nguyên khối"),
                    new ShopItem("minecraft:spruce_log", "Gỗ Vân Sam (Spruce Log)", 120L, "Gỗ nguyên khối tông trầm"),
                    new ShopItem("minecraft:birch_log", "Gỗ Bạch Dương (Birch Log)", 120L, "Gỗ nguyên khối sáng"),
                    new ShopItem("minecraft:jungle_log", "Gỗ Rừng (Jungle Log)", 120L, "Gỗ nhiệt đới"),
                    new ShopItem("minecraft:acacia_log", "Gỗ Keo (Acacia Log)", 120L, "Gỗ xám cam"),
                    new ShopItem("minecraft:dark_oak_log", "Gỗ Sồi Sẫm (Dark Oak)", 120L, "Gỗ tối cổ điển"),
                    new ShopItem("minecraft:mangrove_log", "Gỗ Đước (Mangrove Log)", 120L, "Gỗ đỏ nâu ấm"),
                    new ShopItem("minecraft:cherry_log", "Gỗ Anh Đào (Cherry Log)", 120L, "Gỗ hồng siêu đẹp"),
                    new ShopItem("minecraft:bamboo_block", "Khối Tre (Bamboo Block)", 120L, "Khối tre xanh"),
                    new ShopItem("minecraft:crimson_stem", "Thân Nấm Đỏ (Crimson)", 120L, "Gỗ Nether chống cháy"),
                    new ShopItem("minecraft:warped_stem", "Thân Nấm Xanh (Warped)", 120L, "Gỗ Nether xanh ngọc"),
                    new ShopItem("cobblemon:apricorn_log", "Gỗ Apricorn (Cobblemon)", 140L, "Gỗ đặc trưng Cobblemon"),
                    // 12 Stripped Logs (120-140 CD)
                    new ShopItem("minecraft:stripped_oak_log", "Gỗ Sồi Bóc Vỏ", 120L, "Cột nhà cực đẹp"),
                    new ShopItem("minecraft:stripped_spruce_log", "Gỗ Vân Sam Bóc Vỏ", 120L, "Tường gỗ trầm sang"),
                    new ShopItem("minecraft:stripped_birch_log", "Gỗ Bạch Dương Bóc Vỏ", 120L, "Tường gỗ sáng mịn"),
                    new ShopItem("minecraft:stripped_jungle_log", "Gỗ Rừng Bóc Vỏ", 120L, "Gỗ bóc vỏ màu ấm"),
                    new ShopItem("minecraft:stripped_acacia_log", "Gỗ Keo Bóc Vỏ", 120L, "Gỗ bóc vỏ cam rực"),
                    new ShopItem("minecraft:stripped_dark_oak_log", "Gỗ Sồi Sẫm Bóc Vỏ", 120L, "Cột nhà cổ điển"),
                    new ShopItem("minecraft:stripped_mangrove_log", "Gỗ Đước Bóc Vỏ", 120L, "Gỗ đỏ rượu vang"),
                    new ShopItem("minecraft:stripped_cherry_log", "Gỗ Anh Đào Bóc Vỏ", 120L, "Gỗ hồng pastel"),
                    new ShopItem("minecraft:stripped_bamboo_block", "Khối Tre Bóc Vỏ", 120L, "Sàn tre vàng sáng"),
                    new ShopItem("minecraft:stripped_crimson_stem", "Thân Crimson Bóc Vỏ", 120L, "Gỗ tím đỏ chống cháy"),
                    new ShopItem("minecraft:stripped_warped_stem", "Thân Warped Bóc Vỏ", 120L, "Gỗ xanh ngọc chống cháy"),
                    new ShopItem("cobblemon:stripped_apricorn_log", "Gỗ Apricorn Bóc Vỏ", 140L, "Gỗ Cobblemon bóc vỏ")
                )),
                new ShopPage("Trang 2/2 — Ván Gỗ, Tre Mosaic & Giàn Giáo", List.of(
                    // 12 Planks (35-45 CD)
                    new ShopItem("minecraft:oak_planks", "Ván Gỗ Sồi", 35L, "Ván gỗ cơ bản"),
                    new ShopItem("minecraft:spruce_planks", "Ván Gỗ Vân Sam", 35L, "Ván gỗ nâu ấm"),
                    new ShopItem("minecraft:birch_planks", "Ván Gỗ Bạch Dương", 35L, "Ván gỗ sáng"),
                    new ShopItem("minecraft:jungle_planks", "Ván Gỗ Rừng", 35L, "Ván gỗ hồng nâu"),
                    new ShopItem("minecraft:acacia_planks", "Ván Gỗ Keo", 35L, "Ván gỗ cam"),
                    new ShopItem("minecraft:dark_oak_planks", "Ván Gỗ Sồi Sẫm", 35L, "Ván gỗ nâu đen"),
                    new ShopItem("minecraft:mangrove_planks", "Ván Gỗ Đước", 35L, "Ván gỗ đỏ thẫm"),
                    new ShopItem("minecraft:cherry_planks", "Ván Gỗ Anh Đào", 35L, "Ván gỗ hồng phấn"),
                    new ShopItem("minecraft:bamboo_planks", "Ván Tre (Bamboo)", 35L, "Ván tre vàng"),
                    new ShopItem("minecraft:crimson_planks", "Ván Gỗ Crimson", 35L, "Ván gỗ Nether đỏ tím"),
                    new ShopItem("minecraft:warped_planks", "Ván Gỗ Warped", 35L, "Ván gỗ Nether xanh"),
                    new ShopItem("cobblemon:apricorn_planks", "Ván Gỗ Apricorn", 45L, "Ván gỗ Cobblemon"),
                    // Extras (5 items -> 17 total on page 2)
                    new ShopItem("minecraft:bamboo_mosaic", "Tre Ghép Hoa (Bamboo Mosaic)", 60L, "Lát sàn hoa văn cực đẹp"),
                    new ShopItem("minecraft:mangrove_roots", "Rễ Cây Đước", 90L, "Khung gỗ trang trí rỗng"),
                    new ShopItem("minecraft:bookshelf", "Kệ Sách (Bookshelf)", 350L, "Nội thất & phòng phù phép"),
                    new ShopItem("minecraft:ladder", "Thang Gỗ (Ladder)", 60L, "Leo lên xuống gọn gàng"),
                    new ShopItem("minecraft:scaffolding", "Giàn Giáo (Scaffolding)", 120L, "Leo cao xây công trình lớn")
                ))
            )
        ),

        // ==================== 3. ĐÁ, GẠCH & KIẾN TRÚC 1.21 (56 món — 2 trang đầy đặn!) ====================
        new ShopCategory(
            "stone",
            "🧱 ĐÁ, GẠCH & KIẾN TRÚC 1.21",
            "minecraft:tuff_bricks",
            "minecraft:light_gray_stained_glass_pane",
            "80 – 350 CD",
            List.of(
                "Full bộ Stone, Deepslate, Tuff 1.21 & Đồng Waxed 1.21",
                "Blackstone, Quartz, Prismarine, Mud Bricks, End Stone",
                "Full 9 loại Gạch & Đá Mài Tumblestone (Cobblemon)"
            ),
            false,
            List.of(
                new ShopPage("Trang 1/2 — Stone, Deepslate, Tuff 1.21 & Đá Tự Nhiên", List.of(
                    new ShopItem("minecraft:cobblestone", "Đá Cuội (Cobblestone)", 80L, "Đá xây dựng cơ bản"),
                    new ShopItem("minecraft:mossy_cobblestone", "Đá Cuội Rêu", 100L, "Phong cách cổ kính"),
                    new ShopItem("minecraft:stone", "Đá Mịn (Stone)", 80L, "Đá xây dựng cơ bản"),
                    new ShopItem("minecraft:smooth_stone", "Đá Trơn (Smooth Stone)", 90L, "Lát nền & viền tường"),
                    new ShopItem("minecraft:stone_bricks", "Gạch Đá (Stone Bricks)", 80L, "Xây lâu đài & pháo đài"),
                    new ShopItem("minecraft:mossy_stone_bricks", "Gạch Đá Rêu", 100L, "Tường lâu đài cổ"),
                    new ShopItem("minecraft:cracked_stone_bricks", "Gạch Đá Nứt", 100L, "Tạo chi tiết cổ kính"),
                    new ShopItem("minecraft:chiseled_stone_bricks", "Gạch Đá Chạm Khắc", 110L, "Hoa văn cột trụ"),
                    new ShopItem("minecraft:deepslate", "Đá Phiến Sâu (Deepslate)", 100L, "Tông đen xám hiện đại"),
                    new ShopItem("minecraft:cobbled_deepslate", "Đá Cuội Deepslate", 100L, "Mái nhà & nền tối"),
                    new ShopItem("minecraft:polished_deepslate", "Deepslate Mài Bóng", 110L, "Khối đá đen mịn"),
                    new ShopItem("minecraft:deepslate_bricks", "Gạch Deepslate", 110L, "Tường lâu đài tối"),
                    new ShopItem("minecraft:deepslate_tiles", "Ngói Deepslate (Tiles)", 110L, "Lợp mái cực đẹp"),
                    new ShopItem("minecraft:chiseled_deepslate", "Deepslate Chạm Khắc", 120L, "Khối trang trí viền"),
                    new ShopItem("minecraft:tuff", "Đá Tuff", 100L, "Đá xám rêu tự nhiên"),
                    new ShopItem("minecraft:polished_tuff", "Đá Tuff Mài Bóng (1.21)", 110L, "Block mới bản 1.21"),
                    new ShopItem("minecraft:tuff_bricks", "Gạch Đá Tuff (1.21)", 110L, "Gạch xám siêu sang 1.21"),
                    new ShopItem("minecraft:chiseled_tuff_bricks", "Gạch Tuff Chạm Khắc (1.21)", 120L, "Hoa văn mới bản 1.21"),
                    new ShopItem("minecraft:calcite", "Đá Calcite (Trắng)", 110L, "Tường trắng tự nhiên"),
                    new ShopItem("minecraft:granite", "Đá Granite", 100L, "Đá nâu đỏ"),
                    new ShopItem("minecraft:polished_granite", "Granite Mài Bóng", 110L, "Lát sàn đỏ nâu"),
                    new ShopItem("minecraft:diorite", "Đá Diorite", 100L, "Đá trắng đốm"),
                    new ShopItem("minecraft:polished_diorite", "Diorite Mài Bóng", 110L, "Lát sàn trắng sáng"),
                    new ShopItem("minecraft:andesite", "Đá Andesite", 100L, "Đá xám tự nhiên"),
                    new ShopItem("minecraft:polished_andesite", "Andesite Mài Bóng", 110L, "Lát sàn công nghiệp"),
                    new ShopItem("minecraft:bricks", "Gạch Đỏ (Bricks)", 120L, "Nhà gạch cổ điển"),
                    new ShopItem("minecraft:mud_bricks", "Gạch Bùn (Mud Bricks)", 120L, "Gạch nâu ấm Địa Trung Hải"),
                    new ShopItem("minecraft:smooth_sandstone", "Đá Cát Kết Mịn", 120L, "Tường vàng sa mạc")
                )),
                new ShopPage("Trang 2/2 — Đồng Waxed 1.21, Nether, End, Quartz & Tumblestone", List.of(
                    // Waxed Copper 1.21 (không bị oxy hóa đổi màu!)
                    new ShopItem("minecraft:waxed_cut_copper", "Đồng Cắt Phủ Sáp (Cam)", 240L, "Giữ nguyên màu cam vĩnh viễn"),
                    new ShopItem("minecraft:waxed_exposed_cut_copper", "Đồng Cắt Phủ Sáp (Nâu Cam)", 240L, "Giữ màu đồng cổ vĩnh viễn"),
                    new ShopItem("minecraft:waxed_weathered_cut_copper", "Đồng Cắt Phủ Sáp (Xanh Rêu)", 240L, "Giữ màu xanh rêu vĩnh viễn"),
                    new ShopItem("minecraft:waxed_oxidized_cut_copper", "Đồng Cắt Phủ Sáp (Xanh Ngọc)", 240L, "Mái vòm xanh ngọc siêu đẹp"),
                    new ShopItem("minecraft:waxed_copper_grate", "Lưới Đồng Phủ Sáp (1.21)", 260L, "Khối lưới steampunk 1.21"),
                    new ShopItem("minecraft:waxed_oxidized_copper_grate", "Lưới Đồng Xanh Ngọc (1.21)", 260L, "Lưới xanh ngọc cực chất"),
                    new ShopItem("minecraft:waxed_chiseled_copper", "Đồng Chạm Khắc (1.21)", 260L, "Hoa văn đồng bản 1.21"),
                    // Nether / End / Quartz / Prismarine
                    new ShopItem("minecraft:blackstone", "Đá Đen (Blackstone)", 150L, "Đá đen Nether"),
                    new ShopItem("minecraft:polished_blackstone_bricks", "Gạch Đá Đen Bóng", 160L, "Kiến trúc đen siêu ngầu"),
                    new ShopItem("minecraft:gilded_blackstone", "Đá Đen Dát Vàng", 350L, "Đá đen khảm vàng cực hiếm"),
                    new ShopItem("minecraft:smooth_basalt", "Đá Bazan Mịn", 140L, "Tông xám đen bóng"),
                    new ShopItem("minecraft:nether_bricks", "Gạch Nether", 150L, "Gạch đỏ sẫm Nether"),
                    new ShopItem("minecraft:red_nether_bricks", "Gạch Nether Đỏ Tươi", 170L, "Mái ngói đỏ trầm"),
                    new ShopItem("minecraft:quartz_block", "Khối Thạch Anh (Quartz)", 240L, "Nhà hiện đại trắng tinh"),
                    new ShopItem("minecraft:smooth_quartz", "Thạch Anh Mịn", 250L, "Tường trắng không viền"),
                    new ShopItem("minecraft:quartz_pillar", "Cột Thạch Anh", 250L, "Cột trụ Hy Lạp"),
                    new ShopItem("minecraft:quartz_bricks", "Gạch Thạch Anh", 250L, "Gạch trắng hiện đại"),
                    new ShopItem("minecraft:end_stone_bricks", "Gạch Đá End", 240L, "Vàng kem sang trọng"),
                    new ShopItem("minecraft:purpur_block", "Khối Purpur (End)", 250L, "Tím hoa cà End City"),
                    new ShopItem("minecraft:prismarine_bricks", "Gạch Biển (Prismarine)", 280L, "Xanh ngọc đại dương"),
                    new ShopItem("minecraft:dark_prismarine", "Prismarine Tối", 300L, "Lợp mái xanh đậm cực đẹp"),
                    // Cobblemon Tumblestone Architecture (7 items -> 28 full page!)
                    new ShopItem("cobblemon:tumblestone_bricks", "Gạch Tumblestone Đỏ", 260L, "Gạch đặc trưng Cobblemon"),
                    new ShopItem("cobblemon:sky_tumblestone_bricks", "Gạch Sky Tumblestone Xanh", 260L, "Gạch xanh Cobblemon"),
                    new ShopItem("cobblemon:black_tumblestone_bricks", "Gạch Black Tumblestone Đen", 260L, "Gạch đen Cobblemon"),
                    new ShopItem("cobblemon:polished_tumblestone", "Đá Mài Tumblestone Đỏ", 260L, "Đá bóng đỏ Cobblemon"),
                    new ShopItem("cobblemon:polished_sky_tumblestone", "Đá Mài Sky Tumblestone", 260L, "Đá bóng xanh Cobblemon"),
                    new ShopItem("cobblemon:polished_black_tumblestone", "Đá Mài Black Tumblestone", 260L, "Đá bóng đen Cobblemon"),
                    new ShopItem("cobblemon:chiseled_sky_tumblestone_bricks", "Gạch Tumblestone Chạm Khắc", 280L, "Hoa văn Cobblemon")
                ))
            )
        ),

        // ==================== 4. BÊ TÔNG & ĐẤT NUNG (33 món — 2 trang tách riêng không cắt đôi bộ màu!) ====================
        new ShopCategory(
            "concrete_terracotta",
            "🌈 BÊ TÔNG & ĐẤT NUNG (33 MÀU)",
            "minecraft:cyan_concrete",
            "minecraft:light_blue_stained_glass_pane",
            "120 CD",
            List.of(
                "Trang 1: Full 16 màu Bê Tông (Concrete) mịn đẹp",
                "Trang 2: Đất Nung gốc + Full 16 màu Terracotta",
                "Đồng giá 120 CD/block (7,680 CD / 1 Stack)"
            ),
            false,
            List.of(
                new ShopPage("Trang 1/2 — Full 16 Màu Bê Tông (Concrete)", List.of(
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
                    new ShopItem("minecraft:pink_concrete", "Bê Tông Hồng", 120L, "Khối màu mịn hiện đại")
                )),
                new ShopPage("Trang 2/2 — Full 17 Màu Đất Nung (Terracotta)", List.of(
                    new ShopItem("minecraft:terracotta", "Đất Nung Tự Nhiên", 120L, "Màu đất cam ấm cổ điển"),
                    new ShopItem("minecraft:white_terracotta", "Đất Nung Trắng Kem", 120L, "Màu kem cực đẹp cho tường nhà"),
                    new ShopItem("minecraft:light_gray_terracotta", "Đất Nung Xám Nhạt", 120L, "Tông be xám dịu mắt"),
                    new ShopItem("minecraft:gray_terracotta", "Đất Nung Xám", 120L, "Tông nâu xám trầm"),
                    new ShopItem("minecraft:black_terracotta", "Đất Nung Đen", 120L, "Tông tối mịn sang"),
                    new ShopItem("minecraft:brown_terracotta", "Đất Nung Nâu", 120L, "Tông đất sẫm"),
                    new ShopItem("minecraft:red_terracotta", "Đất Nung Đỏ", 120L, "Mái ngói & tường đỏ gạch"),
                    new ShopItem("minecraft:orange_terracotta", "Đất Nung Cam", 120L, "Tông cam đất sa mạc"),
                    new ShopItem("minecraft:yellow_terracotta", "Đất Nung Vàng", 120L, "Tường vàng Địa Trung Hải"),
                    new ShopItem("minecraft:lime_terracotta", "Đất Nung Xanh Chanh", 120L, "Tông xanh ô-liu sáng"),
                    new ShopItem("minecraft:green_terracotta", "Đất Nung Xanh Lá", 120L, "Tông rêu trầm"),
                    new ShopItem("minecraft:cyan_terracotta", "Đất Nung Xám Xanh", 120L, "Màu xám khói cực hay dùng"),
                    new ShopItem("minecraft:light_blue_terracotta", "Đất Nung Xanh Nhạt", 120L, "Tông xanh pastel dịu"),
                    new ShopItem("minecraft:blue_terracotta", "Đất Nung Xanh Dương", 120L, "Tông xanh tím trầm"),
                    new ShopItem("minecraft:purple_terracotta", "Đất Nung Tím", 120L, "Tông tím đậm mịn"),
                    new ShopItem("minecraft:magenta_terracotta", "Đất Nung Hồng Tím", 120L, "Tông đỏ rượu dịu"),
                    new ShopItem("minecraft:pink_terracotta", "Đất Nung Hồng", 120L, "Tông hồng đất dễ thương")
                ))
            )
        ),

        // ==================== 5. KÍNH MÀU, LEN & THUỐC NHUỘM (50 món — 3 trang chuẩn bộ!) ====================
        new ShopCategory(
            "glass_wool_dye",
            "🪟 KÍNH MÀU, LEN & THUỐC NHUỘM",
            "minecraft:magenta_stained_glass",
            "minecraft:magenta_stained_glass_pane",
            "100 – 300 CD",
            List.of(
                "Trang 1: Kính Trong, Tinted Glass & Full 16 màu Kính",
                "Trang 2: Full 16 màu Len (Wool)",
                "Trang 3: Full 16 màu Thuốc Nhuộm (Dye)"
            ),
            false,
            List.of(
                new ShopPage("Trang 1/3 — Kính Trong, Tinted & 16 Màu Kính", List.of(
                    new ShopItem("minecraft:glass", "Kính Trong (Glass)", 100L, "Cửa sổ & nhà kính"),
                    new ShopItem("minecraft:tinted_glass", "Kính Chống Sáng (Tinted)", 300L, "Nhìn xuyên nhưng chắn sáng"),
                    new ShopItem("minecraft:white_stained_glass", "Kính Trắng", 120L, "Kính mờ hiện đại"),
                    new ShopItem("minecraft:light_gray_stained_glass", "Kính Xám Nhạt", 120L, "Kính trong dịu mắt"),
                    new ShopItem("minecraft:gray_stained_glass", "Kính Xám", 120L, "Kính nhà cao tầng"),
                    new ShopItem("minecraft:black_stained_glass", "Kính Đen", 120L, "Kính râm hiện đại"),
                    new ShopItem("minecraft:brown_stained_glass", "Kính Nâu", 120L, "Kính màu trà"),
                    new ShopItem("minecraft:red_stained_glass", "Kính Đỏ", 120L, "Kính màu đỏ rực"),
                    new ShopItem("minecraft:orange_stained_glass", "Kính Cam", 120L, "Kính màu cam ấm"),
                    new ShopItem("minecraft:yellow_stained_glass", "Kính Vàng", 120L, "Kính màu vàng nắng"),
                    new ShopItem("minecraft:lime_stained_glass", "Kính Xanh Chanh", 120L, "Kính màu xanh neon"),
                    new ShopItem("minecraft:green_stained_glass", "Kính Xanh Lá", 120L, "Kính màu xanh lục"),
                    new ShopItem("minecraft:cyan_stained_glass", "Kính Xanh Lam Đậm", 120L, "Kính xanh ngọc sâu"),
                    new ShopItem("minecraft:light_blue_stained_glass", "Kính Xanh Da Trời", 120L, "Kính màu nước biển"),
                    new ShopItem("minecraft:blue_stained_glass", "Kính Xanh Dương", 120L, "Kính xanh dương đậm"),
                    new ShopItem("minecraft:purple_stained_glass", "Kính Tím", 120L, "Kính tím huyền bí"),
                    new ShopItem("minecraft:magenta_stained_glass", "Kính Hồng Tím", 120L, "Kính tím hồng nổi bật"),
                    new ShopItem("minecraft:pink_stained_glass", "Kính Hồng", 120L, "Kính hồng pastel")
                )),
                new ShopPage("Trang 2/3 — Full 16 Màu Len (Wool)", List.of(
                    new ShopItem("minecraft:white_wool", "Len Trắng", 120L, "Làm thảm, cờ, giường & tường"),
                    new ShopItem("minecraft:light_gray_wool", "Len Xám Nhạt", 120L, "Trang trí & làm thảm"),
                    new ShopItem("minecraft:gray_wool", "Len Xám", 120L, "Trang trí & làm thảm"),
                    new ShopItem("minecraft:black_wool", "Len Đen", 120L, "Trang trí & làm thảm"),
                    new ShopItem("minecraft:brown_wool", "Len Nâu", 120L, "Trang trí & làm thảm"),
                    new ShopItem("minecraft:red_wool", "Len Đỏ", 120L, "Trang trí & làm thảm"),
                    new ShopItem("minecraft:orange_wool", "Len Cam", 120L, "Trang trí & làm thảm"),
                    new ShopItem("minecraft:yellow_wool", "Len Vàng", 120L, "Trang trí & làm thảm"),
                    new ShopItem("minecraft:lime_wool", "Len Xanh Chanh", 120L, "Trang trí & làm thảm"),
                    new ShopItem("minecraft:green_wool", "Len Xanh Lá", 120L, "Trang trí & làm thảm"),
                    new ShopItem("minecraft:cyan_wool", "Len Xanh Lam Đậm", 120L, "Trang trí & làm thảm"),
                    new ShopItem("minecraft:light_blue_wool", "Len Xanh Da Trời", 120L, "Trang trí & làm thảm"),
                    new ShopItem("minecraft:blue_wool", "Len Xanh Dương", 120L, "Trang trí & làm thảm"),
                    new ShopItem("minecraft:purple_wool", "Len Tím", 120L, "Trang trí & làm thảm"),
                    new ShopItem("minecraft:magenta_wool", "Len Hồng Tím", 120L, "Trang trí & làm thảm"),
                    new ShopItem("minecraft:pink_wool", "Len Hồng", 120L, "Trang trí & làm thảm")
                )),
                new ShopPage("Trang 3/3 — Full 16 Màu Thuốc Nhuộm (Dye)", List.of(
                    new ShopItem("minecraft:white_dye", "Thuốc Nhuộm Trắng", 140L, "Nhuộm Shulker, Banner, Giáp, Kính"),
                    new ShopItem("minecraft:light_gray_dye", "Thuốc Nhuộm Xám Nhạt", 140L, "Nhuộm Shulker, Banner, Giáp, Kính"),
                    new ShopItem("minecraft:gray_dye", "Thuốc Nhuộm Xám", 140L, "Nhuộm Shulker, Banner, Giáp, Kính"),
                    new ShopItem("minecraft:black_dye", "Thuốc Nhuộm Đen", 140L, "Nhuộm Shulker, Banner, Giáp, Kính"),
                    new ShopItem("minecraft:brown_dye", "Thuốc Nhuộm Nâu", 140L, "Nhuộm Shulker, Banner, Giáp, Kính"),
                    new ShopItem("minecraft:red_dye", "Thuốc Nhuộm Đỏ", 140L, "Nhuộm Shulker, Banner, Giáp, Kính"),
                    new ShopItem("minecraft:orange_dye", "Thuốc Nhuộm Cam", 140L, "Nhuộm Shulker, Banner, Giáp, Kính"),
                    new ShopItem("minecraft:yellow_dye", "Thuốc Nhuộm Vàng", 140L, "Nhuộm Shulker, Banner, Giáp, Kính"),
                    new ShopItem("minecraft:lime_dye", "Thuốc Nhuộm Xanh Chanh", 140L, "Nhuộm Shulker, Banner, Giáp, Kính"),
                    new ShopItem("minecraft:green_dye", "Thuốc Nhuộm Xanh Lá", 140L, "Nhuộm Shulker, Banner, Giáp, Kính"),
                    new ShopItem("minecraft:cyan_dye", "Thuốc Nhuộm Xanh Lam Đậm", 140L, "Nhuộm Shulker, Banner, Giáp, Kính"),
                    new ShopItem("minecraft:light_blue_dye", "Thuốc Nhuộm Xanh Da Trời", 140L, "Nhuộm Shulker, Banner, Giáp, Kính"),
                    new ShopItem("minecraft:blue_dye", "Thuốc Nhuộm Xanh Dương", 140L, "Nhuộm Shulker, Banner, Giáp, Kính"),
                    new ShopItem("minecraft:purple_dye", "Thuốc Nhuộm Tím", 140L, "Nhuộm Shulker, Banner, Giáp, Kính"),
                    new ShopItem("minecraft:magenta_dye", "Thuốc Nhuộm Hồng Tím", 140L, "Nhuộm Shulker, Banner, Giáp, Kính"),
                    new ShopItem("minecraft:pink_dye", "Thuốc Nhuộm Hồng", 140L, "Nhuộm Shulker, Banner, Giáp, Kính")
                ))
            )
        ),

        // ==================== 6. ĐÈN & ÁNH SÁNG (22 món — CHỈ GIỮ ĐÈN!) ====================
        new ShopCategory(
            "lighting",
            "💡 ĐÈN & ÁNH SÁNG",
            "minecraft:sea_lantern",
            "minecraft:yellow_stained_glass_pane",
            "100 – 1,200 CD",
            List.of(
                "Đuốc, Đuốc Linh Hồn, Đuốc Galar (LegendaryMonuments)",
                "Đèn Lồng, Đèn Biển, Glowstone, Shroomlight, End Rod",
                "3 màu Đèn Ếch Froglight & 4 màu Đèn Đồng 1.21 (Waxed)"
            ),
            true,
            List.of(
                new ShopPage("Đèn & Ánh Sáng (22 món)", List.of(
                    new ShopItem("minecraft:torch", "Đuốc Thường (Torch)", 100L, "Chiếu sáng cơ bản"),
                    new ShopItem("minecraft:soul_torch", "Đuốc Linh Hồn (Soul Torch)", 160L, "Ánh sáng xanh ma mị"),
                    new ShopItem("minecraft:redstone_torch", "Đuốc Redstone", 160L, "Ánh sáng đỏ nhẹ"),
                    new ShopItem("legendarymonuments:galarian_torch", "Đuốc Galar (Galarian Torch)", 1_200L, "Đuốc phát sáng LegendaryMonuments"),
                    new ShopItem("minecraft:lantern", "Đèn Lồng (Lantern)", 250L, "Ánh sáng vàng ấm cổ điển"),
                    new ShopItem("minecraft:soul_lantern", "Đèn Lồng Linh Hồn", 300L, "Ánh sáng xanh huyền bí"),
                    new ShopItem("minecraft:chain", "Dây Xích Treo Đèn (Chain)", 150L, "Treo Đèn Lồng cực đẹp"),
                    new ShopItem("minecraft:glowstone", "Đá Phát Sáng (Glowstone)", 450L, "Khối đèn vàng ấm"),
                    new ShopItem("minecraft:shroomlight", "Đèn Nấm (Shroomlight)", 500L, "Ánh sáng cam dịu tự nhiên"),
                    new ShopItem("minecraft:sea_lantern", "Đèn Biển (Sea Lantern)", 600L, "Đèn trắng xanh hiện đại"),
                    new ShopItem("minecraft:redstone_lamp", "Đèn Redstone (Lamp)", 400L, "Đèn bật/tắt bằng công tắc"),
                    new ShopItem("minecraft:end_rod", "Thanh Đèn End Rod", 600L, "Đèn ống trang trí siêu sang"),
                    new ShopItem("minecraft:ochre_froglight", "Đèn Ếch Vàng (Ochre)", 800L, "Ánh sáng vàng pastel"),
                    new ShopItem("minecraft:verdant_froglight", "Đèn Ếch Xanh (Verdant)", 800L, "Ánh sáng xanh ngọc"),
                    new ShopItem("minecraft:pearlescent_froglight", "Đèn Ếch Tím (Pearlescent)", 800L, "Ánh sáng tím pastel"),
                    new ShopItem("minecraft:waxed_copper_bulb", "Đèn Đồng 1.21 (Cam — Sáp)", 550L, "Bật tắt 1 chạm, giữ màu gốc"),
                    new ShopItem("minecraft:waxed_exposed_copper_bulb", "Đèn Đồng 1.21 (Nâu Cam)", 550L, "Bật tắt 1 chạm, giữ màu gốc"),
                    new ShopItem("minecraft:waxed_weathered_copper_bulb", "Đèn Đồng 1.21 (Xanh Rêu)", 550L, "Bật tắt 1 chạm, giữ màu gốc"),
                    new ShopItem("minecraft:waxed_oxidized_copper_bulb", "Đèn Đồng 1.21 (Xanh Ngọc)", 550L, "Bật tắt 1 chạm, giữ màu gốc"),
                    new ShopItem("minecraft:jack_o_lantern", "Đèn Bí Ngô (Jack o'Lantern)", 250L, "Đèn khối rẻ & sáng"),
                    new ShopItem("minecraft:campfire", "Lửa Trại (Campfire)", 300L, "Ánh sáng ấm có khói bay"),
                    new ShopItem("minecraft:white_candle", "Nến Trắng (Candle)", 200L, "Đặt tối đa 4 cây trên 1 block")
                ))
            )
        )
    );

    public static int totalItemCount() {
        int sum = 0;
        for (ShopCategory c : CATEGORIES) sum += c.itemCount();
        return sum;
    }
}
