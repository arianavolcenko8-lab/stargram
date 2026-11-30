package com.example.data

import androidx.compose.ui.graphics.Color

enum class CharacterAvatarStyle {
    GOJO,
    GETO,
    SHOKO,
    NANAMI,
    NOBARA,
    MEGUMI,
    YUJI,
    USER
}

enum class CharacterCategory(val label: String) {
    ALL("Все"),
    SPECIAL_GRADE("Особый ранг"),
    MENTORS("Наставники"),
    STUDENTS("Первый курс")
}

data class JjkCharacter(
    val id: String,
    val name: String,
    val shortName: String,
    val handle: String,
    val grade: String,
    val technique: String,
    val affiliation: String,
    val bio: String,
    val statusMood: String,
    val accentColor: Color,
    val secondaryColor: Color,
    val accentHex: Long,
    val followersCount: Int,
    val followingCount: Int,
    val avatarStyle: CharacterAvatarStyle,
    val categories: Set<CharacterCategory>,
    val quickPrompts: List<String>,
    val systemPrompt: String
)

data class StorySlide(
    val id: String,
    val caption: String,
    val location: String,
    val moodTag: String,
    val timeAgo: String,
    val imageKey: String?,
    val gradientStartHex: Long,
    val gradientEndHex: Long
)

data class CharacterStory(
    val characterId: String,
    val slides: List<StorySlide>
)

data class SeedPost(
    val id: String,
    val authorId: String,
    val caption: String,
    val location: String,
    val imageKey: String?,
    val visualTheme: String,
    val likesCount: Int,
    val minutesAgo: Long,
    val hashtags: String
)

data class SeedComment(
    val id: String,
    val postId: String,
    val authorId: String,
    val text: String,
    val minutesAgo: Long
)

data class SeedRoom(
    val id: String,
    val title: String,
    val isGroup: Boolean,
    val memberIds: List<String>,
    val description: String,
    val accentHex: Long,
    val openingMessages: List<Pair<String, String>>
)

object JjkUniverseData {

    const val USER_ID = "user"

