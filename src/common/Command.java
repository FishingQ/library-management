package common;

public enum Command {
    // 用户认证
    LOGIN,
    REGISTER,

    // 单条图书操作
    ADD,
    DELETE,
    DELETE_BY_NAME,
    UPDATE,
    SEARCH_ALL,
    SEARCH_BY_ID,
    SEARCH_BY_NAME,
    SEARCH_BY_AUTHOR,

    // 批量操作
    BATCH_ADD,
    BATCH_DELETE,

    // Excel 导入导出
    EXPORT_EXCEL,
    IMPORT_EXCEL,

    // 退出
    EXIT
}
