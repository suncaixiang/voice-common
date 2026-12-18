package com.voice.common.bean;

import com.voice.common.error.BizException;
import com.voice.common.error.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serial;
import java.io.Serializable;

/**
 * 提供按属性复制到另一个对象的能力。
 *
 * @author scx
 */
public class AbstractObject implements Serializable {
    private static final Logger log = LoggerFactory.getLogger(AbstractObject.class);
    @Serial
    private static final long serialVersionUID = -6161190888504756144L;

    /**
     * 新建目标类型，并复制同名属性。
     */
    public <T> T clone(Class<T> targetClazz) {
        // 没有目标类型无法实例化，当内部错误。
        if (targetClazz == null) {
            throw new BizException(ErrorCode.INTERNAL, "转换数据异常");
        }
        try {
            T target = targetClazz.getDeclaredConstructor().newInstance();
            BeanCopierUtils.copyProperties(this, target);
            return target;
        } catch (BizException ex) {
            // 复制器已经转成业务异常，再包一层会丢掉原来的码。
            throw ex;
        } catch (Exception ex) {
            // 无参构造或复制失败对外仍是内部错误，细节只进日志。
            log.error("转换数据异常，className:{}", targetClazz.getName(), ex);
            throw new BizException(ErrorCode.INTERNAL, "转换数据异常", ex);
        }
    }

    /**
     * 把同名属性复制到已有对象。
     */
    public <T> T clone(T target) {
        // 目标已由调用方建好，只填同名属性，引用仍是原来那个。
        BeanCopierUtils.copyProperties(this, target);
        return target;
    }
}
