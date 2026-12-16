package com.example.dashcam;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.dashcam.effects.NightMode;

/**
 * Настройки приложения-видеорегистратора, хранятся в SharedPreferences.
 */
public final class Prefs {

    private static final String FILE = "dashcam_settings";

    /** Типовой адрес MJPEG-потока у недорогих WiFi-камер; правится в настройках. */
    public static final String DEFAULT_REAR_CAMERA_URL = "http://192.168.4.1/video";

    public static final String KEY_QUALITY = "quality";            // HD | FHD | UHD
    public static final String KEY_SEGMENT_MIN = "segment_min";    // 0 = без разбиения
    public static final String KEY_MAX_STORAGE_GB = "max_storage_gb";
    public static final String KEY_AUDIO = "audio";
    public static final String KEY_AUTO_START = "auto_start";
    public static final String KEY_LENS = "lens";                  // BACK | FRONT
    public static final String KEY_RING_MINUTES = "ring_minutes";  // 0 = без ограничения по времени
    public static final String KEY_TIMESTAMP = "timestamp";        // дата/время на видео
    public static final String KEY_GPS = "gps";                    // координаты на видео
    public static final String KEY_AUTO_BRIGHT = "auto_bright";    // автояркость в сумерках
    public static final String KEY_NIGHT_LEVEL = "night_level";    // 0…10, агрессивность автояркости
    /** Ступени ночного режима 1.49 пересчитаны из четырёх в семь; ставим один раз. */
    public static final String KEY_NIGHT_LEVEL_V2 = "night_level_v2";
    /** Ступени ночного режима 1.50 пересчитаны из семи в одиннадцать (0…10); ставим один раз. */
    public static final String KEY_NIGHT_LEVEL_V3 = "night_level_v3";
    public static final String KEY_AUTO_START_CHARGE = "auto_start_charge";
    /** Открывать приложение при разблокировке телефона. */
    public static final String KEY_AUTO_OPEN_ON_UNLOCK = "auto_open_on_unlock";
    public static final String KEY_LANDSCAPE_REVERSED = "landscape_reversed";
    public static final String KEY_CAMERA_MODE = "camera_mode";     // BACK | FRONT
    public static final String KEY_REAR_CAMERA_URL = "rear_camera_url";
    public static final String KEY_REAR_SSID = "rear_ssid";
    public static final String KEY_REAR_PASSWORD = "rear_password";
    public static final String KEY_REAR_AUTO_CONNECT = "rear_auto_connect";
    public static final String KEY_REAR_AUTO_OPEN = "rear_auto_open";
    public static final String KEY_RECORD_TO_SD = "record_to_sd";
    /** Компонент приложения, которое открывает жест «открытая ладонь» (пусто — выключено). */
    public static final String KEY_PALM_APP = "palm_app";
    public static final String KEY_TWO_GIS_KEY = "two_gis_key";
    /** Останавливать запись и блокировать экран, когда координаты не меняются. */
    public static final String KEY_STATIONARY_STOP = "stationary_stop";
    public static final String KEY_STATIONARY_MIN = "stationary_min";
    /** Г-сенсор: включать ли датчик удара (v1.45). */
    public static final String KEY_GSENSOR = "gsensor";
    /** Порог срабатывания Г-сенсора в g. */
    public static final String KEY_GSENSOR_THRESHOLD_G = "gsensor_threshold_g";
    /** Служебное: когда был последний зафиксированный удар и сколько их было. */
    public static final String KEY_IMPACT_AT = "impact_at";
    public static final String KEY_IMPACT_COUNT = "impact_count";
    /** Служебный флаг: кэш тайлов карты очищен после исправления User-Agent (1.51.2). */
    public static final String KEY_MAP_CACHE_PURGED = "map_cache_purged";

    /**
     * Служебный флаг (не настройка): пользователь хочет, чтобы запись шла. Нужен, чтобы
     * после убийства процесса системой sticky-сервис мог восстановить запись, а после
     * осознанной остановки — не поднимался снова.
     */
    public static final String KEY_RECORDING_DESIRED = "recording_desired";

