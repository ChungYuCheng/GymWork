package com.gymwork.app.data.db

import java.time.LocalDate

/**
 * 預設四天分化菜單（依使用者提供的訓練計畫圖）。
 * 首次啟動資料庫為空時寫入；之後可在 App 內編輯。
 */
object SeedData {

    data class ExSeed(
        val key: String,
        val nameZh: String,
        val nameEn: String,
        val equipment: String,
        val muscles: String,
        val cues: List<String>,
    )

    data class ItemSeed(
        val exKey: String,
        val sets: Int,
        val repMin: Int,
        val repMax: Int,
        val weight: Double,
        val increment: Double = 2.5,
        val note: String = "",
    )

    data class DaySeed(
        val name: String,
        val subtitle: String,
        val weekday: Int,
        val color: Long,
        val items: List<ItemSeed>,
    )

    /** 上次訓練紀錄：exKey -> list of (weight, reps, rir) */
    data class LogSeed(val dayIndex: Int, val date: LocalDate, val sets: List<Triple<String, Double, Pair<Int, Int?>>>)

    val exercises = listOf(
        // ---- Push / Chest ----
        ExSeed("chest_press", "機械胸推", "Chest Press Machine", "胸推機", "胸大肌、前三角、三頭肌", listOf(
            "座椅高度調整到握把與胸部中段同高",
            "肩胛骨後收下壓，背部貼緊椅背",
            "推出時吐氣，手臂不要完全鎖死",
            "回程慢慢控制 2–3 秒，感受胸部伸展",
        )),
        ExSeed("incline_smith", "上斜史密斯胸推", "Incline Smith Press", "史密斯機＋上斜椅", "上胸（胸大肌鎖骨部）", listOf(
            "椅背調 30–45 度，槓下放位置約在上胸／鎖骨下方",
            "握距略寬於肩，前臂垂直地面",
            "肩胛後收、胸口挺起，下放至槓輕觸上胸",
            "推起時想像兩手往內夾，不要聳肩",
        )),
        ExSeed("incline_press", "上斜胸推（啞鈴／史密斯）", "Incline Press (DB/Smith)", "啞鈴或史密斯機", "上胸（胸大肌鎖骨部）", listOf(
            "椅背 30–45 度，肩胛後收下壓",
            "啞鈴下放至胸側、手肘約 45–60 度",
            "推起時兩啞鈴往中間靠攏但不碰撞",
            "全程控制速度，底部稍作停頓",
        )),
        ExSeed("pec_deck", "蝴蝶機夾胸", "Pec Deck (Chest Fly)", "蝴蝶機", "胸大肌（內側・線條）", listOf(
            "座椅調整到握把與胸部同高",
            "手肘微彎並保持固定角度",
            "夾合時想像用胸部把雙臂抱在一起，頂峰停 1 秒",
            "回程控制，感受胸部伸展但肩膀不要往前",
        )),
        ExSeed("cable_pushdown", "繩索三頭下壓", "Cable Triceps Pushdown", "滑輪＋繩索", "三頭肌（整體）", listOf(
            "上臂夾緊身體兩側，只有前臂移動",
            "下壓到底時把繩索向外拉開，鎖緊三頭",
            "回程至前臂約與地面平行即可",
            "身體微前傾，避免用身體重量下壓",
        )),
        ExSeed("overhead_ext", "繩索過頭三頭伸展", "Cable Overhead Triceps Extension", "滑輪＋繩索", "三頭肌（長頭）", listOf(
            "背對滑輪，繩索從頭後方開始",
            "上臂靠近耳朵、保持固定",
            "向前上方伸直手肘，感受三頭長頭收縮",
            "回程讓三頭充分伸展，核心收緊避免腰部過度伸展",
        )),
        ExSeed("shoulder_press", "機械肩推", "Shoulder Press Machine", "肩推機", "前三角、三角肌（整體）", listOf(
            "座椅調整到握把約與肩同高",
            "背部貼緊椅背，核心收緊",
            "推起時不要聳肩，手臂不完全鎖死",
            "下放至握把約與下巴同高",
        )),
        ExSeed("cable_lateral", "單手滑輪側平舉", "Cable Lateral Raise", "滑輪（低位）", "三角肌中束（肩膀寬度）", listOf(
            "滑輪設在最低，從對側手拉起",
            "手肘微彎，以手肘帶動往側邊抬起",
            "抬到約與肩同高，小指略高於拇指",
            "慢慢放下，維持張力不要讓重量片碰到底",
        )),
        ExSeed("reverse_fly", "反向飛鳥機／Face Pull", "Reverse Fly / Face Pull", "蝴蝶機（反向）或滑輪＋繩索", "後三角、上背（肩胛穩定）", listOf(
            "反向飛鳥：面向機台，手肘微彎往外後方打開",
            "Face Pull：繩索與臉同高，拉向額頭並將手往外拉開",
            "專注用後三角發力，避免斜方肌聳肩代償",
            "頂峰停 1 秒，回程控制",
        )),
        // ---- Legs ----
        ExSeed("leg_press", "腿推機", "Leg Press", "腿推機", "股四頭肌、臀大肌", listOf(
            "雙腳與肩同寬踩在踏板中間",
            "下背與臀部全程貼緊椅墊",
            "下放至膝蓋約 90 度或臀部即將離墊前",
            "推起時膝蓋不要鎖死，膝蓋方向與腳尖一致",
        )),
        ExSeed("rdl", "羅馬尼亞硬舉", "Romanian Deadlift (RDL)", "槓鈴", "臀部、腿後肌", listOf(
            "雙腳與髖同寬，膝蓋微彎並固定",
            "髖關節往後推（屈髖），背部保持中立",
            "槓鈴沿大腿貼身下滑至腿後有明顯伸展感",
            "用臀部發力把髖往前推回站姿，頂端不要過度後仰",
        )),
        ExSeed("leg_curl", "坐姿腿彎舉", "Leg Curl (Seated)", "坐姿腿彎舉機", "腿後肌（股二頭）", listOf(
            "膝關節對齊機器轉軸，大腿壓墊固定",
            "腳跟往下往後彎曲到底，頂峰收縮 1 秒",
            "回程慢慢放，不要讓重量片撞擊",
            "上半身保持穩定，不要用身體擺動",
        )),
        ExSeed("hip_abduction", "臀外展機", "Hip Abduction", "臀外展機", "臀中肌（臀側）", listOf(
            "背部貼緊椅背或上身微前傾以加強臀部刺激",
            "雙腿往外推開到最大，停 1 秒",
            "回程控制，不要讓重量片完全回到底",
            "用臀部側邊發力，不要用腳掌推",
        )),
        ExSeed("calf_raise", "小腿推舉機（坐姿）", "Calf Raise (Seated)", "坐姿小腿機", "小腿（腓腸肌・比目魚肌）", listOf(
            "前腳掌踩在踏板邊緣，腳跟懸空",
            "腳跟往下放到最深，充分伸展",
            "往上踮到最高並停 1–2 秒",
            "動作慢、不要彈震",
        )),
        ExSeed("ab_crunch", "腹部捲腹機", "Ab Crunch Machine", "捲腹機", "腹直肌（核心）", listOf(
            "調整座椅讓胸墊／握把位置舒適",
            "以腹部捲曲脊椎，把胸口往骨盆靠近",
            "吐氣收縮到底，停 1 秒",
            "回程控制，不要用手臂拉",
        )),
        // ---- Pull ----
        ExSeed("lat_pulldown", "寬握滑輪下拉", "Lat Pulldown (Wide Grip)", "滑輪下拉機", "背闊肌（背部寬度）", listOf(
            "握距約肩寬 1.5 倍，大腿固定在墊下",
            "胸口挺起、身體微後傾約 10–15 度",
            "以手肘往下往後帶動，拉至上胸",
            "回程讓背闊充分伸展，但肩膀不要完全放鬆聳起",
        )),
        ExSeed("seated_row", "坐姿滑輪划船", "Seated Cable Row", "坐姿划船機", "中背、菱形肌（背部厚度）", listOf(
            "膝蓋微彎，脊椎保持中立",
            "以手肘往後拉，把握把拉至腹部",
            "肩胛骨用力夾緊，停 1 秒",
            "回程讓肩胛向前伸展，但上身不要大幅前後擺動",
        )),
        ExSeed("chest_supported_row", "胸靠式划船機", "Chest-supported Row", "胸靠式划船機", "中背、菱形肌（背部厚度）", listOf(
            "胸口貼緊胸墊，避免借力",
            "手肘往後拉，肩胛骨夾緊",
            "頂峰停 1 秒後慢慢放回",
            "不要聳肩，脖子保持放鬆",
        )),
        ExSeed("straight_arm", "繩索直臂下壓", "Straight-arm Pulldown", "滑輪＋繩索或直槓", "背闊肌（延伸與收縮）", listOf(
            "身體微前傾，手臂幾乎伸直（手肘微彎固定）",
            "以背闊發力把繩索從頭前方往下壓到大腿",
            "底部收縮停 1 秒",
            "回程讓手臂回到頭部前上方，感受背闊伸展",
        )),
        ExSeed("incline_db_curl", "45°上斜啞鈴彎舉", "Incline DB Curl", "啞鈴＋上斜椅", "二頭肌（長頭・整體）", listOf(
            "椅背 45 度，手臂自然垂下",
            "上臂固定不前後移動",
            "彎舉時掌心朝上並微外旋",
            "下放至手臂完全伸直，感受二頭伸展",
        )),
        ExSeed("preacher_curl", "牧師椅二頭彎舉", "Preacher Curl", "牧師椅＋EZ 槓／機器", "二頭肌（短頭・厚度）", listOf(
            "腋下緊貼墊子上緣，上臂完全貼墊",
            "彎舉到頂部收縮，不要讓前臂垂直失去張力",
            "下放慢且控制，接近伸直但不鎖死",
            "避免用身體往後擺動借力",
        )),
    )

