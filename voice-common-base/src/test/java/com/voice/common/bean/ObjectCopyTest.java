package com.voice.common.bean;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证同名属性复制和列表空值约定。
 *
 * @author scx
 */
class ObjectCopyTest {
    @Test
    void cloneCopiesSameNameProperties() {
        Source source = new Source();
        source.setMenuName("账号管理");
        source.setSort(2);

        Target target = source.clone(Target.class);

        assertEquals("账号管理", target.getMenuName());
        assertEquals(2, target.getSort());
    }

    @Test
    void convertListSkipsNullAndEmpty() {
        Source source = new Source();
        source.setMenuName("角色管理");
        source.setSort(1);

        List<Target> copied = ObjectUtils.convertList(Arrays.asList(source, null), Target.class);
        assertEquals(1, copied.size());
        assertEquals("角色管理", copied.get(0).getMenuName());
        assertTrue(ObjectUtils.convertList(List.of(), Target.class).isEmpty());
    }

    /**
     * 复制源，提供标准属性访问器。
     *
     * @author scx
     */
    public static class Source extends AbstractObject {
        /** 菜单显示名称。 */
        private String menuName;
        /** 菜单排序值。 */
        private Integer sort;

        public String getMenuName() {
            return menuName;
        }

        public void setMenuName(String menuName) {
            this.menuName = menuName;
        }

        public Integer getSort() {
            return sort;
        }

        public void setSort(Integer sort) {
            this.sort = sort;
        }
    }

    /**
     * 无需继承复制基类的目标对象。
     *
     * @author scx
     */
    public static class Target {
        /** 菜单显示名称。 */
        private String menuName;
        /** 菜单排序值。 */
        private Integer sort;

        public String getMenuName() {
            return menuName;
        }

        public void setMenuName(String menuName) {
            this.menuName = menuName;
        }

        public Integer getSort() {
            return sort;
        }

        public void setSort(Integer sort) {
            this.sort = sort;
        }
    }
}