    private Prefs() {
    }

    public static SharedPreferences get(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static String quality(Context context) {
        return get(context).getString(KEY_QUALITY, "FHD");
    }

    public static void setQuality(Context context, String value) {
        get(context).edit().putString(KEY_QUALITY, value).apply();
    }

    public static int segmentMinutes(Context context) {
        return get(context).getInt(KEY_SEGMENT_MIN, 3);
    }

    public static void setSegmentMinutes(Context context, int minutes) {
        get(context).edit().putInt(KEY_SEGMENT_MIN, minutes).apply();
    }

    public static int maxStorageGb(Context context) {
        return get(context).getInt(KEY_MAX_STORAGE_GB, 2);
    }

    public static void setMaxStorageGb(Context context, int gb) {
        get(context).edit().putInt(KEY_MAX_STORAGE_GB, gb).apply();
    }

    public static boolean audio(Context context) {
        return get(context).getBoolean(KEY_AUDIO, true);
    }

    public static void setAudio(Context context, boolean value) {
        get(context).edit().putBoolean(KEY_AUDIO, value).apply();
    }

    public static boolean autoStart(Context context) {
        return get(context).getBoolean(KEY_AUTO_START, false);
    }

    public static void setAutoStart(Context context, boolean value) {
        get(context).edit().putBoolean(KEY_AUTO_START, value).apply();
    }

    public static String lens(Context context) {
        return get(context).getString(KEY_LENS, "BACK");
    }

    public static void setLens(Context context, String value) {
        get(context).edit().putString(KEY_LENS, value).apply();
    }

    /**
     * Отпечаток настроек, влияющих на привязку камеры: активность перезапускает
     * камеру, только если отпечаток изменился. GPS и автояркость входят в него,
     * потому что меняют состав оверлея/эффекта на кадре (нужен ли GL-эффект вообще).
     */
    public static String cameraSignature(Context context) {
        return quality(context) + "|" + cameraMode(context) + "|" + timestamp(context)
                + "|" + gps(context) + "|" + autoBright(context);
    }

    /** Какая камера используется: BACK — основная, FRONT — фронтальная. */
    public static String cameraMode(Context context) {
        String mode = get(context).getString(KEY_CAMERA_MODE, null);
        if (mode != null) {
            // SECONDARY/THERMAL остались от версий 1.8–1.9 с кнопкой доп. камеры.
            if ("SECONDARY".equals(mode) || "THERMAL".equals(mode)) {
                return "BACK";
            }
            return mode;
        }
        // Переносим прежнюю настройку «камера».
        return "FRONT".equals(lens(context)) ? "FRONT" : "BACK";
    }

    public static void setCameraMode(Context context, String mode) {
        get(context).edit().putString(KEY_CAMERA_MODE, mode).apply();
    }

    /** Сколько минут записей хранить по кругу; 0 — только лимит объёма. */
    public static int ringMinutes(Context context) {
        return get(context).getInt(KEY_RING_MINUTES, 60);
    }

    public static void setRingMinutes(Context context, int minutes) {
        get(context).edit().putInt(KEY_RING_MINUTES, minutes).apply();
    }

    /** Дата и время на видео (вжигается в кадр). */
    public static boolean timestamp(Context context) {
        return get(context).getBoolean(KEY_TIMESTAMP, true);
    }

    public static void setTimestamp(Context context, boolean value) {
        get(context).edit().putBoolean(KEY_TIMESTAMP, value).apply();
    }

    /** GPS-координаты и скорость на видео. */
    public static boolean gps(Context context) {
        return get(context).getBoolean(KEY_GPS, true);
    }

    public static void setGps(Context context, boolean value) {
        get(context).edit().putBoolean(KEY_GPS, value).apply();
    }

    /** Авто-повышение экспозиции в сумерках/ночь по датчику освещённости телефона. */
    public static boolean autoBright(Context context) {
        return get(context).getBoolean(KEY_AUTO_BRIGHT, true);
    }

    public static void setAutoBright(Context context, boolean value) {
        get(context).edit().putBoolean(KEY_AUTO_BRIGHT, value).apply();
    }

    /**
     * Ступень «ночного режима» (агрессивность автояркости) по шкале 0…10:
     * 0 — усиление выключено, 4 — поведение 1.44–1.49 (3×), 10 — максимальное усиление.
     * Значение вне диапазона прижимается.
     */
    public static int nightLevel(Context context) {
        SharedPreferences sp = get(context);
        if (!sp.getBoolean(KEY_NIGHT_LEVEL_V3, false)) {
            return migratedNightLevel(context);
        }
        return NightMode.clamp(sp.getInt(KEY_NIGHT_LEVEL, NightMode.DEFAULT));
    }

    public static void setNightLevel(Context context, int level) {
        get(context).edit().putInt(KEY_NIGHT_LEVEL, NightMode.clamp(level))
                .putBoolean(KEY_NIGHT_LEVEL_V2, true)
                .putBoolean(KEY_NIGHT_LEVEL_V3, true).apply();
    }

    /**
     * Пересчёт сохранённой ступени в одиннадцатиступенчатую шкалу 1.50 (0…10).
     *
     * <p>Учитываются две старые шкалы: 1.48 — четыре ступени (0 мягкий, 1 средний, 2 сильный,
     * 3 максимальный) и 1.49 — семь ступеней (0…6). Пересчёт идёт по смыслу профиля, чтобы
     * привычная картинка не сместилась молча: «Средний» обеих старых шкал становится ступенью
     * {@link NightMode#DEFAULT} (3×). Делается один раз: после пересчёта ставится
     * {@link #KEY_NIGHT_LEVEL_V3}.</p>
     */
    private static int migratedNightLevel(Context context) {
        SharedPreferences sp = get(context);
        int mapped;
        if (!sp.contains(KEY_NIGHT_LEVEL)) {
            mapped = NightMode.DEFAULT;   // настройки вообще не трогали
        } else {
            int stored = sp.getInt(KEY_NIGHT_LEVEL, NightMode.DEFAULT);
            if (!sp.getBoolean(KEY_NIGHT_LEVEL_V2, false)) {
                mapped = fromFourLevels(stored);   // шкала 1.48
            } else {
                mapped = fromSevenLevels(stored);  // шкала 1.49
            }
        }
        sp.edit().putInt(KEY_NIGHT_LEVEL, mapped)
                .putBoolean(KEY_NIGHT_LEVEL_V2, true)
                .putBoolean(KEY_NIGHT_LEVEL_V3, true).apply();
        return mapped;
    }

    /** 1.48 (0…3) → 1.50 (0…10) по совпадению профиля. */
    private static int fromFourLevels(int level) {
        switch (Math.max(0, Math.min(3, level))) {
            case 0:
                return 2;    // «Мягкий» 1.48 (2×)
            case 1:
                return 4;    // «Средний» 1.48 = поведение 1.44–1.48 (3×)
            case 2:
                return 7;    // «Сильный» 1.48 (4,5×)
            default:
                return 10;   // «Максимальный» 1.48 (6×)
        }
    }

    /** 1.49 (0…6) → 1.50 (0…10) по совпадению профиля. */
    private static int fromSevenLevels(int level) {
        switch (Math.max(0, Math.min(6, level))) {
            case 0:
                return 1;    // «Минимальный» (1,4×)
            case 1:
                return 2;    // «Мягкий» (2×)
            case 2:
                return 3;    // «Умеренный» (2,5×)
            case 3:
                return 4;    // «Средний» (3×)
            case 4:
                return 7;    // «Сильный» (4,5×)
            case 5:
                return 9;    // «Очень сильный» (5,2×)
            default:
                return 10;   // «Максимальный» (6×)
        }
    }

    /** Начинать запись автоматически при подключении зарядки. */
    public static boolean autoStartOnCharge(Context context) {
        return get(context).getBoolean(KEY_AUTO_START_CHARGE, true);
    }

    public static void setAutoStartOnCharge(Context context, boolean value) {
        get(context).edit().putBoolean(KEY_AUTO_START_CHARGE, value).apply();
    }

    /** Открывать регистратор сразу после разблокировки телефона. */
    public static boolean autoOpenOnUnlock(Context context) {
        return get(context).getBoolean(KEY_AUTO_OPEN_ON_UNLOCK, false);
    }

    public static void setAutoOpenOnUnlock(Context context, boolean value) {
        get(context).edit().putBoolean(KEY_AUTO_OPEN_ON_UNLOCK, value).apply();
    }

    /** true — обратный ландшафт: экран перевёрнут на 180°, камера и зарядка меняются местами. */
    public static boolean landscapeReversed(Context context) {
        return get(context).getBoolean(KEY_LANDSCAPE_REVERSED, false);
    }

    public static void setLandscapeReversed(Context context, boolean value) {
        get(context).edit().putBoolean(KEY_LANDSCAPE_REVERSED, value).apply();
    }

    /** Адрес потока WiFi-камеры заднего хода (http://… для MJPEG или rtsp://…). */
    public static String rearCameraUrl(Context context) {
        String url = get(context).getString(KEY_REAR_CAMERA_URL, null);
        return url != null ? url.trim() : DEFAULT_REAR_CAMERA_URL;
    }

    public static void setRearCameraUrl(Context context, String url) {
        get(context).edit().putString(KEY_REAR_CAMERA_URL, url != null ? url.trim() : "").apply();
    }

    /** Имя Wi-Fi сети камеры заднего хода. */
    public static String rearSsid(Context context) {
        String value = get(context).getString(KEY_REAR_SSID, null);
        return value != null ? value.trim() : "";
    }

    public static void setRearSsid(Context context, String ssid) {
        get(context).edit().putString(KEY_REAR_SSID, ssid != null ? ssid.trim() : "").apply();
    }

    /** Пароль Wi-Fi камеры: хранится зашифрованным (см. {@link SecureStore}). */
    public static String rearPassword(Context context) {
        String value = get(context).getString(KEY_REAR_PASSWORD, null);
        if (value == null) {
            return "";
        }
        // Старые версии хранили пароль открытым текстом — unprotect их вернёт как есть.
        return SecureStore.unprotect(value);
    }

    public static void setRearPassword(Context context, String password) {
        String value = password != null ? password : "";
        get(context).edit()
                .putString(KEY_REAR_PASSWORD, value.isEmpty() ? "" : SecureStore.protect(value))
                .apply();
    }

    /** Подключаться к сети камеры автоматически, когда она появляется. */
    public static boolean rearAutoConnect(Context context) {
        return get(context).getBoolean(KEY_REAR_AUTO_CONNECT, true);
    }

    public static void setRearAutoConnect(Context context, boolean value) {
        get(context).edit().putBoolean(KEY_REAR_AUTO_CONNECT, value).apply();
    }

    /** Открывать задний вид автоматически, когда телефон подключён к сети камеры. */
    public static boolean rearAutoOpen(Context context) {
        return get(context).getBoolean(KEY_REAR_AUTO_OPEN, true);
    }

    public static void setRearAutoOpen(Context context, boolean value) {
        get(context).edit().putBoolean(KEY_REAR_AUTO_OPEN, value).apply();
    }

    /** Писать записи на SD-карту вместо внутренней памяти. */
    public static boolean recordToSdCard(Context context) {
        return get(context).getBoolean(KEY_RECORD_TO_SD, false);
    }

    public static void setRecordToSdCard(Context context, boolean value) {
        get(context).edit().putBoolean(KEY_RECORD_TO_SD, value).apply();
    }

    /** Компонент приложения для жеста «ладонь» в виде «пакет/активность»; пусто — не выбрано. */
    public static String palmApp(Context context) {
        String value = get(context).getString(KEY_PALM_APP, null);
        return value != null ? value.trim() : "";
    }

    public static void setPalmApp(Context context, String component) {
        get(context).edit().putString(KEY_PALM_APP, component != null ? component.trim() : "").apply();
    }

    /**
     * Ключ 2GIS Geocoder API. Пусто — геокодирование не работает, приложение подсказывает,
     * что ключ надо задать в настройках. Значение по умолчанию — {@link TwoGisGeocoder#DEFAULT_KEY}.
     */
    public static String twoGisKey(Context context) {
        String value = get(context).getString(KEY_TWO_GIS_KEY, TwoGisGeocoder.DEFAULT_KEY);
        return value != null ? value.trim() : "";
    }

    public static void setTwoGisKey(Context context, String key) {
        get(context).edit().putString(KEY_TWO_GIS_KEY, key != null ? key.trim() : "").apply();
    }

    /**
     * Останавливать запись, когда координаты не меняются, и блокировать экран.
     * По умолчанию включено — так просил пользователь; выключается в настройках.
     */
    public static boolean stationaryStop(Context context) {
        return get(context).getBoolean(KEY_STATIONARY_STOP, true);
    }

    public static void setStationaryStop(Context context, boolean value) {
        get(context).edit().putBoolean(KEY_STATIONARY_STOP, value).apply();
    }

    /** Сколько минут без движения считать стоянкой. */
    public static int stationaryMinutes(Context context) {
        return get(context).getInt(KEY_STATIONARY_MIN, 5);
    }

    public static void setStationaryMinutes(Context context, int minutes) {
        get(context).edit().putInt(KEY_STATIONARY_MIN, minutes).apply();
    }

    /**
     * Г-сенсор: датчик ускорения следит за ударом и защищает затронутые записи от
     * кольцевой перезаписи (v1.45). По умолчанию включён.
     */
    public static boolean gsensorEnabled(Context context) {
        return get(context).getBoolean(KEY_GSENSOR, true);
    }

    public static void setGsensorEnabled(Context context, boolean value) {
        get(context).edit().putBoolean(KEY_GSENSOR, value).apply();
    }

    /** Порог Г-сенсора в g: сколько лишнего ускорения считать ударом. */
    public static float gsensorThresholdG(Context context) {
        return get(context).getFloat(KEY_GSENSOR_THRESHOLD_G, 2.5f);
    }

    public static void setGsensorThresholdG(Context context, float value) {
        get(context).edit().putFloat(KEY_GSENSOR_THRESHOLD_G, value).apply();
    }

    /** Время последнего удара ({@code System.currentTimeMillis()}); 0 — ударов не было. */
    public static long lastImpactAt(Context context) {
        return get(context).getLong(KEY_IMPACT_AT, 0L);
    }

    public static int impactCount(Context context) {
        return get(context).getInt(KEY_IMPACT_COUNT, 0);
    }

    public static void recordImpact(Context context, long timestampMs) {
        get(context).edit()
                .putLong(KEY_IMPACT_AT, timestampMs)
                .putInt(KEY_IMPACT_COUNT, impactCount(context) + 1)
                .apply();
    }

    /** true — запись должна продолжаться (в т.ч. после перезапуска сервиса системой). */
    public static boolean recordingDesired(Context context) {
        return get(context).getBoolean(KEY_RECORDING_DESIRED, false);
    }

    public static void setRecordingDesired(Context context, boolean value) {
        // commit(), а не apply(): флаг должен пережить внезапное убийство процесса.
        get(context).edit().putBoolean(KEY_RECORDING_DESIRED, value).commit();
    }

    /** true — тайлы-заглушки «403» из 1.51.0–1.51.1 уже вычищены из кэша osmdroid. */
    public static boolean mapCachePurged(Context context) {
        return get(context).getBoolean(KEY_MAP_CACHE_PURGED, false);
    }

    public static void setMapCachePurged(Context context) {
        get(context).edit().putBoolean(KEY_MAP_CACHE_PURGED, true).apply();
    }
}