    val days = listOf(
        DaySeed("Day 1 Push", "胸＋三頭肌", 2, 0xFFE53935, listOf(
            ItemSeed("chest_press", 3, 8, 12, 20.0),
            ItemSeed("incline_smith", 3, 8, 12, 5.0, note = "每側"),
            ItemSeed("pec_deck", 3, 12, 15, 10.0),
            ItemSeed("cable_pushdown", 2, 10, 12, 10.0),
            ItemSeed("overhead_ext", 2, 10, 12, 0.0),
        )),
        DaySeed("Day 2 Legs", "臀腿＋核心", 3, 0xFF1E88E5, listOf(
            ItemSeed("leg_press", 3, 10, 12, 20.0, note = "每側"),
            ItemSeed("rdl", 3, 8, 12, 20.0, note = "空槓"),
            ItemSeed("leg_curl", 3, 10, 15, 0.0),
            ItemSeed("hip_abduction", 2, 12, 15, 0.0),
            ItemSeed("calf_raise", 2, 12, 15, 0.0),
            ItemSeed("ab_crunch", 2, 12, 15, 0.0),
        )),
        DaySeed("Day 3 Pull", "背＋二頭肌", 4, 0xFF43A047, listOf(
            ItemSeed("lat_pulldown", 3, 8, 12, 25.0),
            ItemSeed("seated_row", 3, 8, 12, 25.0),
            ItemSeed("chest_supported_row", 2, 10, 12, 0.0),
            ItemSeed("straight_arm", 2, 12, 15, 10.0),
            ItemSeed("incline_db_curl", 3, 10, 12, 5.0, increment = 1.0, note = "每手"),
            ItemSeed("preacher_curl", 2, 10, 12, 2.5, increment = 1.25, note = "1.25kg 片×2"),
            ItemSeed("reverse_fly", 2, 12, 15, 0.0),
        )),
        DaySeed("Day 4 胸＋肩", "胸肌專項＋肩膀", 6, 0xFF8E24AA, listOf(
            ItemSeed("chest_press", 2, 10, 12, 20.0),
            ItemSeed("incline_press", 2, 10, 12, 0.0),
            ItemSeed("pec_deck", 2, 12, 15, 10.0),
            ItemSeed("shoulder_press", 2, 10, 12, 0.0),
            ItemSeed("cable_lateral", 3, 12, 15, 0.0, increment = 1.25),
            ItemSeed("reverse_fly", 2, 12, 15, 0.0),
        )),
    )

