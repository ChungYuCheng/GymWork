package com.gymwork.app.data.db

import java.time.LocalDate

/**
 * 內建動作庫與菜單組合。
 * 啟動時由 WorkoutRepository.syncSeedData 補上缺少的內容（以 key 對應），不覆蓋使用者改過的資料。
 * 之後新增內容時：把 [VERSION] 加 1，新項目的 since 設為新版本，已安裝的使用者就會收到。
 */
object SeedData {
    const val VERSION = 2

    /** 動作的部位分類（依顯示順序） */
    val muscleGroups = listOf("胸", "背", "肩", "手臂", "腿", "臀", "核心")

    /** 組合類型（依首頁顯示順序） */
    val categories = listOf("推", "拉", "腿臀", "上肢", "全身", "專項")

    /** 類型的預設顏色（使用者自建組合用） */
    val categoryColors = mapOf(
        "推" to PUSH, "拉" to PULL, "腿臀" to LEGS,
        "上肢" to UPPER, "全身" to FULL, "專項" to FOCUS,
    )

    data class ExSeed(
        val key: String,
        val group: String,
        val nameZh: String,
        val nameEn: String,
        val equipment: String,
        val muscles: String,
        val cues: List<String>,
        val since: Int = 1,
    )

    data class ItemSeed(
        val exKey: String,
        val sets: Int,
        val repMin: Int,
        val repMax: Int,
        val weight: Double = 0.0,
        val increment: Double = 2.5,
        val note: String = "",
    )

    data class ComboSeed(
        val key: String,
        val category: String,
        val name: String,
        val subtitle: String,
        val color: Long,
        val items: List<ItemSeed>,
        val since: Int = 1,
    )

    /** 上次訓練紀錄：exKey -> list of (weight, reps, rir) */
    data class LogSeed(val comboKey: String, val date: LocalDate, val sets: List<Triple<String, Double, Pair<Int, Int?>>>)

    /** v1 四個訓練日的原名稱 → 對應的內建組合 key（資料庫 migration 用） */
    val legacyDayNames = listOf(
        "Day 1 Push" to "push_a",
        "Day 2 Legs" to "legs_a",
        "Day 3 Pull" to "pull_a",
        "Day 4 胸＋肩" to "chest_shoulder",
    )

