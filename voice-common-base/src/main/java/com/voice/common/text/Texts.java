package com.voice.common.text;

/**
 * 文本整理。
 *
 * @author scx
 */
public final class Texts {
    private Texts() {
    }

    /**
     * 去掉首尾空白，并删掉中间的换行。整理后没有内容时返回空。
     */
    public static String clean(String value) {
        // 空白当没填，调用方用 null 决定写不写。
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.strip().replace("\r", "").replace("\n", "");
        // 去掉换行后可能只剩空，仍当没填。
        return text.isEmpty() ? null : text;
    }

    /**
     * 空白当成没填。有内容时去掉首尾空格。
     *
     * @param value 原文
     * @return 去掉首尾空格。空白时为空
     */
    public static String blankToNull(String value) {
        // 查询条件和可选字段里的空白不能当成真实值。
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.strip();
    }

    /**
     * LIKE 条件。去掉 % 和 _，避免用户输入扩成全表匹配。
     *
     * @param value 查询词
     * @return 可写入 Mapper 的字面量。没填或去掉通配符后没有字时为空
     */
    public static String like(String value) {
        String text = blankToNull(value);
        // 没填就不做模糊查询。
        if (text == null) {
            return null;
        }
        // 用户输入里的通配符不能扩大成全表匹配。
        text = text.replace("%", "").replace("_", "");
        // 去掉通配符后没有字，按不筛选，避免 LIKE '%%'。
        return text.isEmpty() ? null : text;
    }
}