    private fun s(key: String, w: Double, reps: Int, rir: Int? = null) = Triple(key, w, reps to rir)

    /** 圖中「上次訓練紀錄」 */
    val logs = listOf(
        LogSeed(0, LocalDate.of(2026, 11, 12), listOf(
            s("chest_press", 20.0, 12, 3), s("chest_press", 20.0, 12, 3), s("chest_press", 20.0, 12, 3),
            s("incline_smith", 5.0, 12), s("incline_smith", 5.0, 12), s("incline_smith", 5.0, 7),
            s("pec_deck", 10.0, 12, 1), s("pec_deck", 10.0, 12, 1), s("pec_deck", 10.0, 12, 1),
            s("cable_pushdown", 10.0, 12, 1), s("cable_pushdown", 10.0, 6, 1), s("cable_pushdown", 7.5, 6, 1),
        )),
        LogSeed(1, LocalDate.of(2026, 11, 10), listOf(
            s("leg_press", 20.0, 10, 1), s("leg_press", 20.0, 10, 1), s("leg_press", 20.0, 12, 1),
            s("rdl", 20.0, 12, 0), s("rdl", 20.0, 12, 0), s("rdl", 20.0, 12, 0),
        )),
        LogSeed(2, LocalDate.of(2026, 11, 9), listOf(
            s("lat_pulldown", 25.0, 12), s("lat_pulldown", 25.0, 12), s("lat_pulldown", 25.0, 12),
            s("seated_row", 25.0, 12), s("seated_row", 25.0, 12), s("seated_row", 25.0, 12),
            s("straight_arm", 10.0, 12), s("straight_arm", 10.0, 12),
            s("incline_db_curl", 5.0, 12), s("incline_db_curl", 5.0, 12), s("incline_db_curl", 5.0, 12),
            s("preacher_curl", 2.5, 10), s("preacher_curl", 2.5, 12),
        )),
    )
}
