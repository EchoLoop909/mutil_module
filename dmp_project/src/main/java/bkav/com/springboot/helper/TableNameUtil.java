package bkav.com.springboot.helper;

import bkav.com.springboot.models.Entities.DataTable;

import javax.persistence.Table;

public class TableNameUtil {

    public static String getTableName(Class<?> clazz) {
        Table tableAnnotation = clazz.getAnnotation(Table.class);
        if (tableAnnotation != null && !tableAnnotation.name().isEmpty()) {
            return tableAnnotation.name();
        } else {
            return clazz.getSimpleName();
        }
    }
}
