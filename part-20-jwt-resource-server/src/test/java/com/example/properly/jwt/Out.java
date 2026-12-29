package com.example.properly.jwt;

/** Short, exact lines for the article. */
final class Out {

    /** The status, plus the WWW-Authenticate error description (or the body when the request got through). */
    static String result(Api.Resp r) {
        String www = r.wwwAuthenticate();
        if (www != null && www.contains("error_description=\"")) {
            String d = www.substring(www.indexOf("error_description=\"") + 19);
            return r.status() + " " + d.substring(0, d.indexOf('"')).replace("An error occurred while attempting to decode the Jwt: ", "");
        }
        return r.status() + (r.body().isEmpty() ? "" : " " + r.body());
    }

    static void print(String label, Api.Resp r) {
        System.out.println("=== " + label + " -> " + result(r));
    }
}
