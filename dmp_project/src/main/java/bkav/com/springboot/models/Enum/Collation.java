package bkav.com.springboot.models.Enum;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum Collation {

    armscii8_bin(CharacterSet.armscii8, false),
    armscii8_general_ci(CharacterSet.armscii8, true),

    ascii_bin(CharacterSet.ascii, false),
    ascii_general_ci(CharacterSet.ascii, true),

    big5_bin(CharacterSet.big5, false),
    big5_chinese_ci(CharacterSet.big5, true),

    binary(CharacterSet.binary, true),

    cp1250_bin(CharacterSet.cp1250, false),
    cp1250_croatian_ci(CharacterSet.cp1250, false),
    cp1250_czech_cs(CharacterSet.cp1250, false),
    cp1250_general_ci(CharacterSet.cp1250, true),
    cp1250_polish_ci(CharacterSet.cp1250, false),

    cp1251_bin(CharacterSet.cp1251, false),
    cp1251_bulgarian_ci(CharacterSet.cp1251, false),
    cp1251_general_ci(CharacterSet.cp1251, true),
    cp1251_general_cs(CharacterSet.cp1251, false),
    cp1251_ukrainian_ci(CharacterSet.cp1251, false),

    cp1256_bin(CharacterSet.cp1256, false),
    cp1256_general_ci(CharacterSet.cp1256, true),

    cp1257_bin(CharacterSet.cp1257, false),
    cp1257_general_ci(CharacterSet.cp1257, true),
    cp1257_lithuanian_ci(CharacterSet.cp1257, false),

    cp850_bin(CharacterSet.cp850, false),
    cp850_general_ci(CharacterSet.cp850, true),

    cp852_bin(CharacterSet.cp852, false),
    cp852_general_ci(CharacterSet.cp852, true),

    cp866_bin(CharacterSet.cp866, false),
    cp866_general_ci(CharacterSet.cp866, true),

    cp932_bin(CharacterSet.cp932, false),
    cp932_japanese_ci(CharacterSet.cp932, true),

    dec8_bin(CharacterSet.dec8, false),
    dec8_swedish_ci(CharacterSet.dec8, true),

    eucjpms_bin(CharacterSet.eucjpms, false),
    eucjpms_japanese_ci(CharacterSet.eucjpms, true),

    euckr_bin(CharacterSet.euckr, false),
    euckr_korean_ci(CharacterSet.euckr, true),

    gb18030_bin(CharacterSet.gb18030, false),
    gb18030_chinese_ci(CharacterSet.gb18030, true),
    gb18030_unicode_520_ci(CharacterSet.gb18030, false),

    gb2312_bin(CharacterSet.gb2312, false),
    gb2312_chinese_ci(CharacterSet.gb2312, true),

    gbk_bin(CharacterSet.gbk, false),
    gbk_chinese_ci(CharacterSet.gbk, true),

    geostd8_bin(CharacterSet.geostd8, false),
    geostd8_general_ci(CharacterSet.geostd8, true),

    greek_bin(CharacterSet.greek, false),
    greek_general_ci(CharacterSet.greek, true),

    hebrew_bin(CharacterSet.hebrew, false),
    hebrew_general_ci(CharacterSet.hebrew, true),

    hp8_bin(CharacterSet.hp8, false),
    hp8_english_ci(CharacterSet.hp8, true),

    keybcs2_bin(CharacterSet.keybcs2, false),
    keybcs2_general_ci(CharacterSet.keybcs2, true),

    koi8r_bin(CharacterSet.koi8r, false),
    koi8r_general_ci(CharacterSet.koi8r, true),

    koi8u_bin(CharacterSet.koi8u, false),
    koi8u_general_ci(CharacterSet.koi8u, true),

    latin1_bin(CharacterSet.latin1, false),
    latin1_danish_ci(CharacterSet.latin1, false),
    latin1_general_ci(CharacterSet.latin1, false),
    latin1_general_cs(CharacterSet.latin1, false),
    latin1_german1_ci(CharacterSet.latin1, false),
    latin1_german2_ci(CharacterSet.latin1, false),
    latin1_spanish_ci(CharacterSet.latin1, false),
    latin1_swedish_ci(CharacterSet.latin1, true),

    macce_bin(CharacterSet.macce, false),
    macce_general_ci(CharacterSet.macce, true),

    macroman_bin(CharacterSet.macroman, false),
    macroman_general_ci(CharacterSet.macroman, true),

    sjis_bin(CharacterSet.sjis, false),
    sjis_japanese_ci(CharacterSet.sjis, true),

    swe7_bin(CharacterSet.swe7, false),
    swe7_swedish_ci(CharacterSet.swe7, true),

    tis620_bin(CharacterSet.tis620, false),
    tis620_thai_ci(CharacterSet.tis620, true),

    ucs2_bin(CharacterSet.ucs2, false),
    ucs2_croatian_ci(CharacterSet.ucs2, false),
    ucs2_czech_ci(CharacterSet.ucs2, false),
    ucs2_danish_ci(CharacterSet.ucs2, false),
    ucs2_esperanto_ci(CharacterSet.ucs2, false),
    ucs2_estonian_ci(CharacterSet.ucs2, false),
    ucs2_general_ci(CharacterSet.ucs2, true),
    ucs2_general_mysql500_ci(CharacterSet.ucs2, false),
    ucs2_german2_ci(CharacterSet.ucs2, false),
    ucs2_hungarian_ci(CharacterSet.ucs2, false),
    ucs2_icelandic_ci(CharacterSet.ucs2, false),
    ucs2_latvian_ci(CharacterSet.ucs2, false),
    ucs2_lithuanian_ci(CharacterSet.ucs2, false),
    ucs2_persian_ci(CharacterSet.ucs2, false),
    ucs2_polish_ci(CharacterSet.ucs2, false),
    ucs2_romanian_ci(CharacterSet.ucs2, false),
    ucs2_roman_ci(CharacterSet.ucs2, false),
    ucs2_sinhala_ci(CharacterSet.ucs2, false),
    ucs2_slovak_ci(CharacterSet.ucs2, false),
    ucs2_slovenian_ci(CharacterSet.ucs2, false),
    ucs2_spanish2_ci(CharacterSet.ucs2, false),
    ucs2_spanish_ci(CharacterSet.ucs2, false),
    ucs2_swedish_ci(CharacterSet.ucs2, false),
    ucs2_turkish_ci(CharacterSet.ucs2, false),
    ucs2_unicode_520_ci(CharacterSet.ucs2, false),
    ucs2_unicode_ci(CharacterSet.ucs2, false),
    ucs2_vietnamese_ci(CharacterSet.ucs2, false),


    ujis_bin(CharacterSet.ujis, false),
    ujis_japanese_ci(CharacterSet.ujis, true),

    utf16_bin(CharacterSet.utf16, false),
    utf16_croatian_ci(CharacterSet.utf16, false),
    utf16_czech_ci(CharacterSet.utf16, false),
    utf16_danish_ci(CharacterSet.utf16, false),
    utf16_esperanto_ci(CharacterSet.utf16, false),
    utf16_estonian_ci(CharacterSet.utf16, false),
    utf16_general_ci(CharacterSet.utf16, true),
    utf16_german2_ci(CharacterSet.utf16, false),
    utf16_hungarian_ci(CharacterSet.utf16, false),
    utf16_icelandic_ci(CharacterSet.utf16, false),
    utf16_latvian_ci(CharacterSet.utf16, false),
    utf16_lithuanian_ci(CharacterSet.utf16, false),
    utf16_persian_ci(CharacterSet.utf16, false),
    utf16_polish_ci(CharacterSet.utf16, false),
    utf16_romanian_ci(CharacterSet.utf16, false),
    utf16_roman_ci(CharacterSet.utf16, false),
    utf16_sinhala_ci(CharacterSet.utf16, false),
    utf16_slovak_ci(CharacterSet.utf16, false),
    utf16_slovenian_ci(CharacterSet.utf16, false),
    utf16_spanish2_ci(CharacterSet.utf16, false),
    utf16_spanish_ci(CharacterSet.utf16, false),
    utf16_swedish_ci(CharacterSet.utf16, false),
    utf16_turkish_ci(CharacterSet.utf16, false),
    utf16_unicode_520_ci(CharacterSet.utf16, false),
    utf16_unicode_ci(CharacterSet.utf16, false),
    utf16_vietnamese_ci(CharacterSet.utf16, false),
    utf16le_bin(CharacterSet.utf16le, false),
    utf16le_general_ci(CharacterSet.utf16le, true),

    utf32_bin(CharacterSet.utf32, false),
    utf32_croatian_ci(CharacterSet.utf32, false),
    utf32_czech_ci(CharacterSet.utf32, false),
    utf32_danish_ci(CharacterSet.utf32, false),
    utf32_esperanto_ci(CharacterSet.utf32, false),
    utf32_estonian_ci(CharacterSet.utf32, false),
    utf32_general_ci(CharacterSet.utf32, true),
    utf32_german2_ci(CharacterSet.utf32, false),
    utf32_hungarian_ci(CharacterSet.utf32, false),
    utf32_icelandic_ci(CharacterSet.utf32, false),
    utf32_latvian_ci(CharacterSet.utf32, false),
    utf32_lithuanian_ci(CharacterSet.utf32, false),
    utf32_persian_ci(CharacterSet.utf32, false),
    utf32_polish_ci(CharacterSet.utf32, false),
    utf32_romanian_ci(CharacterSet.utf32, false),
    utf32_roman_ci(CharacterSet.utf32, false),
    utf32_sinhala_ci(CharacterSet.utf32, false),
    utf32_slovak_ci(CharacterSet.utf32, false),
    utf32_slovenian_ci(CharacterSet.utf32, false),
    utf32_spanish2_ci(CharacterSet.utf32, false),
    utf32_spanish_ci(CharacterSet.utf32, false),
    utf32_swedish_ci(CharacterSet.utf32, false),
    utf32_turkish_ci(CharacterSet.utf32, false),
    utf32_unicode_520_ci(CharacterSet.utf32, false),
    utf32_unicode_ci(CharacterSet.utf32, false),
    utf32_vietnamese_ci(CharacterSet.utf32, false),

    utf8mb3_bin(CharacterSet.utf8mb3, false),
    utf8mb3_croatian_ci(CharacterSet.utf8mb3, false),
    utf8mb3_czech_ci(CharacterSet.utf8mb3, false),
    utf8mb3_danish_ci(CharacterSet.utf8mb3, false),
    utf8mb3_esperanto_ci(CharacterSet.utf8mb3, false),
    utf8mb3_estonian_ci(CharacterSet.utf8mb3, false),
    utf8mb3_general_ci(CharacterSet.utf8mb3, true),
    utf8mb3_general_mysql500_ci(CharacterSet.utf8mb3, false),
    utf8mb3_german2_ci(CharacterSet.utf8mb3, false),
    utf8mb3_hungarian_ci(CharacterSet.utf8mb3, false),
    utf8mb3_icelandic_ci(CharacterSet.utf8mb3, false),
    utf8mb3_latvian_ci(CharacterSet.utf8mb3, false),
    utf8mb3_lithuanian_ci(CharacterSet.utf8mb3, false),
    utf8mb3_persian_ci(CharacterSet.utf8mb3, false),
    utf8mb3_polish_ci(CharacterSet.utf8mb3, false),
    utf8mb3_romanian_ci(CharacterSet.utf8mb3, false),
    utf8mb3_roman_ci(CharacterSet.utf8mb3, false),
    utf8mb3_sinhala_ci(CharacterSet.utf8mb3, false),
    utf8mb3_slovak_ci(CharacterSet.utf8mb3, false),
    utf8mb3_slovenian_ci(CharacterSet.utf8mb3, false),
    utf8mb3_spanish2_ci(CharacterSet.utf8mb3, false),
    utf8mb3_spanish_ci(CharacterSet.utf8mb3, false),
    utf8mb3_swedish_ci(CharacterSet.utf8mb3, false),
    utf8mb3_tolower_ci(CharacterSet.utf8mb3, false),
    utf8mb3_turkish_ci(CharacterSet.utf8mb3, false),
    utf8mb3_unicode_520_ci(CharacterSet.utf8mb3, false),
    utf8mb3_unicode_ci(CharacterSet.utf8mb3, false),
    utf8mb3_vietnamese_ci(CharacterSet.utf8mb3, false),

    utf8mb4_0900_ai_ci(CharacterSet.utf8mb4, true),
    utf8mb4_0900_as_ci(CharacterSet.utf8mb4, false),
    utf8mb4_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_0900_bin(CharacterSet.utf8mb4, false),
    utf8mb4_bg_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_bg_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_bin(CharacterSet.utf8mb4, false),
    utf8mb4_bs_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_bs_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_croatian_ci(CharacterSet.utf8mb4, false),
    utf8mb4_cs_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_cs_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_czech_ci(CharacterSet.utf8mb4, false),
    utf8mb4_danish_ci(CharacterSet.utf8mb4, false),
    utf8mb4_da_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_da_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_de_pb_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_de_pb_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_eo_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_eo_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_es_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_es_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_es_trad_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_es_trad_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_et_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_et_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_general_ci(CharacterSet.utf8mb4, false),
    utf8mb4_german2_ci(CharacterSet.utf8mb4, false),
    utf8mb4_gl_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_gl_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_hr_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_hr_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_hungarian_ci(CharacterSet.utf8mb4, false),
    utf8mb4_hu_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_hu_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_icelandic_ci(CharacterSet.utf8mb4, false),
    utf8mb4_is_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_is_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_ja_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_ja_0900_as_cs_ks(CharacterSet.utf8mb4, false),
    utf8mb4_latvian_ci(CharacterSet.utf8mb4, false),
    utf8mb4_la_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_la_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_lithuanian_ci(CharacterSet.utf8mb4, false),
    utf8mb4_lt_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_lt_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_lv_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_lv_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_mn_cyrl_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_mn_cyrl_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_nb_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_nb_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_nn_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_nn_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_persian_ci(CharacterSet.utf8mb4, false),
    utf8mb4_pl_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_pl_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_polish_ci(CharacterSet.utf8mb4, false),
    utf8mb4_romanian_ci(CharacterSet.utf8mb4, false),
    utf8mb4_roman_ci(CharacterSet.utf8mb4, false),
    utf8mb4_ro_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_ro_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_ru_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_ru_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_sinhala_ci(CharacterSet.utf8mb4, false),
    utf8mb4_sk_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_sk_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_slovak_ci(CharacterSet.utf8mb4, false),
    utf8mb4_slovenian_ci(CharacterSet.utf8mb4, false),
    utf8mb4_sl_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_sl_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_spanish2_ci(CharacterSet.utf8mb4, false),
    utf8mb4_spanish_ci(CharacterSet.utf8mb4, false),
    utf8mb4_sr_latn_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_sr_latn_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_sv_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_sv_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_swedish_ci(CharacterSet.utf8mb4, false),
    utf8mb4_tr_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_tr_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_turkish_ci(CharacterSet.utf8mb4, false),
    utf8mb4_unicode_520_ci(CharacterSet.utf8mb4, false),
    utf8mb4_unicode_ci(CharacterSet.utf8mb4, false),
    utf8mb4_vietnamese_ci(CharacterSet.utf8mb4, false),
    utf8mb4_vi_0900_ai_ci(CharacterSet.utf8mb4, false),
    utf8mb4_vi_0900_as_cs(CharacterSet.utf8mb4, false),
    utf8mb4_zh_0900_as_cs(CharacterSet.utf8mb4, false);

    @Getter
    private final CharacterSet characterSet;
    private final boolean isDefault;

    Collation(CharacterSet characterSet, boolean isDefault) {
        this.characterSet = characterSet;
        this.isDefault = isDefault;
    }

    @Override
    public String toString() {
        return name().toLowerCase();
    }

    public static Collation fromString(String name) {
        try {
            return Collation.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("No collation found with name: " + name, e);
        }
    }

    public boolean isDefault() {
        return isDefault;
    }

    public static List<Collation> getByCharacterSet(CharacterSet characterSet) {
        return Arrays.stream(values())
                .filter(c -> c.characterSet == characterSet)
                .collect(Collectors.toList());
    }
}

