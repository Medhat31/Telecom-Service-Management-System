package com.group5.telecom.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

public class JsonUtil {
    private static final Gson gson = new GsonBuilder()
            .setDateFormat("yyyy-MM-dd HH:mm:ss")
            .serializeNulls()
            .create();

    public static Gson getGson() {
        return gson;
    }

    public static <T> T fromJson(HttpServletRequest request, Class<T> classOfT) throws IOException {
        return gson.fromJson(request.getReader(), classOfT);
    }

    public static void toJson(HttpServletResponse response, Object src) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try (PrintWriter out = response.getWriter()) {
            gson.toJson(src, out);
            out.flush();
        }
    }
}