    val exercises = listOf(
        // ---- Push / Chest ----
        ExSeed("chest_press", "胸", "機械胸推", "Chest Press Machine", "胸推機", "胸大肌、前三角、三頭肌", listOf(
            "座椅高度調整到握把與胸部中段同高",
            "肩胛骨後收下壓，背部貼緊椅背",
            "推出時吐氣，手臂不要完全鎖死",
            "回程慢慢控制 2–3 秒，感受胸部伸展",
        )),
        ExSeed("incline_smith", "胸", "上斜史密斯胸推", "Incline Smith Press", "史密斯機＋上斜椅", "上胸（胸大肌鎖骨部）", listOf(
            "椅背調 30–45 度，槓下放位置約在上胸／鎖骨下方",
            "握距略寬於肩，前臂垂直地面",
            "肩胛後收、胸口挺起，下放至槓輕觸上胸",
            "推起時想像兩手往內夾，不要聳肩",
        )),
        ExSeed("incline_press", "胸", "上斜胸推（啞鈴／史密斯）", "Incline Press (DB/Smith)", "啞鈴或史密斯機", "上胸（胸大肌鎖骨部）", listOf(
            "椅背 30–45 度，肩胛後收下壓",
            "啞鈴下放至胸側、手肘約 45–60 度",
            "推起時兩啞鈴往中間靠攏但不碰撞",
            "全程控制速度，底部稍作停頓",
        )),
        ExSeed("pec_deck", "胸", "蝴蝶機夾胸", "Pec Deck (Chest Fly)", "蝴蝶機", "胸大肌（內側・線條）", listOf(
            "座椅調整到握把與胸部同高",
            "手肘微彎並保持固定角度",
            "夾合時想像用胸部把雙臂抱在一起，頂峰停 1 秒",
            "回程控制，感受胸部伸展但肩膀不要往前",
        )),
        ExSeed("cable_pushdown", "手臂", "繩索三頭下壓", "Cable Triceps Pushdown", "滑輪＋繩索", "三頭肌（整體）", listOf(
            "上臂夾緊身體兩側，只有前臂移動",
            "下壓到底時把繩索向外拉開，鎖緊三頭",
            "回程至前臂約與地面平行即可",
            "身體微前傾，避免用身體重量下壓",
        )),
        ExSeed("overhead_ext", "手臂", "繩索過頭三頭伸展", "Cable Overhead Triceps Extension", "滑輪＋繩索", "三頭肌（長頭）", listOf(
            "背對滑輪，繩索從頭後方開始",
            "上臂靠近耳朵、保持固定",
            "向前上方伸直手肘，感受三頭長頭收縮",
            "回程讓三頭充分伸展，核心收緊避免腰部過度伸展",
        )),
        ExSeed("shoulder_press", "肩", "機械肩推", "Shoulder Press Machine", "肩推機", "前三角、三角肌（整體）", listOf(
            "座椅調整到握把約與肩同高",
            "背部貼緊椅背，核心收緊",
            "推起時不要聳肩，手臂不完全鎖死",
            "下放至握把約與下巴同高",
        )),
        ExSeed("cable_lateral", "肩", "單手滑輪側平舉", "Cable Lateral Raise", "滑輪（低位）", "三角肌中束（肩膀寬度）", listOf(
            "滑輪設在最低，從對側手拉起",
            "手肘微彎，以手肘帶動往側邊抬起",
            "抬到約與肩同高，小指略高於拇指",
            "慢慢放下，維持張力不要讓重量片碰到底",
        )),
        ExSeed("reverse_fly", "肩", "反向飛鳥機／Face Pull", "Reverse Fly / Face Pull", "蝴蝶機（反向）或滑輪＋繩索", "後三角、上背（肩胛穩定）", listOf(
            "反向飛鳥：面向機台，手肘微彎往外後方打開",
            "Face Pull：繩索與臉同高，拉向額頭並將手往外拉開",
            "專注用後三角發力，避免斜方肌聳肩代償",
            "頂峰停 1 秒，回程控制",
        )),
        // ---- Legs ----
        ExSeed("leg_press", "腿", "腿推機", "Leg Press", "腿推機", "股四頭肌、臀大肌", listOf(
            "雙腳與肩同寬踩在踏板中間",
            "下背與臀部全程貼緊椅墊",
            "下放至膝蓋約 90 度或臀部即將離墊前",
            "推起時膝蓋不要鎖死，膝蓋方向與腳尖一致",
        )),
        ExSeed("rdl", "腿", "羅馬尼亞硬舉", "Romanian Deadlift (RDL)", "槓鈴", "臀部、腿後肌", listOf(
            "雙腳與髖同寬，膝蓋微彎並固定",
            "髖關節往後推（屈髖），背部保持中立",
            "槓鈴沿大腿貼身下滑至腿後有明顯伸展感",
            "用臀部發力把髖往前推回站姿，頂端不要過度後仰",
        )),
        ExSeed("leg_curl", "腿", "坐姿腿彎舉", "Leg Curl (Seated)", "坐姿腿彎舉機", "腿後肌（股二頭）", listOf(
            "膝關節對齊機器轉軸，大腿壓墊固定",
            "腳跟往下往後彎曲到底，頂峰收縮 1 秒",
            "回程慢慢放，不要讓重量片撞擊",
            "上半身保持穩定，不要用身體擺動",
        )),
        ExSeed("hip_abduction", "臀", "臀外展機", "Hip Abduction", "臀外展機", "臀中肌（臀側）", listOf(
            "背部貼緊椅背或上身微前傾以加強臀部刺激",
            "雙腿往外推開到最大，停 1 秒",
            "回程控制，不要讓重量片完全回到底",
            "用臀部側邊發力，不要用腳掌推",
        )),
        ExSeed("calf_raise", "腿", "小腿推舉機（坐姿）", "Calf Raise (Seated)", "坐姿小腿機", "小腿（腓腸肌・比目魚肌）", listOf(
            "前腳掌踩在踏板邊緣，腳跟懸空",
            "腳跟往下放到最深，充分伸展",
            "往上踮到最高並停 1–2 秒",
            "動作慢、不要彈震",
        )),
        ExSeed("ab_crunch", "核心", "腹部捲腹機", "Ab Crunch Machine", "捲腹機", "腹直肌（核心）", listOf(
            "調整座椅讓胸墊／握把位置舒適",
            "以腹部捲曲脊椎，把胸口往骨盆靠近",
            "吐氣收縮到底，停 1 秒",
            "回程控制，不要用手臂拉",
        )),
        // ---- Pull ----
        ExSeed("lat_pulldown", "背", "寬握滑輪下拉", "Lat Pulldown (Wide Grip)", "滑輪下拉機", "背闊肌（背部寬度）", listOf(
            "握距約肩寬 1.5 倍，大腿固定在墊下",
            "胸口挺起、身體微後傾約 10–15 度",
            "以手肘往下往後帶動，拉至上胸",
            "回程讓背闊充分伸展，但肩膀不要完全放鬆聳起",
        )),
        ExSeed("seated_row", "背", "坐姿滑輪划船", "Seated Cable Row", "坐姿划船機", "中背、菱形肌（背部厚度）", listOf(
            "膝蓋微彎，脊椎保持中立",
            "以手肘往後拉，把握把拉至腹部",
            "肩胛骨用力夾緊，停 1 秒",
            "回程讓肩胛向前伸展，但上身不要大幅前後擺動",
        )),
        ExSeed("chest_supported_row", "背", "胸靠式划船機", "Chest-supported Row", "胸靠式划船機", "中背、菱形肌（背部厚度）", listOf(
            "胸口貼緊胸墊，避免借力",
            "手肘往後拉，肩胛骨夾緊",
            "頂峰停 1 秒後慢慢放回",
            "不要聳肩，脖子保持放鬆",
        )),
        ExSeed("straight_arm", "背", "繩索直臂下壓", "Straight-arm Pulldown", "滑輪＋繩索或直槓", "背闊肌（延伸與收縮）", listOf(
            "身體微前傾，手臂幾乎伸直（手肘微彎固定）",
            "以背闊發力把繩索從頭前方往下壓到大腿",
            "底部收縮停 1 秒",
            "回程讓手臂回到頭部前上方，感受背闊伸展",
        )),
        ExSeed("incline_db_curl", "手臂", "45°上斜啞鈴彎舉", "Incline DB Curl", "啞鈴＋上斜椅", "二頭肌（長頭・整體）", listOf(
            "椅背 45 度，手臂自然垂下",
            "上臂固定不前後移動",
            "彎舉時掌心朝上並微外旋",
            "下放至手臂完全伸直，感受二頭伸展",
        )),
        ExSeed("preacher_curl", "手臂", "牧師椅二頭彎舉", "Preacher Curl", "牧師椅＋EZ 槓／機器", "二頭肌（短頭・厚度）", listOf(
            "腋下緊貼墊子上緣，上臂完全貼墊",
            "彎舉到頂部收縮，不要讓前臂垂直失去張力",
            "下放慢且控制，接近伸直但不鎖死",
            "避免用身體往後擺動借力",
        )),

        // ===== v2 擴充動作 =====
        // ---- 胸 ----
        ExSeed("bench_press", "胸", "槓鈴臥推", "Barbell Bench Press", "槓鈴＋臥推架", "胸大肌、前三角、三頭肌", listOf(
            "眼睛在槓正下方，雙腳踩穩地面",
            "肩胛後收下壓，上背頂住椅面、微拱下背",
            "槓下放至乳頭附近，手肘約 45–70 度",
            "推起時槓往臉的方向略斜，不要彈胸",
        ), since = 2),
        ExSeed("db_bench", "胸", "啞鈴臥推", "Dumbbell Bench Press", "啞鈴＋平板椅", "胸大肌、前三角、三頭肌", listOf(
            "啞鈴放大腿上，躺下時順勢帶到胸側",
            "肩胛後收，手肘約 45–60 度",
            "下放到胸部有伸展感即可，不要過深拉扯肩膀",
            "推起時兩啞鈴往中間靠攏",
        ), since = 2),
        ExSeed("db_fly", "胸", "啞鈴飛鳥", "Dumbbell Fly", "啞鈴＋平板椅", "胸大肌（伸展）", listOf(
            "手肘保持微彎且角度固定",
            "像抱大樹一樣往兩側打開，下放到胸部伸展",
            "不要下放過低，肩膀有壓力就停",
            "收回時用胸部發力夾合",
        ), since = 2),
        ExSeed("cable_crossover", "胸", "繩索夾胸", "Cable Crossover", "雙滑輪（高位或中位）", "胸大肌（內側・下胸）", listOf(
            "站在兩滑輪中間，單腳前跨穩定身體",
            "身體微前傾，手肘微彎固定",
            "雙手往身體前下方夾合，頂峰停 1 秒",
            "回程控制，不要讓重量把手臂往後拉",
        ), since = 2),
        ExSeed("push_up", "胸", "伏地挺身", "Push-up", "徒手", "胸大肌、前三角、三頭肌、核心", listOf(
            "雙手略寬於肩，身體從頭到腳成一直線",
            "收緊腹部與臀部，不要塌腰",
            "下放至胸口接近地面，手肘約 45 度",
            "太輕可加背負重，太難可改跪姿或上斜",
        ), since = 2),
        ExSeed("dips", "胸", "雙槓撐體", "Parallel Bar Dips", "雙槓或輔助撐體機", "下胸、三頭肌、前三角", listOf(
            "身體微前傾偏胸，直立偏三頭",
            "下放到上臂約與地面平行，不要過深",
            "肩膀下壓，不要聳肩",
            "做不到可用輔助機或彈力帶",
        ), since = 2),
        // ---- 背 ----
        ExSeed("pull_up", "背", "引體向上", "Pull-up", "單槓", "背闊肌、二頭肌", listOf(
            "握距略寬於肩，掌心朝前",
            "先下壓肩胛再拉，想像手肘往口袋拉",
            "拉到下巴過槓，胸口迎向槓",
            "下放到手臂接近伸直，不要甩身體",
        ), since = 2),
        ExSeed("assisted_pullup", "背", "輔助引體向上機", "Assisted Pull-up Machine", "輔助引體機", "背闊肌、二頭肌", listOf(
            "重量越重＝輔助越多，越輕越難",
            "跪或站在踏板上，握距略寬於肩",
            "先下壓肩胛，再把手肘往下往後拉",
            "下放慢且控制，感受背部伸展",
        ), since = 2),
        ExSeed("barbell_row", "背", "槓鈴划船", "Barbell Row", "槓鈴", "中背、背闊肌、後三角", listOf(
            "髖關節前傾約 45 度，背部打直",
            "槓拉向下腹部，手肘貼近身體",
            "頂部擠壓肩胛，停 1 秒",
            "全程核心收緊，不要用上半身甩起",
        ), since = 2),
        ExSeed("db_row", "背", "單臂啞鈴划船", "One-arm Dumbbell Row", "啞鈴＋平板椅", "背闊肌、中背", listOf(
            "同側手膝撐在椅上，背部與地面平行",
            "啞鈴往髖部方向拉，不是往胸口",
            "頂部停 1 秒，不要轉動軀幹",
            "下放讓背部充分伸展",
        ), since = 2),
        ExSeed("close_grip_pulldown", "背", "窄握滑輪下拉", "Close-grip Lat Pulldown", "滑輪下拉機＋V 把", "背闊肌（下側）、中背", listOf(
            "使用 V 把或窄握把，大腿卡緊護墊",
            "身體微後仰，把手拉到上胸",
            "手肘往下往後拉，擠壓背部",
            "回程控制，讓肩胛自然上提伸展",
        ), since = 2),
        ExSeed("deadlift", "背", "傳統硬舉", "Conventional Deadlift", "槓鈴", "臀部、腿後肌、下背、全背", listOf(
            "雙腳與髖同寬，槓在腳掌中段上方",
            "屈髖握槓，背部打直、胸口挺起",
            "把地板推開站起，槓貼著腿走",
            "站直即可，不要後仰；下放時先推髖",
        ), since = 2),
        ExSeed("back_extension", "背", "背伸展", "Back Extension", "羅馬椅", "豎脊肌、臀部、腿後肌", listOf(
            "髖骨剛好在墊子邊緣",
            "以髖為軸心下放，背部保持中立",
            "起身到身體成一直線，不要過度後仰",
            "可抱槓片增加重量",
        ), since = 2),
        // ---- 肩 ----
        ExSeed("db_shoulder_press", "肩", "啞鈴肩推", "Dumbbell Shoulder Press", "啞鈴＋可調椅", "三角肌前束、中束、三頭肌", listOf(
            "椅背調直或接近 90 度",
            "啞鈴起始在耳朵兩側，前臂垂直",
            "推到頭頂上方但不要互撞",
            "下放到耳朵高度，避免腰部過度拱起",
        ), since = 2),
        ExSeed("db_lateral", "肩", "啞鈴側平舉", "Dumbbell Lateral Raise", "啞鈴", "三角肌中束", listOf(
            "手肘微彎，身體微前傾",
            "用手肘帶動往兩側舉到與肩同高",
            "不要聳肩、不要用身體甩",
            "下放慢且控制",
        ), since = 2),
        ExSeed("front_raise", "肩", "啞鈴前平舉", "Dumbbell Front Raise", "啞鈴或槓片", "三角肌前束", listOf(
            "手肘微彎，掌心朝下或相對",
            "往前舉到與肩同高即可",
            "身體不要後仰借力",
            "可左右交替進行",
        ), since = 2),
        ExSeed("rear_delt_fly", "肩", "俯身啞鈴反向飛鳥", "Bent-over Rear Delt Fly", "啞鈴", "後三角、上背", listOf(
            "髖前傾讓上身接近與地面平行",
            "手肘微彎，往兩側打開",
            "想像用手肘往外推，而不是夾肩胛",
            "重量輕、次數多，控制為主",
        ), since = 2),
        // ---- 手臂 ----
        ExSeed("barbell_curl", "手臂", "槓鈴彎舉", "Barbell Curl", "槓鈴或 EZ 槓", "二頭肌（整體）", listOf(
            "握距與肩同寬，上臂貼近身體",
            "彎舉時不要前後擺動身體",
            "頂部收縮後慢慢下放",
            "手腕保持中立",
        ), since = 2),
        ExSeed("hammer_curl", "手臂", "錘式彎舉", "Hammer Curl", "啞鈴", "肱肌、肱橈肌、二頭肌", listOf(
            "掌心相對握啞鈴（像拿鐵鎚）",
            "上臂固定，只動前臂",
            "可左右交替或同時進行",
            "下放到手臂接近伸直",
        ), since = 2),
        ExSeed("cable_curl", "手臂", "繩索彎舉", "Cable Curl", "滑輪（低位）＋直槓或繩索", "二頭肌", listOf(
            "站離滑輪一小步，讓底部也有張力",
            "上臂貼身固定",
            "彎舉到頂部擠壓 1 秒",
            "回程控制，不要讓重量拉直手臂",
        ), since = 2),
        ExSeed("close_grip_bench", "手臂", "窄握臥推", "Close-grip Bench Press", "槓鈴或史密斯機", "三頭肌、內側胸", listOf(
            "握距約與肩同寬，不要太窄傷手腕",
            "下放時手肘貼近身體",
            "槓落在下胸位置",
            "推起時專注三頭出力",
        ), since = 2),
        ExSeed("skull_crusher", "手臂", "仰臥三頭伸展", "Skull Crusher", "EZ 槓或啞鈴＋平板椅", "三頭肌（長頭）", listOf(
            "上臂略往頭部方向傾斜並固定",
            "只彎曲手肘，把槓下放到額頭後方",
            "伸直時不要鎖死手肘",
            "手肘不要往外張",
        ), since = 2),
        // ---- 腿 ----
        ExSeed("back_squat", "腿", "槓鈴深蹲", "Barbell Back Squat", "槓鈴＋深蹲架", "股四頭肌、臀大肌、內收肌", listOf(
            "槓放在上斜方肌，雙腳略寬於肩、腳尖微外",
            "吸氣撐住核心再下蹲",
            "膝蓋與腳尖同方向，蹲到大腿至少與地面平行",
            "腳掌全踩地，起身時不要讓膝蓋內夾",
        ), since = 2),
        ExSeed("goblet_squat", "腿", "高腳杯深蹲", "Goblet Squat", "啞鈴或壺鈴", "股四頭肌、臀大肌", listOf(
            "雙手捧啞鈴在胸前，手肘朝下",
            "身體保持直立往下坐",
            "手肘可在底部輕觸膝蓋內側",
            "適合學習深蹲姿勢",
        ), since = 2),
        ExSeed("hack_squat", "腿", "哈克深蹲機", "Hack Squat Machine", "哈克深蹲機", "股四頭肌、臀大肌", listOf(
            "背部與肩膀貼緊靠墊",
            "雙腳放在踏板中段、與肩同寬",
            "下蹲到膝蓋約 90 度或更深",
            "推起時不要鎖死膝蓋",
        ), since = 2),
        ExSeed("bulgarian_split", "腿", "保加利亞分腿蹲", "Bulgarian Split Squat", "啞鈴＋平板椅", "股四頭肌、臀大肌（單側）", listOf(
            "後腳腳背放在椅上，前腳往前一大步",
            "垂直往下蹲，前膝不要內夾",
            "身體微前傾偏臀，直立偏股四頭",
            "兩腳各做一次才算一組",
        ), since = 2),
        ExSeed("walking_lunge", "腿", "啞鈴弓箭步", "Dumbbell Walking Lunge", "啞鈴", "股四頭肌、臀大肌", listOf(
            "雙手持啞鈴，身體直立",
            "往前跨一大步，後膝接近地面",
            "前腳發力站起並往前接下一步",
            "次數以單腳計算",
        ), since = 2),
        ExSeed("leg_extension", "腿", "腿伸屈", "Leg Extension", "腿伸屈機", "股四頭肌", listOf(
            "膝蓋對齊機器轉軸，靠墊在腳踝上方",
            "伸直到頂部擠壓 1 秒",
            "下放慢且控制",
            "雙手握緊把手，臀部不要離開座椅",
        ), since = 2),
        ExSeed("lying_leg_curl", "腿", "俯臥腿彎舉", "Lying Leg Curl", "俯臥腿彎舉機", "腿後肌", listOf(
            "膝蓋剛好在墊子邊緣外，對齊轉軸",
            "髖部貼緊墊子，不要翹臀借力",
            "彎到最高點停 1 秒",
            "下放控制到接近伸直",
        ), since = 2),
        ExSeed("db_rdl", "腿", "啞鈴羅馬尼亞硬舉", "Dumbbell Romanian Deadlift", "啞鈴", "腿後肌、臀部", listOf(
            "膝蓋微彎固定，以推髖往後的方式下放",
            "啞鈴貼著大腿往下，背部打直",
            "下放到腿後有明顯拉伸感",
            "夾臀推髖站直",
        ), since = 2),
        ExSeed("standing_calf", "腿", "站姿提踵", "Standing Calf Raise", "站姿小腿機或史密斯機", "小腿（腓腸肌）", listOf(
            "前腳掌踩在踏板邊緣",
            "膝蓋伸直但不鎖死",
            "腳跟下放到最低充分伸展",
            "踮到最高停 1 秒",
        ), since = 2),
        // ---- 臀 ----
        ExSeed("hip_thrust", "臀", "槓鈴臀推", "Barbell Hip Thrust", "槓鈴＋平板椅（或臀推機）", "臀大肌", listOf(
            "上背靠在椅邊，槓放在髖骨上（加護墊）",
            "雙腳與髖同寬，小腿在頂部約垂直地面",
            "推到身體從肩到膝成一直線，夾臀停 1 秒",
            "下巴微收，不要用下背拱起",
        ), since = 2),
        ExSeed("cable_kickback", "臀", "繩索後踢腿", "Cable Glute Kickback", "滑輪（低位）＋腳踝套", "臀大肌", listOf(
            "腳踝套接低位滑輪，雙手扶機器",
            "身體微前傾，核心收緊",
            "腿往後上方踢，用臀部發力",
            "不要用下背拱起代償",
        ), since = 2),
        // ---- 核心 ----
        ExSeed("plank", "核心", "棒式", "Plank", "徒手", "腹橫肌、腹直肌（核心穩定）", listOf(
            "手肘在肩膀正下方",
            "身體從頭到腳成一直線，收緊臀部",
            "不要塌腰或翹臀",
            "次數欄記錄秒數",
        ), since = 2),
        ExSeed("side_plank", "核心", "側棒式", "Side Plank", "徒手", "腹斜肌、臀中肌", listOf(
            "手肘在肩膀正下方，雙腳疊放",
            "髖部抬起，身體成一直線",
            "不要讓髖部往下掉",
            "兩側各做一次，次數欄記錄秒數",
        ), since = 2),
        ExSeed("hanging_leg_raise", "核心", "懸垂舉腿", "Hanging Leg Raise", "單槓或羅馬椅", "下腹、髂腰肌", listOf(
            "吊在單槓上，肩膀下壓穩定",
            "捲起骨盆把腿往上舉",
            "下放慢，不要甩動",
            "太難可改屈膝舉腿",
        ), since = 2),
        ExSeed("ab_wheel", "核心", "健腹輪", "Ab Wheel Rollout", "健腹輪", "腹直肌、核心", listOf(
            "跪姿開始，骨盆後傾收緊腹部",
            "慢慢往前推，背部不要塌",
            "推到能控制的最遠處",
            "用腹部把身體拉回",
        ), since = 2),
        ExSeed("dead_bug", "核心", "死蟲式", "Dead Bug", "徒手", "腹橫肌、核心穩定", listOf(
            "仰躺，雙手朝天、膝蓋 90 度抬起",
            "下背貼緊地面",
            "對側手腳同時慢慢伸直",
            "左右交替，次數以單側計算",
        ), since = 2),
        ExSeed("cable_crunch", "核心", "跪姿繩索捲腹", "Kneeling Cable Crunch", "滑輪（高位）＋繩索", "腹直肌", listOf(
            "跪在滑輪前，雙手握繩放在頭兩側",
            "髖部固定不動",
            "用腹部把胸口往骨盆捲",
            "回程控制，不要用手拉",
        ), since = 2),
    )

