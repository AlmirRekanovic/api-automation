package app.config;

public class Config {
    public static final String BASE_URL = setenv("BASE_URL", "https://fakerestapi.azurewebsites.net");
    public static final String API_TOKEN = setenv("API_TOKEN", ""); // optional
    public static final boolean LOG_HTTP = Boolean.parseBoolean(setenv("LOG_HTTP", "true"));

    private static String setenv(String k, String def) {
        String v = System.getenv(k);
        return (v == null || v.isBlank()) ? def : v;
    }
}
