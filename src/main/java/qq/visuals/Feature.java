package qq.visuals;

public enum Feature {
    WATERMARK("Водяной знак", true), LIST("Список функций", true), FPS("FPS", true), PING("Пинг", true),
    COORDS("Координаты", true), DIRECTION("Направление", true), SPEED("Скорость", true), CLOCK("Часы", false),
    CPS("CPS", true), KEYS("Клавиши", true), ARMOR("Броня", true), EFFECTS("Эффекты", true),
    TARGET_HUD("Target HUD", true), TOTEMS("Счётчик тотемов", true),
    CROSSHAIR("Свой прицел", false, new Setting("Длина", 4, 1, 12, 1), new Setting("Зазор", 2, 0, 8, 1)),
    JUMP_CIRCLES("Круги прыжка", true, new Setting("Радиус", 1.6f, 0.6f, 4, 0.2f)),
    TRAILS("Следы", true, new Setting("Размер", 1, 0.4f, 3, 0.2f)),
    CHINA_HAT("China Hat", true, new Setting("Ширина", 0.8f, 0.4f, 1.6f, 0.1f), new Setting("Высота", 0.3f, 0, 1, 0.1f)),
    NIMBUS("Нимб", false, new Setting("Радиус", 0.4f, 0.2f, 1, 0.05f), new Setting("Высота", 0.4f, 0.1f, 1, 0.05f)),
    TARGET_ESP("Target ESP", true, new Setting("Скорость", 1, 0.25f, 3, 0.25f)),
    HIT_PARTICLES("Частицы удара", true, new Setting("Количество", 20, 5, 80, 5)),
    HIT_SOUND("Звук удара", true, new Setting("Звук", "Опыт", "Стрела", "Пинг", "Колокол", "Аметист"),
            new Setting("Громкость", 0.6f, 0.1f, 1, 0.1f), new Setting("Тон", 1.4f, 0.5f, 2, 0.1f)),
    WORLD_PARTICLES("Частицы мира", false, new Setting("Вид", "Искры", "Снег", "Души", "Сакура", "Светлячки"),
            new Setting("Количество", 3, 1, 20, 1), new Setting("Радиус", 12, 4, 32, 2)),
    FULLBRIGHT("Fullbright", false), ZOOM("Зум (держать C)", true, new Setting("Кратность", 4, 1.5f, 10, 0.5f)),
    TIME("Своё время", false, new Setting("Время", "Закат", "Ночь", "День", "Рассвет")),
    NO_FIRE("Убрать огонь", false), NO_HURTCAM("Без тряски", false);

    public final String title;
    public final Setting[] settings;
    public boolean on;
    public int dx, dy;                  // сдвиг на экране
    public int bx, by, bw, bh;          // где нарисовано

    Feature(String title, boolean on, Setting... settings) { this.title = title; this.on = on; this.settings = settings; }

    public float get(int i) { return settings[i].value; }
}