    private const val PUSH = 0xFFE53935
    private const val PULL = 0xFF43A047
    private const val LEGS = 0xFF1E88E5
    private const val UPPER = 0xFFFB8C00
    private const val FULL = 0xFF00897B
    private const val FOCUS = 0xFF8E24AA

    val combos = listOf(
        // ---- 推 ----
        ComboSeed("push_a", "推", "推 A", "胸＋三頭肌", PUSH, listOf(
            ItemSeed("chest_press", 3, 8, 12, 20.0),
            ItemSeed("incline_smith", 3, 8, 12, 5.0, note = "每側"),
            ItemSeed("pec_deck", 3, 12, 15, 10.0),
            ItemSeed("cable_pushdown", 2, 10, 12, 10.0),
            ItemSeed("overhead_ext", 2, 10, 12, 0.0),
        )),
        ComboSeed("chest_shoulder", "推", "胸肩", "胸肌專項＋肩膀", FOCUS, listOf(
            ItemSeed("chest_press", 2, 10, 12, 20.0),
            ItemSeed("incline_press", 2, 10, 12, 0.0),
            ItemSeed("pec_deck", 2, 12, 15, 10.0),
            ItemSeed("shoulder_press", 2, 10, 12, 0.0),
            ItemSeed("cable_lateral", 3, 12, 15, 0.0, increment = 1.25),
            ItemSeed("reverse_fly", 2, 12, 15, 0.0),
        )),
        ComboSeed("push_b", "推", "推 B", "啞鈴胸肩＋三頭", PUSH, listOf(
            ItemSeed("db_bench", 3, 8, 12, increment = 2.0, note = "每手"),
            ItemSeed("incline_press", 3, 8, 12),
            ItemSeed("db_shoulder_press", 3, 8, 12, increment = 2.0, note = "每手"),
            ItemSeed("db_lateral", 3, 12, 15, increment = 1.0, note = "每手"),
            ItemSeed("dips", 2, 8, 12),
            ItemSeed("skull_crusher", 2, 10, 12),
        ), since = 2),
        ComboSeed("push_c", "推", "推 C", "槓鈴力量＋夾胸", PUSH, listOf(
            ItemSeed("bench_press", 4, 5, 8),
            ItemSeed("incline_smith", 3, 8, 12, note = "每側"),
            ItemSeed("cable_crossover", 3, 12, 15, increment = 1.25),
            ItemSeed("close_grip_bench", 3, 8, 10),
            ItemSeed("cable_pushdown", 2, 10, 12),
        ), since = 2),
        // ---- 拉 ----
        ComboSeed("pull_a", "拉", "拉 A", "背＋二頭肌", PULL, listOf(
            ItemSeed("lat_pulldown", 3, 8, 12, 25.0),
            ItemSeed("seated_row", 3, 8, 12, 25.0),
            ItemSeed("chest_supported_row", 2, 10, 12, 0.0),
            ItemSeed("straight_arm", 2, 12, 15, 10.0),
            ItemSeed("incline_db_curl", 3, 10, 12, 5.0, increment = 1.0, note = "每手"),
            ItemSeed("preacher_curl", 2, 10, 12, 2.5, increment = 1.25, note = "1.25kg 片×2"),
            ItemSeed("reverse_fly", 2, 12, 15, 0.0),
        )),
        ComboSeed("pull_b", "拉", "拉 B", "自由重量背部厚度", PULL, listOf(
            ItemSeed("pull_up", 3, 5, 10, note = "可用輔助機"),
            ItemSeed("barbell_row", 3, 8, 10),
            ItemSeed("db_row", 3, 10, 12, increment = 2.0, note = "每手"),
            ItemSeed("rear_delt_fly", 2, 12, 15, increment = 1.0, note = "每手"),
            ItemSeed("barbell_curl", 3, 8, 12),
            ItemSeed("hammer_curl", 2, 10, 12, increment = 1.0, note = "每手"),
        ), since = 2),
        ComboSeed("pull_c", "拉", "拉 C", "背部寬度＋二頭", PULL, listOf(
            ItemSeed("assisted_pullup", 3, 8, 12, note = "重量＝輔助"),
            ItemSeed("close_grip_pulldown", 3, 10, 12),
            ItemSeed("chest_supported_row", 3, 10, 12),
            ItemSeed("straight_arm", 2, 12, 15),
            ItemSeed("cable_curl", 3, 10, 12, increment = 1.25),
            ItemSeed("reverse_fly", 2, 12, 15),
        ), since = 2),
        // ---- 腿臀 ----
        ComboSeed("legs_a", "腿臀", "腿 A", "臀腿＋核心", LEGS, listOf(
            ItemSeed("leg_press", 3, 10, 12, 20.0, note = "每側"),
            ItemSeed("rdl", 3, 8, 12, 20.0, note = "空槓"),
            ItemSeed("leg_curl", 3, 10, 15, 0.0),
            ItemSeed("hip_abduction", 2, 12, 15, 0.0),
            ItemSeed("calf_raise", 2, 12, 15, 0.0),
            ItemSeed("ab_crunch", 2, 12, 15, 0.0),
        )),
        ComboSeed("legs_b", "腿臀", "腿 B", "深蹲為主＋股四頭", LEGS, listOf(
            ItemSeed("back_squat", 4, 5, 8),
            ItemSeed("bulgarian_split", 3, 8, 12, increment = 2.0, note = "每手"),
            ItemSeed("leg_extension", 3, 12, 15),
            ItemSeed("lying_leg_curl", 3, 10, 12),
            ItemSeed("standing_calf", 3, 12, 15),
            ItemSeed("hanging_leg_raise", 2, 10, 15, increment = 0.0),
        ), since = 2),
        ComboSeed("glutes_c", "腿臀", "臀 C", "臀部專項＋腿後", LEGS, listOf(
            ItemSeed("hip_thrust", 4, 8, 12),
            ItemSeed("db_rdl", 3, 10, 12, increment = 2.0, note = "每手"),
            ItemSeed("walking_lunge", 3, 10, 12, increment = 2.0, note = "每手・單腳次數"),
            ItemSeed("cable_kickback", 2, 12, 15, increment = 1.25, note = "每側"),
            ItemSeed("hip_abduction", 3, 15, 20),
            ItemSeed("back_extension", 2, 12, 15),
        ), since = 2),
        // ---- 上肢 ----
        ComboSeed("upper_a", "上肢", "上肢 A", "胸背肩手一次練", UPPER, listOf(
            ItemSeed("bench_press", 3, 6, 10),
            ItemSeed("barbell_row", 3, 8, 10),
            ItemSeed("db_shoulder_press", 3, 8, 12, increment = 2.0, note = "每手"),
            ItemSeed("lat_pulldown", 3, 10, 12),
            ItemSeed("cable_lateral", 2, 12, 15, increment = 1.25),
            ItemSeed("cable_curl", 2, 10, 12, increment = 1.25),
            ItemSeed("cable_pushdown", 2, 10, 12),
        ), since = 2),
        // ---- 全身 ----
        ComboSeed("full_a", "全身", "全身 A", "槓鈴大重量", FULL, listOf(
            ItemSeed("back_squat", 3, 5, 8),
            ItemSeed("bench_press", 3, 5, 8),
            ItemSeed("barbell_row", 3, 8, 10),
            ItemSeed("rdl", 2, 8, 10),
            ItemSeed("plank", 3, 30, 60, increment = 0.0, note = "秒"),
        ), since = 2),
        ComboSeed("full_b", "全身", "全身 B", "器械為主", FULL, listOf(
            ItemSeed("leg_press", 3, 10, 12, note = "每側"),
            ItemSeed("chest_press", 3, 8, 12),
            ItemSeed("lat_pulldown", 3, 8, 12),
            ItemSeed("hip_thrust", 3, 8, 12),
            ItemSeed("shoulder_press", 2, 10, 12),
            ItemSeed("ab_crunch", 2, 12, 15),
        ), since = 2),
        ComboSeed("full_c", "全身", "全身 C", "啞鈴＋徒手", FULL, listOf(
            ItemSeed("goblet_squat", 3, 10, 12, increment = 2.0),
            ItemSeed("push_up", 3, 8, 15, increment = 0.0),
            ItemSeed("db_row", 3, 10, 12, increment = 2.0, note = "每手"),
            ItemSeed("db_rdl", 3, 10, 12, increment = 2.0, note = "每手"),
            ItemSeed("db_lateral", 2, 12, 15, increment = 1.0, note = "每手"),
            ItemSeed("dead_bug", 2, 10, 12, increment = 0.0, note = "每側"),
        ), since = 2),
        // ---- 專項 ----
        ComboSeed("arms", "專項", "手臂日", "二頭＋三頭", FOCUS, listOf(
            ItemSeed("barbell_curl", 3, 8, 12),
            ItemSeed("close_grip_bench", 3, 8, 10),
            ItemSeed("incline_db_curl", 3, 10, 12, increment = 1.0, note = "每手"),
            ItemSeed("overhead_ext", 3, 10, 12),
            ItemSeed("hammer_curl", 2, 10, 12, increment = 1.0, note = "每手"),
            ItemSeed("cable_pushdown", 2, 12, 15),
        ), since = 2),
        ComboSeed("shoulders", "專項", "肩膀日", "三角肌前中後束", FOCUS, listOf(
            ItemSeed("db_shoulder_press", 3, 8, 12, increment = 2.0, note = "每手"),
            ItemSeed("cable_lateral", 3, 12, 15, increment = 1.25),
            ItemSeed("db_lateral", 2, 15, 20, increment = 1.0, note = "每手"),
            ItemSeed("front_raise", 2, 10, 12, increment = 1.0),
            ItemSeed("rear_delt_fly", 3, 12, 15, increment = 1.0, note = "每手"),
            ItemSeed("reverse_fly", 2, 12, 15),
        ), since = 2),
        ComboSeed("core", "專項", "核心日", "腹肌＋核心穩定", FOCUS, listOf(
            ItemSeed("cable_crunch", 3, 12, 15),
            ItemSeed("hanging_leg_raise", 3, 10, 15, increment = 0.0),
            ItemSeed("ab_wheel", 3, 8, 12, increment = 0.0),
            ItemSeed("side_plank", 2, 30, 45, increment = 0.0, note = "每側・秒"),
            ItemSeed("dead_bug", 2, 10, 12, increment = 0.0, note = "每側"),
        ), since = 2),
    )

