package com.search.common.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

    String title() default "";

    /**
     * 业务类型：1-新增, 2-修改, 3-删除, 4-授权, 5-导出, 6-导入, 7-强退, 8-生成代码, 9-清空数据, 0-其他
     */
    int businessType() default 0;

    /**
     * 操作类别：0-其它, 1-后台用户, 2-手机端用户
     */
    int operatorType() default 1;
}