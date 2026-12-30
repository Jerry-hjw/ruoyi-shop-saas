package com.ruoyi.common.annotation.excel;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelStatu {
	int length() default 15;
	int width() default 5000;
	String name() default "";
	String red() default "";
	String green()default "";
}