    private fun s(key: String, w: Double, reps: Int, rir: Int? = null) = Triple(key, w, reps to rir)

    /** 圖中「上次訓練紀錄」 */
    val logs = listOf(
        LogSeed("push_a", LocalDate.of(2026, 11, 12), listOf(
            s("chest_press", 20.0, 12, 3), s("chest_press", 20.0, 12, 3), s("chest_press", 20.0, 12, 3),
            s("incline_smith", 5.0, 12), s("incline_smith", 5.0, 12), s("incline_smith", 5.0, 7),
            s("pec_deck", 10.0, 12, 1), s("pec_deck", 10.0, 12, 1), s("pec_deck", 10.0, 12, 1),
            s("cable_pushdown", 10.0, 12, 1), s("cable_pushdown", 10.0, 6, 1), s("cable_pushdown", 7.5, 6, 1),
        )),
        LogSeed("legs_a", LocalDate.of(2026, 11, 10), listOf(
            s("leg_press", 20.0, 10, 1), s("leg_press", 20.0, 10, 1), s("leg_press", 20.0, 12, 1),
            s("rdl", 20.0, 12, 0), s("rdl", 20.0, 12, 0), s("rdl", 20.0, 12, 0),
        )),
        LogSeed("pull_a", LocalDate.of(2026, 11, 9), listOf(
            s("lat_pulldown", 25.0, 12), s("lat_pulldown", 25.0, 12), s("lat_pulldown", 25.0, 12),
            s("seated_row", 25.0, 12), s("seated_row", 25.0, 12), s("seated_row", 25.0, 12),
            s("straight_arm", 10.0, 12), s("straight_arm", 10.0, 12),
            s("incline_db_curl", 5.0, 12), s("incline_db_curl", 5.0, 12), s("incline_db_curl", 5.0, 12),
            s("preacher_curl", 2.5, 10), s("preacher_curl", 2.5, 12),
        )),
    )
}
