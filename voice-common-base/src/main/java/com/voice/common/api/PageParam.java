package com.voice.common.api;

import lombok.EqualsAndHashCode;
import com.voice.common.bean.AbstractObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 分页查询的页码和每页条数。
 *
 * @author scx
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class PageParam extends AbstractObject {
    /** 页码，从 1 开始。 */
    @Schema(description = "页码，从 1 开始")
    private Integer page;
    /** 每页条数。 */
    @Schema(description = "每页条数")
    private Integer size;
}
