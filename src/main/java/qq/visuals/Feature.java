package qq.visuals;

public enum Feature {
    WATERMARK("Водяной знак", true), LIST("Список функций", true), FPS("FPS", true), PING("Пинг", true),
    COORDS("Координаты", true), DIRECTION("Направление", true), SPEED("Скорость", true), CLOCK("Часы", false),
    CPS("CPS", true), KEYS("Клавиши", true), ARMOR("Броня", true), EFFECTS("Эффекты", true),
    TARGET_HUD("Target HUD", true), TOTEMS("Счётчик тотемов", true), CROSSHAIR("Свой прицел", false),
    JUMP_CIRCLES("Круги прыжка", true), TRAILS("Следы", true), CHINA_HAT("China Hat", true),
    NIMBUS("Нимб", false), TARGET_ESP("Target ESP", true), HIT_PARTICLES("Частицы удара", true),
    HIT_SOUND("Звук удара", true), WORLD_PARTICLES("Частицы мира", false), FULLBRIGHT("Fullbright", false),
    ZOOM("Зум (держать C)", true), TIME("Свой закат", false), NO_FIRE("Убрать огонь", false),
    NO_HURTCAM("Без тряски", false);

    public final String title;
    public boolean on;
    Feature(String title, boolean on) { this.title = title; this.on = on; }
}
