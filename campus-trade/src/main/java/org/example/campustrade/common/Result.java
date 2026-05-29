package org.example.campustrade.common;

/**
 * ClassName: Result
 *
 * @Author 高宇
 * @Create 2026/5/22 15:20
 * @Version 1.0
 */

    public class Result<T> {
        private Integer code;
        private String msg;
        private T data;

        public static <T> Result<T> success(T data) {
            Result<T> result = new Result<>();
            result.setCode(200);
            result.setMsg("success");
            result.setData(data);
            return result;
        }

        public static <T> Result<T> success() {
            return success(null);
        }

        public static <T> Result<T> error(String msg) {
            Result<T> result = new Result<>();
            result.setCode(500);
            result.setMsg(msg);
            result.setData(null);
            return result;
        }

        public Integer getCode() { return code; }
        public void setCode(Integer code) { this.code = code; }
        public String getMsg() { return msg; }
        public void setMsg(String msg) { this.msg = msg; }
        public T getData() { return data; }
        public void setData(T data) { this.data = data; }
    }

