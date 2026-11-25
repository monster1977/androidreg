package com.example.dashcam.effects;

/**
 * Профиль ночного режима — насколько агрессивно цифровое осветление вытягивает тёмный кадр.
 *
 * <p>Шкала — 11 положений 0…10: {@link #OFF} (0) — усиление выключено, кадр не осветляется;
 * {@link #MAX} (10) — максимальное усиление. Ступень {@link #DEFAULT} (4) в точности повторяет
 * поведение версий 1.44–1.49: включение при сглаженной яркости ниже 60, выключение выше 88,
 * цель 70 и максимальное усиление 3×. Чем выше ступень, тем раньше включается осветление
 * и тем сильнее вытягивает кадр (и тем больше шума).</p>
 *
 * <p>Ступени, оставшиеся от семиступенчатой шкалы 1.49, сохранены в точности: 1 — «Минимальный»
 * (×1,4), 2 — «Мягкий» (×2), 3 — «Умеренный» (×2,5), 4 — «Средний» (×3), 7 — «Сильный» (×4,5),
 * 9 — «Очень сильный» (×5,2), 10 — «Максимальный» (×6). Промежуточные 0, 5, 6 и 8 добавлены
 * между ними, поэтому миграция сохранённой ступени не меняет привычную картинку.</p>
 *
 * <p>Класс без зависимостей от Android — профили проверяются юнит-тестами.</p>
 */
public final class NightMode {

    /** Усиление выключено: кадр идёт без цифрового осветления. */
    public static final int OFF = 0;
    /** Ступень по умолчанию — совпадает с автояркостью 1.44–1.49 (3×). */
    public static final int DEFAULT = 4;
    /** Максимальное усиление шкалы. */
    public static final int MAX = 10;

    /** Сколько ступеней предлагается в настройках (0…10 включительно). */
    public static final int COUNT = MAX + 1;

    /**
     * Все профили, индекс = ступень. Порядок — от выключенного усиления к максимальному;
     * тест проверяет, что пороги и усиление строго растут, а ступень {@link #DEFAULT}
     * не меняется относительно версий 1.44–1.49.
     */
    private static final NightMode[] PROFILES = {
            new NightMode(OFF, 36f, 26f, 46f, 1.0f, 0.10f, 0.20f),
            new NightMode(1, 40f, 30f, 50f, 1.4f, 0.10f, 0.20f),
            new NightMode(2, 55f, 45f, 68f, 2.0f, 0.15f, 0.30f),
            new NightMode(3, 62f, 52f, 78f, 2.5f, 0.20f, 0.40f),
            new NightMode(DEFAULT, 70f, 60f, 88f, 3.0f, 0.25f, 0.50f),
            new NightMode(5, 77f, 66f, 96f, 3.5f, 0.27f, 0.55f),
            new NightMode(6, 82f, 69f, 101f, 4.0f, 0.29f, 0.58f),
            new NightMode(7, 85f, 72f, 105f, 4.5f, 0.30f, 0.60f),
            new NightMode(8, 89f, 76f, 110f, 5.0f, 0.31f, 0.63f),
            new NightMode(9, 92f, 80f, 115f, 5.2f, 0.32f, 0.65f),
            new NightMode(MAX, 100f, 88f, 125f, 6.0f, 0.35f, 0.70f),
    };

    /** Ступень (0…{@link #MAX}). */
    public final int level;
    /** Средняя яркость кадра (0…255), к которой стремимся при осветлении. */
    public final float targetY;
    /** Включение осветления: сглаженная яркость ниже этого порога. */
    public final float onY;
    /** Выключение осветления: сглаженная яркость выше этого порога (гистерезис). */
    public final float offY;
    /** Максимальное цифровое усиление: выше — слишком много шума. */
    public final float maxGain;
    /** Шаг усиления вверх за одну оценку. */
    public final float stepUp;
    /** Шаг усиления вниз за одну оценку: быстрее, чтобы не пересветить. */
    public final float stepDown;

    private NightMode(int level, float targetY, float onY, float offY, float maxGain,
            float stepUp, float stepDown) {
        this.level = level;
        this.targetY = targetY;
        this.onY = onY;
        this.offY = offY;
        this.maxGain = maxGain;
        this.stepUp = stepUp;
        this.stepDown = stepDown;
    }

    /** Профиль для ступени; значения вне диапазона прижимаются к ближайшему. */
    public static NightMode of(int level) {
        return PROFILES[clamp(level)];
    }

    /** Прижимает ступень к допустимому диапазону 0…{@link #MAX}. */
    public static int clamp(int level) {
        return Math.max(OFF, Math.min(MAX, level));
    }
}