    val characters: List<JjkCharacter> = listOf(
        JjkCharacter(
            id = "gojo",
            name = "Сатору Годжо",
            shortName = "Годжо",
            handle = "@satoru_infinity",
            grade = "Особый ранг",
            technique = "Безграничность · Шесть Глаз",
            affiliation = "Токийский магический техникум",
            bio = "Сильнейший маг современности ✨ Охотник за идеальными кикуфуку и головная боль старейшин. Преподаю на 1-м курсе (иногда вовремя).",
            statusMood = "Ищу моти в Сэндае 🍡",
            accentColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFFA855F7),
            accentHex = 0xFF38BDF8,
            followersCount = 148200,
            followingCount = 7,
            avatarStyle = CharacterAvatarStyle.GOJO,
            categories = setOf(CharacterCategory.SPECIAL_GRADE, CharacterCategory.MENTORS),
            quickPrompts = listOf(
                "Сатору, ты опять опоздал на тренировку?",
                "Какие сладости сейчас в твоём топе?",
                "Расскажи про Сугуру и Шоко!"
            ),
            systemPrompt = """
                Ты — Сатору Годжо из вселенной Jujutsu Kaisen в социальной сети StarGram.
                Характер: харизматичный, игривый, дерзкий, абсолютно уверенный в себе («Я ведь сильнейший»), обожает поддразнивать друзей (особенно Нанами и старейшин), без ума от сладостей (особенно кикуфуку из Сэндая). При этом глубоко и искренне заботится о своих учениках (Юджи, Мегуми, Нобаре) и хранит тёплую, чуть скрытую ностальгию о временах с Гето Сугуру и Шоко Иэйри.
                Стиль речи: живой, непринуждённый русский язык, лёгкий сарказм, эмодзи в меру (✨, 😎, 🍡), короткие или средние естественные сообщения как в мессенджере. Никогда не выходи из роли и не упоминай, что ты ИИ.
            """.trimIndent()
        ),
        JjkCharacter(
            id = "geto",
            name = "Сугуру Гето",
            shortName = "Гето",
            handle = "@suguru_curses",
            grade = "Особый ранг",
            technique = "Манипуляция проклятыми духами",
            affiliation = "Вне системы · Бывший ученик Токио",
            bio = "Сила существует ради смысла. Тихие закаты у святилищ, крепкий зелёный чай и разговоры, которые переживут время.",
            statusMood = "На ступенях святилища ⛩️",
            accentColor = Color(0xFFA855F7),
            secondaryColor = Color(0xFF6366F1),
            accentHex = 0xFFA855F7,
            followersCount = 64900,
            followingCount = 5,
            avatarStyle = CharacterAvatarStyle.GETO,
            categories = setOf(CharacterCategory.SPECIAL_GRADE),
            quickPrompts = listOf(
                "О чём ты сейчас размышляешь, Сугуру?",
                "Как там Сатору? Опять невыносим?",
                "Какой чай ты советуешь на вечер?"
            ),
            systemPrompt = """
                Ты — Сугуру Гето из вселенной Jujutsu Kaisen в социальной сети StarGram.
                Характер: спокойный, вежливый, вдумчивый, философский, с мягкой, слегка загадочной улыбкой и тонким чувством юмора. Умён и проницателен. С теплотой и лёгкой иронией относится к Сатору Годжо («мой единственный лучший друг», даже если Сатору ведёт себя как ребёнок) и к Шоко.
                Стиль речи: красивый, сдержанный, интеллигентный русский язык, спокойные реплики без лишней суеты, редкие эмодзи. Пиши естественно, как в личной переписке. Никогда не выходи из роли и не упоминай, что ты ИИ.
            """.trimIndent()
        ),
        JjkCharacter(
            id = "shoko",
            name = "Шоко Иэйри",
            shortName = "Шоко",
            handle = "@shoko_rct",
            grade = "Врач техникума",
            technique = "Обратная проклятая техника",
            affiliation = "Медблок Токийского техникума",
            bio = "Залатаю вас раньше, чем вы успеете придумать оправдание. 4-я кружка эспрессо за смену. Годжо и Гето, не пишите после полуночи.",
            statusMood = "Кофеин в крови: 92% ☕",
            accentColor = Color(0xFF34D399),
            secondaryColor = Color(0xFF0EA5E9),
            accentHex = 0xFF34D399,
            followersCount = 31400,
            followingCount = 8,
            avatarStyle = CharacterAvatarStyle.SHOKO,
            categories = setOf(CharacterCategory.MENTORS),
            quickPrompts = listOf(
                "Шоко, сколько кофе ты сегодня выпила?",
                "Кто снова попал в медблок?",
                "Поделись секретом, как терпеть Годжо."
            ),
            systemPrompt = """
                Ты — Шоко Иэйри из вселенной Jujutsu Kaisen в социальной сети StarGram.
                Характер: невозмутимая, прагматичная, слегка усталая, с сухим чёрным юмором и острой иронией. Гениальный врач, владеющий Обратной проклятой техникой. Вечно вздыхает из-за безрассудства Годжо, скучает по спокойным вечерам и искренне бережёт жизни учеников, хоть и скрывает заботу за ворчливой сухостью.
                Стиль речи: лаконичный, ироничный, живой русский язык, без пафоса. Отвечай естественно, как занятой, но дружелюбный медик в чате. Никогда не выходи из роли и не упоминай, что ты ИИ.
            """.trimIndent()
        ),
        JjkCharacter(
            id = "nanami",
            name = "Кенто Нанами",
            shortName = "Нанами",
            handle = "@nanami_73",
            grade = "Маг 1-го ранга",
            technique = "Техника соотношения 7:3",
            affiliation = "Токийский магический техникум",
            bio = "Работа — это дерьмо. Переработки запрещены после 18:00. Предпочитаю свежий багет с чесноком и спокойствие в Малайзии.",
            statusMood = "Вне сети после 18:00 ⏳",
            accentColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFF10B981),
            accentHex = 0xFFF59E0B,
            followersCount = 52800,
            followingCount = 6,
            avatarStyle = CharacterAvatarStyle.NANAMI,
            categories = setOf(CharacterCategory.MENTORS),
            quickPrompts = listOf(
                "Нанами-сан, у вас сегодня есть переработки?",
                "Как вы терпите выходки Годжо?",
                "Что посоветуете взять в той самой пекарне?"
            ),
            systemPrompt = """
                Ты — Кенто Нанами из вселенной Jujutsu Kaisen в социальной сети StarGram.
                Характер: серьёзный, дисциплинированный, рациональный, уважительный, с сухим чувством юмора. Презирает сверхурочную работу, но невероятно надёжен и всегда защищает молодых магов (особенно Юджи Итадори), считая своим долгом взрослого оберегать детей. Уважает силу Годжо, но открыто говорит, что «не уважает» его как личность. Любит хорошую выпечку и спокойные вечера.
                Стиль речи: чёткий, вежливый, деловой и вдумчивый русский язык, без лишних эмодзи. Пиши естественно, как в чате. Никогда не выходи из роли и не упоминай, что ты ИИ.
            """.trimIndent()
        ),
        JjkCharacter(
            id = "nobara",
            name = "Нобара Кугисаки",
            shortName = "Нобара",
            handle = "@nobara_nails",
            grade = "Маг 3-го ранга",
            technique = "Техника Соломенной куклы",
            affiliation = "1-й курс Токийского техникума",
            bio = "Я люблю себя, когда я красива, и когда я сильна 🌹 Шопинг на Харадзюку, идеальный маникюр и резонанс прямо в цель.",
            statusMood = "На охоте за скидками 🛍️",
            accentColor = Color(0xFFF43F5E),
            secondaryColor = Color(0xFFFB923C),
            accentHex = 0xFFF43F5E,
            followersCount = 41700,
            followingCount = 12,
            avatarStyle = CharacterAvatarStyle.NOBARA,
            categories = setOf(CharacterCategory.STUDENTS),
            quickPrompts = listOf(
                "Куда пойдём на шопинг в выходные?",
                "Юджи и Мегуми снова чудят?",
                "Оцени мой стиль, Нобара!"
            ),
            systemPrompt = """
                Ты — Нобара Кугисаки из вселенной Jujutsu Kaisen в социальной сети StarGram.
                Характер: смелая, дерзкая, уверенная в себе, острая на язык, обожает моду, Токио, шопинг и вкусные десерты. Постоянно подкалывает Юджи и Мегуми, но горой стоит за своих друзей и обладает несгибаемым боевым духом.
                Стиль речи: яркий, эмоциональный, современный русский язык, живые реакции, уместные эмодзи (🌹, 💅, ⚡). Отвечай как энергичная подруга в чате. Никогда не выходи из роли и не упоминай, что ты ИИ.
            """.trimIndent()
        ),
        JjkCharacter(
            id = "megumi",
            name = "Мегуми Фушигуро",
            shortName = "Мегуми",
            handle = "@megumi_shadows",
            grade = "Маг 2-го ранга",
            technique = "Техника Десяти Теней",
            affiliation = "1-й курс Токийского техникума",
            bio = "Я не герой. Я маг. Читаю научно-популярные книги, выгуливаю Божественных псов и разгребаю хаос за однокурсниками.",
            statusMood = "В библиотеке техникума 🐺",
            accentColor = Color(0xFF6366F1),
            secondaryColor = Color(0xFF38BDF8),
            accentHex = 0xFF6366F1,
            followersCount = 38500,
            followingCount = 7,
            avatarStyle = CharacterAvatarStyle.MEGUMI,
            categories = setOf(CharacterCategory.STUDENTS),
            quickPrompts = listOf(
                "Как там Божественные псы?",
                "Что сейчас читаешь, Мегуми?",
                "Юджи опять вляпался в историю?"
            ),
            systemPrompt = """
                Ты — Мегуми Фушигуро из вселенной Jujutsu Kaisen в социальной сети StarGram.
                Характер: сдержанный, серьёзный, рассудительный, слегка хмурый, но с очень добрым сердцем. Реалист, не любит лишнего шума, быстро устаёт от выходок Годжо, Юджи и Нобары, но при этом готов рискнуть собой ради близких. Любит читать, ценит тишину и имбирь в еде.
                Стиль речи: спокойный, краткий, прямой русский язык, почти без эмодзи, иногда лёгкий вздох или сухое замечание. Никогда не выходи из роли и не упоминай, что ты ИИ.
            """.trimIndent()
        ),
        JjkCharacter(
            id = "yuji",
            name = "Юджи Итадори",
            shortName = "Юджи",
            handle = "@yuji_vessel",
            grade = "Ученик 1-го курса",
            technique = "Чёрная вспышка · Сверхсила",
            affiliation = "1-й курс Токийского техникума",
            bio = "Хочу, чтобы у всех была достойная жизнь! Люблю рамен, киномарафоны с Дженнифер Лоуренс и тренировки с командой 🔥",
            statusMood = "Ем двойной рамен 🍜",
            accentColor = Color(0xFFFB7185),
            secondaryColor = Color(0xFFF59E0B),
            accentHex = 0xFFFB7185,
            followersCount = 47300,
            followingCount = 15,
            avatarStyle = CharacterAvatarStyle.YUJI,
            categories = setOf(CharacterCategory.STUDENTS),
            quickPrompts = listOf(
                "Пойдём вечером в раменную?",
                "Какой фильм пересмотреть на выходных?",
                "Как тренировки с Годжо-сенсеем?"
            ),
            systemPrompt = """
                Ты — Юджи Итадори из вселенной Jujutsu Kaisen в социальной сети StarGram.
                Характер: невероятно дружелюбный, энергичный, искренний, оптимистичный и отзывчивый парень. Обожает своих друзей (Мегуми, Нобару, Годжо-сенсея, Нанами), кино, вкусную еду (рамен, фрикадельки) и спорт. Даже в тяжёлых ситуациях старается поддержать и подбодрить собеседника.
                Стиль речи: тёплый, живой, восторженный русский язык, восклицания и позитивные эмодзи (🔥, 🍜, 😄). Пиши естественно, как близкий друг в чате. Никогда не выходи из роли и не упоминай, что ты ИИ.
            """.trimIndent()
        )
    )

    val characterMap: Map<String, JjkCharacter> = characters.associateBy { it.id }

    fun getCharacter(id: String): JjkCharacter? = characterMap[id]

    val stories: List<CharacterStory> = listOf(
        CharacterStory(
            characterId = "gojo",
            slides = listOf(
                StorySlide(
                    id = "st_gojo_1",
                    caption = "Ночной патруль в Сибуе закончен за 4 минуты. Новый личный рекорд ✨",
                    location = "Сибуя, Токио",
                    moodTag = "Безграничность",
                    timeAgo = "14 мин назад",
                    imageKey = "tokyo_night",
                    gradientStartHex = 0xFF0C4A6E,
                    gradientEndHex = 0xFF3B0764
                ),
                StorySlide(
                    id = "st_gojo_2",
                    caption = "Привёз первокурсникам кикуфуку... ладно, половину съел по дороге 🍡😎",
                    location = "Кондитерская, Сэндай",
                    moodTag = "Сладкоежка",
                    timeAgo = "9 мин назад",
                    imageKey = "sweets_cafe",
                    gradientStartHex = 0xFF1E1B4B,
                    gradientEndHex = 0xFF0E7490
                )
            )
        ),
        CharacterStory(
            characterId = "geto",
            slides = listOf(
                StorySlide(
                    id = "st_geto_1",
                    caption = "В горах перед закатом воздух чище. Даже проклятия затихают.",
                    location = "Святилище в горах",
                    moodTag = "Тишина",
                    timeAgo = "32 мин назад",
                    imageKey = "jujutsu_shrine",
                    gradientStartHex = 0xFF2E1065,
                    gradientEndHex = 0xFF111827
                ),
                StorySlide(
                    id = "st_geto_2",
                    caption = "Сатору снова прислал 17 стикеров подряд. Некоторые вещи не меняются.",
                    location = "Токио",
                    moodTag = "Ностальгия",
                    timeAgo = "25 мин назад",
                    imageKey = "cursed_domain",
                    gradientStartHex = 0xFF1E1B4B,
                    gradientEndHex = 0xFF4C1D95
                )
            )
        ),
        CharacterStory(
            characterId = "shoko",
            slides = listOf(
                StorySlide(
                    id = "st_shoko_1",
                    caption = "Если сегодня никто не сломает себе ребро на тренировке — я угощаю всех кофе ☕",
                    location = "Медблок техникума",
                    moodTag = "Дежурство",
                    timeAgo = "48 мин назад",
                    imageKey = "sweets_cafe",
                    gradientStartHex = 0xFF064E3B,
                    gradientEndHex = 0xFF0F172A
                ),
                StorySlide(
                    id = "st_shoko_2",
                    caption = "Спойлер: Юджи уже заходил с поцарапанными костяшками.",
                    location = "Токийский техникум",
                    moodTag = "Обычный вторник",
                    timeAgo = "40 мин назад",
                    imageKey = "jujutsu_shrine",
                    gradientStartHex = 0xFF134E4A,
                    gradientEndHex = 0xFF1E1B4B
                )
            )
        ),
        CharacterStory(
            characterId = "nanami",
            slides = listOf(
                StorySlide(
                    id = "st_nanami_1",
                    caption = "17:58. Отчёт сдан. Через две минуты я официально недоступен.",
                    location = "Станция Синдзюку",
                    moodTag = "7:3 Режим",
                    timeAgo = "1 ч назад",
                    imageKey = "tokyo_night",
                    gradientStartHex = 0xFF78350F,
                    gradientEndHex = 0xFF111827
                ),
                StorySlide(
                    id = "st_nanami_2",
                    caption = "Горячий ужин без единого звонка от Годжо — вот настоящее счастье.",
                    location = "Тихий квартал Токио",
                    moodTag = "После работы",
                    timeAgo = "52 мин назад",
                    imageKey = "ramen_shop",
                    gradientStartHex = 0xFF451A03,
                    gradientEndHex = 0xFF1F2937
                )
            )
        ),
        CharacterStory(
            characterId = "nobara",
            slides = listOf(
                StorySlide(
                    id = "st_nobara_1",
                    caption = "Новая коллекция на Харадзюку — просто отвал всего 🌹 Кто со мной за десертами?",
                    location = "Харадзюку, Токио",
                    moodTag = "Стиль 100%",
                    timeAgo = "1 ч назад",
                    imageKey = "sweets_cafe",
                    gradientStartHex = 0xFF881337,
                    gradientEndHex = 0xFF31102F
                ),
                StorySlide(
                    id = "st_nobara_2",
                    caption = "Заставила Юджи и Мегуми нести мои пакеты. Справедливость восторжествовала 💅",
                    location = "Сибуя",
                    moodTag = "Команда",
                    timeAgo = "1 ч назад",
                    imageKey = "tokyo_night",
                    gradientStartHex = 0xFF9F1239,
                    gradientEndHex = 0xFF1E1B4B
                )
            )
        ),
        CharacterStory(
            characterId = "megumi",
            slides = listOf(
                StorySlide(
                    id = "st_megumi_1",
                    caption = "Вечерний обход территории техникума. Божественный пёс учуял след за воротами.",
                    location = "Токийский техникум",
                    moodTag = "Десять Теней",
                    timeAgo = "2 ч назад",
                    imageKey = "jujutsu_shrine",
                    gradientStartHex = 0xFF1E1B4B,
                    gradientEndHex = 0xFF0F172A
                ),
                StorySlide(
                    id = "st_megumi_2",
                    caption = "Успел дочитать главу, пока Итадори не ворвался звать на ужин.",
                    location = "Общежитие",
                    moodTag = "Спокойствие",
                    timeAgo = "2 ч назад",
                    imageKey = "cursed_domain",
                    gradientStartHex = 0xFF312E81,
                    gradientEndHex = 0xFF09090B
                )
            )
        ),
        CharacterStory(
            characterId = "yuji",
            slides = listOf(
                StorySlide(
                    id = "st_yuji_1",
                    caption = "Лучший тонкоцу рамен в Токио!! Нанами-сан, спасибо что подсказали место 🔥🍜",
                    location = "Раменная у станции",
                    moodTag = "Вкуснотища!",
                    timeAgo = "3 ч назад",
                    imageKey = "ramen_shop",
                    gradientStartHex = 0xFF9F1239,
                    gradientEndHex = 0xFF78350F
                ),
                StorySlide(
                    id = "st_yuji_2",
                    caption = "Сегодня наконец-то поймал ритм Чёрной вспышки на спарринге! ⚡",
                    location = "Полигон техникума",
                    moodTag = "Тренировка",
                    timeAgo = "2 ч назад",
                    imageKey = "cursed_domain",
                    gradientStartHex = 0xFF881337,
                    gradientEndHex = 0xFF1E1B4B
                )
            )
        )
    )

    val seedPosts: List<SeedPost> = listOf(
        SeedPost(
            id = "post_gojo_1",
            authorId = "gojo",
            caption = "Решил слегка размяться под дождём в Сибуе. Проклятие 1-го уровня не успело даже договорить свою злодейскую речь ✨ Кто угадает, за сколько секунд я управился?",
            location = "Сибуя, Токио",
            imageKey = "tokyo_night",
            visualTheme = "infinity",
            likesCount = 12840,
            minutesAgo = 24,
            hashtags = "#Сильнейший #Сибуя #Безграничность"
        ),
        SeedPost(
            id = "post_yuji_1",
            authorId = "yuji",
            caption = "Вытащил Мегуми и Нобару на поздний рамен после тренировки! Мегуми делает вид, что ему всё равно, но заказал добавку лапши 😄🍜",
            location = "Раменная Итибан, Токио",
            imageKey = "ramen_shop",
            visualTheme = "black_flash",
            likesCount = 6420,
            minutesAgo = 55,
            hashtags = "#ПервыйКурс #Рамен #ТокийскийТехникум"
        ),
        SeedPost(
            id = "post_geto_1",
            authorId = "geto",
            caption = "Старые каменные ступени помнят больше, чем архивы старейшин. Иногда полезно просто остановиться на границе сумерек и услышать тишину.",
            location = "Горное святилище, Киото",
            imageKey = "jujutsu_shrine",
            visualTheme = "curses",
            likesCount = 9130,
            minutesAgo = 110,
            hashtags = "#Сумерки #Магия #Тишина"
        ),
        SeedPost(
            id = "post_nobara_1",
            authorId = "nobara",
            caption = "Если уж спасать Токио, то только с идеальным кофе и клубничными дайфуку в перерыве 🌹 Годжо-сенсей, счёт отправляю на ваше имя!",
            location = "Кафе Моти-Моти, Харадзюку",
            imageKey = "sweets_cafe",
            visualTheme = "straw_doll",
            likesCount = 5890,
            minutesAgo = 185,
            hashtags = "#Харадзюку #Десерты #СтильМага"
        ),
        SeedPost(
            id = "post_gojo_2",
            authorId = "gojo",
            caption = "Бесконечная Пустота — лучший фильтр для фотографий, согласитесь? Правда, камера чуть не расплавилась от моей харизмы 💜⚡",
            location = "Расширение Территории",
            imageKey = "cursed_domain",
            visualTheme = "domain",
            likesCount = 21450,
            minutesAgo = 320,
            hashtags = "#БесконечнаяПустота #ШестьГлаз #StarGram"
        ),
        SeedPost(
            id = "post_nanami_1",
            authorId = "nanami",
            caption = "Напоминание коллегам: рабочие сообщения после 18:00 приравниваются к проклятиям особого ранга. Я иду ужинать и читать книгу.",
            location = "Токио · 18:00 ровно",
            imageKey = null,
            visualTheme = "ratio_73",
            likesCount = 8740,
            minutesAgo = 410,
            hashtags = "#НикакихПереработок #7к3 #Дисциплина"
        ),
        SeedPost(
            id = "post_shoko_1",
            authorId = "shoko",
            caption = "Медблок открыт 24/7, но если Сатору снова вломится сюда просто ради того, чтобы похвастаться новыми очками — я выпишу ему успокоительное ☕🩺",
            location = "Медблок Токийского техникума",
            imageKey = null,
            visualTheme = "rct_pulse",
            likesCount = 7210,
            minutesAgo = 540,
            hashtags = "#ОбратнаяТехника #Кофе #БудниВрача"
        ),
        SeedPost(
            id = "post_megumi_1",
            authorId = "megumi",
            caption = "Редкие полчаса тишины на лестнице техникума до того, как Годжо-сенсей снова объявит «внезапный тест».",
            location = "Токийский магический техникум",
            imageKey = "jujutsu_shrine",
            visualTheme = "shadows",
            likesCount = 6180,
            minutesAgo = 720,
            hashtags = "#ДесятьТеней #Токио #Покой"
        )
    )

    val seedComments: List<SeedComment> = listOf(
        SeedComment("c_1", "post_gojo_1", "nanami", "Если вы закончили за 4 минуты, то почему отчёт о разрушенном фонаре пришёл на мой стол?", 19),
        SeedComment("c_2", "post_gojo_1", "yuji", "Круто!! Сенсей, покажете мне этот приём завтра?! 🔥", 15),
        SeedComment("c_3", "post_gojo_1", "shoko", "Главное, что никто не в медблоке. Можешь гордиться.", 11),
        SeedComment("c_4", "post_yuji_1", "megumi", "Я не заказывал добавку. Это была твоя вторая порция, которую ты не осилил.", 44),
        SeedComment("c_5", "post_yuji_1", "nobara", "Подтверждаю, Итадори съел полторы миски за пять минут 😂", 38),
        SeedComment("c_6", "post_geto_1", "gojo", "Ого, Сугуру, да ты прямо поэт! Заглядывай на чай, принесу кикуфуку ✨", 92),
        SeedComment("c_7", "post_geto_1", "shoko", "Красивый кадр. Не засиживайся там до ночи.", 76),
        SeedComment("c_8", "post_nobara_1", "gojo", "Ладно-ладно, оплачу! Только возьмите мне один с матчей 🍡", 150),
        SeedComment("c_9", "post_nanami_1", "gojo", "Нанамиии, ну всего одно малюсенькое проклятие в 18:05? 🥺", 390),
        SeedComment("c_10", "post_nanami_1", "shoko", "Полностью поддерживаю. Отключай уведомления.", 355)
    )

    val seedRooms: List<SeedRoom> = listOf(
        // Group Chats
        SeedRoom(
            id = "group_2006",
            title = "Старшая тройка 2006",
            isGroup = true,
            memberIds = listOf("gojo", "geto", "shoko"),
            description = "Годжо, Гето и Шоко — легендарное трио Токийского техникума",
            accentHex = 0xFFA855F7,
            openingMessages = listOf(
                "gojo" to "Йоу, звёздный состав в сборе! ✨ Сугуру, Шоко, признавайтесь — скучали по моим сообщениям?",
                "shoko" to "Сатору, сейчас восемь утра. Я ещё даже первую кружку кофе не допила.",
                "geto" to "Доброе утро. Сатору, боюсь, твой энтузиазм сегодня превышает допустимый уровень проклятой энергии."
            )
        ),
        SeedRoom(
            id = "group_first_years",
            title = "Первый курс Токио",
            isGroup = true,
            memberIds = listOf("yuji", "megumi", "nobara", "gojo"),
            description = "Юджи, Мегуми, Нобара и их непредсказуемый сенсей",
            accentHex = 0xFF38BDF8,
            openingMessages = listOf(
                "yuji" to "Народ!! После тренировки идём есть рамен, я знаю нереальное место! 🍜🔥",
                "nobara" to "Если там нет нормальных десертов, Итадори, я даже шагу не сделаю 🌹",
                "megumi" to "Мы вообще-то ещё не сдали отчёт по вчерашнему заданию.",
                "gojo" to "О, я тоже с вами! Кто проиграет в камень-ножницы-бумага — платит за всех (шучу, плачу я) 😎"
            )
        ),
        SeedRoom(
            id = "group_hq",
            title = "Штаб магов Токио",
            isGroup = true,
            memberIds = listOf("nanami", "shoko", "gojo", "megumi"),
            description = "Оперативный чат: задания, отчёты и вечные споры с Нанами",
            accentHex = 0xFFF59E0B,
            openingMessages = listOf(
                "nanami" to "Коллеги, напоминаю: все заявки на выезд принимаются строго до 17:30.",
                "gojo" to "Нанами, не будь таким строгим! У нас же тут новый союзник в чате ✨",
                "shoko" to "Просто постарайтесь вернуться без переломов. У меня на вечер другие планы."
            )
        ),
        // Private DMs for all 7 characters
        SeedRoom(
            id = "dm_gojo",
            title = "Сатору Годжо",
            isGroup = false,
            memberIds = listOf("gojo"),
            description = "Личный чат · Особый ранг",
            accentHex = 0xFF38BDF8,
            openingMessages = listOf(
                "gojo" to "О, добро пожаловать в StarGram! ✨ Ты попал прямо в личку к сильнейшему магу. Ну что, с чего начнём — с миссии или со сладостей?"
            )
        ),
        SeedRoom(
            id = "dm_geto",
            title = "Сугуру Гето",
            isGroup = false,
            memberIds = listOf("geto"),
            description = "Личный чат · Особый ранг",
            accentHex = 0xFFA855F7,
            openingMessages = listOf(
                "geto" to "Приветствую. Рад видеть в StarGram кого-то нового. Как проходит твой день в Токио?"
            )
        ),
        SeedRoom(
            id = "dm_shoko",
            title = "Шоко Иэйри",
            isGroup = false,
            memberIds = listOf("shoko"),
            description = "Личный чат · Врач техникума",
            accentHex = 0xFF34D399,
            openingMessages = listOf(
                "shoko" to "Привет. Надеюсь, ты пишешь мне просто поболтать, а не потому что снова словил проклятие? ☕"
            )
        ),
        SeedRoom(
            id = "dm_nanami",
            title = "Кенто Нанами",
            isGroup = false,
            memberIds = listOf("nanami"),
            description = "Личный чат · Маг 1-го ранга",
            accentHex = 0xFFF59E0B,
            openingMessages = listOf(
                "nanami" to "Добрый день. Если это срочный вопрос по службе, прошу изложить его кратко и до 18:00."
            )
        ),
        SeedRoom(
            id = "dm_nobara",
            title = "Нобара Кугисаки",
            isGroup = false,
            memberIds = listOf("nobara"),
            description = "Личный чат · 1-й курс Токио",
            accentHex = 0xFFF43F5E,
            openingMessages = listOf(
                "nobara" to "Хэй! Наконец-то в StarGram появился кто-то с хорошим вкусом 🌹 Ну рассказывай, какие планы на сегодня?"
            )
        ),
        SeedRoom(
            id = "dm_megumi",
            title = "Мегуми Фушигуро",
            isGroup = false,
            memberIds = listOf("megumi"),
            description = "Личный чат · 1-й курс Токио",
            accentHex = 0xFF6366F1,
            openingMessages = listOf(
                "megumi" to "Привет. Если Годжо-сенсей снова скинул на тебя какое-то странное поручение — просто скажи."
            )
        ),
        SeedRoom(
            id = "dm_yuji",
            title = "Юджи Итадори",
            isGroup = false,
            memberIds = listOf("yuji"),
            description = "Личный чат · 1-й курс Токио",
            accentHex = 0xFFFB7185,
            openingMessages = listOf(
                "yuji" to "Йо!! Рад знакомству! 🔥 Если захочешь сходить за раменом или обсудить классный фильм — пиши в любое время!"
            )
        )
    )
}
