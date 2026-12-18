package com.voice.common.bean;

import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 批量把对象复制成另一种类型。
 *
 * @author scx
 */
public final class ObjectUtils {
    private ObjectUtils() {
    }

    /** 保留非空元素的原始顺序。空输入返回可修改的空列表，空元素不占位。 */
    public static <T> List<T> convertList(List<? extends AbstractObject> sourceList, Class<T> targetClazz) {
        // 空名单返回空列表，调用方不用再判 null。
        if (CollectionUtils.isEmpty(sourceList)) {
            return new ArrayList<>();
        }
        List<T> targetList = new ArrayList<>(sourceList.size());
        for (AbstractObject source : sourceList) {
            // 空元素跳过，对 null 复制会变成内部错误。
            if (source != null) {
                targetList.add(source.clone(targetClazz));
            }
        }
        return targetList;
    }
}
