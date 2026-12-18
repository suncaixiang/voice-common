package com.voice.common.bean;

import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;
import org.springframework.cglib.beans.BeanCopier;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 按同名、同类型属性复制对象，并缓存复制器。
 *
 * @author scx
 */
public final class BeanCopierUtils {
    /** 按源和目标类型缓存生成的复制器，避免每次转换重复生成字节码。 */
    private static final ConcurrentMap<String, BeanCopier> CACHE = new ConcurrentHashMap<>();

    private BeanCopierUtils() {
    }

    /** 浅复制同名且类型兼容的 Bean 属性。调用方负责处理敏感字段和类型转换。 */
    public static void copyProperties(Object source, Object target) {
        // 源或目标为空无法按属性拷，当内部错误。
        if (source == null || target == null) {
            throw new BizException(ErrorCode.INTERNAL, "转换数据异常");
        }
        String cacheKey = source.getClass().getName() + "->" + target.getClass().getName();
        // 同一对类型只生成一次复制器。false：类型对不上的字段跳过，不做转换。
        BeanCopier copier = CACHE.computeIfAbsent(cacheKey, key -> BeanCopier.create(source.getClass(), target.getClass(), false));
        copier.copy(source, target, null);
    }
}
